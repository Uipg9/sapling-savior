package dev.brian.saplingsavior;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class IgnoreZonesTest {
	private static final Object OVERWORLD = "overworld";
	private static final Object NETHER = "nether";

	@Test
	void emptyIgnoresNothing() {
		IgnoreZones<Object> zones = new IgnoreZones<>();
		assertTrue(zones.isEmpty());
		assertFalse(zones.contains(OVERWORLD, 0, 0, 0));
	}

	@Test
	void containsPositionsWithinRadiusOnEveryAxis() {
		IgnoreZones<Object> zones = new IgnoreZones<>();
		zones.add(OVERWORLD, 10, 64, 10, 1);
		assertTrue(zones.contains(OVERWORLD, 10, 64, 10));
		assertTrue(zones.contains(OVERWORLD, 11, 65, 9));
		assertFalse(zones.contains(OVERWORLD, 12, 64, 10));
		assertFalse(zones.contains(OVERWORLD, 10, 62, 10));
	}

	@Test
	void largerRadiusForDeaths() {
		IgnoreZones<Object> zones = new IgnoreZones<>();
		zones.add(OVERWORLD, 0, 64, 0, 2);
		assertTrue(zones.contains(OVERWORLD, 2, 66, -2));
		assertFalse(zones.contains(OVERWORLD, 3, 64, 0));
	}

	@Test
	void otherLevelIsNotAffected() {
		IgnoreZones<Object> zones = new IgnoreZones<>();
		zones.add(OVERWORLD, 0, 64, 0, 1);
		assertFalse(zones.contains(NETHER, 0, 64, 0));
	}

	@Test
	void clearForgetsEverything() {
		IgnoreZones<Object> zones = new IgnoreZones<>();
		zones.add(OVERWORLD, 0, 64, 0, 1);
		zones.clear();
		assertTrue(zones.isEmpty());
		assertFalse(zones.contains(OVERWORLD, 0, 64, 0));
	}
}
