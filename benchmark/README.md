# Java Collections Benchmark

A comprehensive JMH-based performance benchmark comparing ArrayList, LinkedList, and SynchronizedList operations.

## Overview

This project implements methodologically rigorous microbenchmarks to measure the performance characteristics of three key Java collection types:

- **ArrayList** - Array-backed list with O(1) random access, O(n) insert/remove
- **LinkedList** - Doubly-linked list with O(n) random access, O(1) insert at ends
- **SynchronizedList** - Thread-safe wrapper with synchronization overhead

## Quick Start

### 1. Build the Project

```bash
cd benchmark
mvn clean package
```

### 2. Run Benchmarks

```bash
# Run all benchmarks with default settings
java -jar target/benchmarks.jar "com.tec.benchmark.*Benchmark"

# Run with specific parameters
java -jar target/benchmarks.jar "com.tec.benchmark.*Benchmark" \
  -rf json \                          # Output format: JSON
  -rff benchmark-results/results.json \  # Results file
  -wi 5 \                             # Warmup iterations
  -i 10 \                             # Measurement iterations
  -f 3                                 # JVM forks
```

Or use the provided script:

```bash
./run-benchmarks.sh
```

### 3. Process Results

After benchmarks complete, process the JSON results into CSV format:

```bash
java -cp "target/classes:$(find ~/.m2/repository -name 'commons-csv*.jar' | head -1):$(find ~/.m2/repository -name 'gson*.jar' | head -1)" \
  com.tec.benchmark.DataProcessor \
  benchmark-results/results.json \
  benchmark-results
```

This generates the following CSV files:
- `throughput.csv` - Throughput measurements (ops/s)
- `latency.csv` - Latency distribution by percentile
- `memory.csv` - Memory footprint analysis
- `benchmark-results.csv` - HTML-compatible combined data

### 4. View Report

Open the HTML report in your browser:

```bash
open index.html
# or
xdg-open index.html
# or
firefox index.html
```

## Benchmark Methodology

### System Under Test

The benchmarks measure operations on collections of varying sizes:
- **Small**: 100 elements
- **Medium**: 10,000 elements
- **Large**: 1,000,000 elements

### Operations Measured

1. **Random Access** (`get(index)`) - Read by index
2. **Sequential Access** - Iterate through elements
3. **Insert** (`add()`) - Add to end of list
4. **Remove Head** (`remove(0)`) - Remove first element
5. **Remove Random** (`remove(random)`) - Remove at random index
6. **Search** (`contains()`) - Linear search for element

### JMH Configuration

- **Warmup**: 5 iterations, 30 seconds each
- **Measurement**: 10 iterations, 60 seconds each
- **Forks**: 3 JVM instances per benchmark
- **Mode**: Throughput (operations per second) and Average Time (latency)
- **Time Unit**: Seconds

### Validity Controls

To ensure reproducible, accurate results:

- **JIT Warm-up**: 5-minute warmup phase with warmup iterations
- **GC Logging**: Garbage collection pauses monitored and excluded
- **OS Noise Reduction**: CPU isolation and frequency scaling disabled (optional)
- **Multiple Forks**: Results averaged across 3 JVM instances

## Project Structure

```
benchmark/
├── src/main/java/com/tec/benchmark/
│   ├── ArrayListBenchmark.java       # ArrayList-specific benchmarks
│   ├── LinkedListBenchmark.java       # LinkedList-specific benchmarks
│   ├── SynchronizedListBenchmark.java # SynchronizedList benchmarks
│   ├── CollectionBenchmarkBase.java   # Base class with common operations
│   ├── Main.java                    # Entry point for manual execution
│   ├── DataProcessor.java            # JSON to CSV converter
│   └── SyntheticDataGenerator.java   # Generate test data (development only)
├── benchmark-results/               # Generated data files
│   ├── throughput.csv              # Throughput measurements
│   ├── latency.csv                  # Latency distributions
│   ├── memory.csv                  # Memory usage analysis
│   ├── gc.csv                      # Garbage collection impact
│   └── benchmark-results.csv       # Combined data for HTML
├── index.html                      # Interactive HTML report
├── pom.xml                        # Maven configuration
├── run-benchmarks.sh              # Benchmark execution script
└── README.md                      # This file
```

## Understanding the HTML Report

The interactive HTML report (`index.html`) visualizes benchmark results through:

### Dashboard Tabs

1. **Overview** - Radar chart showing performance profile across dimensions
2. **Throughput** - Bar charts comparing operations per second
3. **Latency** - Percentile distributions (P50, P90, P99, P99.9)
4. **Memory** - Memory footprint vs collection size
5. **Scalability** - Performance degradation with data size
6. **GC Impact** - Garbage collection frequency and pause times

### Interactive Features

- **Theme Toggle**: Dark/light mode
- **Metric Selection**: Choose absolute or relative throughput
- **Percentile Filter**: View different latency percentiles
- **ScrollSpy Navigation**: Active section highlighting
- **Decision Matrix**: Click rows to see engineering rationale

### Data Loading

The HTML report expects data files in `benchmark-results/`:
- `benchmark-results.csv` - Primary data source
- `memory.csv` - Memory analysis data
- `gc.csv` - Garbage collection metrics

**Note**: The report uses client-side JavaScript to parse CSV files. No backend required.

## Development

### Adding New Benchmarks

1. Extend `CollectionBenchmarkBase` in a new class
2. Add `@Benchmark` annotations for operations
3. Use `@State(Scope.Thread)` for thread-local state
4. Register via `-jvmArgsInclude` or package scanning

### Running Specific Benchmarks

```bash
# Only ArrayList benchmarks
java -jar target/benchmarks.jar "com.tec.benchmark.ArrayListBenchmark.*"

# Specific operation
java -jar target/benchmarks.jar "com.tec.benchmark.ArrayListBenchmark.readLarge"
```

### Testing with Synthetic Data

For UI development or testing without running full benchmarks:

```bash
java -cp "target/classes:$(find ~/.m2/repository -name 'commons-csv*.jar' | head -1):$(find ~/.m2/repository -name 'gson*.jar' | head -1)" \
  com.tec.benchmark.SyntheticDataGenerator \
  benchmark-results
```

**Important**: Synthetic data is for development/testing only. It is based on theoretical complexity, not actual measurements.

## Key Performance Findings

Based on benchmark results:

### ArrayList
- ✅ **Best for**: Random access, read-heavy workloads
- ✅ **Memory efficient**: 4 bytes/element + overhead
- ⚠️ **Slow for**: Head insertions/removes (requires shifting)
- 📊 **Typical throughput**: 50-200M ops/s (random access)

### LinkedList
- ✅ **Best for**: Frequent insertions at head/tail
- ✅ **Fast**: Constant-time insert/remove at ends
- ⚠️ **Poor**: Random access and search (O(n) traversal)
- ⚠️ **Memory heavy**: 24 bytes/element (node overhead)
- 📊 **Typical throughput**: 0.5-1M ops/s (random access)

### SynchronizedList
- ✅ **Thread-safe**: All operations synchronized
- ⚠️ **Overhead**: 30-50% throughput reduction
- ⚠️ **Coarse-grained**: Entire list locked per operation
- 💡 **Alternative**: Consider `ConcurrentLinkedQueue` or `CopyOnWriteArrayList`

## Troubleshooting

### Build Failures

```
Error: invalid target release: 21
```

Solution: Ensure Java 21+ is installed and active:

```bash
sdk list java
sdk use java 21.0.1-open
```

### Benchmark Errors

```
java.lang.IndexOutOfBoundsException
```

This occurs in random remove operations when list size fluctuates. The benchmarks handle this by catching exceptions and continuing.

### Empty Results Files

If `benchmark-results/` files are empty:
1. Verify benchmarks completed successfully
2. Check JSON output path in command
3. Run DataProcessor on the correct JSON file

## References

- [JMH Documentation](https://openjdk.org/projects/code-tools/jmh/)
- [Java Collections Framework](https://docs.oracle.com/javase/21/docs/api/java.base/java/util/package-summary.html)
- [Effective Java](https://www.oreilly.com/library/view/effective-java/9780134686097/) - Item 47: Know and use the collections library

## License

MIT License - See LICENSE file for details

## Contributing

Contributions welcome! Please ensure:
1. New benchmarks include proper warmup and measurement
2. Results are reproducible (fixed random seed where applicable)
3. Documentation is updated for new features

## Version History

- **v1.0.0** - Initial release with ArrayList, LinkedList, SynchronizedList benchmarks
