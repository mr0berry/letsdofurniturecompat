package dev.example.createfurnitureseats.mixin;

import com.mojang.datafixers.util.Pair;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Iterator;
import java.util.Map;

@Mixin(targets = "com.berksire.furniture.core.entity.ChairEntity")
public abstract class ChairEntityMixin {
    private static final Logger CREATE_FURNITURE_SEATS$LOGGER = LoggerFactory.getLogger("CreateFurnitureSeatsCompat");

    @Inject(method = "remove", at = @At("HEAD"))
    private void createfurnitureseats$removeTrackedChairEntry(Entity.RemovalReason reason, CallbackInfo ci) {
        Entity self = (Entity) (Object) this;
        Level level = self.level();
        if (level == null || level.isClientSide()) {
            return;
        }

        Map<ResourceLocation, Map<BlockPos, Pair<Entity, BlockPos>>> chairs = GeneralUtilAccessor.createfurnitureseats$getChairs();
        if (chairs == null || chairs.isEmpty()) {
            return;
        }

        ResourceLocation dimensionId = level.dimension().location();
        Map<BlockPos, Pair<Entity, BlockPos>> byPos = chairs.get(dimensionId);
        if (byPos == null || byPos.isEmpty()) {
            return;
        }

        int removed = 0;
        Iterator<Map.Entry<BlockPos, Pair<Entity, BlockPos>>> iterator = byPos.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<BlockPos, Pair<Entity, BlockPos>> entry = iterator.next();
            Pair<Entity, BlockPos> pair = entry.getValue();
            if (pair != null && pair.getFirst() == self) {
                iterator.remove();
                removed++;
            }
        }

        if (removed > 0) {
        }
    }
}
