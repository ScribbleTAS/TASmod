package com.minecrafttas.tasmod.savestates.typeadapters;

import com.minecrafttas.mctcommon.json.FineField.FineMode;
import com.minecrafttas.mctcommon.json.FineGson;
import com.minecrafttas.mctcommon.json.FineMultiTarget;
import com.minecrafttas.mctcommon.json.FineTarget;
import com.minecrafttas.mctcommon.json.FineTypeAdapter;

@FineMultiTarget
public class EnderDragonTypeAdapter {

	@FineTarget(net.minecraft.entity.boss.EntityDragon.class)
	public static class EntityDragonTypeAdapter extends FineTypeAdapter {

		public EntityDragonTypeAdapter() {
			register("LOGGER", FineMode.EXCLUDED);
			register("PHASE", FineMode.EXCLUDED);
			register("ringBuffer", FineMode.FINE);
			register("ringBufferIndex", FineMode.FINE);
			register("dragonPartArray", FineMode.EXCLUDED);
			register("dragonPartHead", FineMode.EXCLUDED);
			register("dragonPartNeck", FineMode.EXCLUDED);
			register("dragonPartBody", FineMode.EXCLUDED);
			register("dragonPartTail1", FineMode.EXCLUDED);
			register("dragonPartTail2", FineMode.EXCLUDED);
			register("dragonPartTail3", FineMode.EXCLUDED);
			register("dragonPartWing1", FineMode.EXCLUDED);
			register("dragonPartWing2", FineMode.EXCLUDED);
			register("prevAnimTime", FineMode.FINE);
			register("animTime", FineMode.FINE);
			register("slowed", FineMode.FINE);
			register("deathTicks", FineMode.FINE);
			register("healingEnderCrystal", FineMode.FINE);
			register("fightManager", FineMode.FINE);
			register("phaseManager", FineMode.FINE);
			register("growlTime", FineMode.FINE);
			register("sittingDamageReceived", FineMode.FINE);
			register("pathPoints", FineMode.EXCLUDED);
			register("neighbors", FineMode.EXCLUDED);
			register("pathFindQueue", FineMode.EXCLUDED);
		}

		@Override
		public Class<? extends FineTypeAdapter> getSuperTypeAdapter(FineGson fineGson) {
			return null;
		}
	}

	@FineTarget(net.minecraft.world.end.DragonFightManager.class)
	public static class DragonFightManagerTypeAdapter extends FineTypeAdapter {

		public DragonFightManagerTypeAdapter() {
			register("LOGGER", FineMode.EXCLUDED);
			register("VALID_PLAYER", FineMode.EXCLUDED);
			register("bossInfo", FineMode.EXCLUDED);
			register("world", FineMode.EXCLUDED);
			register("gateways", FineMode.EXCLUDED);
			register("portalPattern", FineMode.EXCLUDED);
			register("ticksSinceDragonSeen", FineMode.FINE);
			register("aliveCrystals", FineMode.FINE);
			register("ticksSinceCrystalsScanned", FineMode.FINE);
			register("ticksSinceLastPlayerScan", FineMode.FINE);
			register("dragonKilled", FineMode.FINE);
			register("previouslyKilled", FineMode.FINE);
			register("dragonUniqueId", FineMode.FINE);
			register("scanForLegacyFight", FineMode.FINE);
			register("exitPortalLocation", FineMode.FINE);
			register("respawnState", FineMode.FINE);
			register("respawnStateTicks", FineMode.FINE);
			register("crystals", FineMode.EXCLUDED);
			register("ticks", FineMode.EXCLUDED);
		}
	}

	@FineTarget(net.minecraft.entity.boss.dragon.phase.PhaseManager.class)
	public static class PhaseManagerTypeAdapter extends FineTypeAdapter {

		public PhaseManagerTypeAdapter() {
			register("LOGGER", FineMode.EXCLUDED);
			register("dragon", FineMode.GSON);
			register("phases", FineMode.FINE);
			register("phase", FineMode.FINE);
		}
	}

	@FineTarget(net.minecraft.entity.boss.dragon.phase.PhaseBase.class)
	public static class PhaseBaseTypeAdapter extends FineTypeAdapter {

		public PhaseBaseTypeAdapter() {
			register("dragon", FineMode.GSON);
		}
	}

	@FineTarget(net.minecraft.entity.boss.dragon.phase.PhaseHoldingPattern.class)
	public static class PhaseHoldingPatternTypeAdapter extends FineTypeAdapter {

		public PhaseHoldingPatternTypeAdapter() {
			register("currentPath", FineMode.FINE);
			register("targetLocation", FineMode.FINE);
			register("clockwise", FineMode.FINE);
		}
	}

	@FineTarget(net.minecraft.entity.boss.dragon.phase.PhaseStrafePlayer.class)
	public static class PhaseStrafePlayerTypeAdapter extends FineTypeAdapter {

		public PhaseStrafePlayerTypeAdapter() {
			register("LOGGER", FineMode.EXCLUDED);
			register("fireballCharge", FineMode.FINE);
			register("currentPath", FineMode.FINE);
			register("targetLocation", FineMode.FINE);
			register("attackTarget", FineMode.FINE);
			register("holdingPatternClockwise", FineMode.FINE);
		}
	}

	@FineTarget(net.minecraft.entity.boss.dragon.phase.PhaseLandingApproach.class)
	public static class PhaseLandingApproachTypeAdapter extends FineTypeAdapter {

		public PhaseLandingApproachTypeAdapter() {
			register("currentPath", FineMode.FINE);
			register("targetLocation", FineMode.FINE);
		}
	}

	@FineTarget(net.minecraft.entity.boss.dragon.phase.PhaseLanding.class)
	public static class PhaseLandingTypeAdapter extends FineTypeAdapter {

		public PhaseLandingTypeAdapter() {
			register("targetLocation", FineMode.FINE);
		}
	}

	@FineTarget(net.minecraft.entity.boss.dragon.phase.PhaseTakeoff.class)
	public static class PhaseTakeoffTypeAdapter extends FineTypeAdapter {

		public PhaseTakeoffTypeAdapter() {
			register("firstTick", FineMode.FINE);
			register("currentPath", FineMode.FINE);
			register("targetLocation", FineMode.FINE);
		}
	}

	@FineTarget(net.minecraft.entity.boss.dragon.phase.PhaseSittingBase.class)
	public static class PhaseSittingBaseTypeAdapter extends FineTypeAdapter {

		public PhaseSittingBaseTypeAdapter() {
		}
	}

	@FineTarget(net.minecraft.entity.boss.dragon.phase.PhaseSittingFlaming.class)
	public static class PhaseSittingFlamingTypeAdapter extends FineTypeAdapter {

		public PhaseSittingFlamingTypeAdapter() {
			register("flameTicks", FineMode.FINE);
			register("flameCount", FineMode.FINE);
			register("areaEffectCloud", FineMode.FINE);
		}
	}

	@FineTarget(net.minecraft.entity.boss.dragon.phase.PhaseSittingScanning.class)
	public static class PhaseSittingScanningTypeAdapter extends FineTypeAdapter {

		public PhaseSittingScanningTypeAdapter() {
			register("scanningTime", FineMode.FINE);
		}
	}

	@FineTarget(net.minecraft.entity.boss.dragon.phase.PhaseSittingAttacking.class)
	public static class PhaseSittingAttackingTypeAdapter extends FineTypeAdapter {

		public PhaseSittingAttackingTypeAdapter() {
			register("attackingTicks", FineMode.FINE);
		}
	}

	@FineTarget(net.minecraft.entity.boss.dragon.phase.PhaseChargingPlayer.class)
	public static class PhaseChargingPlayerTypeAdapter extends FineTypeAdapter {

		public PhaseChargingPlayerTypeAdapter() {
			register("LOGGER", FineMode.EXCLUDED);
			register("targetLocation", FineMode.FINE);
			register("timeSinceCharge", FineMode.FINE);
		}
	}

	@FineTarget(net.minecraft.entity.boss.dragon.phase.PhaseDying.class)
	public static class PhaseDyingTypeAdapter extends FineTypeAdapter {

		public PhaseDyingTypeAdapter() {
			register("targetLocation", FineMode.FINE);
			register("time", FineMode.FINE);
		}
	}

	@FineTarget(net.minecraft.entity.boss.dragon.phase.PhaseHover.class)
	public static class PhaseHoverTypeAdapter extends FineTypeAdapter {

		public PhaseHoverTypeAdapter() {
			register("targetLocation", FineMode.FINE);
		}
	}
}
