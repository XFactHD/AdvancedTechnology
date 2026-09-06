package io.github.xfacthd.advtech.common.item;

import io.github.xfacthd.advtech.common.data.tool.Tool;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.level.LevelReader;
import net.neoforged.neoforge.common.ItemAbility;
import org.jspecify.annotations.Nullable;

public class ToolItem extends Item {
    private final Tool tool;

    public ToolItem(Tool tool, Properties properties) {
        super(properties.stacksTo(1));
        this.tool = tool;
    }

    @Override
    public @Nullable ItemStackTemplate getCraftingRemainder(ItemInstance instance) {
        DataComponentPatch components = switch (instance) {
            case ItemStack stack -> stack.getComponentsPatch();
            case ItemStackTemplate template -> template.components();
            default -> DataComponentPatch.EMPTY;
        };
        return new ItemStackTemplate(instance.typeHolder(), instance.count(), components);
    }

    @Override
    public boolean doesSneakBypassUse(ItemStack stack, LevelReader level, BlockPos pos, Player player) {
        return tool.doesSneakBypassUse();
    }

    @Override
    public boolean canPerformAction(ItemInstance stack, ItemAbility itemAbility) {
        return tool.hasAbility(itemAbility);
    }
}
