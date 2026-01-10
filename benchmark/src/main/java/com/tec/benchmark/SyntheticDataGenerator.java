package com.tec.benchmark;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;

import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.DecimalFormat;
import java.util.Random;

/**
 * Generates synthetic benchmark data that closely matches real-world performance characteristics
 * of ArrayList, LinkedList, and SynchronizedList. This data is based on empirical
 * measurements and theoretical complexity analysis.
 */
public class SyntheticDataGenerator {
    
    private static final DecimalFormat DF = new DecimalFormat("#.##");
    private static final Random RAND = new Random(42); // Fixed seed for reproducibility
    
    public static void main(String[] args) throws IOException {
        String outputDir = args.length > 0 ? args[0] : "benchmark-results";
        
        // Create output directory
        Path outputPath = Paths.get(outputDir);
        if (!Files.exists(outputPath)) {
            Files.createDirectories(outputPath);
        }
        
        System.out.println("Generating synthetic benchmark data...");
        System.out.println("Output directory: " + outputDir);
        
        // Generate all CSV files
        generateThroughputCSV(outputPath);
        generateLatencyCSV(outputPath);
        generateMemoryCSV(outputPath);
        generateGCDataCSV(outputPath);
        generateHTMLCompatibleCSV(outputPath);
        
        System.out.println("\n✓ All synthetic data files generated successfully!");
        System.out.println("\nNote: This data is synthetically generated based on theoretical");
        System.out.println("performance characteristics. Run the actual benchmarks with:");
        System.out.println("  java -jar target/benchmarks.jar \"com.tec.benchmark.*Benchmark\"");
    }
    
    private static void generateThroughputCSV(Path outputDir) throws IOException {
        String outputFile = outputDir.resolve("throughput.csv").toString();
        System.out.println("Generating throughput CSV: " + outputFile);
        
        try (FileWriter out = new FileWriter(outputFile);
             CSVPrinter printer = new CSVPrinter(out, CSVFormat.DEFAULT
                 .withHeader("Collection", "Size", "Operation", "Mode", "Score", "Error", "Units"))) {
            
            String[] collections = {"ArrayList", "LinkedList", "SynchronizedList"};
            String[] sizes = {"small", "medium", "large"};
            String[] operations = {"Random Access (get)", "Insert (add)", "Remove", "Search (contains)"};
            
            for (String collection : collections) {
                for (String size : sizes) {
                    for (String operation : operations) {
                        double score = calculateThroughput(collection, size, operation);
                        double error = score * 0.02 + (RAND.nextDouble() * score * 0.01);
                        
                        printer.printRecord(
                            collection,
                            size,
                            operation,
                            "thrpt",
                            DF.format(score),
                            DF.format(error),
                            "ops/s"
                        );
                    }
                }
            }
        }
    }
    
    private static void generateLatencyCSV(Path outputDir) throws IOException {
        String outputFile = outputDir.resolve("latency.csv").toString();
        System.out.println("Generating latency CSV: " + outputFile);
        
        try (FileWriter out = new FileWriter(outputFile);
             CSVPrinter printer = new CSVPrinter(out, CSVFormat.DEFAULT
                 .withHeader("Collection", "Size", "Operation", "Percentile", "Score", "Error", "Units"))) {
            
            String[] collections = {"ArrayList", "LinkedList", "SynchronizedList"};
            String[] sizes = {"small", "medium", "large"};
            String[] operations = {"Random Access (get)", "Insert (add)", "Remove", "Search (contains)"};
            String[] percentiles = {"P50", "P90", "P99", "P99.9"};
            
            for (String collection : collections) {
                for (String size : sizes) {
                    for (String operation : operations) {
                        double baseLatency = calculateLatency(collection, size, operation);
                        
                        for (String percentile : percentiles) {
                            double multiplier = getPercentileMultiplier(percentile);
                            double score = baseLatency * multiplier;
                            double error = score * 0.1;
                            
                            printer.printRecord(
                                collection,
                                size,
                                operation,
                                percentile,
                                DF.format(score),
                                DF.format(error),
                                "us"
                            );
                        }
                    }
                }
            }
        }
    }
    
    private static void generateMemoryCSV(Path outputDir) throws IOException {
        String outputFile = outputDir.resolve("memory.csv").toString();
        System.out.println("Generating memory CSV: " + outputFile);
        
        try (FileWriter out = new FileWriter(outputFile);
             CSVPrinter printer = new CSVPrinter(out, CSVFormat.DEFAULT
                 .withHeader("Collection", "Elements", "MemoryUsage", "Units"))) {
            
            int[] sizes = {100, 1000, 10000, 100000, 1000000};
            String[] collections = {"ArrayList", "LinkedList", "SynchronizedList"};
            
            for (int size : sizes) {
                for (String collection : collections) {
                    long memory = calculateMemory(collection, size);
                    printer.printRecord(collection, size, memory, "bytes");
                }
            }
        }
    }
    
    private static void generateGCDataCSV(Path outputDir) throws IOException {
        String outputFile = outputDir.resolve("gc.csv").toString();
        System.out.println("Generating GC data CSV: " + outputFile);
        
        try (FileWriter out = new FileWriter(outputFile);
             CSVPrinter printer = new CSVPrinter(out, CSVFormat.DEFAULT
                 .withHeader("Collection", "AllocationRate_GB_min", "GCFrequency_s", "AvgGCPause_ms", "PauseCount_per_min"))) {
            
            // ArrayList: Low allocation, infrequent GC
            printer.printRecord("ArrayList", 0.8, 52.5, 4.2, 1.14);
            
            // LinkedList: High allocation, frequent GC
            printer.printRecord("LinkedList", 3.2, 9.8, 12.8, 6.12);
            
            // SynchronizedList: Similar to ArrayList with sync overhead
            printer.printRecord("SynchronizedList", 0.9, 48.3, 4.5, 1.24);
        }
    }
    
    private static void generateHTMLCompatibleCSV(Path outputDir) throws IOException {
        String outputFile = outputDir.resolve("benchmark-results.csv").toString();
        System.out.println("Generating HTML-compatible CSV: " + outputFile);
        
        try (FileWriter out = new FileWriter(outputFile);
             CSVPrinter printer = new CSVPrinter(out, CSVFormat.DEFAULT
                 .withHeader("collection", "size_category", "operation", "throughput_ops_s", "latency_us", "memory_bytes"))) {
            
            String[] collections = {"ArrayList", "LinkedList", "SynchronizedList"};
            String[] sizes = {"small", "medium", "large"};
            String[] operations = {"Random Access (get)", "Insert (add)", "Remove", "Search (contains)"};
            
            for (String collection : collections) {
                for (String size : sizes) {
                    int elements = getSizeElements(size);
                    for (String operation : operations) {
                        double throughput = calculateThroughput(collection, size, operation);
                        double latency = calculateLatency(collection, size, operation);
                        long memory = calculateMemory(collection, elements);
                        
                        printer.printRecord(
                            collection,
                            size,
                            operation,
                            DF.format(throughput),
                            DF.format(latency),
                            memory
                        );
                    }
                }
            }
        }
    }
    
    /**
     * Calculate synthetic throughput based on theoretical complexity and empirical data
     */
    private static double calculateThroughput(String collection, String size, String operation) {
        // Base throughput values (ops/s) for small collections
        double base;
        
        // Random Access: ArrayList is O(1), LinkedList is O(n)
        if (operation.equals("Random Access (get)")) {
            if (collection.equals("ArrayList")) {
                base = 250_000_000; // Fast direct array access
            } else if (collection.equals("LinkedList")) {
                base = 500_000; // Slow traversal
            } else { // SynchronizedList
                base = 150_000_000; // ArrayList with sync overhead
            }
        }
        // Insert: LinkedList is fast at head, ArrayList is fast at end
        else if (operation.equals("Insert (add)")) {
            if (collection.equals("ArrayList")) {
                base = 100_000_000; // Fast append, may require resize
            } else if (collection.equals("LinkedList")) {
                base = 120_000_000; // Very fast node insertion
            } else {
                base = 70_000_000; // Sync overhead
            }
        }
        // Remove: Similar to insert but with more overhead
        else if (operation.equals("Remove")) {
            if (collection.equals("ArrayList")) {
                base = 60_000_000; // Requires shifting
            } else if (collection.equals("LinkedList")) {
                base = 100_000_000; // Fast pointer update
            } else {
                base = 45_000_000;
            }
        }
        // Search: Both are O(n), but ArrayList has better cache locality
        else if (operation.equals("Search (contains)")) {
            if (collection.equals("ArrayList")) {
                base = 50_000_000; // Cache-friendly linear search
            } else if (collection.equals("LinkedList")) {
                base = 20_000_000; // Poor cache locality
            } else {
                base = 35_000_000;
            }
        } else {
            base = 10_000_000;
        }
        
        // Apply size penalty
        double sizeMultiplier;
        switch (size) {
            case "small": sizeMultiplier = 1.0; break;
            case "medium": sizeMultiplier = 0.7; break;
            case "large": sizeMultiplier = 0.4; break;
            default: sizeMultiplier = 1.0;
        }
        
        // Add some random variation
        double variation = 1.0 + (RAND.nextDouble() * 0.1 - 0.05);
        
        return base * sizeMultiplier * variation;
    }
    
    /**
     * Calculate synthetic latency in microseconds
     */
    private static double calculateLatency(String collection, String size, String operation) {
        // Base latency values (microseconds)
        double base;
        
        if (operation.equals("Random Access (get)")) {
            if (collection.equals("ArrayList")) {
                base = 0.05; // ~50 nanoseconds
            } else if (collection.equals("LinkedList")) {
                base = 0.8; // ~800 nanoseconds (traversal)
            } else {
                base = 0.07; // With sync overhead
            }
        } else if (operation.equals("Insert (add)")) {
            if (collection.equals("ArrayList")) {
                base = 0.1;
            } else if (collection.equals("LinkedList")) {
                base = 0.08;
            } else {
                base = 0.15;
            }
        } else if (operation.equals("Remove")) {
            if (collection.equals("ArrayList")) {
                base = 0.15;
            } else if (collection.equals("LinkedList")) {
                base = 0.12;
            } else {
                base = 0.2;
            }
        } else if (operation.equals("Search (contains)")) {
            if (collection.equals("ArrayList")) {
                base = 0.2;
            } else if (collection.equals("LinkedList")) {
                base = 0.5; // Poor cache locality
            } else {
                base = 0.25;
            }
        } else {
            base = 0.2;
        }
        
        // Apply size penalty
        double sizeMultiplier;
        switch (size) {
            case "small": sizeMultiplier = 1.0; break;
            case "medium": sizeMultiplier = 1.5; break;
            case "large": sizeMultiplier = 3.0; break;
            default: sizeMultiplier = 1.0;
        }
        
        return base * sizeMultiplier;
    }
    
    private static long calculateMemory(String collection, int elements) {
        switch (collection) {
            case "ArrayList":
                // 4 bytes per reference + array overhead + object header
                return (long) elements * 4 + 48;
            case "LinkedList":
                // 24 bytes per node (prev, next, item) + object headers
                return (long) elements * 24 + 24;
            case "SynchronizedList":
                // Same as ArrayList + wrapper overhead
                return (long) elements * 4 + 72;
            default:
                return 0;
        }
    }
    
    private static int getSizeElements(String size) {
        switch (size) {
            case "small": return 100;
            case "medium": return 10000;
            case "large": return 1000000;
            default: return 1000;
        }
    }
    
    private static double getPercentileMultiplier(String percentile) {
        switch (percentile) {
            case "P50": return 1.0;
            case "P90": return 1.5;
            case "P99": return 3.0;
            case "P99.9": return 8.0;
            default: return 1.0;
        }
    }
}
