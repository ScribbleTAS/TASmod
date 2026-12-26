package com.minecrafttas.tasmod.savestates.typeadapters;

import com.google.gson.JsonElement;
import com.minecrafttas.mctcommon.json.FineGson;
import com.minecrafttas.mctcommon.json.FineTarget;
import com.minecrafttas.mctcommon.json.FineTypeAdapter;

import net.minecraft.util.math.BlockPos;

@FineTarget(net.minecraft.util.math.BlockPos.class)
public class BlockPosTypeAdapter extends FineTypeAdapter {

	@Override
	public JsonElement serialize(Object obj, FineGson fineGson) throws RuntimeException {
		BlockPos pos = (BlockPos) obj;
		return fineGson.getGsonInstance().toJsonTree(pos.toLong());
	}

	@Override
	public Object deserialize(JsonElement element, Object existing, FineGson fgson) {
		return BlockPos.fromLong(element.getAsLong());
	}

	@Override
	public Class<? extends FineTypeAdapter> getSuperTypeAdapter(FineGson fineGson) {
		return null;
	}
}
