#!/bin/bash

# Java Collections Benchmark Runner
# This script runs the full benchmark suite and generates all required output files

set -e  # Exit on error

BENCHMARK_JAR="target/benchmarks.jar"
OUTPUT_DIR="benchmark-results"

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

echo -e "${BLUE}╔════════════════════════════════════════════════════════════╗${NC}"
echo -e "${BLUE}║  Java Collections Benchmark Suite                       ║${NC}"
echo -e "${BLUE}╚════════════════════════════════════════════════════════════╝${NC}"
echo ""

# Check if JAR exists
if [ ! -f "$BENCHMARK_JAR" ]; then
    echo -e "${RED}Error: Benchmark JAR not found at $BENCHMARK_JAR${NC}"
    echo "Please run 'mvn package' first."
    exit 1
fi

# Create output directory
mkdir -p "$OUTPUT_DIR"
echo -e "${GREEN}✓ Output directory: $OUTPUT_DIR${NC}"
echo ""

# Function to run a benchmark
run_benchmark() {
    local name=$1
    local pattern=$2
    local output_file=$3
    
    echo -e "${YELLOW}Running: $name${NC}"
    echo "  Pattern: $pattern"
    echo "  Output: $output_file"
    
    java -jar "$BENCHMARK_JAR" \
        "$pattern" \
        -rf json \
        -rff "$OUTPUT_DIR/$output_file" \
        -wi 3 \
        -i 5 \
        -f 3 \
        -t 1 \
        -jvmArgsPrepend "-XX:+UseG1GC,-Xms4g,-Xmx4g" \
        2>&1 | tee "$OUTPUT_DIR/$(basename $output_file .json).log"
    
    echo -e "${GREEN}✓ Completed: $name${NC}"
    echo ""
}

# Run all benchmarks
echo -e "${BLUE}Starting benchmark execution...${NC}"
echo ""

# 1. Throughput Benchmarks
run_benchmark "Throughput Benchmarks" \
    "com.tec.benchmark.*Benchmark" \
    "throughput-results.json"

# 2. Latency Benchmarks (if they exist)
if java -jar "$BENCHMARK_JAR" -l 2>/dev/null | grep -q "LatencyBenchmark"; then
    run_benchmark "Latency Benchmarks" \
        ".*LatencyBenchmark" \
        "latency-results.json"
fi

echo -e "${GREEN}╔════════════════════════════════════════════════════════════╗${NC}"
echo -e "${GREEN}║  All benchmarks completed successfully!                      ║${NC}"
echo -e "${GREEN}╚════════════════════════════════════════════════════════════╝${NC}"
echo ""
echo "Results available in: $OUTPUT_DIR/"
ls -lh "$OUTPUT_DIR"/*.json 2>/dev/null || echo "No JSON files found"
echo ""
echo -e "${YELLOW}Next steps:${NC}"
echo "1. Process JSON results to CSV format"
echo "2. Update the HTML report with actual benchmark data"
echo "3. Open the HTML report to visualize results"
