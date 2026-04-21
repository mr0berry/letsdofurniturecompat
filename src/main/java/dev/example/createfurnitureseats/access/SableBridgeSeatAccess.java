package dev.example.createfurnitureseats.access;

import net.minecraft.world.phys.Vec3;

public interface SableBridgeSeatAccess {
    void createfurnitureseats$setBridgeSeat(boolean value);
    boolean createfurnitureseats$isBridgeSeat();
    void createfurnitureseats$setLogicalSeatPos(Vec3 pos);
    Vec3 createfurnitureseats$getLogicalSeatPos();
}
