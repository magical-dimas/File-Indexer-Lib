package com.mystical_mage.indexer.watcher;

import java.nio.file.Path;
import java.util.Set;
import java.util.function.Consumer;

public interface FileWatcher {
    void setListener(Consumer<Set<Path>> listener);
    void start();
    void stop();
    boolean addTrackedPath(Path path);
    boolean removeTrackedPath(Path path);
    Set<Path> getTrackedFilesDebug();
    void setTrackedPaths(Set<Path> paths);
}