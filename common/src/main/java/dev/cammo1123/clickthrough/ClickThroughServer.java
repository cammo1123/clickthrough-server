package dev.cammo1123.clickthrough;

import java.nio.file.Path;
import java.util.Locale;
import java.util.Optional;

import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.logging.LogUtils;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.HangingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.EnderChestBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

public final class ClickThroughServer {
	public static final Logger LOGGER = LogUtils.getLogger();

	private final ClickThroughConfig config;
	private final PlayerPreferences preferences;

	private ClickThroughServer(Path configDir) {
		this.config = ClickThroughConfig.load(configDir);
		this.preferences = new PlayerPreferences(configDir);

		if (LOGGER.isInfoEnabled()) {
			LOGGER.info("ClickThrough Server initialized ({})", listModes());
		}
	}

	public static ClickThroughServer init(Path configDir) {
		return new ClickThroughServer(configDir);
	}

	private String listModes() {
		StringBuilder modes = new StringBuilder();
		for (ClickType type : ClickType.values()) {
			if (!modes.isEmpty()) {
				modes.append(", ");
			}

			modes.append(type.name().toLowerCase(Locale.ROOT));
			modes.append('=');
			modes.append(config.modeFor(type));
		}
		return modes.toString();
	}

	private InteractionResult handle(Player player, Level level, InteractionHand hand, Optional<ClickTarget> target) {
		ServerPlayer serverPlayer = serverPlayerOrNull(player, level);
		if (serverPlayer == null || target.isEmpty()) {
			return InteractionResult.PASS;
		}

		ClickTarget clickTarget = target.get();
		if (!config.modeFor(clickTarget.type()).shouldClickThrough(player.isSecondaryUseActive()) || !preferences.isEnabledFor(player.getUUID())) {
			return InteractionResult.PASS;
		}

		return openContainerBehind(serverPlayer, hand, clickTarget);
	}

	public InteractionResult onUseBlock(Player player, Level level, InteractionHand hand, BlockHitResult hitResult) {
		BlockPos pos = hitResult.getBlockPos();
		return handle(player, level, hand, clickTarget(pos, level.getBlockState(pos)));
	}

	public InteractionResult onUseEntity(Player player, Level level, InteractionHand hand, Entity entity) {
		return handle(player, level, hand, clickTarget(entity));
	}

	public void registerCommand(CommandDispatcher<CommandSourceStack> dispatcher) {
		ClickThroughCommand.register(dispatcher, preferences);
	}

	@Nullable
	private static ServerPlayer serverPlayerOrNull(Player player, Level level) {
		if (level.isClientSide() || !(player instanceof ServerPlayer serverPlayer) || serverPlayer.isSpectator()) {
			return null;
		}
		return serverPlayer;
	}

	/**
	 * Maps a clicked block
	 */
	private Optional<ClickTarget> clickTarget(BlockPos pos, BlockState state) {
		if (!state.hasProperty(BlockStateProperties.HORIZONTAL_FACING)) {
			return Optional.empty();
		}

		return ClickType.ofBlock(state).map(type -> new ClickTarget(type, state.getValue(BlockStateProperties.HORIZONTAL_FACING), pos));
	}

	/**
	 * Maps a clicked entity
	 */
	private Optional<ClickTarget> clickTarget(Entity entity) {
		if (!(entity instanceof HangingEntity hangingEntity)) {
			return Optional.empty();
		}

		return ClickType.ofEntity(entity).map(type -> new ClickTarget(type, hangingEntity.getDirection(), hangingEntity.blockPosition()));
	}

	private static InteractionResult openContainerBehind(ServerPlayer player, InteractionHand hand, ClickTarget target) {
		ServerLevel level = (ServerLevel) player.level();
		BlockPos behindPos = target.frontPos().relative(target.facing().getOpposite());

		if (!isContainer(level, behindPos) || !level.mayInteract(player, behindPos)) {
			return InteractionResult.PASS;
		}

		// Clients also click with the off hand when the main hand does nothing on their side.
		if (hand == InteractionHand.OFF_HAND) {
			return InteractionResult.CONSUME;
		}

		return useContainer(player, level, new BlockHitResult(Vec3.atCenterOf(behindPos), target.facing(), behindPos, false));
	}

	private static boolean isContainer(Level level, BlockPos pos) {
		BlockState state = level.getBlockState(pos);
		return state.getBlock() instanceof EnderChestBlock || state.getMenuProvider(level, pos) != null;
	}

	private static InteractionResult useContainer(ServerPlayer player, ServerLevel level, BlockHitResult hitResult) {
		// Sneaking with an item in hand skips the block, which would break CLICKTHROUGH_WHEN_SNEAKING.
		boolean sneaking = player.isShiftKeyDown();
		player.setShiftKeyDown(false);

		try {
			// Goes through the game mode so other mods, such as claim protection, can deny it.
			InteractionResult result = player.gameMode.useItemOn(player, level, ItemStack.EMPTY, InteractionHand.MAIN_HAND, hitResult);
			return result.consumesAction() ? InteractionResult.SUCCESS : InteractionResult.PASS;
		} finally {
			player.setShiftKeyDown(sneaking);
		}
	}

	private record ClickTarget(ClickType type, Direction facing, BlockPos frontPos) {
	}
}
