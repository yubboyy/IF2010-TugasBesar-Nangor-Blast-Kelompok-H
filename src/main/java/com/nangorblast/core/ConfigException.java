package com.nangorblast.core;

/** A file in config/ is missing or malformed (patrol routes, Remote Detonator block, arena). */
public class ConfigException extends GameException {

    public ConfigException(String message) {
        super(message);
    }

    public ConfigException(String message, Throwable cause) {
        super(message, cause);
    }
}
