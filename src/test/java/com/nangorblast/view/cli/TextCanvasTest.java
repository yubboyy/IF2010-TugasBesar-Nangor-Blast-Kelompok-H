package com.nangorblast.view.cli;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class TextCanvasTest {

    private final TextCanvas canvas = new TextCanvas(10, 4);

    @Test
    void write_pastTheRightEdge_isCutOff() {
        canvas.write(7, 0, "hello", Style.TEXT);

        assertEquals("       hel", canvas.rowText(0));
    }

    @Test
    void put_outsideCanvas_isIgnored() {
        canvas.put(-1, 0, 'x', Style.TEXT);
        canvas.put(0, 9, 'x', Style.TEXT);

        assertEquals("          ", canvas.rowText(0));
    }

    @Test
    void put_controlCharacter_isShownAsAQuestionMarkBecauseLanternaRefusesIt() {
        canvas.write(0, 0, "a\u0007b\u0000c\td\u001b", Style.TEXT);

        assertEquals("a?b?c?d?  ", canvas.rowText(0));
    }

    @Test
    void frame_drawsAsciiBoxWithTitle() {
        canvas.frame(0, 0, 10, 4, "HI", Style.FRAME);

        assertEquals("+- HI ---+", canvas.rowText(0));
        assertEquals("|        |", canvas.rowText(1));
        assertEquals("+--------+", canvas.rowText(3));
        assertEquals(Style.TITLE, canvas.styleAt(3, 0));
        assertEquals(Style.FRAME, canvas.styleAt(0, 1));
    }

    @Test
    void writeCentered_putsTextInTheMiddle() {
        canvas.writeCentered(1, "ab", Style.ACCENT);

        assertEquals("    ab    ", canvas.rowText(1));
        assertEquals(Style.ACCENT, canvas.styleAt(4, 1));
    }

    @Test
    void restyleAll_keepsSymbolsButChangesEveryStyle() {
        canvas.write(0, 0, "x", Style.PLAYER);

        canvas.restyleAll(Style.DIM);

        assertEquals('x', canvas.symbolAt(0, 0));
        assertEquals(Style.DIM, canvas.styleAt(0, 0));
        assertEquals(Style.DIM, canvas.styleAt(9, 3));
    }

    @Test
    void constructor_emptySize_isRejected() {
        assertThrows(IllegalArgumentException.class, () -> new TextCanvas(0, 5));
    }
}
