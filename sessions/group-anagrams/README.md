# Group anagrams

Given a list of words, group together the words that are anagrams of each other (same letters, same counts, any order). Return the groups.

## Examples

```
["eat", "tea", "tan", "ate", "nat", "bat"]
  -> [["eat", "tea", "ate"], ["tan", "nat"], ["bat"]]

["a"]   -> [["a"]]
[""]    -> [[""]]
```

## Constraints

- `0 <= words.size() <= 10^4`
- `0 <= word.length() <= 100`
- The same word can appear more than once in the input. It appears only once in its group.
