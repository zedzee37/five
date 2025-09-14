package zedzee.github.io;

import net.fabricmc.api.ModInitializer;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerChunkEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerWorldEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.Team;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;
import net.minecraft.world.WorldEvents;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import zedzee.github.io.attachment.FiveAttachmentTypes;
import zedzee.github.io.block.FiveBlockRegistry;
import zedzee.github.io.blockentity.FiveBlockEntityRegistry;
import zedzee.github.io.blockentity.FiveCoreBlockEntity;
import zedzee.github.io.event.FiveItemEvent;
import zedzee.github.io.networking.CoreScreenPayload;
import zedzee.github.io.networking.FiveOpenCoreScreenPayload;
import zedzee.github.io.networking.KeyBindPressedPayload;

public class Five implements ModInitializer {
	public static final String MOD_ID = "five";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		ServerTickEvents.END_SERVER_TICK.register(FiveItemEvent::onEndTick);
		PayloadTypeRegistry.playC2S().register(KeyBindPressedPayload.ID, KeyBindPressedPayload.CODEC);
		PayloadTypeRegistry.playC2S().register(CoreScreenPayload.ID, CoreScreenPayload.CODEC);

		FiveAttachmentTypes.init();

		ServerPlayNetworking.registerGlobalReceiver(KeyBindPressedPayload.ID, (payload, context) -> {
			PlayerEntity player = context.player();
			CacheInventory inv = CacheInventory.getCache(player);
			inv.openInventory(player);
		});

		ServerPlayNetworking.registerGlobalReceiver(CoreScreenPayload.ID, (payload, context) -> {
			World world = context.server().getWorld(payload.worldKey());

			BlockEntity blockEntity = world.getBlockEntity(payload.pos());
			if (!(blockEntity instanceof FiveCoreBlockEntity coreBlock)) {
				return;
			}

			Team team = context.server().getScoreboard().getTeam(payload.teamName());
			coreBlock.setTeam(team);
		});

		FiveWeightsLoader.register();
		FiveBlockRegistry.init();
		FiveBlockEntityRegistry.init();
	}

	public static Identifier identifier(String path) {
		return Identifier.of(MOD_ID, path);
	}
}