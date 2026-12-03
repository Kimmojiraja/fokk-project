/**
 * Fokk AI Production Edge Relay (Cloudflare Worker)
 *
 * Moves API keys off the Android APK onto Cloudflare's global edge, adds automatic
 * multi-provider failover across Gemini, Groq, Mistral, Zhipu, and OpenRouter,
 * enforces basic per-IP burst protection, and supports OpenAI SSE streaming.
 */

const GROQ_URL = "https://api.groq.com/openai/v1/chat/completions";
const CEREBRAS_URL = "https://api.cerebras.ai/v1/chat/completions";
const NVIDIA_URL = "https://integrate.api.nvidia.com/v1/chat/completions";
const GEMINI_OPENAI_URL = "https://generativelanguage.googleapis.com/v1beta/openai/chat/completions";
const MISTRAL_URL = "https://api.mistral.ai/v1/chat/completions";
const ZHIPU_URL = "https://open.bigmodel.cn/api/paas/v4/chat/completions";
const OPENROUTER_URL = "https://openrouter.ai/api/v1/chat/completions";

// Ephemeral per-isolate IP burst window (stops naive abuse before hitting paid limits)
const ipWindows = new Map();
const BURST_WINDOW_MS = 60_000;
const BURST_MAX_REQ_PER_MIN = 25;

function allowRequest(ip) {
  const now = Date.now();
  const entry = ipWindows.get(ip);
  if (!entry || now - entry.start > BURST_WINDOW_MS) {
    if (ipWindows.size > 5000) ipWindows.clear();
    ipWindows.set(ip, { start: now, count: 1 });
    return true;
  }
  if (entry.count >= BURST_MAX_REQ_PER_MIN) return false;
  entry.count += 1;
  return true;
}

function splitKeys(raw) {
  return (raw || "").split(",").map((s) => s.trim()).filter(Boolean);
}

function buildUpstreamCandidates(env, needVision) {
  const candidates = [];
  const groqKeys = splitKeys(env.GROQ_API_KEYS);
  const cerebrasKeys = splitKeys(env.CEREBRAS_API_KEYS);
  const nvidiaKeys = splitKeys(env.NVIDIA_API_KEYS);
  const geminiKeys = splitKeys(env.GEMINI_API_KEYS);
  const mistralKeys = splitKeys(env.MISTRAL_API_KEYS);
  const zhipuKeys = splitKeys(env.ZHIPU_API_KEY);
  const orKeys = splitKeys(env.OPENROUTER_API_KEY);

  if (needVision) {
    for (const k of geminiKeys) {
      candidates.push({ url: GEMINI_OPENAI_URL, key: k, model: "gemini-2.5-flash", headers: {} });
    }
    for (const k of orKeys) {
      candidates.push({
        url: OPENROUTER_URL,
        key: k,
        model: "nvidia/nemotron-3.5-super-vl:free",
        headers: { "HTTP-Referer": "https://fokk.app", "X-Title": "Fokk Browser AI" },
      });
    }
    return candidates;
  }

  for (const k of groqKeys) {
    candidates.push({ url: GROQ_URL, key: k, model: "openai/gpt-oss-120b", headers: {} });
  }
  for (const k of cerebrasKeys) {
    candidates.push({ url: CEREBRAS_URL, key: k, model: "llama-3.3-70b", headers: {} });
  }
  for (const k of geminiKeys) {
    candidates.push({ url: GEMINI_OPENAI_URL, key: k, model: "gemini-2.5-flash", headers: {} });
  }
  for (const k of nvidiaKeys) {
    candidates.push({ url: NVIDIA_URL, key: k, model: "meta/llama-3.3-70b-instruct", headers: {} });
  }
  for (const k of groqKeys) {
    candidates.push({ url: GROQ_URL, key: k, model: "qwen/qwen3.8-27b", headers: {} });
  }
  for (const k of mistralKeys) {
    candidates.push({ url: MISTRAL_URL, key: k, model: "ministral-14b-latest", headers: {} });
  }
  for (const k of groqKeys) {
    candidates.push({ url: GROQ_URL, key: k, model: "openai/gpt-oss-20b", headers: {} });
  }
  for (const k of zhipuKeys) {
    candidates.push({ url: ZHIPU_URL, key: k, model: "glm-4.5-flash", headers: {} });
  }
  for (const k of orKeys) {
    candidates.push({
      url: OPENROUTER_URL,
      key: k,
      model: "google/gemma-4-31b-it:free",
      headers: { "HTTP-Referer": "https://fokk.app", "X-Title": "Fokk Browser AI" },
    });
  }
  return candidates;
}

export default {
  async fetch(request, env) {
    const url = new URL(request.url);
    if (request.method === "GET" && (url.pathname === "/" || url.pathname === "/v1/health")) {
      return Response.json({ ok: true, service: "fokk-ai-relay" });
    }

    if (request.method !== "POST" || !url.pathname.endsWith("/chat/completions")) {
      return Response.json({ error: "Not found" }, { status: 404 });
    }

    const requiredToken = (env.FOKK_RELAY_TOKEN || "").trim();
    if (requiredToken) {
      const auth = (request.headers.get("Authorization") || "").replace(/^Bearer\s+/i, "").trim();
      if (auth !== requiredToken) {
        return Response.json({ error: "Unauthorized" }, { status: 401 });
      }
    }

    const clientIp = request.headers.get("CF-Connecting-IP") || "unknown";
    if (!allowRequest(clientIp)) {
      return Response.json({ error: "Rate limit exceeded" }, { status: 429 });
    }

    let payload;
    try {
      payload = await request.json();
    } catch {
      return Response.json({ error: "Invalid JSON body" }, { status: 400 });
    }

    const needVision = payload.model === "fokk-vision" ||
      (Array.isArray(payload.messages) &&
        payload.messages.some((m) => Array.isArray(m.content) && m.content.some((p) => p.type === "image_url")));

    const candidates = buildUpstreamCandidates(env, needVision);
    if (candidates.length === 0) {
      return Response.json({ error: "No upstream providers configured on relay" }, { status: 503 });
    }

    // Rotate starting Tier-1 candidate per request for smooth distribution across keys/orgs
    const offset = Math.floor(Math.random() * Math.min(3, candidates.length));
    const ordered = [...candidates.slice(offset), ...candidates.slice(0, offset)];

    let lastStatus = 502;
    let lastError = "Upstream unavailable";

    for (const target of ordered) {
      try {
        const upstreamBody = {
          ...payload,
          model: target.model,
          max_tokens: Math.min(Number(payload.max_tokens) || 4096, 4096),
        };
        const res = await fetch(target.url, {
          method: "POST",
          headers: {
            "Content-Type": "application/json",
            "Authorization": `Bearer ${target.key}`,
            ...target.headers,
          },
          body: JSON.stringify(upstreamBody),
        });

        if (res.ok) {
          const headers = new Headers(res.headers);
          headers.set("X-Fokk-Upstream-Model", target.model);
          return new Response(res.body, { status: res.status, headers });
        }

        lastStatus = res.status;
        lastError = await res.text().catch(() => res.statusText);
      } catch (err) {
        lastError = String(err);
      }
    }

    return Response.json({ error: lastError.slice(0, 400) }, { status: lastStatus });
  },
};
