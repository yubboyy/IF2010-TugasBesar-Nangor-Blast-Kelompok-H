package com.nangorblast.view.cli;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.nangorblast.core.ConfigException;

class BlockLettersTest {

    @Test
    void render_everySupportedCharacter_givesFiveEvenRows() {
        List<String> rows = BlockLetters.render("ABDEGILMNOPRSTUVWY 0123456789");

        assertEquals(BlockLetters.HEIGHT, rows.size());
        for (String row : rows) {
            assertEquals(rows.get(0).length(), row.length());
        }
    }

    @Test
    void render_longestTitle_fitsTheScreen() {
        assertTrue(BlockLetters.render("Nangor Blast").get(0).length() <= Layout.WIDTH);
    }

    @Test
    void render_unsupportedCharacter_isRefused() {
        assertThrows(IllegalArgumentException.class, () -> BlockLetters.render("K"));
    }

    @Test
    void howToPlayText_load_skipsEditorNotes() throws ConfigException {
        List<String> lines = HowToPlayText.load(Path.of("config", "how-to-play.txt"));

        assertEquals("## Goal", lines.get(0));
        assertTrue(lines.stream().noneMatch(line -> line.startsWith(";")));
    }

    @Test
    void howToPlayText_missingFile_isAConfigError() {
        assertThrows(ConfigException.class, () -> HowToPlayText.load(Path.of("config", "missing.txt")));
    }
}
