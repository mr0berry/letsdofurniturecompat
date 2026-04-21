package dev.example.createfurnitureseats.mixin;

import com.berksire.furniture.core.entity.ChairEntity;
import com.mojang.logging.LogUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Position;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import org.slf4j.Logger;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

@Mixin(targets = "com.berksire.furniture.core.util.GeneralUtil")
public abstract class GeneralUtilBlockLdfChairMixin {
    @Unique
    private static final Logger CREATE_FURNITURE_SEATS$LOGGER = LogUtils.getLogger();
    @Unique
    private static boolean createfurnitureseats$reflectionInitialized = false;
    @Unique
    private static Field createfurnitureseats$sableHelperField;
    @Unique
    private static Method createfurnitureseats$getContainingPosition;

    @Unique
    private static void createfurnitureseats$initReflection() {
        if (createfurnitureseats$reflectionInitialized) {
            return;
        }
        createfurnitureseats$reflectionInitialized = true;
        try {
            Class<?> sableClass = Class.forName("dev.ryanhcode.sable.Sable");
            Class<?> helperClass = Class.forName("dev.ryanhcode.sable.ActiveSableCompanion");
            createfurnitureseats$sableHelperField = sableClass.getField("HELPER");
            createfurnitureseats$getContainingPosition = helperClass.getMethod("getContaining", Level.class, Position.class);
        } catch (Throwable t) {
        }
    }

    @Unique
    private static boolean createfurnitureseats$isCustomSeat(Level world, BlockPos pos) {
        ResourceLocation id = BuiltInRegistries.BLOCK.getKey(world.getBlockState(pos).getBlock());
        if (id == null || !"furniture".equals(id.getNamespace())) {
            return false;
        }
        String path = id.getPath();
        return path.endsWith("_desk_chair") || path.endsWith("_bench") || path.startsWith("pouffe_") || path.startsWith("sofa_");
    }

    @Unique
    private static boolean createfurnitureseats$isOnSableSublevel(Level world, BlockPos pos) {
        try {
            if (createfurnitureseats$sableHelperField == null || createfurnitureseats$getContainingPosition == null) {
                return false;
            }
            Object helper = createfurnitureseats$sableHelperField.get(null);
            Object subLevel = createfurnitureseats$getContainingPosition.invoke(helper, world, pos.getCenter());
            return subLevel != null;
        } catch (Throwable t) {
            CREATE_FURNITURE_SEATS$LOGGER.error("[CreateFurnitureSeatsCompat] Failed to detect Sable sublevel while blocking LDF chair at {}", pos, t);
            return false;
        }
    }

    @Inject(
        method = "addChairEntity(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lcom/berksire/furniture/core/entity/ChairEntity;Lnet/minecraft/core/BlockPos;)Z",
        at = @At("HEAD"),
        cancellable = true
    )
    private static void createfurnitureseats$blockLdfChairOnSable(Level world, BlockPos blockPos, ChairEntity entity, BlockPos playerPos, CallbackInfoReturnable<Boolean> cir) {
        createfurnitureseats$initReflection();
        if (world == null || world.isClientSide()) {
            return;
        }
        if (!createfurnitureseats$isCustomSeat(world, blockPos)) {
            return;
        }
        if (!createfurnitureseats$isOnSableSublevel(world, blockPos)) {
            return;
        }
        cir.setReturnValue(false);
    }
}
