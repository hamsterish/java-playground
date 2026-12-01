# java-playground

A bunch of Java problems to sharpen my tools. One folder per problem, each one small and self-contained, written in modern Java (25).

## Layout

```
sessions/
  <problem-slug>/
    README.md          the problem
    src/main/java/     my solution
    src/test/java/     tests for it
```

Each folder under `sessions/` with a `README.md` is picked up by the build on its own, no build file to touch.

## Running

```bash
./gradlew test                    # every session
./gradlew :<problem-slug>:test    # one session
```

Needs a JDK 25 on the machine (Gradle finds it). Preview features are switched on, so newer bits like structured concurrency can be tried out too.

## Adding a problem

1. Make `sessions/<problem-slug>/` with a `README.md` describing the problem.
2. Code goes in package `playground.<slugwithoutdashes>`, e.g. `sessions/two-sum` uses `playground.twosum`.
3. Write the tests next to it and run `./gradlew :<problem-slug>:test`.
