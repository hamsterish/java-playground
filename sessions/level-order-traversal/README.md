# Level-order traversal

Given the root of a binary tree of `int` values, return the values grouped by level: the root's level first, then its children, then their children, and so on. Within a level, values go left to right.

A binary tree is made of nodes. Each node holds a value and has up to two children, a left one and a right one.

## Examples

```
        8
      /   \
     3     10
    /     /  \
   1     9    14

  -> [[8], [3, 10], [1, 9, 14]]


     5
      \
       7

  -> [[5], [7]]
```

## Constraints

- Values fit in an `int`.


## Assumptions
- the provided Node will always be the root node
- if a node is not null, it will always have a value
- Trees will only contain numbers
- A null root returns array of array (empty)
- Recursive node refs are not allowed
- 