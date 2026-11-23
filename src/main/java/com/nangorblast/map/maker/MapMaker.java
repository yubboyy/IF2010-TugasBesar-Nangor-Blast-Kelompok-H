package com.nangorblast.map.maker;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.nangorblast.core.Direction;
import com.nangorblast.core.InvalidMapException;
import com.nangorblast.core.Position;
import com.nangorblast.input.InputSource;
import com.nangorblast.input.KeyInput;
import com.nangorblast.map.MapSetup;
import com.nangorblast.map.MapSymbol;
import com.nangorblast.map.loading.TextMapLoader;

/**
 * The Map Maker (B03): the player moves a cursor over a 14 x 10 map and types legend symbols onto
 * it. Every change is checked with the game's own F00.3 rules, so only a valid map can be played.
 * Maps are kept in five save slots.
 *
 * <p>Runs on the thread that called {@link #run()} (the menu thread), never under the world lock.
 * It only knows {@link MapMakerView} and {@link InputSource}, so it is tested without a window.
 */
public final class MapMaker {

    /** How {@link #run()} ended. */
    public enum Exit { BACK_TO_MENU, CLOSED }

    /** Starts a game on a validated map and reports whether the player closed the window meanwhile. */
    @FunctionalInterface
    public interface Playtest {
        boolean play(MapSetup setup) throws InterruptedException;
    }

    private enum Mode { EDIT, MENU, SAVE_SLOT, LOAD_SLOT, CONFIRM }

    static final List<String> MENU = List.of("Play this map", "Save to a slot", "Load from a slot",
            "Start from White Glacier", "New blank map", "Back to main menu");

    private static final Logger log = LoggerFactory.getLogger(MapMaker.class);
    private static final long POLL_MILLIS = 20;
    private static final Position FIRST_TILE = new Position(1, 1);
    private static final String NEW_MAP = "New map";
    private static final String WELCOME = "Type a legend symbol to place it. Enter opens the menu.";

    private final MapMakerView view;
    private final InputSource input;
    private final CustomMapStore store;
    private final Path officialMap;
    private final Playtest playtest;
    private final DraftValidator validator = new DraftValidator();

    private MapDraft draft;
    private Position cursor;
    private String mapName;
    private boolean unsaved;
    private DraftValidator.Result check;
    private String message;
    private boolean failed; // whether message reports a refusal or a failure
    private Mode mode;
    private String confirmTitle;
    private String confirmYes;
    private Runnable confirmed;
    private Exit result;

    /**
     * @param officialMap the group's own map file, offered as a starting point ("mengubah map")
     * @param playtest plays a map; supplied by the app, so this package does not depend on the engine
     */
    public MapMaker(MapMakerView view, InputSource input, CustomMapStore store, Path officialMap, Playtest playtest) {
        this.view = Objects.requireNonNull(view, "view");
        this.input = Objects.requireNonNull(input, "input");
        this.store = Objects.requireNonNull(store, "store");
        this.officialMap = Objects.requireNonNull(officialMap, "officialMap");
        this.playtest = Objects.requireNonNull(playtest, "playtest");
        open(MapDraft.blank(), NEW_MAP, WELCOME);
    }

    /** Runs the editor until the player goes back to the main menu or closes the window. */
    public Exit run() throws InterruptedException {
        result = null;
        mode = Mode.EDIT;
        while (result == null) {
            view.showMapMaker(frame());
            handle(waitForKey());
        }
        log.info("Map Maker left: {}", result);
        return result;
    }

    /** Applies one key. What it means depends on whether a menu is open. */
    void handle(KeyInput key) throws InterruptedException {
        if (key.type() == KeyInput.Type.CLOSED) {
            result = Exit.CLOSED;
            return;
        }
        failed = false;
        switch (mode) {
            case EDIT -> edit(key);
            case MENU -> chooseFromMenu(key);
            case SAVE_SLOT, LOAD_SLOT -> chooseSlot(key);
            case CONFIRM -> answerConfirmation(key);
        }
    }

    MapMakerFrame frame() {
        return new MapMakerFrame(draft.rows(), cursor, mapName, unsaved, check.problems(), message,
                failed, menuTitle(), menuOptions());
    }

    Optional<Exit> result() {
        return Optional.ofNullable(result);
    }

    // ---- editing --------------------------------------------------------------------------------

    private void edit(KeyInput key) {
        switch (key.type()) {
            case ARROW_UP -> moveCursor(Direction.UP);
            case ARROW_DOWN -> moveCursor(Direction.DOWN);
            case ARROW_LEFT -> moveCursor(Direction.LEFT);
            case ARROW_RIGHT -> moveCursor(Direction.RIGHT);
            case CHARACTER -> type(key.character());
            case ENTER, ESCAPE -> {
                mode = Mode.MENU;
                message = "";
            }
            case CLOSED -> { }
        }
    }

    private void moveCursor(Direction direction) {
        Position next = cursor.step(direction);
        if (draft.isInside(next)) {
            cursor = next;
        }
        message = "";
    }

    private void type(char character) {
        Optional<MapSymbol> symbol = character == ' ' ? Optional.of(MapSymbol.FLOOR) : MapSymbol.fromChar(character);
        if (symbol.isEmpty()) {
            refuse("'" + character + "' is not a legend symbol.");
            return;
        }
        message = "";
        if (draft.place(cursor, symbol.get())) {
            unsaved = true;
            check = validator.check(draft, mapName);
        }
    }

    // ---- menus ----------------------------------------------------------------------------------

    private void chooseFromMenu(KeyInput key) throws InterruptedException {
        if (key.type() == KeyInput.Type.ESCAPE) {
            mode = Mode.EDIT;
            message = "";
            return;
        }
        switch (choice(key, MENU.size())) {
            case 1 -> play();
            case 2 -> openMenu(Mode.SAVE_SLOT);
            case 3 -> openMenu(Mode.LOAD_SLOT);
            case 4 -> discardThen(this::openOfficialMap);
            case 5 -> discardThen(() -> open(MapDraft.blank(), NEW_MAP, "Started a new map."));
            case 6 -> discardThen(this::leave);
            default -> refuse("Press 1 to " + MENU.size() + " to choose, or Esc to keep editing.");
        }
    }

    private void chooseSlot(KeyInput key) {
        if (key.type() == KeyInput.Type.ESCAPE) {
            openMenu(Mode.MENU);
            return;
        }
        int slot = choice(key, CustomMapStore.SLOT_COUNT);
        if (slot == 0) {
            refuse("Press 1 to " + CustomMapStore.SLOT_COUNT + " to pick a slot, or Esc to go back.");
        } else if (mode == Mode.SAVE_SLOT) {
            saveTo(slot);
        } else {
            loadFrom(slot);
        }
    }

    private void answerConfirmation(KeyInput key) {
        int answer = key.type() == KeyInput.Type.ESCAPE ? 2 : choice(key, 2);
        if (answer == 1) {
            mode = Mode.EDIT;
            confirmed.run();
        } else if (answer == 2) {
            mode = Mode.EDIT;
            message = "Kept your map as it is.";
        } else {
            refuse("Press 1 or 2.");
        }
    }

    /** The option number a key picks, or 0 when the key is not one of them. */
    private static int choice(KeyInput key, int optionCount) {
        if (key.type() != KeyInput.Type.CHARACTER) {
            return 0;
        }
        int number = key.character() - '0';
        return number >= 1 && number <= optionCount ? number : 0;
    }

    private void openMenu(Mode menu) {
        mode = menu;
        message = "";
    }

    private void confirm(String title, String yes, Runnable action) {
        mode = Mode.CONFIRM;
        confirmTitle = title;
        confirmYes = yes;
        confirmed = action;
        message = "";
    }

    private void discardThen(Runnable action) {
        if (unsaved) {
            confirm("Discard unsaved changes?", "Yes, discard them", action);
        } else {
            mode = Mode.EDIT;
            action.run();
        }
    }

    // ---- actions --------------------------------------------------------------------------------

    private void play() throws InterruptedException {
        mode = Mode.EDIT;
        int problems = check.problems().size();
        if (problems > 0) {
            refuse("Fix the " + problems + (problems == 1 ? " problem" : " problems") + " before playing.");
            return;
        }
        log.info("Playing {} from the Map Maker", mapName);
        if (playtest.play(check.setup())) {
            result = Exit.CLOSED;
        } else {
            message = "Back in the Map Maker.";
        }
    }

    private void saveTo(int slot) {
        if (store.isUsed(slot)) {
            confirm("Replace the map in slot " + slot + "?", "Yes, replace it", () -> write(slot));
        } else {
            mode = Mode.EDIT;
            write(slot);
        }
    }

    private void write(int slot) {
        try {
            store.save(slot, draft);
            mapName = "Slot " + slot;
            unsaved = false;
            message = "Saved to slot " + slot + ".";
        } catch (IOException unwritable) {
            log.warn("Could not save slot {}", slot, unwritable);
            refuse("Could not save slot " + slot + ": " + unwritable.getMessage());
        }
    }

    private void loadFrom(int slot) {
        if (!store.isUsed(slot)) {
            mode = Mode.EDIT;
            refuse("Slot " + slot + " is empty.");
            return;
        }
        discardThen(() -> {
            try {
                open(store.load(slot), "Slot " + slot, "Loaded slot " + slot + ".");
            } catch (InvalidMapException damaged) {
                log.warn("Slot {} cannot be loaded: {}", slot, damaged.getMessage());
                refuse(damaged.getMessage());
            }
        });
    }

    private void openOfficialMap() {
        try {
            open(MapDraft.of(new TextMapLoader().load(officialMap)), "White Glacier (copy)",
                    "Loaded a copy of White Glacier.");
        } catch (InvalidMapException unreadable) {
            log.warn("The official map cannot be opened in the Map Maker: {}", unreadable.getMessage());
            refuse(unreadable.getMessage());
        }
    }

    private void leave() {
        if (unsaved) {
            open(MapDraft.blank(), NEW_MAP, WELCOME); // the player just confirmed that the changes may go
        }
        result = Exit.BACK_TO_MENU;
    }

    private void refuse(String reason) {
        message = reason;
        failed = true;
    }

    private void open(MapDraft opened, String name, String note) {
        draft = opened;
        cursor = FIRST_TILE;
        mapName = name;
        unsaved = false;
        check = validator.check(draft, mapName);
        message = note;
        mode = Mode.EDIT;
    }

    // ---- frame ----------------------------------------------------------------------------------

    private String menuTitle() {
        return switch (mode) {
            case EDIT -> "";
            case MENU -> "MAP MAKER";
            case SAVE_SLOT -> "SAVE TO SLOT";
            case LOAD_SLOT -> "LOAD FROM SLOT";
            case CONFIRM -> confirmTitle;
        };
    }

    private List<String> menuOptions() {
        return switch (mode) {
            case EDIT -> List.of();
            case MENU -> MENU;
            case SAVE_SLOT, LOAD_SLOT -> slotLabels();
            case CONFIRM -> List.of(confirmYes, "No, keep editing");
        };
    }

    private List<String> slotLabels() {
        List<String> labels = new ArrayList<>();
        for (int slot = 1; slot <= CustomMapStore.SLOT_COUNT; slot++) {
            labels.add("Slot " + slot + (store.isUsed(slot) ? " (saved)" : " (empty)"));
        }
        return labels;
    }

    private KeyInput waitForKey() throws InterruptedException {
        while (true) {
            Optional<KeyInput> key = input.poll();
            if (key.isPresent()) {
                return key.get();
            }
            Thread.sleep(POLL_MILLIS);
        }
    }
}
