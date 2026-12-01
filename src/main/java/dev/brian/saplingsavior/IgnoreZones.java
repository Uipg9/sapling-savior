package dev.brian.saplingsavior;

import java.util.ArrayList;
import java.util.List;

/**
 * Spots where drops must not be planted: a sapling a player just broke, a container a player just
 * broke, a player who just died. Collected during a tick and cleared at its end. Pure, so unit-testable.
 */
public final class IgnoreZones<L> {
	private record Zone<L>(L level, int x, int y, int z, int radius) {}

	private final List<Zone<L>> zones = new ArrayList<>();

	public void add(L level, int x, int y, int z, int radius) {
		zones.add(new Zone<>(level, x, y, z, radius));
	}

	/** True if the block position is within a zone's radius on every axis, in the same level. */
	public boolean contains(L level, int x, int y, int z) {
		for (Zone<L> zone : zones) {
			if (zone.level().equals(level) && Math.abs(x - zone.x()) <= zone.radius()
					&& Math.abs(y - zone.y()) <= zone.radius() && Math.abs(z - zone.z()) <= zone.radius()) return true;
		}
		return false;
	}

	public boolean isEmpty() {
		return zones.isEmpty();
	}

	public void clear() {
		zones.clear();
	}
}
