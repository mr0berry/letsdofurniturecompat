package dev.example.createfurnitureseats;

import com.mojang.logging.LogUtils;
import com.simibubi.create.api.behaviour.interaction.MovingInteractionBehaviour;
import com.simibubi.create.api.behaviour.movement.MovementBehaviour;
import com.simibubi.create.content.contraptions.actors.seat.SeatInteractionBehaviour;
import com.simibubi.create.content.contraptions.actors.seat.SeatMovementBehaviour;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import org.slf4j.Logger;

@Mod(CreateFurnitureSeatsCompat.MOD_ID)
public final class CreateFurnitureSeatsCompat {
    public static final String MOD_ID = "createfurnitureseats";
    private static final Logger LOGGER = LogUtils.getLogger();

    private static final String[] BLOCK_IDS = new String[] {
        "furniture:oak_desk_chair",
        "furniture:spruce_desk_chair",
        "furniture:birch_desk_chair",
        "furniture:jungle_desk_chair",
        "furniture:acacia_desk_chair",
        "furniture:dark_oak_desk_chair",
        "furniture:mangrove_desk_chair",
        "furniture:cherry_desk_chair",

        "furniture:oak_bench",
        "furniture:spruce_bench",
        "furniture:birch_bench",
        "furniture:jungle_bench",
        "furniture:acacia_bench",
        "furniture:dark_oak_bench",
        "furniture:mangrove_bench",
        "furniture:cherry_bench",

        "furniture:pouffe_white",
        "furniture:pouffe_light_gray",
        "furniture:pouffe_gray",
        "furniture:pouffe_black",
        "furniture:pouffe_red",
        "furniture:pouffe_orange",
        "furniture:pouffe_yellow",
        "furniture:pouffe_lime",
        "furniture:pouffe_green",
        "furniture:pouffe_cyan",
        "furniture:pouffe_light_blue",
        "furniture:pouffe_blue",
        "furniture:pouffe_purple",
        "furniture:pouffe_magenta",
        "furniture:pouffe_pink",
        "furniture:pouffe_brown",

        "furniture:sofa_white",
        "furniture:sofa_light_gray",
        "furniture:sofa_gray",
        "furniture:sofa_black",
        "furniture:sofa_red",
        "furniture:sofa_orange",
        "furniture:sofa_yellow",
        "furniture:sofa_lime",
        "furniture:sofa_green",
        "furniture:sofa_cyan",
        "furniture:sofa_light_blue",
        "furniture:sofa_blue",
        "furniture:sofa_purple",
        "furniture:sofa_magenta",
        "furniture:sofa_pink",
        "furniture:sofa_brown"
    };

    public CreateFurnitureSeatsCompat(IEventBus modEventBus) {
        modEventBus.addListener(this::commonSetup);
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            if (!ModList.get().isLoaded("create")) {
                LOGGER.error("[CreateFurnitureSeatsCompat] Create is not loaded");
                return;
            }

            SeatMovementBehaviour movementBehaviour = new SeatMovementBehaviour();
            SeatInteractionBehaviour interactionBehaviour = new SeatInteractionBehaviour();

            int ok = 0;
            for (String id : BLOCK_IDS) {
                ResourceLocation rl = ResourceLocation.tryParse(id);
                if (rl == null || !BuiltInRegistries.BLOCK.containsKey(rl)) {
                    LOGGER.error("[CreateFurnitureSeatsCompat] Missing block {}", id);
                    continue;
                }

                Block block = BuiltInRegistries.BLOCK.get(rl);

                MovementBehaviour.REGISTRY.register(block, movementBehaviour);
                MovingInteractionBehaviour.REGISTRY.register(block, interactionBehaviour);

                ok++;
            }

        });
    }
}
