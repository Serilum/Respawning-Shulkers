package com.serilum.respawningshulkers.events;

import com.serilum.collective.functions.HashMapFunctions;
import com.serilum.collective.util.CollectiveReference;
import com.serilum.respawningshulkers.config.ConfigHandler;
import com.serilum.respawningshulkers.util.Reference;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.monster.Shulker;
import net.minecraft.world.level.Level;

import java.util.HashMap;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;

public class ShulkerEvent {
	private static final HashMap<Entity, Integer> shulkersTicksLeft = new HashMap<Entity, Integer>();
	private static final HashMap<Level, CopyOnWriteArrayList<Entity>> respawnShulkers = new HashMap<Level, CopyOnWriteArrayList<Entity>>();

	public static void onWorldTick(ServerLevel serverLevel) {
		if (HashMapFunctions.computeIfAbsent(respawnShulkers, serverLevel, k -> new CopyOnWriteArrayList<Entity>()).size() > 0) {
			for (Entity shulker : respawnShulkers.get(serverLevel)) {
				int ticksleft = shulkersTicksLeft.get(shulker) - 1;
				if (ticksleft == 0) {
					respawnShulkers.get(serverLevel).remove(shulker);
					shulkersTicksLeft.remove(shulker);
					
					serverLevel.addFreshEntity(shulker);
					continue;
				}
				
				shulkersTicksLeft.put(shulker, ticksleft);
			}
		}
	}
	
	public static void onShulkerDeath(Level level, Entity entity, DamageSource source) {
		if (level.isClientSide()) {
			return;
		}

		if (!(entity instanceof Shulker)) {
			return;
		}
		
		Set<String> tags = entity.entityTags();
		if (tags.contains(CollectiveReference.MOD_ID + ".fromspawner")) {
			if (ConfigHandler.shulkersFromSpawnersDoNotRespawn) {
				return;
			}
		}

		if (tags.contains(Reference.MOD_ID + ".duplicated")) {
			if (ConfigHandler.shulkersFromDuplicationDoNotRespawn) {
				return;
			}
		}

		if (tags.contains("flowermimics.mimic")) {
			return;
		}
		
		Shulker newshulker = EntityTypes.SHULKER.create(level, EntitySpawnReason.NATURAL);
		newshulker.restoreFrom(entity);
		newshulker.setHealth(30F);
		
		shulkersTicksLeft.put(newshulker, ConfigHandler.timeInTicksToRespawn);
		HashMapFunctions.computeIfAbsent(respawnShulkers, level, k -> new CopyOnWriteArrayList<Entity>()).add(newshulker);
	}
	
	public static void onServerShutdown(MinecraftServer server) {
		Set<Level> levels = respawnShulkers.keySet();
		for (Level level : levels) {
			for (Entity shulker : respawnShulkers.get(level)) {
				level.addFreshEntity(shulker);
			}
		}
	}
}
