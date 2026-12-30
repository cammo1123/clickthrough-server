package dev.cammo1123.clickthrough.fabric;

import dev.cammo1123.clickthrough.ClickThroughServer;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.loader.api.FabricLoader;
//? if <26.1
//import net.minecraft.world.InteractionResult;

public class ClickThroughServerFabric implements ModInitializer {
	private ClickThroughServer clickThroughServer;

	@Override
	public void onInitialize() {
		clickThroughServer = ClickThroughServer.init(FabricLoader.getInstance().getConfigDir());

		UseBlockCallback.EVENT.register(clickThroughServer::onUseBlock);
		//? if >=26.1 {
		UseEntityCallback.EVENT.register((player, level, hand, entity, hitResult) -> clickThroughServer.onUseEntity(player, level, hand, entity));
		//?} else {
		/*// Each click arrives twice, first with a hit result and then without one.
		UseEntityCallback.EVENT.register((player, level, hand, entity, hitResult) -> hitResult == null ? clickThroughServer.onUseEntity(player, level, hand, entity) : InteractionResult.PASS);
		*///?}
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> clickThroughServer.registerCommand(dispatcher));
	}
}
