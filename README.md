# telemetry-lab

A hand-built, Grafana-style telemetry engine in plain Java.

Start with [`REQUIREMENTS.md`](REQUIREMENTS.md). Log every design choice in [`docs/decisions.md`](docs/decisions.md).

## Status

| Stage | What | Status |
|---|---|---|
| 1 | Core engine: windows, percentiles, alerts, retention | Not started |
| 2 | Service and load generator, with benchmarks | Not started |
| 3 | Persistence and crash recovery | Not started |
| 4 | Live dashboard | Not started |
| 5 | Distributed: sharding, replication, failure handling | Not started |
| 6 | Hard mode: partitions, skew, rebalancing, query language | Not started |

## Open in IntelliJ

File > Open, select `pom.xml`, choose "Open as Project". IntelliJ imports the Maven build and uses its bundled Maven. Set the Project SDK to JDK 17 or newer. IDE files (`.idea/`, `*.iml`) are git-ignored, so nothing machine-specific gets committed.

## Run

Requires JDK 17+ and Maven (IntelliJ bundles Maven, so a separate install is optional).

```bash
mvn test                 # run the tests
mvn -q compile exec:java # run the app (prints a hello for now)
```

## Layout

```
src/main/java/telemetry/App.java      entry point
src/test/java/telemetry/AppTest.java  smoke test
docs/decisions.md                     design decision log
REQUIREMENTS.md                       what to build
```

There is deliberately no architecture here. Create packages and classes as the design demands.

## Design

_Fill this in as you go: the data model, the concurrency story, and the complexity of each operation._
