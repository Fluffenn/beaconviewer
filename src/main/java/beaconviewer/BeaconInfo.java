package beaconviewer;

import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;

public record BeaconInfo(BlockPos pos, int tier, double radius, AABB box) {
}