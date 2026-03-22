package com.mystical_mage.indexer.watcher;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import java.util.stream.Stream;

public class FileWatcherPeriodic implements FileWatcher {
    private final long periodSeconds;
    private final Set<Path> trackedPaths = ConcurrentHashMap.newKeySet();
    private final Map<Path, Long> fileLastModified = new ConcurrentHashMap<>();
    private Consumer<Set<Path>> listener;
    private ScheduledExecutorService executor;

    public FileWatcherPeriodic(long periodSeconds) {
        this.periodSeconds = periodSeconds;
    }

    @Override
    public void setListener(Consumer<Set<Path>> listener) {
        this.listener = listener;
    }

    @Override
    public boolean addTrackedPath(Path path) {
        return trackedPaths.add(path);
    }

    @Override
    public boolean removeTrackedPath(Path path) {
        return trackedPaths.remove(path);
    }

    @Override
    public Set<Path> getTrackedFilesDebug() {
        return trackedPaths;
    }

    @Override
    public void setTrackedPaths(Set<Path> paths) {
        trackedPaths.clear();
        trackedPaths.addAll(paths);
    }

    @Override
    public void start() {
        executor = Executors.newSingleThreadScheduledExecutor();
        executor.scheduleAtFixedRate(this::checkChanges, 0, periodSeconds, TimeUnit.SECONDS);
    }

    @Override
    public void stop() {
        if (executor != null) executor.shutdown();
    }

    private void checkChanges() {
        Set<Path> allFiles = collectAllFiles();
        Set<Path> changedFiles = new HashSet<>();

        for (Path file : allFiles) {
            long lastModified = file.toFile().lastModified();
            Long prev = fileLastModified.get(file);
            if (prev == null || prev != lastModified) {
                changedFiles.add(file);
                fileLastModified.put(file, lastModified);
            }
        }

        for (Path file : fileLastModified.keySet()) {
            if (!allFiles.contains(file) && !Files.exists(file)) {
                changedFiles.add(file);
                fileLastModified.remove(file);
            }
        }

        if (!changedFiles.isEmpty() && listener != null) {
            listener.accept(changedFiles);
        }
    }

    private Set<Path> collectAllFiles() {
        Set<Path> allFiles = new HashSet<>();
        for (Path path : trackedPaths) {
            if (Files.isRegularFile(path)) {
                if (isTextFile(path)) allFiles.add(path);
            } else if (Files.isDirectory(path)) {
                try (Stream<Path> stream = Files.walk(path)){
                    stream.filter(p -> Files.isRegularFile(p) && isTextFile(p))
                            .forEach(allFiles::add);
                } catch (IOException ignored) {}
            }
        }
        return allFiles;
    }

    private boolean isTextFile(Path path) {
        return path.toString().toLowerCase().endsWith(".txt");
    }
}