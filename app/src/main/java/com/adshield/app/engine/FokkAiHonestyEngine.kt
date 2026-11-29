package com.adshield.app.engine

/**
 * FokkAiHonestyEngine — Fokk AI Anti-Hallucination & Confidence Layer
 *
 * Purpose:
 *   This utility object is the honesty backbone of Fokk AI. It evaluates
 *   model responses for confidence signals, decides when to show uncertainty
 *   badges in the UI, and flags answers that contain critical facts (numbers,
 *   dates, scores, medical/legal/financial info) that the user should verify.
 *
 * Design Philosophy:
 *   - Honesty IS the product. We prefer a "I'm not certain" label over a
 *     confident wrong answer every single time.
 *   - Critical facts (prices, drug names, legal citations, sports scores,
 *     election results) ALWAYS get a verification nudge.
 *   - Low/uncertain confidence answers get a visible badge so the user
 *     knows to double-check before acting on the information.
 *
 * Used by:
 *   - FokkAiEngine.kt  (evaluateResponseConfidence, stripOverconfidenceMarkers)
 *   - UI layer (FokkAiFragment / FokkAiViewModel) for badge rendering
 *
 * @version 1.0
 * @since Fokk AI 4.0
 */
object FokkAiHonestyEngine {

    // ─────────────────────────────────────────────────────────────────────────
    // 1. Confidence Badge Decisions
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Returns true when the response's confidence level is low enough that
     * the UI should render an "Unverified" or "Low confidence" badge.
     *
     * Show badge when:
     *   - Level is LOW  → answer has very few corroborating signals
     *   - Level is UNCERTAIN → model hedging detected ("may", "might", "could be")
     */
    fun shouldShowUncertaintyBadge(signal: ConfidenceSignal): Boolean {
        return signal.level == ConfidenceLevel.LOW || signal.level == ConfidenceLevel.UNCERTAIN
    }

    /**
     * Returns true when any source is live (pulled from the web in this session).
     * Used to show a "Live sources" badge vs a "Knowledge cutoff" badge.
     */
    fun hasLiveSources(signal: ConfidenceSignal): Boolean {
        return signal.sourceCount > 0
    }

    /**
     * Returns a human-readable uncertainty label for the UI badge.
     *
     * Examples:
     *   "Unverified — no live sources checked"
     *   "Low confidence — limited corroboration"
     *   "High confidence — 4 sources agree"
     */
    fun getUncertaintyLabel(signal: ConfidenceSignal): String {
        return when (signal.level) {
            ConfidenceLevel.HIGH -> {
                val src = if (signal.sourceCount > 0) " — ${signal.sourceCount} sources agree" else ""
                "High confidence$src"
            }
            ConfidenceLevel.MEDIUM -> {
                val src = if (signal.sourceCount > 0) " — ${signal.sourceCount} source(s)" else " — limited data"
                "Moderate confidence$src"
            }
            ConfidenceLevel.LOW -> {
                if (signal.sourceCount == 0)
                    "Unverified — no live sources checked"
                else
                    "Low confidence — limited corroboration"
            }
            ConfidenceLevel.UNCERTAIN -> {
                "Uncertain — verify before acting on this"
            }
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // 2. Critical Fact Detection
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Returns true when the answer text contains critical facts that the user
     * should independently verify — regardless of confidence level.
     *
     * Critical fact categories:
     *   - Numeric claims: prices, percentages, statistics, scores
     *   - Dates & deadlines (specific years, "as of YYYY")
     *   - Medical information (drug names, dosages, diagnoses)
     *   - Legal references (court cases, laws, regulations)
     *   - Financial data (stock prices, earnings, rates)
     *   - Election/political results
     *   - Sports scores / standings
     *
     * This triggers a secondary nudge in the UI: "Contains specific facts —
     * always verify before making decisions."
     */
    fun isCriticalFact(text: String): Boolean {
        val lower = text.lowercase()

        // Numeric patterns: percentages, currency, large numbers
        val hasNumbers = Regex("""\b\d+(\.\d+)?[\s]?(%|percent|billion|million|trillion|\$|€|₹|£)\b""")
            .containsMatchIn(text) ||
            Regex("""\b(19|20)\d{2}\b""").containsMatchIn(text) // years

        // Medical keywords
        val hasMedical = MEDICAL_KEYWORDS.any { lower.contains(it) }

        // Legal keywords
        val hasLegal = LEGAL_KEYWORDS.any { lower.contains(it) }

        // Financial keywords
        val hasFinancial = FINANCIAL_KEYWORDS.any { lower.contains(it) }

        // Sports scores/standings
        val hasSports = SPORTS_KEYWORDS.any { lower.contains(it) }

        return hasNumbers || hasMedical || hasLegal || hasFinancial || hasSports
    }

    /**
     * Returns the category label for the most critical fact type found,
     * for display in the UI nudge text. E.g., "medical info", "legal reference".
     */
    fun getCriticalFactCategory(text: String): String {
        val lower = text.lowercase()
        return when {
            MEDICAL_KEYWORDS.any { lower.contains(it) } -> "medical information"
            LEGAL_KEYWORDS.any { lower.contains(it) }   -> "legal reference"
            FINANCIAL_KEYWORDS.any { lower.contains(it) } -> "financial data"
            SPORTS_KEYWORDS.any { lower.contains(it) }  -> "sports result"
            Regex("""\b(19|20)\d{2}\b""").containsMatchIn(text) -> "date or year"
            else -> "specific statistic"
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // 3. Query Intent Detection (for follow-up generation)
    // ─────────────────────────────────────────────────────────────────────────

    enum class QueryIntent {
        SPORTS, NEWS, FINANCE, HEALTH, RECIPE, TECH, LEGAL, TRAVEL, GENERAL
    }

    /**
     * Detects the intent category of the user query. Used by FokkAiEngine
     * to generate contextually relevant follow-up questions rather than
     * generic "Tell me more" prompts.
     */
    fun detectQueryIntent(query: String): QueryIntent {
        val lower = query.lowercase()
        return when {
            SPORTS_QUERY_KEYWORDS.any { lower.contains(it) }   -> QueryIntent.SPORTS
            FINANCE_QUERY_KEYWORDS.any { lower.contains(it) }  -> QueryIntent.FINANCE
            HEALTH_QUERY_KEYWORDS.any { lower.contains(it) }   -> QueryIntent.HEALTH
            RECIPE_QUERY_KEYWORDS.any { lower.contains(it) }   -> QueryIntent.RECIPE
            TECH_QUERY_KEYWORDS.any { lower.contains(it) }     -> QueryIntent.TECH
            LEGAL_QUERY_KEYWORDS.any { lower.contains(it) }    -> QueryIntent.LEGAL
            TRAVEL_QUERY_KEYWORDS.any { lower.contains(it) }   -> QueryIntent.TRAVEL
            NEWS_QUERY_KEYWORDS.any { lower.contains(it) }     -> QueryIntent.NEWS
            else -> QueryIntent.GENERAL
        }
    }

    /**
     * Returns 3 contextually relevant follow-up question suggestions
     * based on the detected query intent and the answer text.
     *
     * These are shown as tappable chips in the UI beneath the AI answer.
     */
    fun buildIntentAwareFollowUps(query: String, answer: String): List<String> {
        return when (detectQueryIntent(query)) {
            QueryIntent.SPORTS -> listOf(
                "What's the current standings in this league?",
                "Who are the key players to watch?",
                "What are the upcoming fixtures?"
            )
            QueryIntent.FINANCE -> listOf(
                "What's the risk level of this investment?",
                "How does this compare to index performance?",
                "What do analysts say about the outlook?"
            )
            QueryIntent.HEALTH -> listOf(
                "Are there any known side effects?",
                "What do major medical bodies recommend?",
                "Should I consult a doctor before trying this?"
            )
            QueryIntent.RECIPE -> listOf(
                "What can I substitute for this ingredient?",
                "How do I store leftovers properly?",
                "What pairs well with this dish?"
            )
            QueryIntent.TECH -> listOf(
                "What are the alternatives to this?",
                "What are the known limitations?",
                "How does the community rate this?"
            )
            QueryIntent.LEGAL -> listOf(
                "Does this vary by jurisdiction?",
                "What are the recent case precedents?",
                "Should I get legal advice on this?"
            )
            QueryIntent.TRAVEL -> listOf(
                "What's the best time of year to visit?",
                "What visa requirements apply?",
                "What are the top safety tips for this destination?"
            )
            QueryIntent.NEWS -> listOf(
                "What's the broader context here?",
                "What do different news outlets say about this?",
                "What are the likely next developments?"
            )
            QueryIntent.GENERAL -> listOf(
                "Can you give a simpler explanation?",
                "What's the most important thing to know here?",
                "Where can I learn more about this?"
            )
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // 4. Keyword Lists (private)
    // ─────────────────────────────────────────────────────────────────────────

    private val MEDICAL_KEYWORDS = setOf(
        "mg", "dosage", "dose", "drug", "medicine", "medication", "symptom",
        "diagnosis", "treatment", "clinical", "trial", "vaccine", "antibiotic",
        "prescription", "side effect", "adverse", "therapy", "surgery",
        "cancer", "diabetes", "hypertension", "depression", "anxiety",
        "fda approved", "who recommends", "study found", "patients", "placebo"
    )

    private val LEGAL_KEYWORDS = setOf(
        "law", "regulation", "statute", "act of", "court ruled", "supreme court",
        "legal", "illegal", "liable", "liability", "lawsuit", "plaintiff",
        "defendant", "verdict", "jurisdiction", "contract", "gdpr", "hipaa",
        "section ", "article ", "clause ", "amendment", "rights"
    )

    private val FINANCIAL_KEYWORDS = setOf(
        "stock price", "share price", "market cap", "earnings", "revenue",
        "profit", "loss", "ipo", "quarterly", "dividend", "interest rate",
        "inflation", "gdp", "fiscal", "portfolio", "investment return",
        "analyst", "rating", "buy", "sell", "hold", "forecast"
    )

    private val SPORTS_KEYWORDS = setOf(
        "score", "won", "lost", "championship", "league table", "standings",
        "goal", "points", "ranking", "tournament", "world cup", "playoff",
        "fixture", "match result", "season record", "batting average",
        "wicket", "transfer fee", "market value"
    )

    private val SPORTS_QUERY_KEYWORDS = setOf(
        "score", "match", "game", "sport", "cricket", "football", "soccer",
        "ipl", "nba", "nfl", "premier league", "la liga", "bundesliga",
        "wimbledon", "us open", "grand prix", "f1", "olympics", "player"
    )

    private val FINANCE_QUERY_KEYWORDS = setOf(
        "stock", "share", "invest", "market", "price", "crypto", "bitcoin",
        "fund", "portfolio", "nifty", "sensex", "nasdaq", "s&p", "forex",
        "gold price", "mutual fund", "sip", "roi", "returns", "tax"
    )

    private val HEALTH_QUERY_KEYWORDS = setOf(
        "medicine", "drug", "symptom", "disease", "diet", "exercise",
        "calorie", "vitamin", "supplement", "cure", "treatment", "doctor",
        "hospital", "health", "medical", "nutrition", "weight loss", "fitness"
    )

    private val RECIPE_QUERY_KEYWORDS = setOf(
        "recipe", "cook", "bake", "ingredient", "dish", "meal", "food",
        "how to make", "preparation", "cuisine", "calories in", "how many calories"
    )

    private val TECH_QUERY_KEYWORDS = setOf(
        "programming", "code", "software", "app", "api", "framework", "library",
        "android", "ios", "kotlin", "python", "javascript", "typescript",
        "database", "server", "cloud", "ai model", "llm", "gpu", "benchmark"
    )

    private val LEGAL_QUERY_KEYWORDS = setOf(
        "law", "legal", "rights", "court", "sue", "contract", "regulation",
        "gdpr", "privacy", "copyright", "trademark", "patent", "tax law"
    )

    private val TRAVEL_QUERY_KEYWORDS = setOf(
        "travel", "visit", "trip", "visa", "hotel", "flight", "destination",
        "tourist", "tour", "country", "city", "currency", "exchange rate"
    )

    private val NEWS_QUERY_KEYWORDS = setOf(
        "news", "latest", "today", "breaking", "current", "happening",
        "election", "government", "policy", "conflict", "war", "protest",
        "economy", "inflation", "budget", "prime minister", "president"
    )
}
