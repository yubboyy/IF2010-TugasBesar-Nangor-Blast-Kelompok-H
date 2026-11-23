package com.nangorblast.map.maker;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Objects;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.nangorblast.core.InvalidMapException;
import com.nangorblast.map.loading.TextMapLoader;

/**
 * The save slots of the Map Maker (B03): {@code slot-1.txt} to {@code slot-5.txt} in one folder, in
 * the same text format as config/maps, so a saved map can also be opened in any editor.
 */
public final class CustomMapStore {

    public static final int SLOT_COUNT = 5;

    private static final Logger log = LoggerFactory.getLogger(CustomMapStore.class);

    private final Path folder;

    public CustomMapStore(Path folder) {
        this.folder = Objects.requireNonNull(folder, "folder");
    }

    public Path fileOf(int slot) {
        if (slot < 1 || slot > SLOT_COUNT) {
            throw new IllegalArgumentException("Slot must be 1 to " + SLOT_COUNT + ", got " + slot);
        }
        return folder.resolve("slot-" + slot + ".txt");
    }

    public boolean isUsed(int slot) {
        return Files.isRegularFile(fileOf(slot));
    }

    /** Writes the draft to its slot, replacing what was there. */
    public void save(int slot, MapDraft draft) throws IOException {
        Path target = fileOf(slot);
        String text = "; Nangor Blast custom map, slot " + slot + ". Made in the Map Maker; same format as config/maps.\n"
                + String.join("\n", draft.rows()) + "\n";
        Files.createDirectories(folder);
        // Written next to the target first, so a failed write never leaves a half-saved slot behind.
        Path temporary = Files.createTempFile(folder, "slot-" + slot + "-", ".tmp");
        try {
            Files.writeString(temporary, text, StandardCharsets.UTF_8);
            Files.move(temporary, target, StandardCopyOption.REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(temporary);
        }
        log.info("Saved custom map to {}", target);
    }

    /** @throws InvalidMapException when the slot is empty or its file is not a 14 x 10 map of legend symbols */
    public MapDraft load(int slot) throws InvalidMapException {
        if (!isUsed(slot)) {
            throw new InvalidMapException("Slot " + slot + " is empty.");
        }
        return MapDraft.of(new TextMapLoader().load(fileOf(slot)));
    }
}
