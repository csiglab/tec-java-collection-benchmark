package com.tec.benchmark;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;

import java.io.*;
import java.nio.file.*;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * Generates CSV and summary reports from JMH JSON output.
 * This utility parses JMH benchmark results and formats them for the HTML report.
 */
public class ResultsGenerator {
    
    private static final String OUTPUT_DIR = "benchmark-results";
    private static final String DATA_DIR = "data";
    
    public static void main(String[] args) {
        try {
            System.out.println("📊 Processing benchmark results...\n");
            
            // Create data directory
            createDataDirectory();
            
            // Parse throughput results
            JsonObject throughputResults = parseJson(OUTPUT_DIR + "/throughput-results.json");

            // Parse latency results
            JsonObject latencyResults = parseJson(OUTPUT_DIR + "/latency-results.json");
            
            // Generate CSV for the report
            generateCSV(throughputResults, latencyResults);
            
            // Generate system info file
            generateSystemInfo();
            
            System.out.println("\n✅ Results generated successfully!");
            System.out.println("📁 Data files saved to: " + DATA_DIR + "/");
            
        } catch (Exception e) {
            System.err.println("❌ Failed to generate results: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }
    
    private static void createDataDirectory() throws IOException {
        Path path = Paths.get(DATA_DIR);
        if (!Files.exists(path)) {
            Files.createDirectories(path);
        }
    }
    
    private static JsonObject parseJson(String filePath) throws IOException {
        Gson gson = new Gson();
        File file = new File(filePath);
        if (!file.exists()) {
            throw new FileNotFoundException("Results file not found: " + filePath);
        }
        
        try (FileReader reader = new FileReader(file)) {
            return gson.fromJson(reader, JsonObject.class);
        }
    }
    
    private static void generateCSV(JsonObject throughput, JsonObject latency) throws IOException {
        try (PrintWriter writer = new PrintWriter(new FileWriter(DATA_DIR + "/benchmark-results.csv"))) {
            // Write CSV header
            writer.println("benchmark_name,throughput_ops_per_second,latency_ns,std_error,confidence_interval_95");
            
            // Process throughput results
            processBenchmarks(throughput, writer, "throughput");
            
            // Process latency results
            processBenchmarks(latency, writer, "latency");
            
            System.out.println("✓ Generated: benchmark-results.csv");
        }
    }
    
    private static void processBenchmarks(JsonElement results, PrintWriter writer, String type) {
        JsonObject resultsObj = results.getAsJsonObject();
        if (!resultsObj.has("benchmarks")) {
            System.err.println("Warning: No benchmarks found in " + type + " results");
            return;
        }
        
        JsonArray benchmarks = resultsObj.getAsJsonArray("benchmarks");
        
        for (int i = 0; i < benchmarks.size(); i++) {
            JsonObject benchmark = benchmarks.get(i).getAsJsonObject();
            String name = benchmark.get("benchmark").getAsString();
            
            JsonObject primaryMetric = benchmark.getAsJsonObject("primaryMetric");
            double primaryScore = primaryMetric.get("score").getAsDouble();
            double error = primaryMetric.get("scoreError").getAsDouble();
            double confidence = error * 1.96; // 95% confidence interval
            
            // Convert to appropriate units
            if ("throughput".equals(type)) {
                // Throughput is in ops/sec
                writer.printf("%s,%.2f,%.2f,%.2f,%.2f%n", 
                    name, primaryScore, 0.0, error, confidence);
            } else {
                // Latency is in nanoseconds
                writer.printf("%s,%.2f,%.2f,%.2f,%.2f%n", 
                    name, 0.0, primaryScore, error, confidence);
            }
        }
    }
    
    private static void generateSystemInfo() throws IOException {
        try (PrintWriter writer = new PrintWriter(new FileWriter(DATA_DIR + "/system-info.txt"))) {
            writer.println("=== System Information ===");
            writer.println("Generated: " + new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'").format(new Date()));
            writer.println();
            
            writer.println("=== Operating System ===");
            writer.println("OS: " + System.getProperty("os.name"));
            writer.println("Version: " + System.getProperty("os.version"));
            writer.println("Arch: " + System.getProperty("os.arch"));
            writer.println();
            
            writer.println("=== Java Runtime ===");
            writer.println("Java Version: " + System.getProperty("java.version"));
            writer.println("Java Vendor: " + System.getProperty("java.vendor"));
            writer.println("Java Home: " + System.getProperty("java.home"));
            writer.println();
            
            writer.println("=== JVM Configuration ===");
            writer.println("JVM Name: " + System.getProperty("java.vm.name"));
            writer.println("JVM Vendor: " + System.getProperty("java.vm.vendor"));
            writer.println("JVM Version: " + System.getProperty("java.vm.version"));
            writer.println();
            
            writer.println("=== Process Information ===");
            writer.println("Processors: " + Runtime.getRuntime().availableProcessors());
            Runtime runtime = Runtime.getRuntime();
            long maxMemory = runtime.maxMemory() / (1024 * 1024);
            long totalMemory = runtime.totalMemory() / (1024 * 1024);
            long freeMemory = runtime.freeMemory() / (1024 * 1024);
            writer.println("Max Memory: " + maxMemory + " MB");
            writer.println("Total Memory: " + totalMemory + " MB");
            writer.println("Free Memory: " + freeMemory + " MB");
            writer.println();
            
            writer.println("=== Benchmark Configuration ===");
            writer.println("Warmup Iterations: 5");
            writer.println("Warmup Time: 30 seconds");
            writer.println("Measurement Iterations: 10");
            writer.println("Measurement Time: 60 seconds");
            writer.println("Forks: 3");
            writer.println("GC: G1GC");
            writer.println("Heap: -Xms4g -Xmx4g");
            
            System.out.println("✓ Generated: system-info.txt");
        }
    }
}
