package dev.example.createfurnitureseats.mixin;

import com.mojang.logging.LogUtils;
import com.simibubi.create.content.contraptions.actors.seat.SeatBlock;
import com.simibubi.create.content.contraptions.actors.seat.SeatEntity;
import dev.example.createfurnitureseats.access.SableBridgeSeatAccess;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

@Mixin(targets = "com.berksire.furniture.core.util.GeneralUtil")
public abstract class GeneralUtilUseItemOnMixin {
    @Unique
    private static final Logger CREATE_FURNITURE_SEATS$LOGGER = LogUtils.getLogger();
    @Unique
    private static boolean createfurnitureseats$reflectionInitialized = false;
    @Unique
    private static Field createfurnitureseats$sableHelperField;
    @Unique
    private static Method createfurnitureseats$getContainingPosition;
    @Unique
    private static Method createfurnitureseats$setPlotPosition;

    @Unique
    private static void createfurnitureseats$initReflection(Object entity) {
        if (createfurnitureseats$reflectionInitialized) {
            return;
        }
        createfurnitureseats$reflectionInitialized = true;
        try {
            Class<?> sableClass = Class.forName("dev.ryanhcode.sable.Sable");
            Class<?> helperClass = Class.forName("dev.ryanhcode.sable.ActiveSableCompanion");
            createfurnitureseats$sableHelperField = sableClass.getField("HELPER");
            createfurnitureseats$getContainingPosition = helperClass.getMethod("getContaining", Level.class, Position.class);
            createfurnitureseats$setPlotPosition = entity.getClass().getMethod("sable$setPlotPosition", Vec3.class);
        } catch (Throwable t) {
        }
    }

    @Unique
    private static boolean createfurnitureseats$isOnSableSublevel(Level world, Vec3 logicalSeatPos) {
        try {
            if (createfurnitureseats$sableHelperField == null || createfurnitureseats$getContainingPosition == null) {
                return false;
            }
            Object helper = createfurnitureseats$sableHelperField.get(null);
            Object subLevel = createfurnitureseats$getContainingPosition.invoke(helper, world, logicalSeatPos);
            return subLevel != null;
        } catch (Throwable t) {
            CREATE_FURNITURE_SEATS$LOGGER.error("[CreateFurnitureSeatsCompat] Failed to detect Sable sublevel for {}", logicalSeatPos, t);
            return false;
        }
    }


    @Unique
    private static float createfurnitureseats$getSeatYaw(Level world, BlockPos pos) {
        BlockState state = world.getBlockState(pos);
        Direction facing = Direction.NORTH;
        if (state.hasProperty(BlockStateProperties.HORIZONTAL_FACING)) {
            facing = state.getValue(BlockStateProperties.HORIZONTAL_FACING);
        } else if (state.hasProperty(BlockStateProperties.FACING)) {
            Direction candidate = state.getValue(BlockStateProperties.FACING);
            if (candidate.getAxis().isHorizontal()) {
                facing = candidate;
            }
        }
        return facing.toYRot();
    }


    @Unique
    private static double createfurnitureseats$getVerticalAdjustment(ResourceLocation id) {
        if (id != null && "furniture".equals(id.getNamespace()) && id.getPath().endsWith("_bench")) {
            return -0.06125D;
        }
        return -0.1875D;
    }



    @Inject(
        method = "useItemOn(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/InteractionHand;Lnet/minecraft/world/phys/BlockHitResult;D)Lnet/minecraft/world/ItemInteractionResult;",
        at = @At("HEAD"),
        cancellable = true
    )
    private static void createfurnitureseats$useCreateSeatOnSable(Level world, Player player, InteractionHand hand, BlockHitResult hitResult, double yOffset, CallbackInfoReturnable<ItemInteractionResult> cir) {
        if (world.isClientSide) {
            return;
        }
        if (player.isShiftKeyDown()) {
            return;
        }
        if (player.isPassenger()) {
            return;
        }
        if (hitResult.getDirection() == net.minecraft.core.Direction.DOWN) {
            return;
        }
        ItemStack stack = player.getItemInHand(hand);
        if (!stack.isEmpty()) {
            return;
        }

        BlockPos pos = hitResult.getBlockPos();
        ResourceLocation blockId = BuiltInRegistries.BLOCK.getKey(world.getBlockState(pos).getBlock());
        double loweredY = pos.getY() + yOffset + createfurnitureseats$getVerticalAdjustment(blockId);
        Vec3 logicalSeatPos = new Vec3(pos.getX() + 0.5D, loweredY, pos.getZ() + 0.5D);
        float seatYaw = createfurnitureseats$getSeatYaw(world, pos);

        SeatEntity probe = new SeatEntity(world);
        createfurnitureseats$initReflection(probe);
        if (!createfurnitureseats$isOnSableSublevel(world, logicalSeatPos)) {
            return;
        }

        if (SeatBlock.isSeatOccupied(world, pos)) {
            cir.setReturnValue(ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION);
            return;
        }

        SeatEntity seat = new SeatEntity(world);
        ((SableBridgeSeatAccess) seat).createfurnitureseats$setBridgeSeat(true);
        ((SableBridgeSeatAccess) seat).createfurnitureseats$setLogicalSeatPos(logicalSeatPos);
        seat.setPos(pos.getX() + 0.5D, loweredY, pos.getZ() + 0.5D);

        try {
            if (createfurnitureseats$setPlotPosition != null) {
                createfurnitureseats$setPlotPosition.invoke(seat, logicalSeatPos);
            }
        } catch (Throwable t) {
            CREATE_FURNITURE_SEATS$LOGGER.error("[CreateFurnitureSeatsCompat] Failed to set Sable plot position for Create-like seat at {}", pos, t);
        }

        if (!world.addFreshEntity(seat)) {
            cir.setReturnValue(ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION);
            return;
        }

        player.startRiding(seat, true);
        try {
            if (createfurnitureseats$setPlotPosition != null) {
                createfurnitureseats$setPlotPosition.invoke(player, logicalSeatPos);
            }
        } catch (Throwable t) {
            CREATE_FURNITURE_SEATS$LOGGER.error("[CreateFurnitureSeatsCompat] Failed to assign rider plotPosition for Create-like Sable seat at {}", pos, t);
        }
        cir.setReturnValue(ItemInteractionResult.SUCCESS);
    }
}
