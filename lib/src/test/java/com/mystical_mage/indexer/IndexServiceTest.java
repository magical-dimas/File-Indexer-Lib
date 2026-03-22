package com.mystical_mage.indexer;

import com.mystical_mage.indexer.Indexer;
import com.mystical_mage.indexer.splitter.SimpleFileSplitter;
import com.mystical_mage.indexer.watcher.FileWatcherPeriodic;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class IndexServiceTest {

    @TempDir
    Path tempDir;

    private Indexer indexService;

    @BeforeEach
    void setUp() {
        indexService = new Indexer(new SimpleFileSplitter(), new FileWatcherPeriodic(1));
    }

    @Test
    void testAddSingleFile() throws Exception {
        Path file = tempDir.resolve("test.txt");
        Files.writeString(file, "Hello world");
        indexService.addPath(file);

        Set<String> result = indexService.search("hello");
        assertEquals(1, result.size());
        assertTrue(result.contains(file.toString()));
    }

    @Test
    void testAddDirectoryWithSubdirectories() throws Exception {
        Path root = tempDir.resolve("root");
        Path sub = root.resolve("sub");
        Files.createDirectories(sub);
        Path fileA = root.resolve("a.txt");
        Path fileB = sub.resolve("b.txt");
        Files.writeString(fileA, "alpha beta");
        Files.writeString(fileB, "beta gamma");

        indexService.addPath(root);

        assertEquals(1, indexService.search("alpha").size());
        assertEquals(2, indexService.search("beta").size());
        assertEquals(1, indexService.search("gamma").size());

        assertTrue(indexService.search("alpha").contains(fileA.toString()));
        assertTrue(indexService.search("beta").contains(fileA.toString()));
        assertTrue(indexService.search("beta").contains(fileB.toString()));
        assertTrue(indexService.search("gamma").contains(fileB.toString()));
    }

    @Test
    void testRemoveFile() throws Exception {
        Path file = tempDir.resolve("test.txt");
        Files.writeString(file, "hello");
        indexService.addPath(file);
        assertFalse(indexService.search("hello").isEmpty());

        indexService.removePath(file);
        assertTrue(indexService.search("hello").isEmpty());
    }

    @Test
    void testRemoveDirectory() throws Exception {
        Path dir = tempDir.resolve("data");
        Path file1 = dir.resolve("a.txt");
        Path file2 = dir.resolve("sub/b.txt");
        Files.createDirectories(file2.getParent());
        Files.writeString(file1, "alpha");
        Files.writeString(file2, "beta");

        indexService.addPath(dir);
        assertEquals(1, indexService.search("alpha").size());
        assertEquals(1, indexService.search("beta").size());

        indexService.removePath(dir);
        assertTrue(indexService.search("alpha").isEmpty());
        assertTrue(indexService.search("beta").isEmpty());
    }

    @Test
    void testCaseInsensitiveSearch() throws Exception {
        Path file = tempDir.resolve("case.txt");
        Files.writeString(file, "Hello WORLD");
        indexService.addPath(file);

        Set<String> result = indexService.search("hello");
        assertEquals(1, result.size());
        result = indexService.search("world");
        assertEquals(1, result.size());
    }

    @Test
    void testAddNonExistentPathReturnsFalse() {
        Path fake = tempDir.resolve("does_not_exist.txt");
        assertFalse(indexService.addPath(fake));
    }

    @Test
    void testRemoveNonTrackedPathReturnsFalse() {
        Path fake = tempDir.resolve("not_tracked.txt");
        assertFalse(indexService.removePath(fake));
    }

    @Test
    void testFileUpdate() throws Exception {
        Path file = tempDir.resolve("update.txt");
        Files.writeString(file, "old");
        indexService.addPath(file);

        assertEquals(1, indexService.search("old").size());

        Files.writeString(file, "new");
        Thread.sleep(1500);

        assertEquals(1, indexService.search("new").size());
        assertTrue(indexService.search("old").isEmpty());
    }
}
