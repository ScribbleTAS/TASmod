package com.minecrafttas.tasmod.savestates.storage.builtin;

import java.util.List;

import org.spongepowered.asm.mixin.Unique;

import com.google.common.base.Predicate;
import com.google.gson.ExclusionStrategy;
import com.google.gson.FieldAttributes;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.minecrafttas.mctcommon.json.FineGson;
import com.minecrafttas.tasmod.savestates.storage.SavestateStorageExtensionBase;
import com.minecrafttas.tasmod.savestates.typeadapters.EnderDragonTypeAdapter;
import com.minecrafttas.tasmod.savestates.typeadapters.EntityClassTypeAdapterFactory;
import com.minecrafttas.tasmod.savestates.typeadapters.EntityTypeAdapterFactory;
import com.minecrafttas.tasmod.savestates.typeadapters.WorldTypeAdapterFactory;
import com.minecrafttas.tasmod.savestates.typeadapters.util.ClassExclusionStrategy;

import net.minecraft.entity.boss.EntityDragon;
import net.minecraft.pathfinding.PathNavigate;
import net.minecraft.server.MinecraftServer;

public class EnderDragonStorage extends SavestateStorageExtensionBase {

	private final FineGson fgson;

	public EnderDragonStorage() {
		//@formatter:off
		super("enderDragon.json", 
				new GsonBuilder()
				.setPrettyPrinting()
				.registerTypeAdapterFactory(
						new EntityTypeAdapterFactory()
						)
				.registerTypeAdapterFactory(
						new WorldTypeAdapterFactory()
						)
				.registerTypeAdapterFactory(
						new EntityClassTypeAdapterFactory()
						)
				.setExclusionStrategies(new ExclusionStrategy() {
					
					@Override
					public boolean shouldSkipField(FieldAttributes f) {
						return f.getAnnotation(Unique.class) != null;
					}
					
					@Override
					public boolean shouldSkipClass(Class<?> c) {
						return false;
					}
				}, 
				new ClassExclusionStrategy(Predicate.class),
				new ClassExclusionStrategy(PathNavigate.class))
				.create());
		//@formatter:on

		fgson = new FineGson(gsonInstance);
		fgson.registerTypeAdapter(EnderDragonTypeAdapter.class);
	}

	@Override
	public String getExtensionName() {
		return "EnderDragonStorage";
	}

	@Override
	public JsonObject onSavestate(MinecraftServer server, JsonObject dataToSave) {
		List<EntityDragon> dragons = server.getWorld(1).getEntities(EntityDragon.class, (e) -> true);
		for (EntityDragon dragon : dragons) {
			dataToSave.add(dragon.getUniqueID().toString(), fgson.serialize(dragon));
		}
		return dataToSave;
	}

	@Override
	public void onLoadstatePost(MinecraftServer server, JsonObject loadedData) {
		List<EntityDragon> dragons = server.getWorld(1).getEntities(EntityDragon.class, (e) -> true);
		for (EntityDragon dragon : dragons) {
			dragon = (EntityDragon) fgson.deserialize(loadedData.get(dragon.getUniqueID().toString()), dragon);
		}
	}

}
