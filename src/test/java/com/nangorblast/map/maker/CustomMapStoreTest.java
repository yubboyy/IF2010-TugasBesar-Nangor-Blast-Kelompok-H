package com.nangorblast.map.maker;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.nangorblast.core.InvalidMapException;
import com.nangorblast.map.LoadedMap;
import com.nangorblast.map.TestMaps;
import com.nangorblast.map.loading.TextMapLoader;

/** X-03: save and load of maps made in the Map Maker (B03 "menyimpan dan memuat map"). */
class CustomMapStoreTest {

    @TempDir
    Path folder;

    @Test
    void savedMapLoadsBackIdentical() throws IOException, InvalidMapException {
        CustomMapStore store = new CustomMapStore(folder);

        store.save(2, MapDraft.of(TestMaps.whiteGlacier()));

        assertEquals(TestMaps.WHITE_GLACIER, store.load(2).rows());
    }

    @Test
    void savingCreatesTheFolder() throws IOException {
        CustomMapStore store = new CustomMapStore(folder.resolve("config").resolve("custom"));

        store.save(1, MapDraft.blank());

        assertTrue(Files.isRegularFile(folder.resolve("config").resolve("custom").resolve("slot-1.txt")));
    }

    @Test
    void aSlotIsUsedOnlyAfterSomethingWasSavedInIt() throws IOException {
        CustomMapStore store = new CustomMapStore(folder);

        assertFalse(store.isUsed(4));
        store.save(4, MapDraft.blank());

        assertTrue(store.isUsed(4));
        assertFalse(store.isUsed(3));
    }

    @Test
    void emptySlotIsRefusedWithAMessage() {
        CustomMapStore store = new CustomMapStore(folder);

        InvalidMapException refused = assertThrows(InvalidMapException.class, () -> store.load(3));

        assertEquals("Slot 3 is empty.", refused.getMessage());
    }

    @Test
    void aFileOfTheWrongSizeIsRefusedWithAMessage() throws IOException {
        CustomMapStore store = new CustomMapStore(folder);
        Files.write(store.fileOf(1), List.of("###", "#P#", "###"));

        InvalidMapException refused = assertThrows(InvalidMapException.class, () -> store.load(1));

        assertTrue(refused.getMessage().contains("3 x 3"), refused.getMessage());
    }

    @Test
    void aFileWithAnUnknownSymbolIsRefusedWithAMessage() throws IOException {
        CustomMapStore store = new CustomMapStore(folder);
        Files.write(store.fileOf(1), TestMaps.whiteGlacierWith(3, 1, 'Z'));

        InvalidMapException refused = assertThrows(InvalidMapException.class, () -> store.load(1));

        assertTrue(refused.getMessage().contains("Unknown symbol 'Z' at row 2, col 4"), refused.getMessage());
    }

    @Test
    void slotsOutsideOneToFiveAreRefused() {
        CustomMapStore store = new CustomMapStore(folder);

        assertEquals(5, CustomMapStore.SLOT_COUNT);
        assertThrows(IllegalArgumentException.class, () -> store.fileOf(0));
        assertThrows(IllegalArgumentException.class, () -> store.isUsed(6));
        assertThrows(IllegalArgumentException.class, () -> store.save(6, MapDraft.blank()));
        assertThrows(IllegalArgumentException.class, () -> store.load(0));
    }

    @Test
    void savedFileIsReadableByTheNormalMapLoader() throws IOException, InvalidMapException {
        CustomMapStore store = new CustomMapStore(folder);
        store.save(1, MapDraft.of(TestMaps.whiteGlacier()));

        LoadedMap loaded = new TextMapLoader().load(store.fileOf(1));

        assertEquals("slot-1.txt", loaded.name());
        assertEquals(TestMaps.WHITE_GLACIER, MapDraft.of(loaded).rows());
    }

    @Test
    void savingOverASlotReplacesItAndLeavesNoTemporaryFile() throws IOException, InvalidMapException {
        CustomMapStore store = new CustomMapStore(folder);
        store.save(1, MapDraft.blank());

        store.save(1, MapDraft.of(TestMaps.whiteGlacier()));

        assertEquals(TestMaps.WHITE_GLACIER, store.load(1).rows());
        try (Stream<Path> files = Files.list(folder)) {
            assertEquals(List.of("slot-1.txt"), files.map(file -> file.getFileName().toString()).toList());
        }
    }

    @Test
    void savedFileExplainsItselfInACommentLine() throws IOException {
        CustomMapStore store = new CustomMapStore(folder);

        store.save(5, MapDraft.blank());

        List<String> lines = Files.readAllLines(store.fileOf(5));
        assertTrue(lines.get(0).startsWith(";"), lines.get(0));
        assertEquals(11, lines.size());
    }
}
