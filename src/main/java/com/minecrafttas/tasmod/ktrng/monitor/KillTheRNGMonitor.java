package com.minecrafttas.tasmod.ktrng.monitor;

import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

import com.minecrafttas.mctcommon.events.EventServer;
import com.minecrafttas.tasmod.events.EventPlaybackServer;
import com.minecrafttas.tasmod.ktrng.RandomBase.RNGSide;
import com.minecrafttas.tasmod.playback.PlaybackControllerClient.TASstate;

import net.minecraft.server.MinecraftServer;

public class KillTheRNGMonitor implements EventPlaybackServer.EventControllerStateChange, EventPlaybackServer.EventRecordClear, EventServer.EventServerTick, RNGMonitor {

	private Queue<Queue<RNGCall>> callList = new ConcurrentLinkedQueue<>();

	private TASstate state = TASstate.NONE;

	private Queue<RNGCall> currentQueue;

	@Override
	public void onControllerStateChange(TASstate newstate, TASstate oldstate) {
		this.currentQueue = new ConcurrentLinkedQueue<>();
		this.state = newstate;
	}

	@Override
	public void onRecordingClear() {
		callList.clear();
	}

	@Override
	public void onRNGCall(RNGSide side, String eventType, long seed, String value, String rngClass) {
		onRNGCall(new RNGCall(side, eventType, seed, value, rngClass));
	}

	public void onRNGCall(RNGCall call) {
		if (state == TASstate.RECORDING) {
			currentQueue.add(call);
		} else if (state == TASstate.PLAYBACK) {
			RNGCall recordedCall = currentQueue.poll();
			if (recordedCall == null)
				throw new RNGException(call, "Too many RNG calls");

			if (!call.equals(recordedCall))
				throw new RNGException(call, recordedCall, "Playback call does not match recorded call");
		}
	}

	@Override
	public void onServerTick(MinecraftServer server) {
		if (state == TASstate.RECORDING)
			callList.add(new ConcurrentLinkedQueue<>(currentQueue));
		if (state == TASstate.PLAYBACK)
			currentQueue = new ConcurrentLinkedQueue<>(callList.poll());
	}

	public static class RNGCall {
		RNGSide side;
		String eventType;
		long seed;
		String value;
		String rngClass;

		public RNGCall(RNGSide side, String eventType, long seed, String value, String rngClass) {
			this.side = side;
			this.eventType = eventType;
			this.seed = seed;
			this.value = value;
			this.rngClass = rngClass;
		}

		@Override
		public boolean equals(Object obj) {
			if (obj instanceof RNGCall) {
				RNGCall other = (RNGCall) obj;
				//@formatter:off
				return this.side == other.side && 
						this.eventType.endsWith(other.eventType) &&
						this.seed == other.seed && 
						this.value.equals(other.value) &&
						this.rngClass.equals(other.rngClass);
				//@formatter:on
			}
			return super.equals(obj);
		}
	}
}
