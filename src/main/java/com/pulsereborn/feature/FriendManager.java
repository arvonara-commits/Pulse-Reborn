package com.pulsereborn.feature;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

/** Persistent client-side friend list keyed by player UUID. */
public final class FriendManager {
    private static final Map<UUID, String> FRIENDS = new LinkedHashMap<>();
    private static final int MAX_FRIENDS = 100;
    private FriendManager() {}

    public static boolean add(Player player) {
        if (player == null || FRIENDS.size() >= MAX_FRIENDS) return false;
        UUID id = player.getUUID();
        if (FRIENDS.containsKey(id)) return false;
        FRIENDS.put(id, player.getName().getString());
        return true;
    }

    public static void load(String encoded) {
        FRIENDS.clear();
        if (encoded == null || encoded.isBlank()) return;
        for (String entry : encoded.split(";")) {
            if (FRIENDS.size() >= MAX_FRIENDS) break;
            int split = entry.indexOf('=');
            if (split <= 0 || split == entry.length() - 1) continue;
            try {
                UUID id = UUID.fromString(entry.substring(0, split));
                String name = entry.substring(split + 1)
                        .replace("%3D", "=").replace("%3B", ";").replace("%25", "%").trim();
                if (!name.isEmpty()) FRIENDS.putIfAbsent(id, name);
            } catch (IllegalArgumentException ignored) { }
        }
    }

    public static String serialize() {
        StringBuilder out = new StringBuilder();
        for (var entry : FRIENDS.entrySet()) {
            if (!out.isEmpty()) out.append(';');
            String safeName = entry.getValue().replace("%", "%25").replace(";", "%3B").replace("=", "%3D");
            out.append(entry.getKey()).append('=').append(safeName);
        }
        return out.toString();
    }

    public static boolean remove(Player player) { return player != null && removeById(player.getUUID()); }
    public static boolean removeById(UUID id) { return id != null && FRIENDS.remove(id) != null; }

    public static boolean isFriend(UUID id) { return FRIENDS.containsKey(id); }
    public static Map<UUID, String> all() { return Map.copyOf(FRIENDS); }

    public static String onlineSummary(Minecraft client) {
        if (client == null || client.level == null) return "";
        String names = client.level.players().stream()
                .filter(player -> isFriend(player.getUUID()))
                .map(player -> player.getName().getString())
                .limit(4)
                .collect(java.util.stream.Collectors.joining(", "));
        return names.isEmpty() ? "" : "Friends: " + names;
    }
}
