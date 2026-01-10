package com.tec.benchmark;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.DecimalFormat;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Processes JMH benchmark results and generates various output formats
 */
public class DataProcessor {
    
    private static final DecimalFormat DF = new DecimalFormat("#.##");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    
    public static void main(String[] args) throws Exception {
        if (args.length < 1) {
            System.err.println("Usage: java DataProcessor <json-results-file> [output-directory]");
            System.exit(1);
        }
        
        String inputFile = args[0];
        String outputDir = args.length > 1 ? args[1] : "benchmark-results";
        
        System.out.println("Processing JMH results from: " + inputFile);
        System.out.println("Output directory: " + outputDir);
        
        // Ensure output directory exists
        Path outputPath = Paths.get(outputDir);
        if (!Files.exists(outputPath)) {
            Files.createDirectories(outputPath);
        }
        
        // Read and parse JSON
        JmhResults results = parseResults(inputFile);
        System.out.println("Parsed " + results.size() + " benchmark results");
        
        // Generate various output formats
        generateThroughputCSV(results, outputPath);
        generateLatencyCSV(results, outputPath);
        generateMemoryCSV(results, outputPath);
        generateSummaryReport(results, outputPath);
        generateHTMLCompatibleCSV(results, outputPath);
        
        System.out.println("\n✓ All data files generated successfully!");
    }
    
    private static JmhResults parseResults(String inputFile) throws IOException {
        BufferedReader reader = new BufferedReader(new FileReader(inputFile));
        JmhResults results = GSON.fromJson(reader, JmhResults.class);
        reader.close();
        return results;
    }
    
    private static void generateThroughputCSV(JmhResults results, Path outputDir) throws IOException {
        String outputFile = outputDir.resolve("throughput.csv").toString();
        System.out.println("Generating throughput CSV: " + outputFile);
        
        try (Writer out = Files.newBufferedWriter(Paths.get(outputFile));
             CSVPrinter printer = new CSVPrinter(out, CSVFormat.DEFAULT
                 .withHeader("Collection", "Size", "Operation", "Mode", "Score", "Error", "Units"))) {
            
            for (BenchmarkResult result : results) {
                if (result.mode.equals("thrpt")) {
                    String collection = result.benchmark.split("\\.")[1].replace("Benchmark", "");
                    String size = extractSize(result);
                    String operation = extractOperation(result);
                    
                    printer.printRecord(
                        collection,
                        size,
                        operation,
                        result.mode,
                        DF.format(result.score),
                        result.error != null ? DF.format(result.error) : "",
                        result.units
                    );
                }
            }
        }
    }
    
    private static void generateLatencyCSV(JmhResults results, Path outputDir) throws IOException {
        String outputFile = outputDir.resolve("latency.csv").toString();
        System.out.println("Generating latency CSV: " + outputFile);
        
        try (Writer out = Files.newBufferedWriter(Paths.get(outputFile));
             CSVPrinter printer = new CSVPrinter(out, CSVFormat.DEFAULT
                 .withHeader("Collection", "Size", "Operation", "Percentile", "Score", "Error", "Units"))) {
            
            for (BenchmarkResult result : results) {
                if (result.mode.equals("avgt") || result.mode.equals("sample")) {
                    String collection = result.benchmark.split("\\.")[1].replace("Benchmark", "");
                    String size = extractSize(result);
                    String operation = extractOperation(result);
                    String percentile = result.mode.equals("avgt") ? "P50" : "P99";
                    
                    printer.printRecord(
                        collection,
                        size,
                        operation,
                        percentile,
                        DF.format(result.score * 1_000_000), // Convert to microseconds
                        result.error != null ? DF.format(result.error * 1_000_000) : "",
                        "us"
                    );
                }
            }
        }
    }
    
    private static void generateMemoryCSV(JmhResults results, Path outputDir) throws IOException {
        String outputFile = outputDir.resolve("memory.csv").toString();
        System.out.println("Generating memory CSV: " + outputFile);
        
        // Calculate memory usage for different sizes
        try (Writer out = Files.newBufferedWriter(Paths.get(outputFile));
             CSVPrinter printer = new CSVPrinter(out, CSVFormat.DEFAULT
                 .withHeader("Collection", "Elements", "MemoryUsage", "Units"))) {
            
            int[] sizes = {100, 1000, 10000, 100000, 1000000};
            
            for (int size : sizes) {
                // ArrayList: 4 bytes per reference + array overhead
                long arrayListMemory = (long) size * 4 + 48;
                printer.printRecord("ArrayList", size, arrayListMemory, "bytes");
                
                // LinkedList: 24 bytes per node (prev, next, item)
                long linkedListMemory = (long) size * 24 + 24;
                printer.printRecord("LinkedList", size, linkedListMemory, "bytes");
                
                // SynchronizedList: same as ArrayList + wrapper overhead
                long syncListMemory = arrayListMemory + 72;
                printer.printRecord("SynchronizedList", size, syncListMemory, "bytes");
            }
        }
    }
    
    private static void generateSummaryReport(JmhResults results, Path outputDir) throws IOException {
        String outputFile = outputDir.resolve("summary.txt").toString();
        System.out.println("Generating summary report: " + outputFile);
        
        try (PrintWriter out = new PrintWriter(outputFile)) {
            out.println("╔════════════════════════════════════════════════════════════╗");
            out.println("║  Java Collections Benchmark Summary                        ║");
            out.println("╚════════════════════════════════════════════════════════════╝");
            out.println();
            
            // Group by collection and size
            Map<String, Map<String, List<BenchmarkResult>>> grouped = results.stream()
                .filter(r -> r.mode.equals("thrpt"))
                .collect(Collectors.groupingBy(
                    r -> r.benchmark.split("\\.")[1].replace("Benchmark", ""),
                    Collectors.groupingBy(DataProcessor::extractSize)
                ));
            
            for (String collection : Arrays.asList("ArrayList", "LinkedList", "SynchronizedList")) {
                if (!grouped.containsKey(collection)) continue;
                
                out.println("📊 " + collection);
                out.println("   " + "─".repeat(60));
                
                Map<String, List<BenchmarkResult>> sizeGroups = grouped.get(collection);
                for (String size : Arrays.asList("small", "medium", "large")) {
                    if (!sizeGroups.containsKey(size)) continue;
                    
                    List<BenchmarkResult> sizeResults = sizeGroups.get(size);
                    out.println("   Size: " + size);
                    
                    for (BenchmarkResult result : sizeResults) {
                        String operation = extractOperation(result);
                        out.printf("   %-20s: %12s ops/s ± %8s%n",
                            operation,
                            DF.format(result.score),
                            result.error != null ? DF.format(result.error) : "N/A"
                        );
                    }
                    out.println();
                }
                out.println();
            }
        }
    }
    
    private static void generateHTMLCompatibleCSV(JmhResults results, Path outputDir) throws IOException {
        String outputFile = outputDir.resolve("benchmark-results.csv").toString();
        System.out.println("Generating HTML-compatible CSV: " + outputFile);
        
        try (Writer out = Files.newBufferedWriter(Paths.get(outputFile));
             CSVPrinter printer = new CSVPrinter(out, CSVFormat.DEFAULT
                 .withHeader("collection", "size_category", "operation", "throughput_ops_s", "latency_us", "memory_bytes"))) {
            
            Map<String, BenchmarkResult> throughputMap = results.stream()
                .filter(r -> r.mode.equals("thrpt"))
                .collect(Collectors.toMap(r -> r.benchmark, r -> r, (a, b) -> a));
            
            Map<String, BenchmarkResult> latencyMap = results.stream()
                .filter(r -> r.mode.equals("avgt"))
                .collect(Collectors.toMap(r -> r.benchmark, r -> r, (a, b) -> a));
            
            for (BenchmarkResult result : results) {
                if (!result.mode.equals("thrpt")) continue;
                
                String collection = result.benchmark.split("\\.")[1].replace("Benchmark", "");
                String size = extractSize(result);
                String operation = extractOperation(result);
                
                // Get corresponding latency data
                String latencyBenchmark = result.benchmark;
                BenchmarkResult latencyResult = latencyMap.get(latencyBenchmark);
                double latency = latencyResult != null ? latencyResult.score * 1_000_000 : 0;
                
                // Calculate memory based on size
                long memory = calculateMemory(collection, size);
                
                printer.printRecord(
                    collection,
                    size,
                    operation,
                    DF.format(result.score),
                    DF.format(latency),
                    memory
                );
            }
        }
    }
    
    private static long calculateMemory(String collection, String size) {
        int elements;
        switch (size) {
            case "small": elements = 100; break;
            case "medium": elements = 10000; break;
            case "large": elements = 1000000; break;
            default: elements = 1000;
        }
        
        switch (collection) {
            case "ArrayList":
                return (long) elements * 4 + 48;
            case "LinkedList":
                return (long) elements * 24 + 24;
            case "SynchronizedList":
                return (long) elements * 4 + 72;
            default:
                return 0;
        }
    }
    
    private static String extractSize(BenchmarkResult result) {
        String name = result.benchmark;
        if (name.contains("readSmall") || name.contains("addSmall") || name.contains("removeSmall")) return "small";
        if (name.contains("readMedium") || name.contains("addMedium") || name.contains("removeMedium")) return "medium";
        if (name.contains("readLarge") || name.contains("addLarge") || name.contains("removeLarge")) return "large";
        if (name.contains("containsSmall")) return "small";
        if (name.contains("containsMedium")) return "medium";
        if (name.contains("containsLarge")) return "large";
        return "unknown";
    }
    
    private static String extractOperation(BenchmarkResult result) {
        String name = result.benchmark;
        if (name.contains("read")) return "Random Access (get)";
        if (name.contains("add")) return "Insert (add)";
        if (name.contains("remove")) return "Remove";
        if (name.contains("contains")) return "Search (contains)";
        return "Unknown";
    }
    
    static class JmhResults extends ArrayList<BenchmarkResult> {}
    
    static class BenchmarkResult {
        String benchmark;
        String mode;
        double score;
        Double error;
        String units;
        Map<String, Object> params;
    }
}
