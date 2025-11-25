package com.brogaming.tsagent.embedding

import android.content.Context

class TextTokenizer(context: Context) {

    private val vocab: Map<String, Int>

    init {
        val vocabStream = context.assets.open("tokenizer.json")
        vocab = vocabStream.bufferedReader().useLines { lines ->
            lines.mapIndexed { idx, token -> token to idx }.toMap()
        }
    }

    private val unkId = vocab["[UNK]"] ?: 100
    private val clsId = vocab["[CLS]"] ?: 101
    private val sepId = vocab["[SEP]"] ?: 102

    fun encode(text: String, maxLen: Int = 512): LongArray {
        val tokens = wordPieceTokenize(text)
        val ids = mutableListOf<Int>()

        ids.add(clsId)
        tokens.forEach { t -> ids.add(vocab[t] ?: unkId) }
        ids.add(sepId)

        // pad / truncate
        return if (ids.size >= maxLen) {
            ids.take(maxLen).map { it.toLong() }.toLongArray()
        } else {
            val padded = ids.toMutableList()
            while (padded.size < maxLen) padded.add(0) // PAD = 0
            padded.map { it.toLong() }.toLongArray()
        }
    }

    private fun wordPieceTokenize(text: String): List<String> {
        val out = mutableListOf<String>()
        val words = text.trim().lowercase().split(" ")

        for (word in words) {
            var current = word
            var subTokens = mutableListOf<String>()

            while (current.isNotEmpty()) {
                var found = false
                for (i in current.length downTo 1) {
                    val part = if (subTokens.isEmpty()) current.substring(0, i)
                    else "##" + current.substring(0, i)

                    if (vocab.containsKey(part)) {
                        subTokens.add(part)
                        current = current.substring(i)
                        found = true
                        break
                    }
                }
                if (!found) {
                    subTokens = mutableListOf("[UNK]")
                    break
                }
            }
            out.addAll(subTokens)
        }
        return out
    }
}
