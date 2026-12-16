# MiniDB

A mini database engine in Java, built from scratch with **change data capture (CDC)** as its
standout feature. The goal is to learn and demonstrate core database internals: storage
engines, durability, indexing, SQL parsing, and streaming changes out of a write-ahead log.

**Status:** work in progress. Week 1 (in-memory storage core) is complete.

## Features (current)
- Byte-array key-value store behind a documented `KVStore` interface
- Sorted storage with unsigned lexicographic key ordering
- Range scans with inclusive start and exclusive end
- Defensive copying and snapshot scans
- Interactive command-line interface
- 30 unit tests (JUnit 5)

## Requirements
- JDK 25 (the release version is set in `pom.xml`; adjust `maven.compiler.release` if you use another JDK)
- Maven 3.9 or newer

## Build and test
```
mvn compile      # compile the project
mvn test         # run all tests
mvn package      # build the jar
```

## Run the CLI
```
mvn compile
java -cp target/classes com.minidb.cli.Cli
```

Commands: `PUT <key> <value>`, `GET <key>`, `DELETE <key>`, `SCAN <start> <end>`
(use `*` for an unbounded side), `SIZE`, `HELP`, `EXIT`.

Sample session:
```
minidb ready. Type HELP for commands.
minidb> PUT name rohan
OK
minidb> PUT a 1
OK
minidb> PUT b 2
OK
minidb> GET name
rohan
minidb> SCAN a c
a = 1
b = 2
minidb> DELETE name
OK
minidb> GET name
(not found)
minidb> SIZE
2
minidb> EXIT
```

## Project layout
```
src/main/java/com/minidb/
  storage/        KVStore interface, InMemoryKVStore, ByteArrayComparator
  storage/model/  KVEntry
  cli/            command-line interface
  wal/ sql/ cdc/ server/   (planned)
src/test/java/    JUnit 5 tests
docs/design.md    design decisions
```

## Roadmap
- [x] Week 0: project setup (Maven, Git, package layout, README and design doc)
- [x] Week 1: in-memory key-value core (interface, sorted store, tests, CLI)
- [ ] Week 2: write-ahead log and crash recovery
- [ ] Weeks 3-4: persistent storage engine (LSM-tree or B+ tree)
- [ ] Weeks 5-6: tables and a SQL subset (parser and executor)
- [ ] Week 7: change data capture (events derived from the WAL, consumer offsets)
- [ ] Week 8: concurrency, TCP server, benchmarks, and polish

## Design
See [docs/design.md](docs/design.md) for the goals, non-goals, and the reasoning behind each decision.
