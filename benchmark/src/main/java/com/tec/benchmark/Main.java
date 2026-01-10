package com.tec.benchmark;

import org.openjdk.jmh.annotations.Mode;
import org.openjdk.jmh.results.format.ResultFormatType;
import org.openjdk.jmh.runner.Runner;
import org.openjdk.jmh.runner.RunnerException;
import org.openjdk.jmh.runner.options.*;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.concurrent.TimeUnit;

/**
 * Main entry point for running the Java Collections Benchmark.
 * 
 * This runner executes comprehensive benchmarks for ArrayList, LinkedList,
 * and SynchronizedList with various operations and collection sizes.
 */
public class Main {
    
    private static final String OUTPUT_DIR = "benchmark-results";
    private static final String VERSION = "1.0.0";
    
    public static void main(String[] args) {
        try {
            // Create output directory
            createOutputDirectory();
            
            // Print banner
            printBanner();
            
            // Run benchmarks
            System.out.println("\n🚀 Starting benchmark suite...\n");
            
            // Run throughput benchmarks
            runThroughputBenchmarks();
            
            // Run latency benchmarks
            runLatencyBenchmarks();
            
            System.out.println("\n✅ All benchmarks completed successfully!");
            System.out.println("\n📊 Results saved to: " + OUTPUT_DIR + "/");
            
        } catch (RunnerException e) {
            System.err.println("\n❌ Benchmark execution failed: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        } catch (Exception e) {
            System.err.println("\n❌ Unexpected error: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }
    
    private static void createOutputDirectory() {
        try {
            Path path = Paths.get(OUTPUT_DIR);
            if (!Files.exists(path)) {
                Files.createDirectories(path);
                System.out.println("📁 Created output directory: " + OUTPUT_DIR);
            }
        } catch (IOException e) {
            System.err.println("Failed to create output directory: " + e.getMessage());
            System.exit(1);
        }
    }
    
    private static void printBanner() {
        System.out.println("╔════════════════════════════════════════════════════════════╗");
        System.out.println("║  Java Collections Benchmark Suite                       ║");
        System.out.println("║  Version: " + VERSION + "                                             ║");
        System.out.println("╚════════════════════════════════════════════════════════════╝");
        System.out.println("\nBenchmarking: ArrayList, LinkedList, SynchronizedList");
        System.out.println("Sizes: 100, 10K, 1M elements");
        System.out.println("Operations: Read, Write, Remove");
    }
    
    private static void runThroughputBenchmarks() throws RunnerException {
        System.out.println("\n📈 Running THROUGHPUT benchmarks...\n");
        
        Options opts = new OptionsBuilder()
                .include(".*Benchmark")
                .exclude(".*LatencyBenchmark")
                .exclude(".*MemoryBenchmark")
                .warmupIterations(5)
                .warmupTime(TimeValue.seconds(30))
                .measurementIterations(10)
                .measurementTime(TimeValue.seconds(60))
                .timeUnit(TimeUnit.SECONDS)
                .forks(3)
                .threads(1)
                .mode(Mode.Throughput)
                .resultFormat(ResultFormatType.JSON)
                .result(getOutputPath("throughput-results.json"))
                .jvmArgs("-XX:+UseG1GC", 
                        "-Xms4g", 
                        "-Xmx4g",
                        "-XX:+AlwaysPreTouch",
                        "-XX:+PrintGC",
                        "-XX:+PrintGCDetails",
                        "-Xlog:gc:file=" + OUTPUT_DIR + "/gc.log")
                .shouldDoGC(true)
                .build();
        
        new Runner(opts).run();
    }
    
    private static void runLatencyBenchmarks() throws RunnerException {
        System.out.println("\n⏱️  Running LATENCY benchmarks...\n");
        
        Options opts = new OptionsBuilder()
                .include(".*LatencyBenchmark")
                .warmupIterations(5)
                .warmupTime(TimeValue.seconds(30))
                .measurementIterations(10)
                .measurementTime(TimeValue.seconds(60))
                .timeUnit(TimeUnit.NANOSECONDS)
                .forks(3)
                .threads(1)
                .mode(Mode.AverageTime)
                .resultFormat(ResultFormatType.JSON)
                .result(getOutputPath("latency-results.json"))
                .jvmArgs("-XX:+UseG1GC", 
                        "-Xms4g", 
                        "-Xmx4g",
                        "-XX:+AlwaysPreTouch")
                .shouldDoGC(true)
                .build();
        
        new Runner(opts).run();
    }
    
    private static String getOutputPath(String filename) {
        return OUTPUT_DIR + File.separator + filename;
    }
}
