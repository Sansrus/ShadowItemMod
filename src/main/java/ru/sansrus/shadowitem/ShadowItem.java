package ru.sansrus.shadowitem;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerChunkEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.Entity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.chunk.WorldChunk;

public class ShadowItem implements ModInitializer {

    public static final String MOD_ID = "shadowitem";

    private static final int PLAYER_SCAN_INTERVAL = 20; // раз в секунду
    private static int playerScanTickCounter = 0;

    @Override
    public void onInitialize() {
        ServerChunkEvents.CHUNK_LOAD.register(this::onChunkLoad);

        ServerTickEvents.END_WORLD_TICK.register(this::onEndWorldTick);

         ServerEntityEvents.ENTITY_LOAD.register(this::onEntityLoad);
    }

    private void onChunkLoad(ServerWorld world, WorldChunk chunk) {
        LinkWorldSync.enqueueChunkScan(world, chunk);
    }

    private void onEndWorldTick(ServerWorld world) {
        LinkWorldSync.processPendingChunkScans(world);

        playerScanTickCounter++;
        if (playerScanTickCounter >= PLAYER_SCAN_INTERVAL) {
            playerScanTickCounter = 0;
            LinkWorldSync.scanPlayerInventories(world);
        }
    }

     private void onEntityLoad(Entity entity, ServerWorld world) {
         LinkWorldSync.scanEntity(entity);
     }
}
