package com.nangorblast.view.gui;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Queue;
import java.util.Set;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.function.IntConsumer;

import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.InputAdapter;
import com.nangorblast.input.InputSource;
import com.nangorblast.input.KeyBindings;
import com.nangorblast.input.KeyInput;

/**
 * Keys of the LibGDX window as library-free {@link KeyInput}s (G-01). The LibGDX thread adds keys, the game's input thread and the
 * menu thread take them, and the only things they share are a thread-safe queue and a volatile flag.
 *
 * <p>The operating system's own key repeat is dropped: a character counts once for each key that went
 * down. Walking on is {@link HeldMoveRepeater}'s job, so a held key can't type into a menu.
 * Two keys belong to the window and never reach the game: M for sound and F11 for fullscreen. The one
 * exception is the cheat box (X-05): while it is open, M is a letter of the code.
 */
final class GdxInputSource extends InputAdapter implements InputSource {

    private static final KeyInput CLOSED = KeyInput.of(KeyInput.Type.CLOSED);
    private static final char FIRST_PRINTABLE = ' ';
    private static final char LAST_PRINTABLE = '~';
    private static final char NOT_IN_THE_FONT = '?'; // a key the menus and the Map Maker can refuse with a message

    private final Queue<KeyInput> keys = new ConcurrentLinkedQueue<>();
    private final Runnable toggleSound;
    private final Runnable toggleFullscreen;
    private final IntConsumer changeOutfit;
    private volatile boolean closed;

    // These are used by the LibGDX thread only.
    private final HeldMoveRepeater repeater = new HeldMoveRepeater();
    // B04: player 2 holds the arrows while player 1 holds WASD, so each player keeps a repeat of their own
    private final HeldMoveRepeater secondRepeater = new HeldMoveRepeater();
    private final Deque<Integer> waitingForCharacter = new ArrayDeque<>();
    private final Set<Integer> down = new HashSet<>();
    private final Map<Integer, Character> typedByHeldKey = new HashMap<>();
    private final MenuFocus focus = new MenuFocus();
    private GuiScreen showing = new GuiScreen.Blank();

    GdxInputSource(Runnable toggleSound, Runnable toggleFullscreen) {
        this(toggleSound, toggleFullscreen, step -> { });
    }

    /** @param changeOutfit gets +1 or -1 when the left or right arrow is pressed on the main menu */
    GdxInputSource(Runnable toggleSound, Runnable toggleFullscreen, IntConsumer changeOutfit) {
        this.toggleSound = Objects.requireNonNull(toggleSound, "toggleSound");
        this.toggleFullscreen = Objects.requireNonNull(toggleFullscreen, "toggleFullscreen");
        this.changeOutfit = Objects.requireNonNull(changeOutfit, "changeOutfit");
    }

    /** After {@link #close()} every call answers CLOSED, so a running game and the menu both stop. */
    @Override
    public Optional<KeyInput> poll() {
        return closed ? Optional.of(CLOSED) : Optional.ofNullable(keys.poll());
    }

    void close() {
        closed = true;
    }

    /** Called once per frame with the screen that is showing. */
    void update(float deltaSeconds, GuiScreen screen) {
        showing = screen;
        focus.follow(screen);
        repeater.update(deltaSeconds, screen).ifPresent(keys::offer);
        secondRepeater.update(deltaSeconds, screen).ifPresent(keys::offer);
    }

    /** The lit menu button, for the painters. */
    MenuFocus focus() {
        return focus;
    }

    /** The window lost focus, so the key-up events will not arrive. */
    void releaseAll() {
        repeater.clear();
        secondRepeater.clear();
        waitingForCharacter.clear();
        down.clear();
        typedByHeldKey.clear();
    }

    @Override
    public boolean keyDown(int keycode) {
        down.add(keycode);
        if (showing instanceof GuiScreen.Menu && (keycode == Keys.LEFT || keycode == Keys.RIGHT)) {
            changeOutfit.accept(keycode == Keys.RIGHT ? 1 : -1); // the main menu takes numbers only, so these are free
            return true;
        }
        if (focus.active() && steersMenu(keycode)) {
            return true;
        }
        switch (keycode) {
            case Keys.UP -> send(keycode, KeyInput.of(KeyInput.Type.ARROW_UP));
            case Keys.DOWN -> send(keycode, KeyInput.of(KeyInput.Type.ARROW_DOWN));
            case Keys.LEFT -> send(keycode, KeyInput.of(KeyInput.Type.ARROW_LEFT));
            case Keys.RIGHT -> send(keycode, KeyInput.of(KeyInput.Type.ARROW_RIGHT));
            case Keys.ENTER, Keys.NUMPAD_ENTER -> send(keycode, KeyInput.of(KeyInput.Type.ENTER));
            case Keys.ESCAPE -> send(keycode, KeyInput.of(KeyInput.Type.ESCAPE));
            case Keys.BACKSPACE -> {
                if (typingCheat()) { // only the cheat box edits text; everywhere else it stays a dropped key
                    send(keycode, KeyInput.of(KeyInput.Type.BACKSPACE));
                }
            }
            case Keys.F11 -> toggleFullscreen.run();
            case Keys.SHIFT_LEFT, Keys.SHIFT_RIGHT, Keys.CONTROL_LEFT, Keys.CONTROL_RIGHT, Keys.ALT_LEFT,
                    Keys.ALT_RIGHT -> { } // they type nothing themselves
            default -> {
                waitingForCharacter.removeIf(waiting -> !down.contains(waiting)); // released without typing (F1)
                waitingForCharacter.addLast(keycode);
            }
        }
        return true;
    }

    @Override
    public boolean keyTyped(char character) {
        // LibGDX reports the key first and its character after it. The keycode is only needed to know
        // when the key is released; the character is what respects the keyboard layout and Shift.
        if (character == '\b') {
            return true; // Backspace was already sent by keyDown and never waits for its character
        }
        char lower = Character.toLowerCase(character);
        if (typedByHeldKey.containsValue(lower)) {
            return true; // a held key's repeat: it must not be taken for a key that types nothing, like Caps Lock
        }
        Integer keycode = waitingForCharacter.pollLast();
        if (keycode == null || Character.isISOControl(character)) {
            return true;
        }
        if (down.contains(keycode)) {
            typedByHeldKey.put(keycode, lower);
        }
        if (lower == 'm' && !typingCheat()) { // no binding and no legend symbol uses M
            toggleSound.run();
        } else {
            boolean printable = character >= FIRST_PRINTABLE && character <= LAST_PRINTABLE;
            send(keycode, KeyInput.of(printable ? character : NOT_IN_THE_FONT));
        }
        return true;
    }

    @Override
    public boolean keyUp(int keycode) {
        // Still waiting for its character: a very short tap can be released before the character arrives.
        down.remove(keycode);
        typedByHeldKey.remove(keycode);
        repeater.release(keycode);
        secondRepeater.release(keycode);
        return true;
    }

    /** True while the game shows the cheat box, where every letter is part of the code. */
    private boolean typingCheat() {
        return showing instanceof GuiScreen.Game game && game.snapshot().cheat().typing();
    }

    /** Up and down light another button and Enter picks the lit one; any other key goes on as usual. */
    private boolean steersMenu(int keycode) {
        switch (keycode) {
            case Keys.UP -> focus.move(-1);
            case Keys.DOWN -> focus.move(1);
            case Keys.ENTER, Keys.NUMPAD_ENTER -> {
                repeater.clear();
                secondRepeater.clear();
                focus.choose().ifPresent(keys::offer);
            }
            default -> {
                return false;
            }
        }
        return true;
    }

    private void send(int keycode, KeyInput key) {
        keys.offer(key);
        if (!down.contains(keycode)) {
            return;
        }
        if (twoPlayers() && KeyBindings.isSecondPlayerKey(key)) {
            secondRepeater.press(keycode, key);
            return;
        }
        repeater.press(keycode, key);
        if (key.type() == KeyInput.Type.ENTER || key.type() == KeyInput.Type.ESCAPE) {
            secondRepeater.clear(); // a menu opens for both players
        }
    }

    /** True while a co-op game (B04) is showing. */
    private boolean twoPlayers() {
        return showing instanceof GuiScreen.Game game && game.snapshot().secondPlayer().isPresent();
    }
}
