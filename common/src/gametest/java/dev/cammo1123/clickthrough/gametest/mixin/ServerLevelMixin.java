package dev.cammo1123.clickthrough.gametest.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import dev.cammo1123.clickthrough.gametest.Protection;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

@Mixin(ServerLevel.class)
public class ServerLevelMixin {
	@Inject(method = "mayInteract", at = @At("HEAD"), cancellable = true)
	//? if >=1.21.11 {
	private void clickthroughTest$protect(Entity entity, BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
	//?} else
	//private void clickthroughTest$protect(Player player, BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
		if (Protection.SPAWN.contains(pos)) {
			cir.setReturnValue(false);
		}
	}
}
