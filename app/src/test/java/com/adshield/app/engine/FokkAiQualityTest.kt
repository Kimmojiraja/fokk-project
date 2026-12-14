package com.adshield.app.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FokkAiQualityTest {

    @Test
    fun `wikipedia visual relevance rejects unrelated films and directors on song queries`() {
        assertFalse(
            FokkSearchAggregator.isWikipediaVisualTitleRelevant(
                entityQuery = "Nadaaniyan",
                candidateTitle = "Mersal",
                candidateDesc = "2017 Tamil action film by Atlee",
                contextHint = "song"
            )
        )
        assertFalse(
            FokkSearchAggregator.isWikipediaVisualTitleRelevant(
                entityQuery = "Quercus Productions",
                candidateTitle = "Sooraj Barjatya",
                candidateDesc = "Indian film director",
                contextHint = "song"
            )
        )
        assertFalse(
            FokkSearchAggregator.isWikipediaVisualTitleRelevant(
                entityQuery = "Akshath",
                candidateTitle = "Bachelor Party (2024 film)",
                candidateDesc = "2024 Indian Malayalam-language comedy film",
                contextHint = "song"
            )
        )
        assertTrue(
            FokkSearchAggregator.isWikipediaVisualTitleRelevant(
                entityQuery = "Jon Jones",
                candidateTitle = "Jon Jones",
                candidateDesc = "American mixed martial artist",
                contextHint = ""
            )
        )
    }

    @Test
    fun `sanitizeLlmOutput strips YouTube description artifacts and fixes punctuation spaces`() {
        val raw = "The song released under Universal Music Group in 2024 YouTube description [1] . It spread across Instagram in mid-2024 [2] ."
        val cleaned = FokkAiEngine.sanitizeLlmOutput(raw)
        assertFalse(cleaned.contains("YouTube description", ignoreCase = true))
        assertFalse(cleaned.contains(" [1] ."))
        assertFalse(cleaned.contains(" [2] ."))
        assertTrue(cleaned.contains("2024[1].") || cleaned.contains("2024 [1]."))
        assertTrue(cleaned.contains("mid-2024[2].") || cleaned.contains("mid-2024 [2]."))
    }

    @Test
    fun `deduplicateParagraphs removes redundant repeated credit paragraphs`() {
        val input = """
            Akshath Acharya created "Nadaaniyan" as an indie-pop ode to innocent love.

            Production credits list Akshath Acharya as composer, lyricist, producer, and vocalist, with Abhishek Ghatak handling mix-mastering and Sharic Sequeira directing the video under Universal Music Group in 2024.

            Production support comes from Abhishek Ghatak (mix-master) and Sharic Sequeira (video direction), released under Universal Music Group in 2024 with Akshath Acharya as vocalist, composer, and producer.

            **Bottom Line** — "Nadaaniyan" became a breakout 2024 viral indie track.
        """.trimIndent()

        val deduped = FokkAiEngine.deduplicateParagraphs(input)
        val firstCreditIdx = deduped.indexOf("Abhishek Ghatak")
        val lastCreditIdx = deduped.lastIndexOf("Abhishek Ghatak")
        assertTrue(firstCreditIdx >= 0)
        assertEquals(firstCreditIdx, lastCreditIdx)
        assertTrue(deduped.contains("Bottom Line"))
    }

    @Test
    fun `cleanPublisherName formats Indian outlets and sports sources cleanly`() {
        assertEquals("HerZindagi", FokkSearchAggregator.cleanPublisherName("www.herzindagi.com"))
        assertEquals("Indian Express", FokkSearchAggregator.cleanPublisherName("indianexpress.com"))
        assertEquals("The Hindu", FokkSearchAggregator.cleanPublisherName("www.thehindu.com"))
        assertEquals("Apple Music", FokkSearchAggregator.cleanPublisherName("music.apple.com"))
        assertEquals("UFC", FokkSearchAggregator.cleanPublisherName("www.ufc.com"))
    }
}
