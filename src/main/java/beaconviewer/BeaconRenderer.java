package beaconviewer;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.gizmos.GizmoProperties;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.util.ARGB;
import net.minecraft.util.Util;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

@Environment(EnvType.CLIENT)
public final class BeaconRenderer {
	private static final long SCAN_INTERVAL_MS = 500L;
	private static final float LINE_WIDTH = 2.0F;
	private static final int WIREFRAME_CELL_SIZE = 5;

	private static List<BeaconInfo> cachedBeacons = List.of();
	private static long lastScanTime;

	private BeaconRenderer() {
	}

	public static void render(WorldRenderContext context) {
		ModConfig config = ModConfig.get();
		if (!config.isLinesEnabled()) {
			cachedBeacons = List.of();
			return;
		}

		Minecraft minecraft = Minecraft.getInstance();
		ClientLevel level = minecraft.level;
		if (level == null || minecraft.player == null) {
			return;
		}

		long now = Util.getMillis();
		if (now - lastScanTime >= SCAN_INTERVAL_MS) {
			lastScanTime = now;
			Vec3 playerPos = minecraft.player.position();
			cachedBeacons = BeaconScanner.scanNearby(level, playerPos);
		}

		if (cachedBeacons.isEmpty()) {
			return;
		}

		int color = ARGB.color(255, config.getColorRed(), config.getColorGreen(), config.getColorBlue());
		boolean xray = config.isXrayEnabled();
		for (BeaconInfo beacon : cachedBeacons) {
			AABB box = beacon.box();
			GizmoProperties border = Gizmos.cuboid(box, GizmoStyle.stroke(color, LINE_WIDTH));
			if (xray) {
				border.setAlwaysOnTop();
			}

			if (config.isWireframeEnabled()) {
				addFaceGrid(box, color, xray, 0, false, 1, 2);
				addFaceGrid(box, color, xray, 0, true, 1, 2);
				addFaceGrid(box, color, xray, 1, false, 0, 2);
				addFaceGrid(box, color, xray, 1, true, 0, 2);
				addFaceGrid(box, color, xray, 2, false, 0, 1);
				addFaceGrid(box, color, xray, 2, true, 0, 1);
			}
		}
	}

	private static void addFaceGrid(AABB box, int color, boolean xray, int constAxis, boolean highSide, int spread1, int spread2) {
		double[] min = new double[] { box.minX, box.minY, box.minZ };
		double[] max = new double[] { box.maxX, box.maxY, box.maxZ };
		double constant = highSide ? max[constAxis] : min[constAxis];

		for (double offset1 = min[spread1] + WIREFRAME_CELL_SIZE; offset1 < max[spread1]; offset1 += WIREFRAME_CELL_SIZE) {
			GizmoProperties line1 = Gizmos.line(
				vec(constAxis, constant, spread1, offset1, spread2, min[spread2]),
				vec(constAxis, constant, spread1, offset1, spread2, max[spread2]),
				color,
				LINE_WIDTH
			);
			if (xray) {
				line1.setAlwaysOnTop();
			}
		}

		for (double offset2 = min[spread2] + WIREFRAME_CELL_SIZE; offset2 < max[spread2]; offset2 += WIREFRAME_CELL_SIZE) {
			GizmoProperties line2 = Gizmos.line(
				vec(constAxis, constant, spread1, min[spread1], spread2, offset2),
				vec(constAxis, constant, spread1, max[spread1], spread2, offset2),
				color,
				LINE_WIDTH
			);
			if (xray) {
				line2.setAlwaysOnTop();
			}
		}
	}

	private static Vec3 vec(int axis, double axisValue, int spread1, double spread1Value, int spread2, double spread2Value) {
		double[] components = new double[3];
		components[axis] = axisValue;
		components[spread1] = spread1Value;
		components[spread2] = spread2Value;
		return new Vec3(components[0], components[1], components[2]);
	}
}