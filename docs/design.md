
## Week 1 decisions

### Keys and values are `byte[]`
The store works on raw bytes, not `String`. The on-disk formats planned for Weeks 2 to 4
(WAL records, SSTables) are byte-oriented, so choosing bytes now avoids a refactor later.
Text is converted with UTF-8 at the edges (the CLI and the tests). Values may be empty;
keys may not.

### Sorted `TreeMap` with an unsigned byte comparator
Entries live in a `TreeMap<byte[], byte[]>` ordered by `ByteArrayComparator`, which delegates
to `Arrays.compareUnsigned`. Java's `byte` is signed, so a plain comparison would put `0x80`
(-128) before `0x7F` (127). Unsigned lexicographic order is what a database expects, and it
matches the order SSTables will use in Weeks 3 and 4. A shorter array that is a prefix of a
longer one sorts first, and an empty array sorts before everything.
`byte[]` has no value-based `equals` or `hashCode`, so a hash map would not work as a key
structure here; a comparator-based tree map is the natural fit.

### Scan bounds
`scan(start, end)` returns entries in ascending key order over the half-open range
`[start, end)`: start is inclusive and end is exclusive. A `null` bound means unbounded on
that side, so `scan(null, null)` returns everything. If both bounds are non-null and
`start >= end`, the result is an empty list (checked first, because `TreeMap.subMap` throws
when start is after end). An empty array is a legal bound even though it is not a legal key.

### Null and empty-key policy
| Input | Result |
|---|---|
| `null` key or `null` value | `NullPointerException` |
| empty key (length 0) | `IllegalArgumentException` |
| empty value | accepted and readable |
| `null` scan bound | unbounded on that side |

An empty value is allowed on purpose. In the LSM-tree (Weeks 3 and 4) a delete will be
recorded as a tombstone, and a tombstone must be distinguishable from a legitimately empty
value, so "empty value" can never be used as the delete marker.

### Copy semantics (defensive copying)
Arrays are mutable, so the store never shares arrays with callers:
- `put` stores **clones** of the key and value. Cloning the key matters most: if a caller
  mutated their key array afterward, the `TreeMap` ordering would silently break.
- `get` returns a **clone** of the stored value.
- `scan` returns `KVEntry` objects built from copies, so the result is a **snapshot**: later
  writes do not change a result already returned, and mutating a returned array does not
  change the store.
Trade-off: each read allocates a copy (and scan results may be copied twice, once by the
store and once by `KVEntry`). This is acceptable at this stage; correctness comes first.

### Lifecycle: `close()`
`close()` is idempotent: calling it more than once is safe and does not throw. After `close()`,
every other operation (`put`, `get`, `delete`, `scan`, `size`) throws `IllegalStateException`.
`close()` declares no checked exception, so callers can use try-with-resources without
catching `Exception`. This matters in Week 2, when closing will release a log file.

### Thread safety
`InMemoryKVStore` is **not thread-safe**. Concurrent access needs external synchronization.
Concurrency (a read-write lock, then multi-client access over a socket server) is planned
for Week 7.

### Why the interface is separate from the implementation
`KVStore` defines the behaviour; `InMemoryKVStore` is only one implementation. Because the CLI
and the tests are written against the interface, the following can be added without changing
them:
- Week 2: a durable store that writes each mutation to a write-ahead log before applying it,
  and rebuilds state by replaying the log on startup.
- Weeks 3 to 4: an LSM-tree engine (memtable, SSTables, compaction) replacing the in-memory map.
- Week 7: a concurrent or networked wrapper.

### Testing approach
Tests were written before the implementation (red, then green). The suite covers basic
operations, validation, scan bounds, unsigned ordering, Unicode and binary data, 100,000
inserts, copy safety, and close behaviour: 30 tests in total (21 store, 4 entry,
5 comparator).
