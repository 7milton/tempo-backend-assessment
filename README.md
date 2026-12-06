# Tempo backend assessment

## Hierarchy filter

The [implementation](src/main/kotlin/Hierarchy.kt) scans the forest in its original depth-first order. After accepting a node at depth `d`, its children at `d + 1` are eligible. After rejecting a node, anything deeper than `d` belongs to the rejected subtree and is skipped. The next sibling or shallower node can be evaluated normally. Surviving nodes keep their original order and depths.

The input is assumed to satisfy the supplied hierarchy invariants and remain stable during traversal. The predicate decides inclusion by node ID and may be skipped for pruned descendants. For *n* input nodes and *k* retained nodes, the scan takes O(n) time assuming constant-time accessors and predicate. Two temporary integer arrays reserve O(n) space, and the result occupies O(k) space. Traversal is iterative.

## Run the tests

From the repository root, with JDK 17 and Maven 3.9 installed, run

```sh
mvn test
```

The [JUnit tests](src/test/kotlin/FilterTest.kt) cover the supplied example, an empty forest, complete acceptance and rejection, sibling order, resuming after a pruned branch, and a chain of 100,000 nodes.

## SimpleCache

The [code review](SimpleCache-review.md) explains the production impact of retaining expired entries, using wall-clock time for expiry, and exposing ambiguous size and null semantics.
