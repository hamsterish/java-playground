# Merge sorted arrays

Given two `int` arrays, each sorted in ascending order, return a single array holding every value from both, also sorted in ascending order.

## Examples

```
a = [1, 3, 5],  b = [2, 4, 6]   ->  [1, 2, 3, 4, 5, 6]
a = [1, 2, 2],  b = [2, 3]      ->  [1, 2, 2, 2, 3]
a = [],         b = [7, 9]      ->  [7, 9]
a = [10, 12, 15], b = [14 ,16, 18, 20]         ->  [10, 12, 15, 14, 16, 18, 20]
```

## Constraints

- `0 <= a.length, b.length <= 10^5`
- Values fit in an `int`.
