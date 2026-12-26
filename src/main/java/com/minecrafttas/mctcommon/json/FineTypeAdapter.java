package com.minecrafttas.mctcommon.json;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.minecrafttas.mctcommon.json.FineField.FineDeserializer;
import com.minecrafttas.mctcommon.json.FineField.FineMode;
import com.minecrafttas.mctcommon.json.FineField.FineSerializer;
import com.minecrafttas.tasmod.util.JsonUtils;

public abstract class FineTypeAdapter implements FineSerializer, FineDeserializer {

	private final List<FineField> fineFields = new ArrayList<>();

	public void register(String name, FineMode mode) {
		register(new FineField(name, mode));
	}

	public void register(String name, FineTypeAdapter adapter) {
		register(new FineField(name, adapter));
	}

	public void register(String name, FineSerializer customSerializer, FineDeserializer customDeserializer) {
		register(new FineField(name, customSerializer, customDeserializer));
	}

	public void register(FineField field) {
		this.fineFields.add(field);
	}

	@Override
	public JsonElement serialize(Object obj, FineGson fineGson) throws RuntimeException {
		Class<?> clazz = getTargetClass();
		JsonObject out = new JsonObject();

		List<Field> clazzFields = getFieldList(clazz);

		if (clazzFields.size() != fineFields.size()) {
			List<String> clazzFieldNames = clazzFields.stream().map(e -> e.getName()).collect(Collectors.toList());
			List<String> fineFieldNames = fineFields.stream().map(e -> e.getName()).collect(Collectors.toList());
			List<String> diffList = getDifference(clazzFieldNames, fineFieldNames);
			List<String> diffList2 = getDifference(fineFieldNames, clazzFieldNames);
			throw new RuntimeException(String.format("Can't serialize %s: The field count differs: %s!=%s\nMissing in clazz:\n%s\nMissing in fields:\n%s", clazz.getSimpleName(), clazzFields.size(), fineFields.size(), diffList.stream().collect(Collectors.joining("\n")), diffList2.stream().collect(Collectors.joining("\n"))));
		}

		for (int i = 0; i < clazzFields.size(); i++) {
			Field field = clazzFields.get(i);
			FineField fineField = fineFields.get(i);

			Object fieldValue = null;
			try {
				field.setAccessible(true);
				fieldValue = field.get(obj);
			} catch (IllegalArgumentException | IllegalAccessException e) {
				e.printStackTrace();
				continue;
			}

			String fieldName = fineField.getName();
//			System.out.println(String.format("[%s|%s] Serializing field %s (%s)", obj.getClass().getSimpleName(), clazz.getSimpleName(), field.getName(), fieldName));
			switch (fineField.getMode()) {
				case CUSTOM:
					out.add(fieldName, fineField.serialize(fieldValue, fineGson));
					break;
				case FINE:
					out.add(fieldName, fineGson.serialize(fieldValue));
					break;
				case GSON:
					out.add(fieldName, fineGson.getGsonInstance().toJsonTree(fieldValue));
					break;

				case EXCLUDED:
				default:
					break;
			}
		}

		return out;
	}

	public List<String> getDifference(List<String> firstList, List<String> secondList) {
		List<String> diffList = firstList.stream().filter(e -> !secondList.contains(e)).collect(Collectors.toList());
		return diffList;
	}

	public Object deserialize(JsonElement element, FineGson fgson) {
		Class<?> clazz = getTargetClass();
		Object existing = FineGson.constructNew(clazz);
		return deserialize(element, existing, fgson);
	}

	@Override
	public Object deserialize(JsonElement element, Object existing, FineGson fgson) {
		Class<?> clazz = getTargetClass();
		List<Field> clazzFields = getFieldList(clazz);

		if (clazzFields.size() != fineFields.size()) {
			throw new RuntimeException(String.format("Can't deserialize %s: The field count differs: %s!=%s", clazz.getSimpleName(), clazzFields.size(), fineFields.size()));
		}

		JsonObject elementObj = element.getAsJsonObject();

		for (int i = 0; i < clazzFields.size(); i++) {
			Field field = clazzFields.get(i);
			field.setAccessible(true);
			Class<?> fieldClass = field.getType();
			FineField fineField = fineFields.get(i);
			String fieldName = fineField.getName();
			JsonElement fieldElement = elementObj.get(fieldName);

//			System.out.println(String.format("[%s|%s] Deserializing field %s (%s)", obj.getClass().getSimpleName(), clazz.getSimpleName(), field.getName(), fieldName));
			Object fieldValue = null;
			switch (fineField.getMode()) {
				case CUSTOM:
					fieldValue = fineField.deserialize(fieldElement, fgson, existing);
					break;
				case FINE:
					fieldValue = fgson.deserialize(fieldElement, field.getType());
					break;
				case GSON:
					fieldValue = fgson.getGsonInstance().fromJson(fieldElement, field.getType());
					break;

				case EXCLUDED:
				default:
					break;
			}
			if (fieldValue != null) {
				try {
					field.set(existing, fieldValue);
				} catch (IllegalArgumentException | IllegalAccessException e) {
					e.printStackTrace();
				}
			}
		}
		return existing;
	}

	protected Object constructNew(Class<?> clazz) {
		return JsonUtils.constructNew(clazz);
	}

	public static List<Field> getFieldListWithSuperclass(Class<?> clazz) {
		List<Field> fields = getFieldList(clazz);
		Class<?> superclazz = clazz.getSuperclass();
		if (superclazz != Object.class)
			fields.addAll(getFieldListWithSuperclass(superclazz));

		return fields;
	}

	public static List<Field> getFieldList(Class<?> clazz) {
		List<Field> fields = new ArrayList<>();
		for (Field field : clazz.getDeclaredFields()) {
			if (!field.getName().startsWith("this"))
				fields.add(field);
		}
		return fields;
	}

	/**
	 * @param fineGson 
	 * @return true if the any superclass should also be serialized/deserialized
	 */
	public Class<? extends FineTypeAdapter> getSuperTypeAdapter(FineGson fineGson) {
		Class<?> targetClass = getTargetClass();
		Class<?> supertargetClass = targetClass.getSuperclass();
		if (supertargetClass != Object.class)
			return fineGson.getTypeAdapters().get(supertargetClass);

		return null;
	}

	public Class<?> getTargetClass() {
		FineTarget target = this.getClass().getAnnotation(FineTarget.class);
		if (target != null) {
			return target.value();
		}
		throw new RuntimeException("FineTypeAdapter doesn't have a target");
	}
}
