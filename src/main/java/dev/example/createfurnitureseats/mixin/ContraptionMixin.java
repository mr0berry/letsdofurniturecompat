package dev.example.createfurnitureseats.mixin;

import com.simibubi.create.content.contraptions.Contraption;
import com.simibubi.create.content.contraptions.StructureTransform;
import com.simibubi.create.content.contraptions.actors.seat.SeatBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;

import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;
import java.util.UUID;

@Mixin(Contraption.class)
public abstract class ContraptionMixin {

    @Shadow private void moveSeat(Level world, BlockPos pos) {}

    @Shadow public abstract Map<UUID, Integer> getSeatMapping();

    @Shadow public abstract List<BlockPos> getSeats();

    @Inject(
            method = "moveBlock",
            at = @At("RETURN"),
            locals = LocalCapture.CAPTURE_FAILSOFT
    )
    private void createfurnitureseats$moveCustomSeats(Level world, Direction forcedDirection, Queue<BlockPos> frontier, Set<BlockPos> visited,
                                                      CallbackInfoReturnable<Boolean> cir,
                                                      BlockPos pos, BlockState state) {
        if (!cir.getReturnValue()) {
            return;
        }
        if (!createfurnitureseats$isCustomSeat(state.getBlock())) {
            return;
        }
        this.moveSeat(world, pos);
    }

    @Inject(
            method = "addPassengersToWorld",
            at = @At("RETURN")
    )
    private void createfurnitureseats$restorePassengersToCustomSeats(Level world, StructureTransform transform, List<Entity> seatedEntities, CallbackInfo ci) {
        for (Entity seatedEntity : seatedEntities) {
            Integer seatIndex = this.getSeatMapping().get(seatedEntity.getUUID());
            if (seatIndex == null) {
                continue;
            }
            if (seatIndex < 0 || seatIndex >= this.getSeats().size()) {
                continue;
            }

            BlockPos seatPos = transform.apply(this.getSeats().get(seatIndex));
            Block block = world.getBlockState(seatPos).getBlock();
            if (!createfurnitureseats$isCustomSeat(block)) {
                continue;
            }
            if (SeatBlock.isSeatOccupied(world, seatPos)) {
                continue;
            }

            SeatBlock.sitDown(world, seatPos, seatedEntity);
        }
    }

    private static boolean createfurnitureseats$isCustomSeat(Block block) {
        ResourceLocation id = BuiltInRegistries.BLOCK.getKey(block);
        if (id == null || !"furniture".equals(id.getNamespace())) {
            return false;
        }

        String path = id.getPath();
        return path.endsWith("_desk_chair")
                || path.endsWith("_bench")
                || path.startsWith("pouffe_")
                || path.startsWith("sofa_");
    }
}
