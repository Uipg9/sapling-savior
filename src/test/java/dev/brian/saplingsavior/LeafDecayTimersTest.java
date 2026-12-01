package dev.brian.saplingsavior;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

class LeafDecayTimersTest {
	private static final Object A = "a";
	private static final Object B = "b";

	@Test
	void remembersDueTickPerLevelAndPos() {
		LeafDecayTimers<Object> t = new LeafDecayTimers<>();
		t.set(A, 5L, 120);
		assertEquals(120L, t.due(A, 5L, 100));
		assertNull(t.due(A, 6L, 100));
		assertNull(t.due(B, 5L, 100));
	}

	@Test
	void clearForgetsOnePos() {
		LeafDecayTimers<Object> t = new LeafDecayTimers<>();
		t.set(A, 5L, 120);
		t.clear(A, 5L);
		assertNull(t.due(A, 5L, 100));
		assertEquals(0, t.size());
	}

	@Test
	void staleTimerCountsAsAbsent() {
		LeafDecayTimers<Object> t = new LeafDecayTimers<>();
		t.set(A, 5L, 100);
		assertEquals(100L, t.due(A, 5L, 100 + LeafDecayTimers.STALE_TICKS));
		assertNull(t.due(A, 5L, 100 + LeafDecayTimers.STALE_TICKS + 1));
	}

	@Test
	void pruneRemovesOnlyStaleTimers() {
		LeafDecayTimers<Object> t = new LeafDecayTimers<>();
		t.set(A, 1L, 0);
		t.set(A, 2L, 1000);
		t.prune(A, 500);
		assertEquals(1, t.size());
		assertEquals(1000L, t.due(A, 2L, 500));
	}

	@Test
	void clearAllEmptiesEveryLevel() {
		LeafDecayTimers<Object> t = new LeafDecayTimers<>();
		t.set(A, 1L, 10);
		t.set(B, 1L, 10);
		t.clearAll();
		assertEquals(0, t.size());
	}
}
