/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.feature.inventoryquery;

/**
 * Per-request sums and bounded optional physical-container locations.
 * 数量统计与可选定位独立限额；定位截断不得丢失总数量。
 */
public final class InventoryQueryTotals {
    public static final int MAX_LOCATIONS = 256, MAX_LOCATION_TEXT = 24000;
    private final long[] counts;
    private final boolean locate;
    private final StringBuilder locations = new StringBuilder();
    private int locationCount;
    private boolean truncated;

    public InventoryQueryTotals(int items, boolean locate) {
        if (items < 1 || items > InventoryQueryRequest.MAX_ITEMS) throw new IllegalArgumentException("Invalid item count");
        this.counts = new long[items];
        this.locate = locate;
    }

    public void add(String dimension, int x, int y, int z, long[] source) {
        if (source.length != counts.length) throw new IllegalArgumentException("Invalid source count");
        boolean matched = false;
        StringBuilder row = locate && !truncated
                ? new StringBuilder(dimension).append(',').append(x).append(',').append(y).append(',').append(z)
                : null;
        for (int i = 0; i < counts.length; i++) {
            if (source[i] < 0) throw new IllegalArgumentException("Negative count");
            counts[i] = Math.addExact(counts[i], source[i]);
            if (source[i] == 0) continue;
            matched = true;
            if (row != null) row.append(',').append(i).append(':').append(source[i]);
        }
        if (!matched || row == null) return;
        if (locationCount >= MAX_LOCATIONS || locations.length() + row.length() + 1 > MAX_LOCATION_TEXT) {
            truncated = true;
            return;
        }
        if (locations.length() != 0) locations.append(';');
        locations.append(row);
        locationCount++;
    }

    public String counts() {
        StringBuilder out = new StringBuilder();
        for (long count : counts) {
            if (out.length() != 0) out.append(',');
            out.append(count);
        }
        return out.toString();
    }

    public String locations() { return locations.toString(); }
    public boolean locationsTruncated() { return truncated; }
}
