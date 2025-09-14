package zedzee.github.io.blockentity;

import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.Team;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.ArrayList;

public class FiveCoreBlockEntity extends BlockEntity {
    public static ArrayList<FiveCoreBlockEntity> uninitializedCoreBlocks = new ArrayList<>();

    private String teamName = "";
    private Team team;

    public FiveCoreBlockEntity(BlockPos pos, BlockState state) {
        super(FiveBlockEntityRegistry.FIVE_CORE_BLOCK_ENTITY, pos, state);
    }

    public static void tick(World world, BlockPos blockPos, BlockState blockState, FiveCoreBlockEntity entity) {
        if (entity.team == null && world.getServer() != null) {
            entity.team = world.getServer().getScoreboard().getTeam(entity.teamName);
        }
    }

    public String getTeamName() {
        return teamName;
    }

    public Team getTeam() {
        return team;
    }

    public void setTeam(Team team) {
        this.team = team;
        markDirty();
    }

    @Override
    protected void writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registryLookup) {
        if (this.team == null) {
            nbt.putString("team", "");
        } else {
            nbt.putString("team", this.team.getName());
        }
        super.writeNbt(nbt, registryLookup);
    }

    @Override
    protected void readNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registryLookup) {
        super.readNbt(nbt, registryLookup);

        teamName = nbt.getString("team");

        World wrld = getWorld();
        if (wrld == null) {
            uninitializedCoreBlocks.add(this);
            return;
        }

        MinecraftServer server = wrld.getServer();
        if (server == null) {
            uninitializedCoreBlocks.add(this);
            return;
        }

        Scoreboard scoreboard = server.getScoreboard();
        if (scoreboard == null) {
            return;
        }

        this.team = scoreboard.getTeam(teamName);
    }

    @Override
    public NbtCompound toInitialChunkDataNbt(RegistryWrapper.WrapperLookup registryLookup) {
        return createNbt(registryLookup);
    }


}
