# Ring buffer

Build a fixed-size queue of `int` values. The size is chosen when the queue is created and never changes. Values come out in the order they went in.

It has four operations:

- `offer(value)`: add a value to the back of the queue.
- `poll()`: remove the value at the front of the queue and return it.
- `isFull()`: is there no room left?
- `isEmpty()`: is there nothing in it?

## Examples

```
queue of size 3

offer(5)
offer(7)
poll()     -> 5
poll()     -> 7
isEmpty()  -> true


queue of size 2

isFull()   -> false
offer(1)
offer(2)
isFull()   -> true
```

## Constraints

- Values are stored in one plain `int[]`, created once. No Java collections.
- Values can be any `int`.
- The queue can be used for as many offers and polls as you like, as long as it never holds more than its size at once.
- One thread uses it at a time.

## Assumptions

