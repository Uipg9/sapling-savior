package dev.brian.saplingsavior;

import java.util.HashMap;
import java.util.Map;

/**
 * When each decaying leaf's random delay ends, per level and packed block position. Lets an early
 * (neighbour-triggered) tick wait instead of removing the leaf. Entries left behind by leaves that
 * vanished some other way go stale and are pruned. Pure, so unit-testable.
 */
public final class LeafDecayTimers<L> {
	/** A timer this many ticks past due is treated as left over and ignored. */
	public static final int STALE_TICKS = 100;

	private final Map<L, Map<Long, Long>> byLevel = new HashMap<>();

	/** The due tick, or {@code null} if there is none or it is stale. */
	public Long due(L level, long pos, long now) {
		Map<Long, Long> timers = byLevel.get(level);
		Long due = timers == null ? null : timers.get(pos);
		return due == null || due < now - STALE_TICKS ? null : due;
	}

	public void set(L level, long pos, long due) {
		byLevel.computeIfAbsent(level, k -> new HashMap<>()).put(pos, due);
	}

	public void clear(L level, long pos) {
		Map<Long, Long> timers = byLevel.get(level);
		if (timers != null) timers.remove(pos);
	}

	public void prune(L level, long now) {
		Map<Long, Long> timers = byLevel.get(level);
		if (timers == null) return;
		timers.values().removeIf(due -> due < now - STALE_TICKS);
		if (timers.isEmpty()) byLevel.remove(level);
	}

	public void clearAll() {
		byLevel.clear();
	}

	public int size() {
		int n = 0;
		for (Map<Long, Long> timers : byLevel.values()) n += timers.size();
		return n;
	}
}
