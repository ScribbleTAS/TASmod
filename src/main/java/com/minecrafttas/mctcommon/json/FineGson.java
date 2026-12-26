package com.minecrafttas.mctcommon.json;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import com.google.gson.internal.ConstructorConstructor;
import com.google.gson.reflect.TypeToken;
import com.minecrafttas.tasmod.util.JsonUtils;

/**
 * A fine grained gson replacement
 * 
 * @author Scribble
 */
public class FineGson {

	private TypeAdapterMap typeAdapters = new TypeAdapterMap();

	private final Gson gsonInstance;

	public FineGson(Gson gsonInstance) {
		this.gsonInstance = gsonInstance;
	}

	@SuppressWarnings("unchecked")
	public void registerTypeAdapter(Class<?> type) {
		if (type.isAnnotationPresent(FineMultiTarget.class)) {
			List<Class<?>> classes = Arrays.asList(type.getDeclaredClasses());
			for (Class<?> clazz : classes) {
				registerTypeAdapter(clazz);
			}
		}
		if (type.isAnnotationPresent(FineTarget.class)) {
			if (!FineTypeAdapter.class.isAssignableFrom(type)) {
				throw new RuntimeException(String.format("Trying to register type adapter %s, but it doesn't extend FineTypeAdapter", type.getName()));
			}
			FineTarget fineTargetAnnotation = type.getAnnotation(FineTarget.class);
			Class<?> targetType = fineTargetAnnotation.value();
			registerTypeAdapter(targetType, (Class<? extends FineTypeAdapter>) type);
		}
	}

	public void registerTypeAdapter(Class<?> type, Class<? extends FineTypeAdapter> adapter) {
		typeAdapters.put(type, adapter);
	}

	public JsonElement serialize(Object obj) {
		if (obj == null)
			return JsonNull.INSTANCE;
		Class<?> type = obj.getClass();
		return serialize(obj, type);
	}

	public JsonElement serialize(Object obj, Class<?> type) {
		if (!typeAdapters.containsKey(type))
			return gsonInstance.toJsonTree(obj);

		Class<? extends FineTypeAdapter> adapter = typeAdapters.get(type);
		return serialize(obj, type, adapter);
	}

	public JsonElement serialize(Object obj, Class<?> type, Class<? extends FineTypeAdapter> adapterClass) {
		FineTypeAdapter adapter = constructNew(adapterClass);
		JsonElement out = adapter.serialize(obj, this);

		Class<? extends FineTypeAdapter> superAdapterClass = adapter.getSuperTypeAdapter(this);
		if (superAdapterClass != null) {
			JsonObject jsonObj = out.getAsJsonObject();
			JsonObject superObj = serialize(obj, type, superAdapterClass).getAsJsonObject();
			out = JsonUtils.mergeJsonObjects(jsonObj, superObj);
		}

		return out;
	}

	public Object deserialize(JsonElement element, Class<?> type) {
		if (!typeAdapters.containsKey(type))
			return gsonInstance.fromJson(element, type);
		return deserialize(element, constructNew(type));
	}

	public Object deserialize(JsonElement element, Object existing) {
		Class<?> type = existing.getClass();
		if (!typeAdapters.containsKey(type))
			return gsonInstance.fromJson(element, type);

		Class<? extends FineTypeAdapter> adapterClass = typeAdapters.get(type);
		return deserialize(element, adapterClass, existing);
	}

	public Object deserialize(JsonElement element, Class<? extends FineTypeAdapter> adapterClass, Object existing) {
		FineTypeAdapter adapter = constructNew(adapterClass);
		Object out = adapter.deserialize(element, existing, this);

		Class<? extends FineTypeAdapter> superAdapterClass = adapter.getSuperTypeAdapter(this);
		if (superAdapterClass != null) {
			out = deserialize(element, superAdapterClass, out);
		}
		return out;
	}

	public Gson getGsonInstance() {
		return gsonInstance;
	}

	public Map<Class<?>, Class<? extends FineTypeAdapter>> getTypeAdapters() {
		return typeAdapters;
	}

	private class TypeAdapterMap extends HashMap<Class<?>, Class<? extends FineTypeAdapter>> {

		@Override
		public boolean containsKey(Object key) {
			return get(key) != null;
		}

		@Override
		public Class<? extends FineTypeAdapter> get(Object key) {
			Class<?> classKey = (Class<?>) key;
			if (classKey.isAnonymousClass()) {
				for (Class<? extends FineTypeAdapter> adapter : values()) {
					FineTarget fineTargetAnnotation = adapter.getAnnotation(FineTarget.class);
					if (fineTargetAnnotation == null)
						continue;
					Class<?> enclosingType = fineTargetAnnotation.enclosingclazz();
					Class<?> superType = fineTargetAnnotation.superclazz();
					if (classKey.getEnclosingClass() == enclosingType && classKey.getSuperclass() == superType)
						return adapter;
				}
				return null;
			}
			return super.get(key);
		}
	}

	public static <T> T constructNew(Class<T> clazz) {
		ConstructorConstructor constructor = new ConstructorConstructor(Collections.emptyMap(), true, Collections.emptyList());
		TypeToken<T> token = TypeToken.get(clazz);
		return constructor.get(token).construct();
	}
}
