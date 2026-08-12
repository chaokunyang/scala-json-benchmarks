# Scala JSON Benchmarks

This project compares JSON serialization and deserialization of the same `MediaContent` payload
using pure Scala benchmark and model code with:

- Fory JSON
- jsoniter-scala
- Jackson Scala

Each library uses its direct `String` and UTF-8 byte-array APIs. Codec and mapper construction plus
cross-library correctness checks run outside the measured methods.

## Performance results

Higher throughput is better. These results describe this benchmark run on one machine; they are
not a general performance guarantee.

### String

![Scala JSON String benchmark throughput](results/string_throughput.png)

### UTF-8 bytes

![Scala JSON UTF-8 bytes benchmark throughput](results/utf8_bytes_throughput.png)

### Throughput

| Representation | Operation   | Fory JSON ops/sec | jsoniter-scala ops/sec | Jackson Scala ops/sec |
| -------------- | ----------- | ----------------: | ---------------------: | --------------------: |
| String         | Serialize   |         7,000,855 |              3,924,996 |             2,252,244 |
| String         | Deserialize |         3,158,754 |              2,309,906 |             1,004,262 |
| UTF-8 bytes    | Serialize   |         9,672,219 |              1,965,783 |             2,052,409 |
| UTF-8 bytes    | Deserialize |         3,136,983 |              2,357,207 |             1,198,119 |

### Fory JSON throughput advantage

Each value is `Fory JSON throughput / compared library throughput` for the same operation. In this
run, Fory JSON delivered 1.33x to 4.92x the throughput of the compared libraries.

| Representation | Operation   | vs jsoniter-scala | vs Jackson Scala |
| -------------- | ----------- | ----------------: | ---------------: |
| String         | Serialize   |             1.78x |            3.11x |
| String         | Deserialize |             1.37x |            3.15x |
| UTF-8 bytes    | Serialize   |             4.92x |            4.71x |
| UTF-8 bytes    | Deserialize |             1.33x |            2.62x |

### Benchmark environment

- Date: 2026-08-12
- Source commit: `d1505fa`
- Machine: Apple M4 Pro, arm64
- OS: macOS 15.7.2
- JDK: OpenJDK 25.0.3
- Scala: 3.8.4
- JMH: 1.37
- Configuration: 1 fork, 1 thread, 3 × 2-second warmup iterations, 5 × 2-second measurement
  iterations
- Libraries: Fory JSON 1.6.0, jsoniter-scala 2.40.1, Jackson Scala 2.22.1

The complete JMH output is available in
[`results/benchmark_results.json`](results/benchmark_results.json).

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
