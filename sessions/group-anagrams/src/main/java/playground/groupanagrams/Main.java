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
public static void main(String[] words) {

    List<List<String>> result = new ArrayList<>();

    for(String word : words){
        word = word.toLowerCase();
        int wordLength = word.length();
        List<String> lettersInWord = List.of(word.split(""));
        if(result.isEmpty()){
            result.add(new ArrayList<>(List.of(word)));
        } else {
            boolean lengthAndLettersMatch = false;
            for (List<String> listOfAnagrams : result) {

                // if I have matching length and maching all letters then add to an existing anagram list
                if (listOfAnagrams.getFirst().length() == wordLength &&
                        doAllLettersOccurTheSameAmount(List.of(listOfAnagrams.getFirst().split("")), lettersInWord)){
                    if(!listOfAnagrams.contains(word)){ // only add it if the exact word does not already appear
                        listOfAnagrams.add(word);
                    }
                    lengthAndLettersMatch = true;
                    break;
                }

            }

            if(!lengthAndLettersMatch){
                result.add(new ArrayList<>(List.of(word)));
            }
        }
    }

    System.out.printf(result.toString());
}

public static boolean doAllLettersOccurTheSameAmount(List<String> list1, List<String> list2){
    HashMap<String, Integer> mapOfL1 = new HashMap<>();
    HashMap<String, Integer> mapOfL2 = new HashMap<>();
    list1.forEach(i -> mapOfL1.merge(i, 1, Integer::sum));
    list2.forEach(i -> mapOfL2.merge(i, 1, Integer::sum));
    return mapOfL1.equals(mapOfL2);
}