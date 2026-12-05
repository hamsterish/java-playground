package playground.groupanagrams;

import java.util.*;

public class MainV2 {


    /**
     * # Group anagrams
     *
     * Given a list of words, group together the words that are anagrams of each other (same letters, same counts, any order). Return the groups.
     *
     * ## Examples
     *
     * ```
     * ["eat", "tea", "tan", "ate", "nat", "bat"]
     *   -> [["eat", "tea", "ate"], ["tan", "nat"], ["bat"]]
     *
     * ["a"]   -> [["a"]]
     * [""]    -> [[""]]
     * ```
     *
     * ## Constraints
     *
     * - `0 <= words.size() <= 10^4`
     * - `0 <= word.length() <= 100`
     *
     */

    /**
     * for each word,
     * 1. lowercase the word
     * 2. create a map of letters and their counts
     *      then
     *
     *      if result is empty, add the word map to the result -> forward to the next word
     *      if result is not empty,
     *          check if the current word map already exists in the result
     *
     *          if it does, add the word to the existing list (value of the matched map)
     *
     *          if it does not, create a new map with the current word map and its value as a list of current word
     *
     *
     * {{{t=1, e=1, a=1}, ["tea", "eat", "ate"]}, {}]}}
     */


    public static void main(String[] words) {

        Map<Map<String, Integer>, Set<String>> result = new HashMap<>();

        for (String word : words) {
            word = word.toLowerCase();
            List<String> lettersInWord = List.of(word.split(""));
            Map<String, Integer> lettersInWordMap = new HashMap<>();
            lettersInWord.forEach(i -> {lettersInWordMap.merge(i, 1, Integer::sum);});

            if (result.containsKey(lettersInWordMap)) {
                result.get(lettersInWordMap).add(word);
            } else {
                result.put(lettersInWordMap, new HashSet<>(Set.of(word)));
            }
        }

        System.out.println(renderResult(result));


    }

    private static List<Set<String>> renderResult(Map<Map<String, Integer>, Set<String>> result) {
        return result.values().stream().toList();
    }


}
