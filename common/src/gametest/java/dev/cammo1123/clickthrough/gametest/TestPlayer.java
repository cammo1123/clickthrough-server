package dev.cammo1123.clickthrough.gametest;

import dev.cammo1123.clickthrough.gametest.mixin.ServerGamePacketListenerImplAccessor;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.protocol.game.ServerboundInteractPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerLoadedPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemOnPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** Clicks by sending packets, because each loader hooks a different step of handling them. */
record TestPlayer(GameTestHelper helper, ServerPlayer player) {
	static TestPlayer join(GameTestHelper helper, BlockPos pos) {
		ServerPlayer player = helper.makeMockServerPlayerInLevel();
		Vec3 position = Vec3.atBottomCenterOf(helper.absolutePos(pos));
		player.connection.teleport(position.x, position.y, position.z, 0, 0);
		// Clicks are ignored until the client confirms the teleport and has loaded.
		((ServerGamePacketListenerImplAccessor) player.connection).setAwaitingPositionFromClient(null);
		player.connection.handleAcceptPlayerLoad(new ServerboundPlayerLoadedPacket());
		return new TestPlayer(helper, player);
	}

	void leave() {
		helper.getLevel().getServer().getPlayerList().remove(player);
	}

	void clickBlock(BlockPos pos, Direction face) {
		BlockPos absolute = helper.absolutePos(pos);
		BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(absolute), face, absolute, false);
		player.connection.handleUseItemOn(new ServerboundUseItemOnPacket(InteractionHand.MAIN_HAND, hit, 0));
	}

	void clickEntity(Entity entity) {
		clickEntity(entity, InteractionHand.MAIN_HAND);
	}

	void clickEntity(Entity entity, InteractionHand hand) {
		player.connection.handleInteract(new ServerboundInteractPacket(entity.getId(), hand, Vec3.ZERO, player.isShiftKeyDown()));
	}

	void hold(InteractionHand hand, ItemStack stack) {
		player.setItemInHand(hand, stack);
	}

	void sneak() {
		player.setShiftKeyDown(true);
	}

	boolean isSneaking() {
		return player.isShiftKeyDown();
	}

	void run(String command) {
		helper.getLevel().getServer().getCommands().performPrefixedCommand(player.createCommandSourceStack(), command);
	}

	int stat(Identifier stat) {
		return player.getStats().getValue(Stats.CUSTOM.get(stat));
	}

	AbstractContainerMenu menu() {
		return player.containerMenu;
	}

	void assertOpen(boolean open) {
		helper.assertTrue((menu() != player.inventoryMenu) == open, open ? "The container did not open" : "The container opened");
	}
}
