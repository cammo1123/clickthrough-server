package dev.cammo1123.clickthrough.gametest.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import dev.cammo1123.clickthrough.gametest.ClickThroughGameTests;

//? if >=1.21.11 {
import java.util.function.BiConsumer;
import java.util.function.Consumer;

import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.BuiltinTestFunctions;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;

@Mixin(BuiltinTestFunctions.class)
public class TestRegistrationMixin {
	@Inject(method = "load", at = @At("TAIL"))
	private void clickthroughTest$register(BiConsumer<ResourceKey<Consumer<GameTestHelper>>, Consumer<GameTestHelper>> output, CallbackInfo ci) {
		ClickThroughGameTests.TESTS.forEach((name, test) -> output.accept(ResourceKey.create(Registries.TEST_FUNCTION, Identifier.fromNamespaceAndPath("clickthrough_test", name)), test));
	}
}
//?} else {
/*import java.util.Collection;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Shadow;

import net.minecraft.gametest.framework.GameTestRegistry;
import net.minecraft.gametest.framework.TestFunction;
import net.minecraft.world.level.block.Rotation;

@Mixin(GameTestRegistry.class)
public class TestRegistrationMixin {
	@Shadow
	@Final
	private static Collection<TestFunction> TEST_FUNCTIONS;

	@Inject(method = "<clinit>", at = @At("TAIL"))
	private static void clickthroughTest$register(CallbackInfo ci) {
		ClickThroughGameTests.TESTS.forEach((name, test) -> TEST_FUNCTIONS.add(new TestFunction("clickthrough_test", "clickthrough_test:" + name, "clickthrough_test:empty", Rotation.NONE, 20, 0, true, false, 1, 1, true, test)));
	}
}
*///?}
