package dev.brian.saplingsavior.mixin;

import dev.brian.saplingsavior.LeafDecayRules;
import dev.brian.saplingsavior.LeafDecayTimers;
import dev.brian.saplingsavior.SaplingSavior;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Fast leaf decay. Vanilla leaves only decay on a random tick, which takes minutes. Here the
 * scheduled tick that already runs when a log disappears carries the decay through: the first
 * tick marks the leaf as decaying and schedules another after a short random delay, and that
 * second tick removes it with the normal drops. Vanilla also ticks a leaf 1 tick after any
 * neighbour changes; such an early tick waits for the leaf's own delay, so a canopy thins out
 * instead of collapsing one block per tick. Idea: Quick Leaf Decay and Leaves Us In Peace (CC0).
 */
@Mixin(LeavesBlock.class)
public abstract class LeavesBlockMixin {
	@Shadow
	protected abstract boolean decaying(BlockState state);

	@Shadow
	protected abstract void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random);

	@Inject(method = "tick", at = @At("TAIL"))
	private void saplingSavior$fastDecay(BlockState before, ServerLevel level, BlockPos pos, RandomSource random, CallbackInfo ci) {
		BlockState now = level.getBlockState(pos);
		if (!(now.getBlock() instanceof LeavesBlock)) return;
		LeafDecayTimers<ServerLevel> timers = SaplingSavior.LEAF_TIMERS;
		long key = pos.asLong();
		long time = level.getGameTime();
		Long due = timers.due(level, key, time);
		switch (LeafDecayRules.next(decaying(now), due, time)) {
			case SCHEDULE -> {
				int delay = LeafDecayRules.delay(random::nextInt);
				timers.set(level, key, time + delay);
				level.scheduleTick(pos, (Block) (Object) this, delay);
			}
			case WAIT -> level.scheduleTick(pos, (Block) (Object) this, (int) (due - time));
			case REMOVE -> {
				timers.clear(level, key);
				randomTick(now, level, pos, random); // vanilla removal + drops
			}
			case NONE -> timers.clear(level, key);
		}
	}
}
