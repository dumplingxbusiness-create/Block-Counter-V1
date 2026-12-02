package com.example.blockcounter;

import net.minecraft.block.Block;
import net.minecraft.client.MinecraftClient;
import net.minecraft.network.packet.c2s.play.ClientStatusC2SPacket;
import net.minecraft.registry.Registries;
import net.minecraft.stat.Stats;

/** Reads the vanilla "Times Used" statistic and adds placements made since the last sync. */
public class Tracker {
    private static String id = "";
    private static int lastV = 0;
    private static int pending = 0;
    private static int timer = 0;

    public static void tick(MinecraftClient mc) {
        if (mc.player == null || mc.getNetworkHandler() == null) return;
        Block b = HudRenderer.trackedBlock();
        String cur = Registries.BLOCK.getId(b).toString();
        int v = mc.player.getStatHandler().getStat(Stats.USED, b.asItem());
        if (!cur.equals(id)) {
            id = cur;
            lastV = v;
            pending = 0;
        } else if (v != lastV) {
            lastV = v;
            pending = 0;
        }
        if (++timer >= 40) { // ask the server for fresh statistics every 2 seconds
            timer = 0;
            mc.getNetworkHandler().sendPacket(new ClientStatusC2SPacket(ClientStatusC2SPacket.Mode.REQUEST_STATS));
        }
    }

    public static void onPlaced(String placedId) {
        if (placedId.equals(id)) pending++;
    }

    /** Vanilla statistic plus placements not yet synced. */
    public static int raw() {
        return lastV + pending;
    }

    public static int total(String blockId) {
        if (!blockId.equals(id)) return 0;
        return Math.max(0, raw() - Config.I.counts.getOrDefault(blockId, 0));
    }
}
