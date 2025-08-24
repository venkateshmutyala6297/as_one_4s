package TESTS;

import java.io.*;
import java.net.URL;
import java.util.*;
import java.util.regex.*;

/**
 * Text Analysis Program
 * 
 * This program analyzes a text file (Moby Dick) and provides statistical insights about the words used in it.
 * It counts total words, identifies the top 5 most frequently used words, and lists unique words alphabetically,
 * all while excluding prepositions, pronouns, conjunctions, articles, and modal verbs.
 * 
 * @author Venkatesh Mutyala
 */
public class Test {

    /**
     * Set of words to exclude from analysis as per requirements:
     * - Prepositions (e.g., "in", "on", "at")
     * - Pronouns (e.g., "he", "she", "it")
     * - Conjunctions (e.g., "and", "or", "but")
     * - Articles (e.g., "the", "a", "an")
     * - Modal verbs and their forms ("is", "was")
     */
    private static final Set<String> EXCLUSIONS = new HashSet<>(Arrays.asList(
            // Articles
            "the", "a", "an",
            // Prepositions
            "in", "on", "at", "by", "with", "about", "against", "between", "into", "through", "during", "before", "after", 
            "above", "below", "to", "from", "up", "down", "over", "under", "of", "for",
            // Pronouns
            "he", "she", "it", "they", "we", "you", "i", "me", "him", "her", "us", "them", "my", "your", "his", "their", 
            "our", "its", "mine", "yours", "hers", "ours", "theirs", "this", "that", "these", "those", "who", "whom", "whose",
            // Conjunctions
            "and", "or", "but", "if", "while", "although", "because", "so", "though", "since", "until", "unless", "nor", "yet",
            // Modal verbs and forms
            "is", "was", "are", "were", "be", "been", "being", "am", "do", "does", "did", "have", "has", "had", "will", 
            "would", "shall", "should", "can", "could", "may", "might", "must"
    ));

    // URL for the input file as specified in the requirements
    static String fileUrl = "https://courses.cs.washington.edu/courses/cse390c/22sp/lectures/moby.txt";

    // Output file path for saving analysis results
    static String outputFilePath = "text_analysis_results.txt";

    /**
     * Main method to execute the text analysis
     * 
     * @param args Command line arguments (not used)
     */
    public static void main(String[] args) {
        // Map to store word frequencies
        Map<String, Integer> wordCount = new HashMap<>();
        // TreeSet for automatically sorted unique words
        Set<String> uniqueWords = new TreeSet<>();
        int totalWords = 0;

        System.out.println("Starting text analysis...");
        long startTime = System.currentTimeMillis();

        try {
            // Read from URL as specified in requirement 1.a
            URL url = new URL(fileUrl);
            try (BufferedReader br = new BufferedReader(new InputStreamReader(url.openStream()))) {
                String line;
                // Regex pattern to match words, including those with apostrophe 's
                // This satisfies the constraint that words are sequences of letters separated by non-letter characters
                Pattern wordPattern = Pattern.compile("[a-zA-Z]+(?:'s)?");

                while ((line = br.readLine()) != null) {
                    Matcher matcher = wordPattern.matcher(line);
                    while (matcher.find()) {
                        // Convert to lowercase for case-insensitive comparison (requirement 4.a)
                        String word = matcher.group().toLowerCase();

                        // Remove possessive 's if present (requirement 3.b)
                        if (word.endsWith("'s")) {
                            word = word.substring(0, word.length() - 2);
                        }

                        // Skip excluded words (requirement 3.a and 3.c)
                        if (EXCLUSIONS.contains(word) || word.isEmpty()) {
                            continue;
                        }

                        // Count word frequency for requirement 2.b (Top 5 Words)
                        wordCount.put(word, wordCount.getOrDefault(word, 0) + 1);
                        // Add to unique words set for requirement 2.c (Unique Words)
                        uniqueWords.add(word);
                        // Increment total word count for requirement 2.a (Count Words)
                        totalWords++;
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Error reading file: " + e.getMessage());
            e.printStackTrace();
            return;
        }

        // Sort words by frequency (descending) to find top 5 most frequent words
        List<Map.Entry<String, Integer>> sortedWords = new ArrayList<>(wordCount.entrySet());
        sortedWords.sort((a, b) -> b.getValue().compareTo(a.getValue()));

        // Calculate processing time for repository naming
        long endTime = System.currentTimeMillis();
        long processingTimeMillis = (endTime - startTime);
        long processingTimeSeconds = processingTimeMillis / 1000;

        // Prepare repository name according to requirement 7.b
        // Format: <First most used word>_<Fifth most used word>_<processing time in seconds>s
        String repoName = "";
        if (sortedWords.size() >= 5) {
            repoName = sortedWords.get(0).getKey() + "_" +
                    sortedWords.get(4).getKey() + "_" +
                    processingTimeSeconds + "s";
        }

        // Create output content as specified in requirement 5
        StringBuilder output = new StringBuilder();
        output.append("=== TEXT ANALYSIS RESULTS ===\n");

        // 5.a: Total word count (excluding the filtered words)
        output.append("\na. Total word count (excluding filtered words): ").append(totalWords).append("\n");

        // 5.b: Top 5 most frequent words with counts (excluding the filtered words)
        output.append("\nb. Top 5 most frequent words (excluding filtered words):\n");
        for (int i = 0; i < Math.min(5, sortedWords.size()); i++) {
            output.append(String.format("   %d. %-15s : %d occurrences\n", 
                    (i+1), sortedWords.get(i).getKey(), sortedWords.get(i).getValue()));
        }

        // 5.c: Alphabetically sorted list of all unique words (top 50, excluding the filtered words)
        output.append("\nc. Alphabetically sorted unique words (top 50, excluding filtered words):\n");
        int count = 0;
        for (String word : uniqueWords) {
            if (count++ == 50) break;
            output.append(String.format("   %2d. %s\n", count, word));
        }

        // Include processing time information for requirement 6.b
        output.append("\nProcessing time: ").append(processingTimeSeconds)
              .append(" seconds (").append(processingTimeMillis).append(" ms)\n");

        // Include repository naming suggestion for requirement 7.b
        if (!repoName.isEmpty()) {
            output.append("\n=== SUGGESTED REPOSITORY NAME ===\n");
            output.append(repoName).append("\n");
        }

        // Display output in console for requirement 6.a.i
        System.out.println(output.toString());

        // Save output to file for requirement 6.a.i
        try (PrintWriter writer = new PrintWriter(new FileWriter(outputFilePath))) {
            writer.print(output.toString());
            System.out.println("\nResults have been saved to: " + outputFilePath);
        } catch (IOException e) {
            System.err.println("Error writing to output file: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
