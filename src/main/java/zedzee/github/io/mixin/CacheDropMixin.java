package zedzee.github.io.mixin;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.GameRules;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import zedzee.github.io.CacheInventory;

@Mixin(PlayerEntity.class)
public class CacheDropMixin {
    @Inject(method = "dropInventory", at = @At("HEAD"))
    public void dropCache(ServerWorld world, CallbackInfo ci) {
        if (!world.getGameRules().getBoolean(GameRules.KEEP_INVENTORY)) {
            PlayerEntity player = (PlayerEntity) (Object) this;
            CacheInventory cache = CacheInventory.getCache(player);

            for (ItemStack itemStack : cache.getItems()) {
                if (!itemStack.isEmpty()) {
                    player.dropItem(itemStack, true, false);
                }
            }

            cache.clear();
        }
    }
}
