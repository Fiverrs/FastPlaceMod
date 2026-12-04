package dev.fastplace.mixin;

import dev.fastplace.FastPlace;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin {
    @Shadow
    private int rightClickDelay;

    /**
     * Vanilla's startUseItem() performs the real right-click and then sets
     * rightClickDelay = 4. After it finishes, shorten that delay, but only
     * when FastPlace says we are in a plain block-placing situation.
     */
    @Inject(method = "startUseItem", at = @At("RETURN"))
    private void fastplace$shortenDelay(CallbackInfo ci) {
        if (FastPlace.shouldSkipDelay((Minecraft) (Object) this)) {
            this.rightClickDelay = FastPlace.DELAY_TICKS;
        }
    }
}
