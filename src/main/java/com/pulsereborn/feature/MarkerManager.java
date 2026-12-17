package com.pulsereborn.feature;

import net.minecraft.client.Minecraft;

import java.util.ArrayList;
import java.util.List;

/** Persistent client-side coordinate markers, scoped to a dimension. */
public final class MarkerManager {
    public record Marker(String name, String dimension, double x, double y, double z) {}
    private static final List<Marker> MARKERS = new ArrayList<>();
    private MarkerManager() {}

    public static void addCurrent(Minecraft client) {
        if (client == null || client.player == null || client.level == null) return;
        if (MARKERS.size() >= 20) MARKERS.remove(0);
        String dimension = client.level.dimension().identifier().toString();
        int nextNumber = 1;
        java.util.Set<String> usedNames = MARKERS.stream().map(marker -> marker.name().toLowerCase(java.util.Locale.ROOT))
                .collect(java.util.stream.Collectors.toSet());
        while (usedNames.contains(("Marker " + nextNumber).toLowerCase(java.util.Locale.ROOT))) nextNumber++;
        MARKERS.add(new Marker("Marker " + nextNumber, dimension,
                client.player.getX(), client.player.getY(), client.player.getZ()));
    }

    public static void load(List<Marker> markers) {
        MARKERS.clear();
        if (markers == null) return;
        java.util.Set<String> names = new java.util.HashSet<>();
        for (Marker marker : markers) {
            if (MARKERS.size() >= 20) break;
            if (marker == null || marker.name() == null || marker.dimension() == null) continue;
            String name = marker.name().trim().replaceAll("\\s+", " ");
            String dimension = marker.dimension().trim();
            if (name.isEmpty() || dimension.isEmpty()
                    || !Double.isFinite(marker.x()) || !Double.isFinite(marker.y()) || !Double.isFinite(marker.z())
                    || name.length() > 24 || !names.add(name.toLowerCase(java.util.Locale.ROOT))) continue;
            MARKERS.add(new Marker(name, dimension, marker.x(), marker.y(), marker.z()));
        }
    }

    public static List<Marker> all() { return List.copyOf(MARKERS); }
    public static boolean removeLast() { if (MARKERS.isEmpty()) return false; MARKERS.remove(MARKERS.size() - 1); return true; }
    public static boolean removeAt(int index) {
        if (index < 0 || index >= MARKERS.size()) return false;
        MARKERS.remove(index);
        return true;
    }
    public static boolean rename(int index, String name) {
        if (index < 0 || index >= MARKERS.size() || name == null) return false;
        String clean = name.trim().replaceAll("\\s+", " ");
        if (clean.isEmpty()) return false;
        if (clean.length() > 24) clean = clean.substring(0, 24);
        for (int i = 0; i < MARKERS.size(); i++) {
            if (i != index && MARKERS.get(i).name().equalsIgnoreCase(clean)) return false;
        }
        Marker old = MARKERS.get(index);
        MARKERS.set(index, new Marker(clean, old.dimension(), old.x(), old.y(), old.z()));
        return true;
    }

    public static String serialize() {
        StringBuilder out = new StringBuilder();
        for (Marker marker : MARKERS) {
            if (!out.isEmpty()) out.append('|');
            out.append(escape(marker.name())).append(',')
                    .append(escape(marker.dimension())).append(',')
                    .append(marker.x()).append(',').append(marker.y()).append(',').append(marker.z());
        }
        return out.toString();
    }

    public static List<Marker> parse(String value) {
        List<Marker> parsed = new ArrayList<>();
        if (value == null || value.isBlank()) return parsed;
        for (String row : value.split("\\|")) {
            String[] parts = row.split(",", 5);
            if (parts.length != 5) continue;
            try {
                String name = unescape(parts[0]).trim();
                String dimension = unescape(parts[1]).trim();
                if (name.length() > 24) name = name.substring(0, 24);
                double x = Double.parseDouble(parts[2]);
                double y = Double.parseDouble(parts[3]);
                double z = Double.parseDouble(parts[4]);
                String normalizedName = name.toLowerCase(java.util.Locale.ROOT);
                boolean duplicate = parsed.stream().anyMatch(marker ->
                        marker.name().toLowerCase(java.util.Locale.ROOT).equals(normalizedName));
                if (!name.isEmpty() && !dimension.isEmpty()
                        && Double.isFinite(x) && Double.isFinite(y) && Double.isFinite(z)
                        && parsed.size() < 20 && !duplicate) {
                    parsed.add(new Marker(name, dimension, x, y, z));
                }
            } catch (IllegalArgumentException ignored) { }
        }
        return parsed;
    }

    private static String escape(String value) { return value.replace("%", "%25").replace(",", "%2C").replace("|", "%7C"); }
    private static String unescape(String value) { return value.replace("%7C", "|").replace("%2C", ",").replace("%25", "%"); }

    public static String nearestText(Minecraft client) {
        if (client == null || client.player == null || client.level == null) return "";
        String dimension = client.level.dimension().identifier().toString();
        Marker nearest = null;
        double best = Double.MAX_VALUE;
        for (Marker marker : MARKERS) {
            if (!marker.dimension().equals(dimension)) continue;
            double dx = marker.x() - client.player.getX();
            double dy = marker.y() - client.player.getY();
            double dz = marker.z() - client.player.getZ();
            double distance = Math.sqrt(dx * dx + dy * dy + dz * dz);
            if (distance < best) { best = distance; nearest = marker; }
        }
        if (nearest == null) return "";
        double dx = nearest.x() - client.player.getX();
        double dz = nearest.z() - client.player.getZ();
        double bearing = Math.toDegrees(Math.atan2(-dx, dz));
        String[] directions = {"S", "SW", "W", "NW", "N", "NE", "E", "SE"};
        int directionIndex = Math.floorMod((int) Math.round(bearing / 45.0), 8);
        return String.format(java.util.Locale.ROOT, "%s: %dm %s (%.0f %.0f %.0f)",
                nearest.name(), Math.round(best), directions[directionIndex],
                nearest.x(), nearest.y(), nearest.z());
    }
}
