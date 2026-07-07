package com.bm.dana.feature.keyboard.prediction

class AutocompleteTrie {
    private class TrieNode {
        val children = mutableMapOf<Char, TrieNode>()
        var isWord = false
        var word: String? = null
        var frequency: Int = 0
    }

    private val root = TrieNode()

    fun insert(word: String, frequency: Int) {
        if (word.isBlank()) return
        val normalized = word.lowercase().trim()
        var current = root
        for (char in normalized) {
            current = current.children.getOrPut(char) { TrieNode() }
        }
        current.isWord = true
        current.word = normalized
        current.frequency = frequency
    }

    fun getSuggestions(prefix: String, limit: Int = 3): List<String> {
        if (prefix.isBlank()) return emptyList()
        val normalized = prefix.lowercase().trim()
        var current = root
        
        // Traverse to the end of the prefix
        for (char in normalized) {
            current = current.children[char] ?: return emptyList()
        }

        // Collect all words under this prefix branch
        val results = mutableListOf<TrieNode>()
        collectWords(current, results)

        // Sort by frequency (highest score first) and return words list
        return results
            .sortedByDescending { it.frequency }
            .take(limit)
            .mapNotNull { it.word }
    }

    private fun collectWords(node: TrieNode, results: MutableList<TrieNode>) {
        if (node.isWord) {
            results.add(node)
        }
        for (child in node.children.values) {
            collectWords(child, results)
        }
    }
}
