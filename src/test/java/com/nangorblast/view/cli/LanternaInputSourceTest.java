package com.nangorblast.view.cli;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.util.Optional;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import com.googlecode.lanterna.TerminalSize;
import com.googlecode.lanterna.input.KeyStroke;
import com.googlecode.lanterna.input.KeyType;
import com.googlecode.lanterna.screen.TerminalScreen;
import com.googlecode.lanterna.terminal.virtual.DefaultVirtualTerminal;
import com.nangorblast.input.KeyInput;

class LanternaInputSourceTest {

    private final DefaultVirtualTerminal terminal = new DefaultVirtualTerminal(new TerminalSize(80, 24));
    private TerminalSession session;

    @AfterEach
    void closeSession() {
        if (session != null) {
            session.close();
        }
    }

    @Test
    void poll_typedKeys_arriveInOrderWithoutEnter() throws IOException {
        LanternaInputSource input = open();
        terminal.addInput(new KeyStroke('w', false, false));
        terminal.addInput(new KeyStroke('b', false, false));

        assertEquals(Optional.of(KeyInput.of('w')), input.poll());
        assertEquals(Optional.of(KeyInput.of('b')), input.poll());
        assertEquals(Optional.empty(), input.poll());
    }

    @Test
    void poll_nothingTyped_returnsEmptyWithoutBlocking() throws IOException {
        assertEquals(Optional.empty(), open().poll());
    }

    @Test
    void poll_unusedKeysInBetween_areSkipped() throws IOException {
        LanternaInputSource input = open();
        terminal.addInput(new KeyStroke(KeyType.F5));
        terminal.addInput(new KeyStroke('w', true, false));
        terminal.addInput(new KeyStroke('d', false, false));

        assertEquals(Optional.of(KeyInput.of('d')), input.poll());
    }

    @Test
    void poll_windowClosed_sendsClosed() throws IOException {
        LanternaInputSource input = open();
        terminal.addInput(new KeyStroke(KeyType.EOF));

        assertEquals(Optional.of(KeyInput.of(KeyInput.Type.CLOSED)), input.poll());
    }

    @Test
    void poll_afterClosed_keepsSendingClosed() throws IOException {
        LanternaInputSource input = open();
        terminal.addInput(new KeyStroke(KeyType.EOF));
        input.poll();
        terminal.addInput(new KeyStroke('w', false, false));

        assertEquals(Optional.of(KeyInput.of(KeyInput.Type.CLOSED)), input.poll());
    }

    @Test
    void toKeyInput_specialKeys_mapToLibraryFreeTypes() {
        assertEquals(Optional.of(KeyInput.of(KeyInput.Type.ARROW_UP)),
                LanternaInputSource.toKeyInput(new KeyStroke(KeyType.ArrowUp)));
        assertEquals(Optional.of(KeyInput.of(KeyInput.Type.ARROW_LEFT)),
                LanternaInputSource.toKeyInput(new KeyStroke(KeyType.ArrowLeft)));
        assertEquals(Optional.of(KeyInput.of(KeyInput.Type.ENTER)),
                LanternaInputSource.toKeyInput(new KeyStroke(KeyType.Enter)));
        assertEquals(Optional.of(KeyInput.of(KeyInput.Type.ESCAPE)),
                LanternaInputSource.toKeyInput(new KeyStroke(KeyType.Escape)));
        assertEquals(Optional.empty(), LanternaInputSource.toKeyInput(new KeyStroke(KeyType.F5)));
    }

    @Test
    void toKeyInput_ctrlW_doesNotCountAsMovingUp() {
        assertEquals(Optional.empty(), LanternaInputSource.toKeyInput(new KeyStroke('w', true, false)));
    }

    private LanternaInputSource open() throws IOException {
        session = new TerminalSession(new TerminalScreen(terminal));
        return new LanternaInputSource(session);
    }
}
