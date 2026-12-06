# Telemetry Lab: requirements

A small, Grafana-style telemetry engine, written by hand in plain Java.
This document says **what** it must do. **How** is up to you. Record your design choices in `docs/decisions.md` as you make them.

## Purpose

Practice building stateful, time-aware, concurrent code from a blank file, in the style of a flight-reliability / platform team. The goal is something you can explain at a whiteboard, not something pretty.

## Domain

A **sensor reading** is `(sensorId, timestampMs, value)`.
Readings arrive from many sensors, possibly from many threads, and may arrive out of order.

## Functional requirements

Work through them in order. Each one should be demoable before you start the next.

**R1. Ingest**
- Accept a reading from any thread.
- Accept raw text lines (`timestampMs,sensorId,value`). Malformed lines are skipped and counted, never crash the stream.

**R2. Window queries**
- For a sensor and a time range: count, min, max, average.
- Ranges are half-open: `(from, to]`.

**R3. Percentiles**
- p50, p95, p99 over a window.

**R4. Downsampling**
- Given a long range and a target number of points, return one aggregated point per bucket.

**R5. Alert rules**
- A rule watches one sensor, for example "average over the last 30s is above X".
- A rule fires when it becomes true and clears when it becomes false.
- It must not flap when the value hovers around the threshold.

**R6. Retention**
- Memory must not grow forever. Old data is dropped or compacted according to a configurable policy.

**R7. Presentation** (last, and optional)
- Something that shows the data: a CLI table, a text sparkline, or a small web page.

## Non-functional requirements

- **Plain Java only.** No frameworks. The JDK plus JUnit for tests.
- **Thread-safe.** Concurrent ingest and queries must not corrupt state or lose writes.
- **Testable time.** Nothing reads the system clock directly. Time is injectable.
- **Defined edge cases.** Unknown sensor, empty window, duplicate timestamps, and boundary timestamps each have a stated behavior.
- **Stated complexity.** Every public operation has its time and space cost written down.

## Out of scope for Stage 1

Persistence, networking, multiple nodes, and a UI. Those arrive in later stages (see the roadmap below). Authentication stays out of scope throughout.

## Questions to answer yourself (log them in `docs/decisions.md`)

- Keep every reading, or only aggregates? What does that cost you?
- What does "late" mean, and what happens to a reading that arrives after you've already answered a query?
- One lock, many locks, or lock-free? Where is the contention?
- Exact percentiles or approximate? Why?
- What is the unit of atomicity?
- What does a query return when there is no data?

## Done means (Stage 1)

- Each requirement has tests, including edge cases and one concurrency stress test.
- `docs/decisions.md` has an entry for each choice above.
- The README explains the design in under a page, with complexities.

---

# Roadmap

Everything above is **Stage 1**. Each later stage builds on the one before it. Finish a stage (working, tested, documented) before starting the next.

Same rule as before: this says **what**, not **how**. Every stage adds entries to `docs/decisions.md`.

## Stage 2: Service and load

**Must do**
- Expose ingest and queries over the network.
- Ingest accepts batches as well as single readings.
- A separate load generator simulates many sensors at a configurable rate, with configurable out-of-order and malformed data.
- The service reports its own metrics: ingest rate, rejected readings, query latency.

**Must decide**
- What happens when ingest outpaces processing? Block, drop, or reject?
- How do you batch, and what does batching cost in latency?
- How many threads, doing what?

**Done means**
- A benchmark you can rerun, with numbers in the README: sustained ingest rate and p50/p99 query latency on your machine.
- A stated bottleneck, backed by measurement.

## Stage 3: Persistence

**Must do**
- Data survives a process crash and restart.
- No acknowledged reading is lost.
- Storage on disk is bounded by the retention policy.
- Queries over old data still work after restart.

**Must decide**
- What does "acknowledged" mean, and when is it safe to say it?
- How is data laid out on disk so time-range queries are cheap?
- What happens to a half-written record after a crash?

**Done means**
- A test that kills the process mid-ingest and verifies nothing acknowledged was lost.
- Disk usage stays flat under steady load once retention kicks in.

## Stage 4: Frontend

**Must do**
- A live dashboard: pick sensors, pick a time range, see charts that update as data arrives.
- An alerts view showing firing and cleared alerts.
- Long time ranges stay responsive.

**Must decide**
- Push or poll? How often?
- How many points does a chart actually need, and who decides?

**Done means**
- The dashboard stays smooth while the load generator runs at your Stage 2 rate.

## Stage 5: Distributed

**Must do**
- Run as several nodes. Sensors are split across nodes.
- Any node can answer a query about any sensor.
- Losing one node does not lose acknowledged data and does not take down queries.
- Nodes can be added without stopping the system.

**Must decide**
- How is a sensor assigned to a node, and what moves when a node joins?
- How many copies of each reading, and when is a write acknowledged?
- What does a query return when a node is unreachable: an error, or a partial answer marked as partial?
- How do percentiles combine across nodes?

**Done means**
- Runs locally as multiple processes or containers with one command.
- A failure test: kill a node under load, and show what queries returned and what was lost (ideally nothing acknowledged).
- Throughput numbers for 1, 2, and 3 nodes, with an explanation of why it does or doesn't scale linearly.

## Stage 6: Hard mode (pick any)

- Late data that arrives after a node has already answered for that window.
- Rebalancing sensors while under full load.
- A network partition between nodes. What does each side do?
- Clock skew between nodes and sensors.
- A query language for expressions like `avg(rate(sensor.x[1m])) by group`.
- Downsampled long-term storage alongside raw recent data.

**Done means**
- A written incident-style report in `docs/` for each one: what you simulated, what broke, what you changed.
