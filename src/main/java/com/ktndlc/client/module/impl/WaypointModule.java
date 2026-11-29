package com.ktndlc.client.module.impl;

import com.ktndlc.client.KTndlcClient;
import com.ktndlc.client.module.Category;
import com.ktndlc.client.module.ClientModule;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.BlockPos;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/** Saved client-side waypoints, scoped to a dimension. */
public final class WaypointModule extends ClientModule {
    public static final int MAX_WAYPOINTS = 50;
    private static final List<Waypoint> WAYPOINTS = new ArrayList<>();
    private static int nextId = 1;
    public record Waypoint(int id, String name, String dimension, int x, int y, int z) {}

    public WaypointModule() { super("Waypoints", "Save, list and track locations in each dimension", Category.WORLD); }
    public static List<Waypoint> all() { return Collections.unmodifiableList(WAYPOINTS); }

    public static boolean addCurrent(MinecraftClient client, String requestedName) {
        if (client == null || client.player == null || client.world == null || WAYPOINTS.size() >= MAX_WAYPOINTS) return false;
        BlockPos pos = client.player.getBlockPos();
        String name = requestedName == null || requestedName.isBlank() ? "Waypoint " + nextId : requestedName.trim();
        if (name.length() > 32) name = name.substring(0, 32);
        String dimension = client.world.getRegistryKey().getValue().toString();
        WAYPOINTS.add(new Waypoint(nextId++, name, dimension, pos.getX(), pos.getY(), pos.getZ()));
        save();
        return true;
    }

    public static void remove(int id) { if (WAYPOINTS.removeIf(point -> point.id() == id)) save(); }
    public static void load(List<Waypoint> values) {
        WAYPOINTS.clear(); nextId = 1;
        if (values == null) return;
        for (Waypoint point : values) {
            if (point == null || WAYPOINTS.size() >= MAX_WAYPOINTS || point.dimension() == null) continue;
            String name = point.name() == null || point.name().isBlank() ? "Waypoint" : point.name();
            if (name.length() > 32) name = name.substring(0, 32);
            WAYPOINTS.add(new Waypoint(point.id(), name, point.dimension(), point.x(), point.y(), point.z()));
            nextId = Math.max(nextId, point.id() + 1);
        }
    }

    public static Waypoint nearest(MinecraftClient client) {
        if (client == null || client.player == null || client.world == null) return null;
        String dimension = client.world.getRegistryKey().getValue().toString();
        Waypoint best = null; double bestDistance = Double.MAX_VALUE;
        for (Waypoint point : WAYPOINTS) {
            if (!point.dimension().equals(dimension)) continue;
            double distance = client.player.squaredDistanceTo(point.x() + 0.5, point.y() + 0.5, point.z() + 0.5);
            if (distance < bestDistance) { bestDistance = distance; best = point; }
        }
        return best;
    }

    public static String lastWaypoint() {
        MinecraftClient client = MinecraftClient.getInstance();
        Waypoint point = nearest(client);
        if (point == null) return WAYPOINTS.isEmpty() ? "None saved" : WAYPOINTS.size() + " saved (other dimension)";
        double distance = Math.sqrt(client.player.squaredDistanceTo(point.x() + 0.5, point.y() + 0.5, point.z() + 0.5));
        return point.name() + "  " + String.format(Locale.ROOT, "%.0fm", distance);
    }
    private static void save() { if (KTndlcClient.CONFIG != null && KTndlcClient.MODULES != null) KTndlcClient.CONFIG.save(KTndlcClient.MODULES); }
}
