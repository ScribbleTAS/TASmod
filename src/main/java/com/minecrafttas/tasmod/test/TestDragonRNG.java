package com.minecrafttas.tasmod.test;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import com.minecrafttas.mctcommon.events.EventListenerRegistry;
import com.minecrafttas.mctcommon.test.Favoured;
import com.minecrafttas.mctcommon.test.Test;
import com.minecrafttas.tasmod.TASmod;
import com.minecrafttas.tasmod.ktrng.builtin.EntityRNG;
import com.minecrafttas.tasmod.ktrng.monitor.KillTheRNGMonitor;

import net.minecraft.entity.boss.EntityDragon;

@Favoured
public class TestDragonRNG extends TASmodTestBase {
	@Override
	public void beforeAll() {
		System.setProperty("tasmod.log.level", "debug");
		System.setProperty("tasmod.marker.killtherng", "ACCEPT");
		System.setProperty("tasmod.marker.savestate", "ACCEPT");
	}

	@Override
	public void beforeEach() {
		TASmod.globalRandomness.setSeed(0);
		launchWorld("DragonSpawned");
	}

	@Favoured
	@Test("Test basic dragon RNG")
	public void testDragonCreative() {
		KillTheRNGMonitor monitor = new KillTheRNGMonitor(monitorSetup -> {
			EntityDragon dragon = (EntityDragon) getEntity(1, UUID.fromString("10dd0b02-418a-463d-a996-5e01f2c98250"));
			EntityRNG dragonRNG = (EntityRNG) dragon.getRNG();
			dragonRNG.registerMonitor(monitorSetup);
		});

		EventListenerRegistry.register(monitor);
		runInputs("testDragonCreative");

		List<String> log = monitor.check();
		assertTrue(log.isEmpty(), log.stream().collect(Collectors.joining("\n")));
		EventListenerRegistry.unregister(monitor);
	}
}
