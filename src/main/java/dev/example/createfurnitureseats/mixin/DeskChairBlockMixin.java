package dev.example.createfurnitureseats.mixin;

import com.berksire.furniture.core.block.DeskChairBlock;
import dev.example.createfurnitureseats.state.DeskChairAssemblyGuard;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(DeskChairBlock.class)
public abstract class DeskChairBlockMixin {
    @Redirect(
        method = "onRemove",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/level/Level;setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;I)Z"
        )
    )
    private boolean createfurnitureseats$skipPartnerDeletionDuringContraptionAssembly(Level level, BlockPos pos, BlockState state, int flags) {
        if (DeskChairAssemblyGuard.isActive()) {
            return false;
        }
        return level.setBlock(pos, state, flags);
    }
}
