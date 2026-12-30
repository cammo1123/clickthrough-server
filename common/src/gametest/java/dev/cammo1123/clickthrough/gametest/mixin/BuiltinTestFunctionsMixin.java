package dev.cammo1123.clickthrough.gametest.mixin;

import java.util.function.BiConsumer;
import java.util.function.Consumer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import dev.cammo1123.clickthrough.gametest.ClickThroughGameTests;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.BuiltinTestFunctions;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;

@Mixin(BuiltinTestFunctions.class)
public class BuiltinTestFunctionsMixin {
	@Inject(method = "load", at = @At("TAIL"))
	private void clickthroughTest$register(BiConsumer<ResourceKey<Consumer<GameTestHelper>>, Consumer<GameTestHelper>> output, CallbackInfo ci) {
		ClickThroughGameTests.TESTS.forEach((name, test) -> output.accept(ResourceKey.create(Registries.TEST_FUNCTION, Identifier.fromNamespaceAndPath("clickthrough_test", name)), test));
	}
}
