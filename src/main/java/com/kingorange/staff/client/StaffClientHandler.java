package com.kingorange.staff.client;

public final class StaffClientHandler {
    private StaffClientHandler() {}

    public static void initialize() {
        // Item.use is handled by vanilla's client-to-server interaction flow; no duplicate key polling is needed.
    }
}
