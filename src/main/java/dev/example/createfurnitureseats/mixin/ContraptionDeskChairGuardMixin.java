package dev.example.createfurnitureseats.mixin;

import com.simibubi.create.content.contraptions.Contraption;
import dev.example.createfurnitureseats.state.DeskChairAssemblyGuard;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Contraption.class)
public abstract class ContraptionDeskChairGuardMixin {
    @Inject(method = "removeBlocksFromWorld", at = @At("HEAD"))
    private void createfurnitureseats$beginDeskChairGuard(Level level, BlockPos offset, CallbackInfo ci) {
        DeskChairAssemblyGuard.push();
    }

    @Inject(method = "removeBlocksFromWorld", at = @At("RETURN"))
    private void createfurnitureseats$endDeskChairGuard(Level level, BlockPos offset, CallbackInfo ci) {
        DeskChairAssemblyGuard.pop();
    }
}
