package dev.fastplace;

import java.util.Set;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

/**
 * Decides when the right-click repeat delay should be skipped.
 *
 * Vanilla waits 4 ticks between repeated right-click actions while the button
 * is held (5 per second). This lets the very next tick click again (20 per
 * second) but only in the "placing a block" case. The click itself is still
 * performed by vanilla's own Minecraft#startUseItem, so nothing is sent
 * except what a normal click sends.
 */
public final class FastPlace {
    /** Ticks to wait between placements while held. 0 = every tick (max). 1 = every 2nd tick, etc. */
    public static final int DELAY_TICKS = 0;

    /** Blocks that react to a plain right-click, so we never spam-click them while not sneaking. */
    private static final Set<Block> INTERACTIVE_BLOCKS = Set.of(
            Blocks.CRAFTING_TABLE,
            Blocks.CARTOGRAPHY_TABLE,
            Blocks.SMITHING_TABLE,
            Blocks.LOOM,
            Blocks.STONECUTTER,
            Blocks.GRINDSTONE,
            Blocks.LEVER,
            Blocks.NOTE_BLOCK,
            Blocks.REPEATER,
            Blocks.COMPARATOR,
            Blocks.CAKE
    );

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
      // Only when the main-hand item is a placeable block (but not obsidian or respawn anchors).
if (!(player.getMainHandItem().getItem() instanceof BlockItem held)) {
    return false;
}
if (held.getBlock() == Blocks.OBSIDIAN || held.getBlock() == Blocks.RESPAWN_ANCHOR) {
    return false;
}
        // Only when the crosshair is on a block face.
        if (!(mc.hitResult instanceof BlockHitResult hit) || hit.getType() != HitResult.Type.BLOCK) {
            return false;
        }
        // Sneaking with an item skips block interaction in vanilla, so it is always a placement.
        if (player.isShiftKeyDown()) {
            return true;
        }
        // Otherwise don't spam doors, chests, buttons, crafting tables, etc.
        return !isInteractive(level.getBlockState(hit.getBlockPos()));
    }

    private static boolean isInteractive(BlockState state) {
        Block block = state.getBlock();
        return block instanceof EntityBlock
                || INTERACTIVE_BLOCKS.contains(block)
                || state.is(BlockTags.DOORS)
                || state.is(BlockTags.TRAPDOORS)
                || state.is(BlockTags.BUTTONS)
                || state.is(BlockTags.FENCE_GATES)
                || state.is(BlockTags.BEDS)
                || state.is(BlockTags.ANVIL);
    }
}
