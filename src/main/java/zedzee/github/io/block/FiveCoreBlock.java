package zedzee.github.io.block;

import com.mojang.serialization.MapCodec;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.block.BlockEntityProvider;
import net.minecraft.block.BlockState;
import net.minecraft.block.BlockWithEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityTicker;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;
import zedzee.github.io.blockentity.FiveBlockEntityRegistry;
import zedzee.github.io.blockentity.FiveCoreBlockEntity;
import zedzee.github.io.networking.FiveOpenCoreScreenPayload;

public class FiveCoreBlock extends BlockWithEntity implements BlockEntityProvider {
    public FiveCoreBlock(Settings settings) {
        super(settings);
    }

    @Override
    protected MapCodec<? extends BlockWithEntity> getCodec() {
        return createCodec(FiveCoreBlock::new);
    }

    @Override
    public @Nullable BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return new FiveCoreBlockEntity(pos, state);
    }

    @Override
    protected ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
        MinecraftServer server = player.getServer();
        BlockEntity blockEntity = world.getBlockEntity(pos);
        if (!(blockEntity instanceof FiveCoreBlockEntity coreBlock)) {
            return super.onUse(state, world, pos, player, hit);
        }
        if (server != null && server.getPermissionLevel(player.getGameProfile()) == 4) {
            player.swingHand(player.getActiveHand());
            ServerPlayNetworking.send((ServerPlayerEntity) player, new FiveOpenCoreScreenPayload(pos, coreBlock.getTeamName()));
        }

        return super.onUse(state, world, pos, player, hit);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(World world, BlockState state, BlockEntityType<T> type) {
        return validateTicker(type, FiveBlockEntityRegistry.FIVE_CORE_BLOCK_ENTITY, FiveCoreBlockEntity::tick);
    }
}
