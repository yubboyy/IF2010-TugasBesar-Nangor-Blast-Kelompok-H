package com.nangorblast.rules;

import com.nangorblast.input.KeyInput;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Objects;
import java.util.Optional;

/**
 * The cheat box of X-05. During a game, {@value #OPEN_KEY} opens it and the game holds still while it is
 * open. The player types a code, Enter uses it and Esc cancels. Afterwards a short message says what
 * happened ("+60 seconds!" or "Unknown code") and the game goes on.
 *
 * <p>A box instead of typing straight into the game, because most letters already play: W A S D move,
 * B places a bomb, N E R pick one, Q detonates and P pauses. Typing BIGBOOM into the game would place a
 * bomb. While the box is open every key belongs to it.
 *
 * <p>Not thread-safe on purpose: the logic thread uses it under the world lock.
 */
public final class CheatConsole {

    /** Opens the box during a game. No binding uses it. */
    public static final char OPEN_KEY = '/';
    /** Longer than the longest code, short enough for the box. */
    public static final int MAX_LENGTH = 12;
    /** How long the message stays after Enter, in game seconds. */
    public static final double MESSAGE_SECONDS = 2.5;

    /** What the box answered last; {@code accepted} is false for an unknown code. */
    public record Message(String text, boolean accepted) {
        public Message {
            Objects.requireNonNull(text, "text");
        }
    }

    private static final Logger log = LoggerFactory.getLogger(CheatConsole.class);

    private final CheatTarget target;
    private final StringBuilder typed = new StringBuilder();
    private boolean open;
    private Message message;
    private double messageSecondsLeft;
    private boolean used;

    public CheatConsole(CheatTarget target) {
        this.target = Objects.requireNonNull(target, "target");
    }

    /**
     * Offers one key typed while PLAYING.
     *
     * @return true if the box took the key, so the game must ignore it
     */
    public boolean accept(KeyInput key) {
        if (!open) {
            if (key.type() == KeyInput.Type.CHARACTER && key.character() == OPEN_KEY) {
                open = true;
                typed.setLength(0);
                message = null;
                return true;
            }
            return false;
        }
        switch (key.type()) {
            case ESCAPE -> open = false;
            case ENTER -> submit();
            case BACKSPACE -> {
                if (!typed.isEmpty()) {
                    typed.deleteCharAt(typed.length() - 1);
                }
            }
            case CHARACTER -> type(key.character());
            default -> { } // arrows and the rest: the box keeps them away from the game
        }
        return true;
    }

    /** Counts the message down. The logic thread calls it every tick while PLAYING. */
    public void tick(double deltaSeconds) {
        if (message != null) {
            messageSecondsLeft -= Math.max(0, deltaSeconds);
            if (messageSecondsLeft <= 0) {
                message = null;
            }
        }
    }

    /** True while the player types; the game holds still meanwhile. */
    public boolean isOpen() {
        return open;
    }

    /** The code typed so far, in capitals. */
    public String typed() {
        return typed.toString();
    }

    public Optional<Message> message() {
        return Optional.ofNullable(message);
    }

    /** True once a code has worked in this game, so the HUD can show a CHEAT badge. */
    public boolean wasUsed() {
        return used;
    }

    private void type(char character) {
        if (Character.isLetterOrDigit(character) && typed.length() < MAX_LENGTH) {
            typed.append(Character.toUpperCase(character));
        }
    }

    private void submit() {
        open = false;
        String code = typed.toString();
        typed.setLength(0);
        if (code.isEmpty()) {
            return; // Enter on an empty box just closes it
        }
        Optional<Cheat> cheat = Cheat.find(code);
        if (cheat.isPresent()) {
            used = true;
            show(new Message(cheat.get().apply(target), true));
            log.info("Cheat {} used", cheat.get());
        } else {
            show(new Message("Unknown code: " + code, false));
            log.info("Unknown cheat code {}", code);
        }
    }

    private void show(Message shown) {
        message = shown;
        messageSecondsLeft = MESSAGE_SECONDS;
    }
}
