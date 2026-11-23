package com.nangorblast.view.cli;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.nangorblast.core.ConfigException;

/**
 * Reads the How to Play text (M-06) from config/how-to-play.txt, ready for
 * {@link com.nangorblast.view.GameView#showHowToPlay(List)}. Lines starting with ';' are notes for
 * whoever edits the file and are left out.
 */
public final class HowToPlayText {

    private static final String COMMENT_PREFIX = ";";
    private static final String BYTE_ORDER_MARK = "\uFEFF";

    private HowToPlayText() {
    }

    public static List<String> load(Path file) throws ConfigException {
        List<String> lines;
        try {
            lines = Files.readAllLines(file, StandardCharsets.UTF_8);
        } catch (NoSuchFileException missing) {
            throw new ConfigException("How to Play text not found: " + file, missing);
        } catch (IOException unreadable) {
            throw new ConfigException("Cannot read " + file + ": " + unreadable.getMessage(), unreadable);
        }
        List<String> shown = new ArrayList<>();
        for (String raw : lines) {
            String line = raw.startsWith(BYTE_ORDER_MARK) ? raw.substring(1) : raw;
            if (!line.startsWith(COMMENT_PREFIX)) {
                shown.add(line.stripTrailing());
            }
        }
        return Collections.unmodifiableList(shown);
    }
}
