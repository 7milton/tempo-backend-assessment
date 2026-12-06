# SimpleCache code review

I would hold deployment until the cache has a memory bound and measures the one-minute TTL with an elapsed-time clock. `ConcurrentHashMap` already supports concurrent lookups and safely publishes each replacement entry. A global lock around `get` and `put` would add contention without addressing either issue. [JDK concurrency guarantees](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/concurrent/ConcurrentHashMap.html)

## Expired entries stay in memory

After 60 seconds, `get` returns `null`, but the map still holds the key, entry and value. Only a later write to the same key replaces that entry. At 200 writes per second to distinct keys, the cache would retain 720,000 entries after one hour, even though only about 12,000 were written in the last minute. Heap use would keep growing, increasing garbage collection pressure and eventually risking an out-of-memory failure. Repeated writes to a fixed set of keys have a different memory profile.

Use a bounded cache with expiration after write and maintenance that also covers keys nobody reads again. Set the capacity from the heap budget and expected value sizes. A count limit suits similarly sized values, while a weight limit can account for large differences.

If a cleanup routine reads an expired entry, use `cache.remove(key, observedEntry)` to compare and remove in one atomic operation. It removes the mapping only if its current value still equals the expired entry. With a separate check followed by `remove(key)`, a writer can refresh the entry between those calls and the cleanup can then delete the fresh value.

## Wall-clock changes can alter the TTL

`System.currentTimeMillis()` measures calendar time. If the clock moves backwards, an entry can remain readable beyond a minute or even become readable again after an earlier miss. A forward adjustment can expire many entries at once and shift load to the backing service if callers reload on misses. Measure elapsed time with `System.nanoTime()` and compare the difference against the TTL in nanoseconds. An injectable time source makes the exact expiry boundary testable without sleeping. [JDK elapsed-time guidance](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/lang/System.html#nanoTime())

## Define what callers can infer from size and null

- **Size.** With writes stopped, all entries can expire while `size()` still reports the full count. During concurrent writes, the count is also transient. It is suitable as a metric for physically stored entries if documented that way. Using it to admit new entries or infer the number of live values would produce incorrect decisions. Let the eviction policy enforce the capacity. [JDK guidance on aggregate operations](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/concurrent/ConcurrentHashMap.html)
- **Nulls.** Kotlin permits a nullable key type here, but the underlying map throws on a null key. A nullable value can be stored inside `CacheEntry`, yet `get` returns the same `null` for that hit as for an expired or absent key. If callers treat every null as a miss, they may repeatedly reload a cached null. For an API where null means a miss, declare `K : Any` and `V : Any`. If caching null is a requirement, expose an explicit hit/miss result.
