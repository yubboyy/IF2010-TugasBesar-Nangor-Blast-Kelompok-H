package com.nangorblast.map;

import java.nio.file.Path;

import com.nangorblast.core.InvalidMapException;

/** Reads a map file into a {@link LoadedMap} (M-01). Only the file format is checked here; F00.3 is the validator's job. */
public interface MapLoader {

    /** @throws InvalidMapException when the file is missing, unreadable, ragged or has an unknown symbol */
    LoadedMap load(Path file) throws InvalidMapException;
}
