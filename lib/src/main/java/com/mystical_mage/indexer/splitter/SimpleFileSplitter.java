package com.mystical_mage.indexer.splitter;

import java.util.HashSet;
import java.util.Set;
import java.util.regex.Pattern;

public class SimpleFileSplitter implements FileSplitter {
    private static final Pattern WORD_PATTERN = Pattern.compile("[\\p{L}]+");

    @Override
    public Set<String> split(String text) {
        Set<String> words = new HashSet<>();
        var matcher = WORD_PATTERN.matcher(text);
        while (matcher.find()) {
            words.add(matcher.group().toLowerCase());
        }
        return words;
    }
}