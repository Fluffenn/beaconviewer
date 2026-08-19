package beaconviewer;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import net.fabricmc.loader.api.FabricLoader;

public class ModConfig {
	private static final Logger LOGGER = LoggerFactory.getLogger(BeaconViewer.MOD_ID);
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static Path configPath;

	private static final ModConfig INSTANCE = new ModConfig();

	private boolean linesEnabled = true;
	private int colorRed = 0;
	private int colorGreen = 255;
	private int colorBlue = 0;
	private boolean xrayEnabled = true;
	private boolean wireframeEnabled = false;

	private ModConfig() {
	}

	public static ModConfig get() {
		return INSTANCE;
	}

	public static void load() {
		configPath = FabricLoader.getInstance().getConfigDir().resolve(BeaconViewer.MOD_ID + ".json");
		if (!Files.exists(configPath)) {
			save();
			return;
		}

		try {
			JsonObject object = JsonParser.parseString(Files.readString(configPath)).getAsJsonObject();
			if (object.has("linesEnabled")) {
				INSTANCE.linesEnabled = object.get("linesEnabled").getAsBoolean();
			} else if (object.has("scanEnabled")) {
				INSTANCE.linesEnabled = object.get("scanEnabled").getAsBoolean();
			}

			if (object.has("colorRed")) {
				INSTANCE.colorRed = clampChannel(object.get("colorRed").getAsInt());
			}

			if (object.has("colorGreen")) {
				INSTANCE.colorGreen = clampChannel(object.get("colorGreen").getAsInt());
			}

			if (object.has("colorBlue")) {
				INSTANCE.colorBlue = clampChannel(object.get("colorBlue").getAsInt());
			}

			if (object.has("xrayEnabled")) {
				INSTANCE.xrayEnabled = object.get("xrayEnabled").getAsBoolean();
			}

			if (object.has("wireframeEnabled")) {
				INSTANCE.wireframeEnabled = object.get("wireframeEnabled").getAsBoolean();
			}
		} catch (Exception exception) {
			LOGGER.error("Failed to load Beacon Viewer config, using defaults", exception);
		}
	}

	public static void save() {
		JsonObject object = new JsonObject();
		object.addProperty("linesEnabled", INSTANCE.linesEnabled);
		object.addProperty("colorRed", INSTANCE.colorRed);
		object.addProperty("colorGreen", INSTANCE.colorGreen);
		object.addProperty("colorBlue", INSTANCE.colorBlue);
		object.addProperty("xrayEnabled", INSTANCE.xrayEnabled);
		object.addProperty("wireframeEnabled", INSTANCE.wireframeEnabled);

		try {
			if (configPath == null) {
				configPath = FabricLoader.getInstance().getConfigDir().resolve(BeaconViewer.MOD_ID + ".json");
			}

			Files.createDirectories(configPath.getParent());
			Files.writeString(configPath, GSON.toJson(object));
		} catch (IOException exception) {
			LOGGER.error("Failed to save Beacon Viewer config", exception);
		}
	}

	private static int clampChannel(int value) {
		return Math.max(0, Math.min(255, value));
	}

	public boolean isLinesEnabled() {
		return this.linesEnabled;
	}

	public void setLinesEnabled(boolean linesEnabled) {
		this.linesEnabled = linesEnabled;
	}

	public int getColorRed() {
		return this.colorRed;
	}

	public void setColorRed(int colorRed) {
		this.colorRed = clampChannel(colorRed);
	}

	public int getColorGreen() {
		return this.colorGreen;
	}

	public void setColorGreen(int colorGreen) {
		this.colorGreen = clampChannel(colorGreen);
	}

	public int getColorBlue() {
		return this.colorBlue;
	}

	public void setColorBlue(int colorBlue) {
		this.colorBlue = clampChannel(colorBlue);
	}

	public boolean isXrayEnabled() {
		return this.xrayEnabled;
	}

	public void setXrayEnabled(boolean xrayEnabled) {
		this.xrayEnabled = xrayEnabled;
	}

	public boolean isWireframeEnabled() {
		return this.wireframeEnabled;
	}

	public void setWireframeEnabled(boolean wireframeEnabled) {
		this.wireframeEnabled = wireframeEnabled;
	}
}