package net.liukrast.eg.content.logistics.board.corner;

public enum CornerRole {
    OUTER,
    INNER_LOW,
    INNER_HIGH;

    public static CornerRole byId(int id) {
        CornerRole[] values = values();
        return id >= 0 && id < values.length ? values[id] : OUTER;
    }
}
