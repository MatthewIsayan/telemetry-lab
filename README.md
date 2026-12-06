# telemetry-lab

A hand-built, Grafana-style telemetry engine in plain Java.

Start with [`REQUIREMENTS.md`](REQUIREMENTS.md). Log every design choice in [`docs/decisions.md`](docs/decisions.md).

## Run

Requires JDK 17+ and Maven.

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
