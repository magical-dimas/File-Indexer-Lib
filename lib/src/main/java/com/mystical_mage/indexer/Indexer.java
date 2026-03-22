package com.mystical_mage.indexer;

import com.mystical_mage.indexer.splitter.FileSplitter;
import com.mystical_mage.indexer.watcher.FileWatcher;

import java.nio.charset.StandardCharsets;
import java.nio.file.AccessDeniedException;
import java.util.logging.Level;
import java.util.logging.Logger;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import java.util.stream.Stream;

public class Indexer {
    private static final Logger logger = Logger.getLogger(Indexer.class.getName());
    private final Map<String, Set<String>> index = new ConcurrentHashMap<>();
    private final ReadWriteLock lock = new ReentrantReadWriteLock();
    private final FileSplitter splitter;
    private final FileWatcher watcher;

    public Indexer(FileSplitter splitter, FileWatcher watcher) {
        this.splitter = splitter;
        this.watcher = watcher;
        watcher.setListener(this::onFilesChanged);
        watcher.start();
    }

    //методы для отладки, не включаются в рабочую версию библиотеки
//    public Map<String, Set<String>> getIndexDebug(){
//        return index;
//    }
//
//    public Set<Path> getTrackedPathsDebug(){
//        return watcher.getTrackedFilesDebug();
//    }

    public boolean addPath(Path path) {
        if (!Files.exists(path)) {
            return false;
        }
        watcher.addTrackedPath(path);
        updatePath(path);
        return true;
    }

    public boolean removePath(Path path) {
        boolean removed = watcher.removeTrackedPath(path);
        if (removed) {
            removePathFromIndex(path);
        }
        return removed;
    }

    public Set<String> search(String word) {
        lock.readLock().lock();
        try {
            Set<String> files = index.get(word);
            return files != null ? new HashSet<>(files) : Collections.emptySet();
        } finally {
            lock.readLock().unlock();
        }
    }

    public void shutdown() {
        watcher.stop();
    }

    public void onFilesChanged(Set<Path> changedFiles) {
        for (Path file : changedFiles) {
            updateFileInIndex(file);
        }
    }

    private void updatePath(Path path) {
        if (Files.isRegularFile(path)) {
            if (isTextFile(path)) updateFileInIndex(path);
        } else if (Files.isDirectory(path)) {
            try (Stream<Path> stream = Files.walk(path)){
                stream.filter(p -> Files.isRegularFile(p) && isTextFile(p))
                        .forEach(this::updateFileInIndex);
            } catch (IOException e) {
                logger.log(Level.WARNING, "Failed to walk directory: " + path, e);
            }
        }
    }

    private void removePathFromIndex(Path path) {
        Path normalizedPath = path.toAbsolutePath().normalize();
        lock.writeLock().lock();
        try {
            index.values().forEach(set ->
                    set.removeIf(filePath ->
                            Path.of(filePath).toAbsolutePath().normalize().startsWith(normalizedPath)
                    )
            );
            index.entrySet().removeIf(entry -> entry.getValue().isEmpty());
        } finally {
            lock.writeLock().unlock();
        }
    }

    private void updateFileInIndex(Path file) {
        lock.writeLock().lock();
        try {
            removePathFromIndex(file);
            if (!Files.exists(file)) return;

            try {
                String content = Files.readString(file);
                Set<String> words = splitter.split(content);
                for (String word : words) {
                    index.computeIfAbsent(word, k ->ConcurrentHashMap.newKeySet()).add(file.toString());
                }
            } catch (IOException e) {
                logger.log(Level.WARNING, "Failed to read file: " + file, e);
            }
        } finally {
            lock.writeLock().unlock();
        }
    }

    private boolean isTextFile(Path path) {
        return path.toString().toLowerCase().endsWith(".txt");
    }
}