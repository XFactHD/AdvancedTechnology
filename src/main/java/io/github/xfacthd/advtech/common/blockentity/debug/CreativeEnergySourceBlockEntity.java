package io.github.xfacthd.advtech.common.blockentity.debug;

import io.github.xfacthd.advtech.common.ATContent;
import io.github.xfacthd.advtech.common.blockentity.BaseBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.BlockCapabilityCache;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public final class CreativeEnergySourceBlockEntity extends BaseBlockEntity {
    private static final Direction[] DIRECTIONS = Direction.values();

    private final List<BlockCapabilityCache<EnergyHandler, @Nullable Direction>> capabilityCaches = new ArrayList<>();

    public CreativeEnergySourceBlockEntity(BlockPos pos, BlockState state) {
        super(ATContent.BE_TYPE_CREATIVE_ENERGY_SOURCE.value(), pos, state);
    }

    public void tick() {
        for (BlockCapabilityCache<EnergyHandler, @Nullable Direction> cache : capabilityCaches) {
            EnergyHandler capability = cache.getCapability();
            if (capability != null) {
                try (Transaction tx = Transaction.openRoot()) {
                    capability.insert(Integer.MAX_VALUE, tx);
                    tx.commit();
                }
            }
        }
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (level() instanceof ServerLevel level) {
            for (Direction dir : DIRECTIONS) {
                capabilityCaches.add(BlockCapabilityCache.create(Capabilities.Energy.BLOCK, level, worldPosition.relative(dir), dir.getOpposite()));
            }
        }
    }
}
