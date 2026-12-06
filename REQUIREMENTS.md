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

## Out of scope

Persistence to disk, authentication, distributed deployment, and a polished UI.

## Questions to answer yourself (log them in `docs/decisions.md`)

- Keep every reading, or only aggregates? What does that cost you?
- What does "late" mean, and what happens to a reading that arrives after you've already answered a query?
- One lock, many locks, or lock-free? Where is the contention?
- Exact percentiles or approximate? Why?
- What is the unit of atomicity?
- What does a query return when there is no data?

## Done means

- Each requirement has tests, including edge cases and one concurrency stress test.
- `docs/decisions.md` has an entry for each choice above.
- The README explains the design in under a page, with complexities.
