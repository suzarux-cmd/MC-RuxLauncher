package com.mcrux.core;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Manages background tasks (downloads, installations, etc.) with progress reporting.
 */
public class TaskManager {
    private final ExecutorService executor;
    private final List<Task<?>> tasks = new ArrayList<>();
    private final AtomicLong nextId = new AtomicLong(1);

    public TaskManager(int parallelTasks) {
        this.executor = Executors.newFixedThreadPool(parallelTasks);
    }

    public <T> CompletableFuture<T> submit(String name, Task<T> task) {
        long id = nextId.getAndIncrement();
        TrackedTask<T> tracked = new TrackedTask<>(id, name, task);
        synchronized (tasks) {
            tasks.add(tracked);
        }
        return CompletableFuture.supplyAsync(() -> {
            tracked.start();
            try {
                T result = task.call();
                tracked.complete(result);
                return result;
            } catch (Throwable e) {
                tracked.fail(e);
                throw new RuntimeException(e);
            }
        }, executor);
    }

    public List<Task<?>> getTasks() {
        synchronized (tasks) {
            return new ArrayList<>(tasks);
        }
    }

    public void shutdown() {
        executor.shutdown();
    }

    public interface Task<T> {
        T call() throws Exception;
    }

    public static class TrackedTask<T> implements Task<T> {
        private final long id;
        private final String name;
        private final Task<T> delegate;
        private State state = State.PENDING;
        private double progress = 0.0;
        private String message;
        private Throwable error;
        private T result;

        TrackedTask(long id, String name, Task<T> delegate) {
            this.id = id;
            this.name = name;
            this.delegate = delegate;
        }

        public long id() { return id; }
        public String name() { return name; }
        public State state() { return state; }
        public double progress() { return progress; }
        public String message() { return message; }
        public Throwable error() { return error; }
        public T result() { return result; }

        @Override
        public T call() throws Exception {
            return delegate.call();
        }

        void start() { state = State.RUNNING; }
        void complete(T result) { this.state = State.COMPLETED; this.progress = 1.0; this.result = result; }
        void fail(Throwable error) { this.state = State.FAILED; this.error = error; }

        public void setProgress(double progress) { this.progress = progress; }
        public void setMessage(String message) { this.message = message; }

        public enum State { PENDING, RUNNING, COMPLETED, FAILED }
    }
}
