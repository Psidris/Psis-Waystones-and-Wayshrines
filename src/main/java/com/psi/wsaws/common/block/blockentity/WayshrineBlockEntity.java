package com.psi.wsaws.common.block.blockentity;

import com.psi.wsaws.common.block.BlockInit;
import com.psi.wsaws.common.util.WayshrineNetworkData;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.DistanceManager;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import java.util.*;
import java.util.stream.Collectors;

public class WayshrineBlockEntity extends BlockEntity {

    public static UUID networkID = UUID.randomUUID();
    public static Map<BlockState, Integer> structure = Map.of(
            BlockInit.RESONANCE_CRYSTAL_BLOCK.get().getStateDefinition().any(), 20
    );
    public Map<UUID, WayshrineNetworkData.WayshrineEntry> sisterShrines = new HashMap<>();

    private boolean enabled = false;

    public WayshrineBlockEntity(BlockPos pos, BlockState blockState) {
        super(BlockEntityInit.WAYSHRINE_BLOCK_ENTITY.get(), pos, blockState);
    }

    @Override
    public void onLoad() {
        if(!getLevel().isClientSide){
            WayshrineNetworkData data = WayshrineNetworkData.get((ServerLevel) getLevel());
            data.register(networkID, new WayshrineNetworkData.WayshrineEntry("Unnamed", getBlockPos()));

            Map<UUID, Double> sisters = new HashMap<>();
            for(var entry : data.getEntries().entrySet()){
                if(entry.getKey().equals(this.getNetworkID())) continue;
                BlockPos entryPos = entry.getValue().pos();
                sisters.put(entry.getKey(), Math.sqrt((entryPos.getX() - worldPosition.getX())^2 + (entryPos.getZ() - worldPosition.getZ())^2));
            }
            sisters = sisters.entrySet()
                    .stream()
                    .sorted(Map.Entry.comparingByValue())
                    .collect(Collectors.toMap(
                            Map.Entry::getKey,
                            Map.Entry::getValue,
                            (oldValue, newValue) -> oldValue,
                            LinkedHashMap::new
                    ));
        }
    }

    public UUID getNetworkID() {
        return networkID;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public boolean setEnabled(boolean enabled) {
        this.enabled = enabled;
        return enabled;
    }

    public boolean validateWayshrine(){
        boolean valid = false;

        List<BlockState> blocks = level.getBlockStates(new AABB(-5, -2, -5, 5, 5, 5)).toList();

        Map<BlockState, Integer> counts = new HashMap<>();

        for(BlockState block : blocks){
            counts.put(block, counts.getOrDefault(block, 0) + 1);
        }

        for(var entry : structure.entrySet()){
            if(counts.getOrDefault(entry.getKey(), 0) > entry.getValue()){
                valid = true;
            }
        }

        return valid;
    }

    private static boolean isNearPlayer(Level level, BlockPos pos) {
        return level.hasNearbyAlivePlayer(
                (double)pos.getX() + 0.5, (double)pos.getY() + 0.5, (double)pos.getZ() + 0.5, 5.0
        );
    }
    public static void clientTick(Level level, BlockPos pos, BlockState state, WayshrineBlockEntity blockEntity) {
        if (!isNearPlayer(level, pos)) { //when no player is near
        } else { //if player is within range
            for (Player player : level.getEntitiesOfClass(Player.class, new AABB(pos).inflate(5, 1, 5))){
                //WSaWS.LOGGER.debug("applying effects to {}", player.getName());

            }
        }
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, WayshrineBlockEntity blockEntity) {
        if(!level.isClientSide()){
            if (isNearPlayer((ServerLevel) level, pos)) { //if player is within range
                //WSaWS.LOGGER.debug("player in range");

                for (Player player : level.getEntitiesOfClass(Player.class, new AABB(pos).inflate(5, 1, 5))){
                    //WSaWS.LOGGER.debug("applying effects to {}", player.getName());

                }
            }
        }
    }
}
