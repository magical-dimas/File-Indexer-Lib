package com.mystical_mage.indexer.splitter;

import java.util.Set;

public interface FileSplitter {
    Set<String> split(String text);
}