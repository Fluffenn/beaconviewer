package beaconviewer;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class BeaconScanner {
	public static final int SCAN_RADIUS = 64;
	private static final int MAX_TIERS = 4;

	private BeaconScanner() {
	}

	public static List<BeaconInfo> scanNearby(ClientLevel level, Vec3 center) {
		List<BeaconInfo> result = new ArrayList<>();
		int centerChunkX = (int) Math.floor(center.x) >> 4;
		int centerChunkZ = (int) Math.floor(center.z) >> 4;
		int radiusChunks = Math.ceilDiv(SCAN_RADIUS, 16);

		for (int chunkX = centerChunkX - radiusChunks; chunkX <= centerChunkX + radiusChunks; chunkX++) {
			for (int chunkZ = centerChunkZ - radiusChunks; chunkZ <= centerChunkZ + radiusChunks; chunkZ++) {
				ChunkAccess chunk = level.getChunk(chunkX, chunkZ, ChunkStatus.FULL, false);
				if (!(chunk instanceof LevelChunk levelChunk)) {
					continue;
				}

				for (BlockEntity blockEntity : levelChunk.getBlockEntities().values()) {
					if (blockEntity.getType() == BlockEntityType.BEACON) {
						int tier = computeTier(level, blockEntity.getBlockPos());
						if (tier > 0) {
							result.add(createInfo(level, blockEntity.getBlockPos(), tier));
						}
					}
				}
			}
		}

		return result;
	}

	public static int computeTier(ClientLevel level, BlockPos beaconPos) {
		int tier = 0;
		for (int layer = 1; layer <= MAX_TIERS; tier = layer++) {
			int y = beaconPos.getY() - layer;
			if (y < level.getMinY()) {
				break;
			}

			boolean complete = true;
			for (int x = beaconPos.getX() - layer; x <= beaconPos.getX() + layer; x++) {
				for (int z = beaconPos.getZ() - layer; z <= beaconPos.getZ() + layer; z++) {
					if (!level.getBlockState(new BlockPos(x, y, z)).is(BlockTags.BEACON_BASE_BLOCKS)) {
						complete = false;
						break;
					}
				}

				if (!complete) {
					break;
				}
			}

			if (!complete) {
				break;
			}
		}

		return tier;
	}

	public static BeaconInfo createInfo(ClientLevel level, BlockPos beaconPos, int tier) {
		double radius = tier * 10.0 + 10.0;
		double buildLimit = level.getMaxY() + 1;
		AABB box = new AABB(
			beaconPos.getX() - radius,
			beaconPos.getY() - radius,
			beaconPos.getZ() - radius,
			beaconPos.getX() + radius,
			buildLimit + radius,
			beaconPos.getZ() + radius
		);
		return new BeaconInfo(beaconPos, tier, radius, box);
	}
}