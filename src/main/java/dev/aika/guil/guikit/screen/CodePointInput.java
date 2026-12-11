package dev.aika.guil.guikit.screen;

/** Assembles UTF-16 code units from legacy {@code charTyped(char)} calls into code points. */
final class CodePointInput {
    private char highSurrogate;
    private boolean pending;

    /** Returns the completed code point, or {@code -1} while a high surrogate is pending. */
    int feed(char character) {
        if (Character.isHighSurrogate(character)) {
            this.highSurrogate = character;
            this.pending = true;
            return -1;
        }
        if (Character.isLowSurrogate(character)) {
            if (!this.pending) {
                return -1;
            }
            char high = this.highSurrogate;
            clear();
            return Character.toCodePoint(high, character);
        }
        clear();
        return character;
    }

    void clear() {
        this.pending = false;
        this.highSurrogate = 0;
    }
}
