package mctcommon.json;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.HashSet;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import com.minecrafttas.mctcommon.json.FineField.FineMode;
import com.minecrafttas.mctcommon.json.FineGson;
import com.minecrafttas.mctcommon.json.FineMultiTarget;
import com.minecrafttas.mctcommon.json.FineTarget;
import com.minecrafttas.mctcommon.json.FineTypeAdapter;
import com.minecrafttas.tasmod.savestates.typeadapters.BlockPosTypeAdapter;

import mctcommon.json.FineGsonTest.TestClassTypeAdapter.TestSuperClassAdapter;
import net.minecraft.util.math.BlockPos;

class FineGsonTest {

	private class TestClass extends TestSuperClass {
		private int index = 7;
		private String lol = "Laughing out loud";
		private TestSubClass subClass = new TestSubClass();
		private boolean excluded = false;
		private BlockPos pos = new BlockPos(3, 3, 3);

		@Override
		public boolean equals(Object obj) {
			if (obj instanceof TestClass) {
				TestClass other = (TestClass) obj;
				return index == other.index && lol.equals(other.lol) && subClass.equals(other.subClass) && excluded == other.excluded && bot == other.bot && evil.equals(other.evil) && pos.equals(other.pos);
			}
			return super.equals(obj);
		}
	}

	private class TestSubClass {
		private boolean isWater = true;

		@Override
		public boolean equals(Object obj) {
			if (obj instanceof TestSubClass) {
				TestSubClass other = (TestSubClass) obj;
				return isWater == other.isWater;
			}
			return super.equals(obj);
		}
	}

	private static class TestSuperClass {
		protected long bot = 8999;
		protected String evil = "Squids are evil!";
	}

	@FineMultiTarget
	@FineTarget(TestClass.class)
	public static class TestClassTypeAdapter extends FineTypeAdapter {
		public TestClassTypeAdapter() {
			register("index", FineMode.FINE);
			register("lol", FineMode.GSON);
			register("subClass", FineMode.FINE);
			register("excluded", FineMode.EXCLUDED);
			register("pos", FineMode.FINE);
		}

		@FineTarget(TestSuperClass.class)
		public static class TestSuperClassAdapter extends FineTypeAdapter {
			public TestSuperClassAdapter() {
				register("bot", FineMode.FINE);
				register("evil", (obj, fgson) -> new JsonPrimitive(((String) obj).toUpperCase()), (element, obj, fgson) -> element.getAsString());
			}
		}

		@FineTarget(TestSubClass.class)
		public static class TestSubClassAdapter extends FineTypeAdapter {
			public TestSubClassAdapter() {
				register("isWater", FineMode.FINE);
			}
		}
	}

	@Test
	void testSerialization() {
		TestClass test = new TestClass();

		FineGson fgson = new FineGson(new GsonBuilder().setPrettyPrinting().create());
		fgson.registerTypeAdapter(TestClass.class, TestClassTypeAdapter.class);
		fgson.registerTypeAdapter(TestSubClass.class, mctcommon.json.FineGsonTest.TestClassTypeAdapter.TestSubClassAdapter.class);
		fgson.registerTypeAdapter(TestSuperClass.class, mctcommon.json.FineGsonTest.TestClassTypeAdapter.TestSuperClassAdapter.class);
		fgson.registerTypeAdapter(BlockPos.class, BlockPosTypeAdapter.class);

		JsonObject actual = fgson.serialize(test).getAsJsonObject();

		JsonObject expected = new JsonObject();
		expected.addProperty("index", 7);
		expected.addProperty("lol", "Laughing out loud");
		JsonObject expectedSubClass = new JsonObject();
		expectedSubClass.addProperty("isWater", true);
		expected.add("subClass", expectedSubClass);
		expected.addProperty("pos", 824835047427L);
		expected.addProperty("bot", 8999);
		expected.addProperty("evil", "SQUIDS ARE EVIL!");

		assertEquals(expected, actual);
	}

	@Test
	void testDeserialization() {
		JsonObject testObj = new JsonObject();
		testObj.addProperty("index", 5);
		testObj.addProperty("lol", "Laughing quietly");
		JsonObject testObjSubClass = new JsonObject();
		testObjSubClass.addProperty("isWater", false);
		testObj.add("subClass", testObjSubClass);
		testObj.addProperty("pos", 824835047427L);
		testObj.addProperty("bot", 9000);
		testObj.addProperty("evil", "SQUIDS ARE STILL EVIL!");

		FineGson fgson = new FineGson(new GsonBuilder().setPrettyPrinting().create());
		fgson.registerTypeAdapter(TestClass.class, TestClassTypeAdapter.class);
		fgson.registerTypeAdapter(BlockPos.class, BlockPosTypeAdapter.class);
		fgson.registerTypeAdapter(TestSubClass.class, mctcommon.json.FineGsonTest.TestClassTypeAdapter.TestSubClassAdapter.class);
		fgson.registerTypeAdapter(TestSuperClass.class, mctcommon.json.FineGsonTest.TestClassTypeAdapter.TestSuperClassAdapter.class);

		TestClass actual = (TestClass) fgson.deserialize(testObj, TestClass.class);

		TestClass expected = new TestClass();
		expected.index = 5;
		expected.lol = "Laughing quietly";
		expected.subClass.isWater = false;
		expected.bot = 9000;
		expected.evil = "SQUIDS ARE STILL EVIL!";
		expected.pos = new BlockPos(3, 3, 3);

		assertEquals(expected, actual);
	}

	@Test
	void testAnnotationRegistration() {
		FineGson fgson = new FineGson(new GsonBuilder().setPrettyPrinting().create());
		fgson.registerTypeAdapter(TestClassTypeAdapter.class);
		Set<Class<?>> actual = fgson.getTypeAdapters().keySet();

		Set<Class<?>> expected = new HashSet<>();
		expected.add(TestClass.class);
		expected.add(TestSubClass.class);
		expected.add(TestSuperClass.class);

		assertEquals(expected, actual);
	}

	@Test
	void testTargetClass() {
		TestClassTypeAdapter adapter = new TestClassTypeAdapter();
		Class<?> actual = adapter.getTargetClass();
		Class<?> expected = TestClass.class;
		assertEquals(expected, actual);
	}

	@Test
	void testSuperAdapter() {
		TestClassTypeAdapter adapter = new TestClassTypeAdapter();
		FineGson fgson = new FineGson(new GsonBuilder().setPrettyPrinting().create());
		fgson.registerTypeAdapter(TestClassTypeAdapter.class);
		Class<? extends FineTypeAdapter> actual = adapter.getSuperTypeAdapter(fgson);
		Class<? extends FineTypeAdapter> expected = TestSuperClassAdapter.class;
		assertEquals(expected, actual);
	}
}
