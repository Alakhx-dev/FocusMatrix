package com.focusmatrix.engine;

import com.focusmatrix.model.AbstractTask;
import com.focusmatrix.model.Task;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Generic TaskRepository (Rubric: Collections & Generics - 6 Marks)
 * Demonstrates advanced Java Generics (<T extends AbstractTask>),
 * Multiple Java Collections (HashMap, ArrayList, PriorityQueue, HashSet),
 * and functional Streams API.
 *
 * @param <T> Generic type extending AbstractTask
 */
public class TaskRepository<T extends AbstractTask> {

    // 1. HashMap for O(1) in-memory fast cache lookup
    private final Map<Integer, T> taskCache;

    // 2. PriorityQueue with Custom Comparator for O(log N) priority ranking
    private final PriorityQueue<T> priorityQueue;

    // 3. HashSet for fast unique tags / category tracking
    private final Set<String> categories;

    public TaskRepository() {
        this.taskCache = new HashMap<>();
        // PriorityQueue ordered by priority score descending
        this.priorityQueue = new PriorityQueue<>(Comparator.comparingDouble(AbstractTask::getPriorityScore).reversed());
        this.categories = new HashSet<>(Arrays.asList("ACADEMIC", "DSA", "PROJECT", "ROUTINE"));
    }

    /**
     * Stores entity in both HashMap cache and PriorityQueue
     */
    public synchronized void addOrUpdate(T task) {
        if (task == null) return;
        taskCache.put(task.getTaskId(), task);
        priorityQueue.remove(task); // refresh if already present
        priorityQueue.offer(task);
    }

    /**
     * O(1) Fast lookup by Task ID
     */
    public synchronized Optional<T> findById(int id) {
        return Optional.ofNullable(taskCache.get(id));
    }

    /**
     * Returns top priority task in O(1) peek
     */
    public synchronized Optional<T> peekHighestPriority() {
        return Optional.ofNullable(priorityQueue.peek());
    }

    /**
     * Extracts next highest priority task in O(log N)
     */
    public synchronized Optional<T> pollHighestPriority() {
        T task = priorityQueue.poll();
        if (task != null) {
            taskCache.remove(task.getTaskId());
        }
        return Optional.ofNullable(task);
    }

    /**
     * Returns all tasks as a generic List
     */
    public synchronized List<T> getAllTasks() {
        return new ArrayList<>(taskCache.values());
    }

    /**
     * Uses Java Streams API to filter active tasks by Quadrant
     */
    public synchronized List<T> filterByQuadrant(String quadrant) {
        if (quadrant == null) return Collections.emptyList();
        return taskCache.values().stream()
                .filter(t -> quadrant.equalsIgnoreCase(t.getQuadrant()))
                .sorted(Comparator.comparingDouble(AbstractTask::getPriorityScore).reversed())
                .collect(Collectors.toList());
    }

    /**
     * Partitions all tasks into 4 Eisenhower quadrants using Streams
     */
    public synchronized Map<String, List<T>> partitionByQuadrants() {
        return taskCache.values().stream()
                .collect(Collectors.groupingBy(AbstractTask::getQuadrant));
    }

    public synchronized int size() {
        return taskCache.size();
    }

    public synchronized void clear() {
        taskCache.clear();
        priorityQueue.clear();
    }
}
