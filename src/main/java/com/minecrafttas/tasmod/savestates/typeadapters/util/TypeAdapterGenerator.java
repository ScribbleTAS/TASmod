package com.minecrafttas.tasmod.savestates.typeadapters.util;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;

import com.minecrafttas.mctcommon.json.FineTypeAdapterGenerator;

import net.minecraft.entity.boss.dragon.phase.PhaseChargingPlayer;
import net.minecraft.entity.boss.dragon.phase.PhaseDying;
import net.minecraft.entity.boss.dragon.phase.PhaseHoldingPattern;
import net.minecraft.entity.boss.dragon.phase.PhaseHover;
import net.minecraft.entity.boss.dragon.phase.PhaseLanding;
import net.minecraft.entity.boss.dragon.phase.PhaseLandingApproach;
import net.minecraft.entity.boss.dragon.phase.PhaseSittingAttacking;
import net.minecraft.entity.boss.dragon.phase.PhaseSittingFlaming;
import net.minecraft.entity.boss.dragon.phase.PhaseSittingScanning;
import net.minecraft.entity.boss.dragon.phase.PhaseStrafePlayer;
import net.minecraft.entity.boss.dragon.phase.PhaseTakeoff;

public class TypeAdapterGenerator {

//	public static void main(String[] args) {
//		FineTypeAdapterGenerator fgenerator = new FineTypeAdapterGenerator("PathNavigateTypeAdapters", "com.minecrafttas.tasmod.savestates.typeadapters");
//		fgenerator.addClass(PathNavigateGround.class, PathNavigateClimber.class, PathNavigateFlying.class, PathNavigateSwimmer.class);
//		try {
//			Files.write(Paths.get("src/main/java/com/minecrafttas/tasmod/savestates/typeadapters/PathNavigateTypeAdapters.java"), fgenerator.generateMulti(), StandardOpenOption.WRITE, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
//		} catch (IOException e) {
//			e.printStackTrace();
//		}
//	}

	public static void main(String[] args) {
		FineTypeAdapterGenerator fgenerator = new FineTypeAdapterGenerator("PhasesTypeAdapter", "com.minecrafttas.tasmod.savestates.typeadapters");
		fgenerator.addClass(PhaseHoldingPattern.class, PhaseStrafePlayer.class, PhaseLandingApproach.class, PhaseLanding.class, PhaseTakeoff.class, PhaseSittingFlaming.class, PhaseSittingScanning.class, PhaseSittingAttacking.class, PhaseChargingPlayer.class, PhaseDying.class, PhaseHover.class);
		try {
			Files.write(Paths.get("src/main/java/com/minecrafttas/tasmod/savestates/typeadapters/PhasesTypeAdapter.java"), fgenerator.generateMulti(), StandardOpenOption.WRITE, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
		} catch (IOException e) {
			e.printStackTrace();
		}
	}
}
