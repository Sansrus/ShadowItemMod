package ru.sansrus.shadowitem;

import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.Entity;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.LootableInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.RegistryKey;
import net.minecraft.loot.LootTable;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.chunk.WorldChunk;
import ru.sansrus.shadowitem.component.LinkNbtUtil;

import java.util.*;

public final class LinkWorldSync {

    private static final java.util.Map<ServerWorld, Set<ChunkPos>> PENDING_CHUNK_SCANS =
            Collections.synchronizedMap(new IdentityHashMap<>());

    private LinkWorldSync() {}

    public static void scanChunk(WorldChunk chunk) {
        for (BlockEntity be : chunk.getBlockEntities().values()) {
            if (!(be instanceof Inventory inv)) {
                continue;
            }

            BlockPos pos = be.getPos();
            String sourceId = "pos=" + pos.toShortString() + ", be=" + be.getClass().getSimpleName();

            if (inv instanceof LootableInventory lootInv) {
                RegistryKey<LootTable> lootKey = lootInv.getLootTable();
                if (lootKey != null) {
                    continue;
                }
            }

            scanInventory(inv, "блок-энтити", sourceId);
        }
    }


    public static void enqueueChunkScan(ServerWorld world, WorldChunk chunk) {
        ChunkPos pos = chunk.getPos();
        Set<ChunkPos> set = PENDING_CHUNK_SCANS.computeIfAbsent(world,
                w -> Collections.newSetFromMap(new IdentityHashMap<>()));
        set.add(new ChunkPos(pos.x, pos.z));
    }
    public static void processPendingChunkScans(ServerWorld world) {
        Set<ChunkPos> set = PENDING_CHUNK_SCANS.get(world);
        if (set == null || set.isEmpty()) {
            return;
        }

        synchronized (PENDING_CHUNK_SCANS) {
            Iterator<ChunkPos> it = set.iterator();
            while (it.hasNext()) {
                ChunkPos pos = it.next();
                if (!world.isChunkLoaded(pos.x, pos.z)) {
                    it.remove();
                    continue;
                }

                WorldChunk loaded = world.getChunk(pos.x, pos.z);
                LinkWorldSync.scanChunk(loaded);
                it.remove();
            }

            if (set.isEmpty()) {
                PENDING_CHUNK_SCANS.remove(world);
            }
        }
    }

    public static void scanInventory(Inventory inv, String sourceType, String sourceId) {
        int size = inv.size();
        int linkStacks = 0;

        for (int i = 0; i < size; i++) {
            ItemStack stack = inv.getStack(i);
            if (stack.isEmpty()) continue;

            Optional<String> linkId = LinkNbtUtil.getLinkId(stack);
            if (linkId.isEmpty()) continue;

            linkStacks++;
        }

        if (linkStacks == 0) {
            return;
        }
        LinkRegistry.syncInventory(inv);
    }

    public static void scanEntity(Entity entity) {
        if (entity instanceof Inventory inv) {
            String sourceId = entity.getName().getString()
                    + "@" + entity.getBlockPos().toShortString()
                    + "(" + entity.getClass().getSimpleName() + ")";
            scanInventory(inv, "энтити", sourceId);
        }
    }

    public static void scanPlayerInventories(ServerWorld world) {
        world.getPlayers().forEach(player -> {
            String sourceId = player.getGameProfile().getName();
            scanInventory(player.getInventory(), "игрок", sourceId);
        });
    }
}
