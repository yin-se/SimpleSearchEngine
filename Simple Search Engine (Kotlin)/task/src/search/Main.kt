package search

import java.io.File

fun readDataFromFile(fileName: String): List<String> {
    return File(fileName).readLines()
}

// 1. Inverted Index maps words to Line Numbers (Indices), not the actual Strings
fun generateInvertedIndex(fileContent: List<String>): Map<String, List<Int>> {
    val invertedIndex = mutableMapOf<String, MutableList<Int>>()

    fileContent.forEachIndexed { index, line ->
        val words = line.split(Regex("\\s+"))
        for (word in words) {
            val key = word.lowercase()
            if (!invertedIndex.containsKey(key)) {
                invertedIndex[key] = mutableListOf()
            }
            // Avoid duplicate indices if a word appears twice in the same line
            if (invertedIndex[key]?.lastOrNull() != index) {
                invertedIndex[key]?.add(index)
            }
        }
    }
    return invertedIndex
}

// 2. Helper to get indices for a single word. Returns empty list if not found.
fun findIndicesForWord(word: String, invertedIndex: Map<String, List<Int>>): List<Int> {
    return invertedIndex[word.lowercase()] ?: emptyList()
}

fun processSearchQuery(fileContent: List<String>, invertedIndex: Map<String, List<Int>>) {
    println("Select a matching strategy: ALL, ANY, NONE")
    val strategy = readln().trim().uppercase()

    println("Enter a name or email to search all matching people.")
    val inputInfo = readln()
    if (inputInfo.isBlank()) return // Handle empty input gracefully

    val queries = inputInfo.lowercase().split(Regex("\\s+"))

    // We will store the resulting line numbers here
    var resultIndices: Set<Int> = emptySet()

    when (strategy) {
        "ALL" -> {
            // Start with the results of the first word
            resultIndices = findIndicesForWord(queries[0], invertedIndex).toSet()
            // Intersect with results of the remaining words
            for (i in 1 until queries.size) {
                val nextIndices = findIndicesForWord(queries[i], invertedIndex)
                resultIndices = resultIndices.intersect(nextIndices.toSet())
            }
        }
        "ANY" -> {
            // Add all matches together (Union)
            val tempResult = mutableSetOf<Int>()
            for (query in queries) {
                tempResult.addAll(findIndicesForWord(query, invertedIndex))
            }
            resultIndices = tempResult
        }
        "NONE" -> {
            // 1. Find all lines that match ANY of the words
            val matcheIndices = mutableSetOf<Int>()
            for (query in queries) {
                matcheIndices.addAll(findIndicesForWord(query, invertedIndex))
            }

            // 2. Start with ALL valid line numbers in the file
            val allIndices = fileContent.indices.toSet() // e.g., 0, 1, 2, 3...

            // 3. Subtract the matches from the full list
            resultIndices = allIndices.subtract(matcheIndices)
        }
        else -> {
            // Default or invalid strategy behavior (optional)
            return
        }
    }

    // Output logic
    if (resultIndices.isEmpty()) {
        println("No matching people found.")
    } else {
        println("${resultIndices.size} persons found:")
        for (i in resultIndices) {
            println(fileContent[i])
        }
    }
}

fun printAllPeople(fileContent: List<String>) {
    println("\n=== List of people ===")
    fileContent.forEach { println(it) }
}

fun launchMenu(fileContent: List<String>, invertedIndex: Map<String, List<Int>>) {
    while (true) {
        println("\n=== Menu ===\n" +
                "1. Find a person\n" +
                "2. Print all people\n" +
                "0. Exit")

        val input = readln()
        // Use toIntOrNull for safer parsing
        when (input.toIntOrNull()) {
            1 -> processSearchQuery(fileContent, invertedIndex)
            2 -> printAllPeople(fileContent)
            0 -> {
                println("\nBye!")
                break
            }
            else -> println("\nIncorrect option! Try again.")
        }
    }
}

fun main(args: Array<String>) {
    val argIndex = args.indexOf("--data")
    if (argIndex != -1 && argIndex + 1 < args.size) {
        val fileName = args[argIndex + 1]
        val file = File(fileName)
        if (file.exists()) {
            val fileContent = readDataFromFile(fileName)
            val invertedIndex = generateInvertedIndex(fileContent)
            launchMenu(fileContent, invertedIndex)
        } else {
            println("Error: File not found.")
        }
    } else {
        println("Error: No file specified. Use --data <filename>")
    }
}