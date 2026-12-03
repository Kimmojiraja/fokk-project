# Fokk AI Edge Relay (Cloudflare Worker)

Deploying this worker moves your LLM API keys off the Android APK onto Cloudflare's global edge, adds per-IP rate limiting, and enables automatic failover across Groq, Gemini, Mistral, Zhipu, and OpenRouter.

## 1. Deploy to Cloudflare Workers

```bash
npm install -g wrangler
wrangler login
cd cloudflare-worker

# Configure provider secrets (comma-separated supported for multi-org scaling)
wrangler secret put GROQ_API_KEYS
wrangler secret put GEMINI_API_KEYS
wrangler secret put MISTRAL_API_KEYS
wrangler secret put ZHIPU_API_KEY
wrangler secret put OPENROUTER_API_KEY

# Optional shared client auth token matching FOKK_AI_RELAY_TOKEN
wrangler secret put FOKK_RELAY_TOKEN

wrangler deploy
```

## 2. Connect the Android App

Add these to your GitHub Actions CI secrets (`FOKK_AI_BUNDLE` or env vars) or `local.properties`:

```properties
FOKK_AI_RELAY_URL=https://fokk-ai-relay.<your-subdomain>.workers.dev
FOKK_AI_RELAY_TOKEN=<same optional FOKK_RELAY_TOKEN>
```

Once `FOKK_AI_RELAY_URL` is set, [FokkAiEngine](../app/src/main/java/com/adshield/app/engine/FokkAiEngine.kt) routes requests through the edge relay first (with automatic fallback to any direct keys if the relay is unreachable).

## 3. Scaling Tips (Free -> Thousands of Users)
- **OpenRouter**: Add at least `$10` credits once so `:free` models increase from `50` RPD to `1,000` RPD.
- **Groq**: Multiple keys in `GROQ_API_KEYS` only multiply quota (`200K` TPD / `8K` TPM) when created under **separate Groq organizations**.
- **Production volume**: Put a paid Gemini Flash / Groq Paid key inside `GEMINI_API_KEYS` / `GROQ_API_KEYS` on the worker so heavy concurrent traffic never hits free-tier `429` limits.
