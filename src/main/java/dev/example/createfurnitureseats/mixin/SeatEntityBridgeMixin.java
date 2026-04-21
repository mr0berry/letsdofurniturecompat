package dev.example.createfurnitureseats.mixin;

import com.mojang.logging.LogUtils;
import com.simibubi.create.content.contraptions.actors.seat.SeatEntity;
import dev.example.createfurnitureseats.access.SableBridgeSeatAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.lang.reflect.Method;

@Mixin(SeatEntity.class)
public abstract class SeatEntityBridgeMixin implements SableBridgeSeatAccess {
    @Unique
    private static final Logger CREATE_FURNITURE_SEATS$LOGGER = LogUtils.getLogger();
    @Unique
    private boolean createfurnitureseats$bridgeSeat;
    @Unique
    private Vec3 createfurnitureseats$logicalSeatPos;
    @Unique
    private static Method createfurnitureseats$setPlotPositionMethod;

    @Override
    public void createfurnitureseats$setBridgeSeat(boolean value) {
        this.createfurnitureseats$bridgeSeat = value;
    }

    @Override
    public boolean createfurnitureseats$isBridgeSeat() {
        return this.createfurnitureseats$bridgeSeat;
    }

    @Override
    public void createfurnitureseats$setLogicalSeatPos(Vec3 pos) {
        this.createfurnitureseats$logicalSeatPos = pos;
    }

    @Override
    public Vec3 createfurnitureseats$getLogicalSeatPos() {
        return this.createfurnitureseats$logicalSeatPos;
    }

    @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
    private void createfurnitureseats$keepBridgeSeatAlive(CallbackInfo ci) {
        SeatEntity self = (SeatEntity) (Object) this;
        if (!this.createfurnitureseats$bridgeSeat || self.level().isClientSide) {
            return;
        }
        if (self.isVehicle() && createfurnitureseats$isCustomSeat(self)) {
            ci.cancel();
        }
    }

    @Inject(method = "removePassenger", at = @At("TAIL"))
    private void createfurnitureseats$clearPassengerPlotPosition(Entity passenger, CallbackInfo ci) {
        if (!this.createfurnitureseats$bridgeSeat || passenger == null) {
            return;
        }
        try {
            if (createfurnitureseats$setPlotPositionMethod == null) {
                createfurnitureseats$setPlotPositionMethod = passenger.getClass().getMethod("sable$setPlotPosition", Vec3.class);
            }
            createfurnitureseats$setPlotPositionMethod.invoke(passenger, new Object[] { null });
        } catch (NoSuchMethodException ignored) {
        } catch (Throwable t) {
            CREATE_FURNITURE_SEATS$LOGGER.error("[CreateFurnitureSeatsCompat] Failed to clear rider plotPosition after leaving Create-like Sable seat", t);
        }
    }

    @Unique
    private static boolean createfurnitureseats$isCustomSeat(SeatEntity seat) {
        ResourceLocation id = BuiltInRegistries.BLOCK.getKey(seat.level().getBlockState(seat.blockPosition()).getBlock());
        if (id == null || !"furniture".equals(id.getNamespace())) {
            return false;
        }
        String path = id.getPath();
        return path.endsWith("_desk_chair") || path.endsWith("_bench") || path.startsWith("pouffe_") || path.startsWith("sofa_");
    }
}
