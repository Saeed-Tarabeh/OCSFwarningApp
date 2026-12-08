package il.cshaifasweng.OCSFMediatorExample.entities;

import java.io.Serializable;

public final class GameStarted implements Serializable {
    private static final long serialVersionUID = 1L;

    private final char yourMark;
    private final char startingMark;

    public GameStarted(char yourMark, char startingMark) {
        this.yourMark = yourMark;
        this.startingMark = startingMark;
    }

    public char yourMark() {
        return yourMark;
    }

    public char startingMark() {
        return startingMark;
    }
}