package dev.fastplace;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

/**
 * Decides when the right-click repeat delay should be skipped.
 * The block lists live in FastPlaceConfig and are edited from the Mod Menu screen.
 */
public final class FastPlace {
    /** Ticks to wait between placements while held. 0 = every tick (max). 1 = every 2nd tick, etc. */
    public static final int DELAY_TICKS = 0;

    private FastPlace() {
    }

    public static boolean shouldSkipDelay(Minecraft mc) {
        LocalPlayer player = mc.player;
        ClientLevel level = mc.level;

        if (player == null || level == null || mc.gui.screen() != null) {
            return false;
        }
        if (player.isUsingItem()) {
            return false;
        }
        // Must be holding a placeable block, and not one from the "holding" list.
        if (!(player.getMainHandItem().getItem() instanceof BlockItem held)) {
            return false;
        }
        if (FastPlaceConfig.HOLDING.contains(FastPlaceConfig.idOf(held.getBlock()))) {
            return false;
        }
        // Crosshair must be on a block face.
        if (!(mc.hitResult instanceof BlockHitResult hit) || hit.getType() != HitResult.Type.BLOCK) {
            return false;
        }
        BlockState state = level.getBlockState(hit.getBlockPos());
        // Blocks you added to the "looking at" list always win, even while sneaking.
        if (FastPlaceConfig.LOOKING.contains(FastPlaceConfig.idOf(state.getBlock()))) {
            return false;
        }
        // Sneaking with an item skips block interaction in vanilla, so it is always a placement.
        if (player.isShiftKeyDown()) {
            return true;
        }
        return !(FastPlaceConfig.autoSkipInteractive && isInteractive(state));
    }

    /** Chests, furnaces, signs, doors, buttons, beds, anvils and similar. */
    private static boolean isInteractive(BlockState state) {
        Block block = state.getBlock();
        return block instanceof EntityBlock
                || state.is(BlockTags.DOORS)
                || state.is(BlockTags.TRAPDOORS)
                || state.is(BlockTags.BUTTONS)
                || state.is(BlockTags.FENCE_GATES)
                || state.is(BlockTags.BEDS)
                || state.is(BlockTags.ANVIL);
    }
}
