package dev.cammo1123.clickthrough.quilt.mixin;

import com.mojang.brigadier.CommandDispatcher;
import dev.cammo1123.clickthrough.ClickThroughServer;
import dev.cammo1123.clickthrough.quilt.ClickThroughServerQuilt;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Commands.class)
public class CommandsMixin {
	//? if >=26.4 {
	@Inject(method = "registerVanillaCommands", at = @At(value = "TAIL"))
	private static void clickthrough$onRegisterCommands(CommandDispatcher<CommandSourceStack> dispatcher, Commands.CommandSelection selection, CommandBuildContext context, CallbackInfo ci) {
	//?} else {
	/*@Inject(method = "<init>", at = @At(value = "TAIL"))
	private void clickthrough$onRegisterCommands(Commands.CommandSelection selection, CommandBuildContext context, CallbackInfo ci) {
		CommandDispatcher<CommandSourceStack> dispatcher = ((Commands) (Object) this).getDispatcher();
	*///?}
		ClickThroughServer clickThroughServer = ClickThroughServerQuilt.clickThroughServer;
		if (clickThroughServer != null) {
			clickThroughServer.registerCommand(dispatcher);
		}
	}
}
