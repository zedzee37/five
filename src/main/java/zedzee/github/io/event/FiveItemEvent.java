package zedzee.github.io.event;


import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import zedzee.github.io.CacheInventory;
import zedzee.github.io.FiveWeightsLoader;

public class FiveItemEvent {
    private static int tick = 0;

    public static void onEndTick(MinecraftServer minecraftServer) {
        int time = 100;

        if (tick < time) {
            tick++;
            return;
        }

        tick = 0;
        for (ServerPlayerEntity player : minecraftServer.getPlayerManager().getPlayerList()) {
            ItemStack itemStack = FiveWeightsLoader.pickRandomItem();
            if (itemStack != null) {
                CacheInventory cache = CacheInventory.getCache(player);
                cache.add(itemStack);
            }
        }
    }
}
