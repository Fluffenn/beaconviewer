package beaconviewer;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.network.chat.Component;

@Environment(EnvType.CLIENT)
public class BeaconViewerClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		ModConfig.load();

		WorldRenderEvents.BEFORE_DEBUG_RENDER.register(BeaconRenderer::render);

		ClientCommandRegistrationCallback.EVENT.register(BeaconViewerClient::registerCommands);
	}

	private static void registerCommands(CommandDispatcher<FabricClientCommandSource> dispatcher, CommandBuildContext registryAccess) {
		dispatcher.register(ClientCommandManager.literal("beaconviewer")
			.then(ClientCommandManager.literal("on")
				.executes(context -> setLines(context, true)))
			.then(ClientCommandManager.literal("off")
				.executes(context -> setLines(context, false)))
			.then(ClientCommandManager.literal("linescolor")
				.then(ClientCommandManager.argument("red", IntegerArgumentType.integer(0, 255))
					.then(ClientCommandManager.argument("green", IntegerArgumentType.integer(0, 255))
						.then(ClientCommandManager.argument("blue", IntegerArgumentType.integer(0, 255))
							.executes(context -> setColor(
								context,
								IntegerArgumentType.getInteger(context, "red"),
								IntegerArgumentType.getInteger(context, "green"),
								IntegerArgumentType.getInteger(context, "blue")
							))
						)
					)
				)
			)
			.then(ClientCommandManager.literal("xraylines")
				.then(ClientCommandManager.literal("on")
					.executes(context -> setXray(context, true)))
				.then(ClientCommandManager.literal("off")
					.executes(context -> setXray(context, false)))
			)
			.then(ClientCommandManager.literal("addwireframe")
				.then(ClientCommandManager.literal("on")
					.executes(context -> setWireframe(context, true)))
				.then(ClientCommandManager.literal("off")
					.executes(context -> setWireframe(context, false)))
			)
		);
	}

	private static int setLines(CommandContext<FabricClientCommandSource> context, boolean enabled) {
		ModConfig.get().setLinesEnabled(enabled);
		ModConfig.save();
		context.getSource().sendFeedback(Component.literal(enabled ? "Beacon lines enabled." : "Beacon lines disabled."));
		return 1;
	}

	private static int setColor(CommandContext<FabricClientCommandSource> context, int red, int green, int blue) {
		ModConfig config = ModConfig.get();
		config.setColorRed(red);
		config.setColorGreen(green);
		config.setColorBlue(blue);
		ModConfig.save();
		context.getSource().sendFeedback(Component.literal("Beacon lines color set to RGB(" + red + ", " + green + ", " + blue + ")."));
		return 1;
	}

	private static int setXray(CommandContext<FabricClientCommandSource> context, boolean enabled) {
		ModConfig.get().setXrayEnabled(enabled);
		ModConfig.save();
		context.getSource().sendFeedback(Component.literal(enabled ? "X-ray lines enabled." : "X-ray lines disabled, only directly visible parts will show."));
		return 1;
	}

	private static int setWireframe(CommandContext<FabricClientCommandSource> context, boolean enabled) {
		ModConfig.get().setWireframeEnabled(enabled);
		ModConfig.save();
		context.getSource().sendFeedback(Component.literal(enabled ? "Wireframe grid enabled." : "Wireframe grid disabled."));
		return 1;
	}
}