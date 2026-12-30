package dev.cammo1123.clickthrough.gametest;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.decoration.GlowItemFrame;
import net.minecraft.world.entity.decoration.HangingEntity;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeverBlock;
import net.minecraft.world.level.block.WallSignBlock;

//? if >=1.21.11 {
import net.minecraft.world.entity.decoration.painting.Painting;
//?} else
//import net.minecraft.world.entity.decoration.Painting;

public final class ClickThroughGameTests {
	public static final Map<String, Consumer<GameTestHelper>> TESTS = new LinkedHashMap<>();

	private static final BlockPos CONTAINER = new BlockPos(0, 1, 0);
	private static final Direction FACING = Direction.NORTH;
	private static final BlockPos FRONT = CONTAINER.relative(FACING);

	static {
		TESTS.put("sign_opens_chest", helper -> withPlayer(helper, player -> {
			placeSignOn(helper, Blocks.CHEST);
			player.clickBlock(FRONT, FACING);
			player.assertOpen(true);
		}));

		TESTS.put("item_frame_opens_chest", helper -> withPlayer(helper, player -> {
			ItemFrame frame = placeFrameOn(helper, Blocks.CHEST);
			player.clickEntity(frame);
			player.assertOpen(true);
		}));

		TESTS.put("ender_chest_opens", helper -> withPlayer(helper, player -> {
			placeSignOn(helper, Blocks.ENDER_CHEST);
			player.clickBlock(FRONT, FACING);
			player.assertOpen(true);
		}));

		TESTS.put("painting_opens_chest_once", helper -> withPlayer(helper, player -> {
			helper.setBlock(CONTAINER, Blocks.CHEST);
			Painting painting = spawn(helper, Painting.create(helper.getLevel(), helper.absolutePos(FRONT), FACING).orElseThrow());
			player.clickEntity(painting);
			player.assertOpen(true);

			AbstractContainerMenu opened = player.menu();
			player.clickEntity(painting, InteractionHand.OFF_HAND);
			helper.assertTrue(player.menu() == opened, "The off-hand click opened the chest again");
		}));

		TESTS.put("off_hand_item_stays_out_of_frame", helper -> withPlayer(helper, player -> {
			ItemFrame frame = placeFrameOn(helper, Blocks.CHEST);
			player.hold(InteractionHand.OFF_HAND, new ItemStack(Items.TORCH));
			player.clickEntity(frame);
			player.clickEntity(frame, InteractionHand.OFF_HAND);
			player.assertOpen(true);
			helper.assertTrue(frame.getItem().isEmpty(), "The off-hand item was put in the frame");
		}));

		TESTS.put("sneaking_keeps_vanilla_behaviour", helper -> withPlayer(helper, player -> {
			placeSignOn(helper, Blocks.CHEST);
			player.sneak();
			player.clickBlock(FRONT, FACING);
			player.assertOpen(false);
		}));

		// The test config sets glow item frames to CLICKTHROUGH_WHEN_SNEAKING.
		TESTS.put("sneaking_mode_works_with_held_item", helper -> withPlayer(helper, player -> {
			helper.setBlock(CONTAINER, Blocks.CHEST);
			GlowItemFrame frame = spawn(helper, new GlowItemFrame(helper.getLevel(), helper.absolutePos(FRONT), FACING));
			frame.setItem(new ItemStack(Items.APPLE));
			player.hold(InteractionHand.MAIN_HAND, new ItemStack(Items.STONE));

			player.clickEntity(frame);
			player.assertOpen(false);

			player.sneak();
			player.clickEntity(frame);
			player.assertOpen(true);
			helper.assertTrue(player.isSneaking(), "The player stopped sneaking");
		}));

		TESTS.put("command_toggles_click_through", helper -> withPlayer(helper, player -> {
			placeSignOn(helper, Blocks.CHEST);
			player.run("clickthrough disable");
			player.clickBlock(FRONT, FACING);
			player.assertOpen(false);

			player.run("clickthrough enable");
			player.clickBlock(FRONT, FACING);
			player.assertOpen(true);
		}));

		TESTS.put("protected_container_stays_closed", helper -> withPlayer(helper, player -> {
			placeSignOn(helper, Blocks.CHEST);
			Protection.SPAWN.add(helper.absolutePos(CONTAINER));
			player.clickBlock(FRONT, FACING);
			player.assertOpen(false);
		}));

		TESTS.put("other_mods_can_deny_container", helper -> withPlayer(helper, player -> {
			placeSignOn(helper, Blocks.CHEST);
			Protection.CLAIMED.add(helper.absolutePos(CONTAINER));
			player.clickBlock(FRONT, FACING);
			player.assertOpen(false);
		}));

		TESTS.put("opening_counts_as_using_the_chest", helper -> withPlayer(helper, player -> {
			placeSignOn(helper, Blocks.CHEST);
			player.clickBlock(FRONT, FACING);
			helper.assertTrue(player.chestsOpened() == 1, "Opening the chest was not counted");
		}));

		TESTS.put("lever_behind_sign_is_not_pulled", helper -> withPlayer(helper, player -> {
			helper.setBlock(CONTAINER, Blocks.LEVER);
			placeSign(helper);
			player.clickBlock(FRONT, FACING);
			player.assertOpen(false);
			helper.assertFalse(helper.getBlockState(CONTAINER).getValue(LeverBlock.POWERED), "The lever was pulled");
		}));
	}

	private ClickThroughGameTests() {
	}

	private static void withPlayer(GameTestHelper helper, Consumer<TestPlayer> test) {
		// Tests are walled in with barriers, which would block paintings and frames.
		helper.setBlock(FRONT, Blocks.AIR);
		TestPlayer player = TestPlayer.join(helper, FRONT.relative(FACING));
		try {
			test.accept(player);
		} finally {
			player.leave();
		}
		helper.succeed();
	}

	private static void placeSignOn(GameTestHelper helper, Block container) {
		helper.setBlock(CONTAINER, container);
		placeSign(helper);
	}

	private static void placeSign(GameTestHelper helper) {
		helper.setBlock(FRONT, Blocks.OAK_WALL_SIGN.defaultBlockState().setValue(WallSignBlock.FACING, FACING));
	}

	private static ItemFrame placeFrameOn(GameTestHelper helper, Block container) {
		helper.setBlock(CONTAINER, container);
		return spawn(helper, new ItemFrame(helper.getLevel(), helper.absolutePos(FRONT), FACING));
	}

	private static <T extends HangingEntity> T spawn(GameTestHelper helper, T entity) {
		helper.getLevel().addFreshEntity(entity);
		return entity;
	}
}
