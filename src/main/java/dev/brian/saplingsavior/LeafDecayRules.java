package dev.brian.saplingsavior;

import java.util.function.IntUnaryOperator;

/** Pure fast-leaf-decay rules, free of Minecraft types so they are unit-testable. */
public final class LeafDecayRules {
	/** Ticks between a leaf becoming "decaying" and it being removed. Randomised so canopies thin out. */
	public static final int MIN_DELAY = 2;
	public static final int MAX_DELAY = 30;

	private LeafDecayRules() {}

	public enum Step { NONE, SCHEDULE, WAIT, REMOVE }

	/** @param nextInt returns a value in {@code [0, bound)} (e.g. {@code RandomSource::nextInt}) */
	public static int delay(IntUnaryOperator nextInt) {
		return MIN_DELAY + nextInt.applyAsInt(MAX_DELAY - MIN_DELAY + 1);
	}

	/**
	 * What to do after a leaf's scheduled tick has recomputed its distance. Vanilla also schedules a
	 * tick one tick later whenever a neighbour changes, so a tick can arrive before the leaf's own
	 * random delay: then it {@link Step#WAIT}s, which stops a canopy from vanishing one block per tick.
	 *
	 * @param decaying decaying after the distance update
	 * @param due      tick at which this leaf's random delay ends, or {@code null} if none is running
	 * @param now      current game time
	 */
	public static Step next(boolean decaying, Long due, long now) {
		if (!decaying) return Step.NONE;
		if (due == null) return Step.SCHEDULE;
		return now >= due ? Step.REMOVE : Step.WAIT;
	}
}
