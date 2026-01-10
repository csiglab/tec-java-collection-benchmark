package com.tec.benchmark;

import org.openjdk.jmh.annotations.*;
import org.openjdk.jmh.infra.Blackhole;

import java.util.Collections;
import java.util.LinkedList;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * Benchmark for synchronized ArrayList and LinkedList operations.
 */
@State(Scope.Benchmark)
public class SynchronizedListBenchmark extends CollectionBenchmarkBase {
    
    private List<Integer> syncSmallArrayList;
    private List<Integer> syncMediumArrayList;
    private List<Integer> syncLargeArrayList;
    
    private List<Integer> syncSmallLinkedList;
    private List<Integer> syncMediumLinkedList;
    private List<Integer> syncLargeLinkedList;
    
    @Setup(Level.Trial)
    @Override
    public void setupTrial() {
        super.setupTrial();
        syncSmallArrayList = Collections.synchronizedList(new ArrayList<>());
        syncMediumArrayList = Collections.synchronizedList(new ArrayList<>());
        syncLargeArrayList = Collections.synchronizedList(new ArrayList<>());
        
        syncSmallLinkedList = Collections.synchronizedList(new LinkedList<>());
        syncMediumLinkedList = Collections.synchronizedList(new LinkedList<>());
        syncLargeLinkedList = Collections.synchronizedList(new LinkedList<>());
    }

    @Setup(Level.Iteration)
    @Override
    public void setupIteration() {
        super.setupIteration();
        syncSmallArrayList = Collections.synchronizedList(getPopulatedList(new ArrayList<>(), SMALL_SIZE));
        syncMediumArrayList = Collections.synchronizedList(getPopulatedList(new ArrayList<>(), MEDIUM_SIZE));
        syncLargeArrayList = Collections.synchronizedList(getPopulatedList(new ArrayList<>(), LARGE_SIZE));
        
        syncSmallLinkedList = Collections.synchronizedList(getPopulatedList(new LinkedList<>(), SMALL_SIZE));
        syncMediumLinkedList = Collections.synchronizedList(getPopulatedList(new LinkedList<>(), MEDIUM_SIZE));
        syncLargeLinkedList = Collections.synchronizedList(getPopulatedList(new LinkedList<>(), LARGE_SIZE));
    }
    
    // ==================== SYNC ARRAYLIST READ OPERATIONS ====================
    
    @Benchmark
    public void syncArrayList_readSmall_RandomAccess(Blackhole bh) {
        int index = getRandomIndex(SMALL_SIZE);
        bh.consume(syncSmallArrayList.get(index));
    }
    
    @Benchmark
    public void syncArrayList_readMedium_RandomAccess(Blackhole bh) {
        int index = getRandomIndex(MEDIUM_SIZE);
        bh.consume(syncMediumArrayList.get(index));
    }
    
    @Benchmark
    public void syncArrayList_readLarge_RandomAccess(Blackhole bh) {
        int index = getRandomIndex(LARGE_SIZE);
        bh.consume(syncLargeArrayList.get(index));
    }
    
    @Benchmark
    public void syncArrayList_readSmall_SequentialAccess(Blackhole bh) {
        for (int i = 0; i < SMALL_SIZE; i++) {
            bh.consume(syncSmallArrayList.get(i));
        }
    }
    
    @Benchmark
    public void syncArrayList_readMedium_SequentialAccess(Blackhole bh) {
        for (int i = 0; i < MEDIUM_SIZE; i++) {
            bh.consume(syncMediumArrayList.get(i));
        }
    }
    
    @Benchmark
    public void syncArrayList_readLarge_SequentialAccess(Blackhole bh) {
        for (int i = 0; i < LARGE_SIZE; i++) {
            bh.consume(syncLargeArrayList.get(i));
        }
    }
    
    @Benchmark
    public void syncArrayList_containsSmall(Blackhole bh) {
        int value = getRandomValue() % SMALL_SIZE;
        bh.consume(syncSmallArrayList.contains(value));
    }
    
    @Benchmark
    public void syncArrayList_containsMedium(Blackhole bh) {
        int value = getRandomValue() % MEDIUM_SIZE;
        bh.consume(syncMediumArrayList.contains(value));
    }
    
    @Benchmark
    public void syncArrayList_containsLarge(Blackhole bh) {
        int value = getRandomValue() % LARGE_SIZE;
        bh.consume(syncLargeArrayList.contains(value));
    }
    
    // ==================== SYNC ARRAYLIST WRITE OPERATIONS ====================
    
    @Benchmark
    public void syncArrayList_writeSmall_Append(Blackhole bh) {
        bh.consume(syncSmallArrayList.add(getRandomValue()));
    }
    
    @Benchmark
    public void syncArrayList_writeMedium_Append(Blackhole bh) {
        bh.consume(syncMediumArrayList.add(getRandomValue()));
    }
    
    @Benchmark
    public void syncArrayList_writeLarge_Append(Blackhole bh) {
        bh.consume(syncLargeArrayList.add(getRandomValue()));
    }
    
    @Benchmark
    public void syncArrayList_writeSmall_InsertHead(Blackhole bh) {
        syncSmallArrayList.add(0, getRandomValue());
        bh.consume(syncSmallArrayList.size());
        syncSmallArrayList.remove(0);
    }
    
    @Benchmark
    public void syncArrayList_writeMedium_InsertHead(Blackhole bh) {
        syncMediumArrayList.add(0, getRandomValue());
        bh.consume(syncMediumArrayList.size());
        syncMediumArrayList.remove(0);
    }
    
    @Benchmark
    public void syncArrayList_writeLarge_InsertHead(Blackhole bh) {
        syncLargeArrayList.add(0, getRandomValue());
        bh.consume(syncLargeArrayList.size());
        syncLargeArrayList.remove(0);
    }
    
    @Benchmark
    public void syncArrayList_writeSmall_InsertMiddle(Blackhole bh) {
        int index = getRandomIndex(SMALL_SIZE);
        syncSmallArrayList.add(index, getRandomValue());
        bh.consume(syncSmallArrayList.size());
        syncSmallArrayList.remove(index);
    }
    
    @Benchmark
    public void syncArrayList_writeMedium_InsertMiddle(Blackhole bh) {
        int index = getRandomIndex(MEDIUM_SIZE);
        syncMediumArrayList.add(index, getRandomValue());
        bh.consume(syncMediumArrayList.size());
        syncMediumArrayList.remove(index);
    }
    
    @Benchmark
    public void syncArrayList_writeLarge_InsertMiddle(Blackhole bh) {
        int index = getRandomIndex(LARGE_SIZE);
        syncLargeArrayList.add(index, getRandomValue());
        bh.consume(syncLargeArrayList.size());
        syncLargeArrayList.remove(index);
    }
    
    // ==================== SYNC ARRAYLIST REMOVE OPERATIONS ====================
    
    @Benchmark
    public void syncArrayList_removeSmall_Head(Blackhole bh) {
        syncSmallArrayList.add(getRandomValue());
        bh.consume(syncSmallArrayList.remove(0));
    }
    
    @Benchmark
    public void syncArrayList_removeMedium_Head(Blackhole bh) {
        syncMediumArrayList.add(getRandomValue());
        bh.consume(syncMediumArrayList.remove(0));
    }
    
    @Benchmark
    public void syncArrayList_removeLarge_Head(Blackhole bh) {
        syncLargeArrayList.add(getRandomValue());
        bh.consume(syncLargeArrayList.remove(0));
    }
    
    @Benchmark
    public void syncArrayList_removeSmall_Random(Blackhole bh) {
        int index = getRandomIndex(SMALL_SIZE);
        bh.consume(syncSmallArrayList.remove(index));
    }
    
    @Benchmark
    public void syncArrayList_removeMedium_Random(Blackhole bh) {
        int index = getRandomIndex(MEDIUM_SIZE);
        bh.consume(syncMediumArrayList.remove(index));
    }
    
    @Benchmark
    public void syncArrayList_removeLarge_Random(Blackhole bh) {
        int index = getRandomIndex(LARGE_SIZE);
        bh.consume(syncLargeArrayList.remove(index));
    }
    
    // ==================== SYNC LINKEDLIST HEAD INSERTIONS ====================
    
    @Benchmark
    public void syncLinkedList_writeSmall_InsertHead(Blackhole bh) {
        syncSmallLinkedList.add(0, getRandomValue());
        bh.consume(syncSmallLinkedList.size());
        syncSmallLinkedList.remove(0);
    }
    
    @Benchmark
    public void syncLinkedList_writeMedium_InsertHead(Blackhole bh) {
        syncMediumLinkedList.add(0, getRandomValue());
        bh.consume(syncMediumLinkedList.size());
        syncMediumLinkedList.remove(0);
    }
    
    @Benchmark
    public void syncLinkedList_writeLarge_InsertHead(Blackhole bh) {
        syncLargeLinkedList.add(0, getRandomValue());
        bh.consume(syncLargeLinkedList.size());
        syncLargeLinkedList.remove(0);
    }
}
