package dev.example.createfurnitureseats.mixin;

import com.mojang.datafixers.util.Pair;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.Map;

@Mixin(targets = "com.berksire.furniture.core.util.GeneralUtil")
public interface GeneralUtilAccessor {
    @Accessor("CHAIRS")
    static Map<ResourceLocation, Map<BlockPos, Pair<Entity, BlockPos>>> createfurnitureseats$getChairs() {
        throw new AssertionError();
    }
}
