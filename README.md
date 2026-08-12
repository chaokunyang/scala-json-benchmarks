# Scala JSON Benchmarks

This project compares JSON serialization and deserialization of the same `MediaContent` payload
using pure Scala benchmark and model code with:

- Fory JSON
- jsoniter-scala
- Jackson Scala

Each library uses its direct `String` and UTF-8 byte-array APIs. Codec and mapper construction plus
cross-library correctness checks run outside the measured methods.

## Requirements

- JDK 25
- sbt

## Verify

```bash
sbt test Jmh/compile
```

## Run

```bash
sbt 'Jmh/run -f 1 -wi 3 -i 5 -w 2s -r 2s -t 1 -bm thrpt -tu s -rf json -rff results/benchmark_results.json MediaContentBenchmark'
```

Regenerate charts with:

```bash
python3 -m pip install matplotlib numpy
python3 plot_json_benchmark.py
```
