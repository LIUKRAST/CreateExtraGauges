package net.liukrast.eg.content.logistics.board.nixie;

public enum NixieAxis {
    NONE,
    HORIZONTAL,
    VERTICAL;

    public static NixieAxis byId(int id) {
        NixieAxis[] values = values();
        return id >= 0 && id < values.length ? values[id] : NONE;
    }
}
