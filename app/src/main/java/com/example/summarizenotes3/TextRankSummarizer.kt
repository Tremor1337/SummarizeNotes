package com.example.summarizenotes3

import java.util.Locale
import kotlin.math.sqrt

object TextRankSummarizer {
    fun summarize(raw: String, maxSentences: Int = 5): String {
        val text = raw.replace("\n", " ").trim()
        val sentences = text.split(Regex("(?<=[.!?])\\s+")).map { it.trim() }.filter { it.isNotEmpty() }
        if (sentences.isEmpty()) return "No content."
        if (sentences.size <= maxSentences) return sentences.joinToString("\n") { "• $it" }

        val tokens = sentences.map { tokenize(it) }
        val scores = DoubleArray(sentences.size)
        for (i in sentences.indices) for (j in i + 1 until sentences.size) {
            val sim = cosine(tokens[i], tokens[j])
            scores[i] += sim; scores[j] += sim
        }
        val top = sentences.indices.sortedByDescending { scores[it] }.take(maxSentences).sorted()
        return top.map { sentences[it].trim() }.joinToString("\n") { "• $it" }
    }

    private fun tokenize(s: String): List<String> {
        val cleaned = s.lowercase(Locale.getDefault()).replace(Regex("[^a-z0-9\\s]"), " ")
        return cleaned.split(Regex("\\s+")).filter { it.length > 2 }
    }
    private fun cosine(a: List<String>, b: List<String>): Double {
        val va = a.groupingBy { it }.eachCount()
        val vb = b.groupingBy { it }.eachCount()
        var dot = 0.0; var na = 0.0; var nb = 0.0
        val keys = (va.keys + vb.keys).toSet()
        for (k in keys) {
            val x = va[k]?.toDouble() ?: 0.0
            val y = vb[k]?.toDouble() ?: 0.0
            dot += x*y; na += x*x; nb += y*y
        }
        return if (na==0.0 || nb==0.0) 0.0 else dot / (sqrt(na)*sqrt(nb))
    }
}
