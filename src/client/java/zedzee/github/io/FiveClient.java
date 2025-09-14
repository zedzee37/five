package zedzee.github.io;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.world.World;
import zedzee.github.io.blockentity.FiveCoreBlockEntity;
import zedzee.github.io.networking.FiveOpenCoreScreenPayload;
import zedzee.github.io.networking.KeyBindPressedPayload;
import zedzee.github.io.screen.FiveCoreBlockScreen;

public class FiveClient implements ClientModInitializer {

	@Override
	public void onInitializeClient() {
		FiveKeyBinds.init();

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			if (FiveKeyBinds.openCacheKeyBinding.isPressed()) {
				ClientPlayNetworking.send(new KeyBindPressedPayload());
			}
		});

		PayloadTypeRegistry.playS2C().register(FiveOpenCoreScreenPayload.ID, FiveOpenCoreScreenPayload.CODEC);

		ClientPlayNetworking.registerGlobalReceiver(FiveOpenCoreScreenPayload.ID, (
				payload, context) -> {
			World world = context.player().getWorld();
			if (!(world.getBlockEntity(payload.fiveCoreBlockPos()) instanceof FiveCoreBlockEntity fiveCoreBlockEntity)) {
				return;
			}

			if (payload.teamName() != null && !payload.teamName().isEmpty()) {
				fiveCoreBlockEntity.setTeam(context.client().getServer().getScoreboard().getTeam(payload.teamName()));
			}

			context.client().setScreen(new FiveCoreBlockScreen(fiveCoreBlockEntity));
		});
	}
}