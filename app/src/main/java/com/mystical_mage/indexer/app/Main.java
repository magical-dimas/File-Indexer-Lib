package com.mystical_mage.indexer.app;

import com.mystical_mage.indexer.Indexer;
import com.mystical_mage.indexer.splitter.SimpleFileSplitter;
import com.mystical_mage.indexer.splitter.FileSplitter;
import com.mystical_mage.indexer.watcher.FileWatcher;
import com.mystical_mage.indexer.watcher.FileWatcherPeriodic;

import java.nio.file.Path;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        FileSplitter splitter = new SimpleFileSplitter();
        FileWatcher watcher = new FileWatcherPeriodic(5);
        Indexer indexService = new Indexer(splitter, watcher);

        Scanner scanner = new Scanner(System.in);
        System.out.println("Indexing Library example CLI");
//        System.out.println("Commands: add <path>, remove <path>, search <word>, base, paths, exit");
        System.out.println("Commands: add <path>, remove <path>, search <word>, exit");

        while (true) {
            System.out.print("> ");
            String line = scanner.nextLine().trim();
            if (line.isEmpty()) continue;
            String[] parts = line.split("\\s+", 2);
            String cmd = parts[0].toLowerCase();
            String arg = parts.length > 1 ? parts[1] : "";

            try {
                switch (cmd) {
                    case "add":
                        if (arg.isEmpty()) System.out.println("Usage: add <path>");
                        else {
                            if(indexService.addPath(Path.of(arg))) System.out.println("Added: " + arg);
                            else System.out.println("This path does not exist");
                        }
                        break;
                    case "remove":
                        if (arg.isEmpty()) System.out.println("Usage: remove <path>");
                        else {
                            if(indexService.removePath(Path.of(arg))) System.out.println("Removed: " + arg);
                            else System.out.println("This path was not tracked");
                        }
                        break;
                    case "search":
                        if (arg.isEmpty()) System.out.println("Usage: search <word>");
                        else {
                            var files = indexService.search(arg);
                            if (files.isEmpty()) System.out.println("No files found.");
                            else {
                                System.out.println("Files containing '" + arg + "':");
                                files.forEach(System.out::println);
                            }
                        }
                        break;
//                    case "base":
//                        System.out.println("Getting the whole index for debug purposes:");
//                        var index = indexService.getIndexDebug();
//                        for (var entry : index.entrySet()) System.out.println(entry);
//                        break;
//                    case "paths":
//                        System.out.println("Getting every tracked path for debug purposes:");
//                        var paths = indexService.getTrackedPathsDebug();
//                        for (var path : paths) System.out.println(path);
//                        break;
                    case "exit":
                        indexService.shutdown();
                        return;
                    default:
                        System.out.println("Unknown command");
                }
            } catch (Exception e) {}
        }
    }
}