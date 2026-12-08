package il.cshaifasweng.OCSFMediatorExample.entities;

import java.io.Serializable;

public final class MoveRequest implements Serializable {
    private static final long serialVersionUID = 1L;

    private final int row;
    private final int column;

    public MoveRequest(int row, int column) {
        this.row = row;
        this.column = column;
    }

    public int row() {
        return row;
    }

    public int column() {
        return column;
    }
}