package dev.brian.saplingsavior;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class LeafDecayRulesTest {
	@Test
	void delayStaysWithinBounds() {
		assertEquals(LeafDecayRules.MIN_DELAY, LeafDecayRules.delay(bound -> 0));
		assertEquals(LeafDecayRules.MAX_DELAY, LeafDecayRules.delay(bound -> bound - 1));
	}

	@Test
	void delayAsksForTheWholeRange() {
		int[] asked = new int[1];
		LeafDecayRules.delay(bound -> {
			asked[0] = bound;
			return 0;
		});
		assertEquals(LeafDecayRules.MAX_DELAY - LeafDecayRules.MIN_DELAY + 1, asked[0]);
	}

	@Test
	void healthyLeafDoesNothing() {
		assertEquals(LeafDecayRules.Step.NONE, LeafDecayRules.next(false, null, 100));
		assertEquals(LeafDecayRules.Step.NONE, LeafDecayRules.next(false, 90L, 100));
	}

	@Test
	void decayingLeafWithoutTimerGetsARandomDelay() {
		assertEquals(LeafDecayRules.Step.SCHEDULE, LeafDecayRules.next(true, null, 100));
	}

	@Test
	void earlyTickFromANeighbourWaitsForItsOwnDelay() {
		// A neighbouring leaf vanished and vanilla scheduled this leaf 1 tick later: no cascade.
		assertEquals(LeafDecayRules.Step.WAIT, LeafDecayRules.next(true, 120L, 101));
	}

	@Test
	void leafIsRemovedOnceItsDelayElapsed() {
		assertEquals(LeafDecayRules.Step.REMOVE, LeafDecayRules.next(true, 120L, 120));
		assertEquals(LeafDecayRules.Step.REMOVE, LeafDecayRules.next(true, 120L, 125));
	}
}
