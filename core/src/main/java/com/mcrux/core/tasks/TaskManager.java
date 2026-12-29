package com.mcrux.core.tasks;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/** In-memory task/cancellation registry for downloads, installs and launches. */
public final class TaskManager {
    public static final class TaskInfo {
        public final String id;
        public final String name;
        public final long total;
        public long done;
        public String state; // running | done | error
        public String error;

        TaskInfo(String id, String name, long total) {
            this.id = id;
            this.name = name;
            this.total = total;
            this.done = 0;
            this.state = "running";
        }
    }

    public interface Listener {
        void onTask(TaskInfo info);
    }

    private final Map<String, TaskInfo> tasks = new ConcurrentHashMap<>();
    private final CopyOnWriteArrayList<Listener> listeners = new CopyOnWriteArrayList<>();

    public void addListener(Listener listener) {
        listeners.add(listener);
    }

    public TaskInfo start(String id, String name, long total) {
        TaskInfo info = new TaskInfo(id, name, total);
        tasks.put(id, info);
        emit(info);
        return info;
    }

    public void progress(String id, long done) {
        TaskInfo info = tasks.get(id);
        if (info == null) return;
        info.done = done;
        emit(info);
    }

    public void finish(String id) {
        TaskInfo info = tasks.get(id);
        if (info == null) return;
        info.state = "done";
        info.done = info.total > 0 ? info.total : info.done;
        emit(info);
    }

    public void fail(String id, String error) {
        TaskInfo info = tasks.get(id);
        if (info == null) return;
        info.state = "error";
        info.error = error;
        emit(info);
    }

    public List<TaskInfo> list() {
        return new ArrayList<>(tasks.values());
    }

    private void emit(TaskInfo info) {
        for (Listener l : listeners) l.onTask(info);
    }
}
