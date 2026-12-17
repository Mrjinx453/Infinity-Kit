package uk.infinitesummergaming.infinitykit;

import java.util.function.Consumer;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

/** Repair-and-upgrade toolbox: not consumed in the crafting grid. */
public final class ToolboxItem extends Item {
    public ToolboxItem(Properties properties) {
        super(properties);
    }

    @Override
    @Deprecated
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay display,
                                Consumer<Component> builder, TooltipFlag flag) {
        builder.accept(Component.translatable("item.infinitykit.repair_toolbox.use")
                .withStyle(ChatFormatting.GOLD));
        {
            builder.accept(Component.translatable("item.infinitykit.repair_toolbox.repair")
                    .withStyle(ChatFormatting.GRAY));
            builder.accept(Component.translatable("item.infinitykit.repair_toolbox.upgrade")
                    .withStyle(ChatFormatting.GRAY));
            builder.accept(Component.translatable("item.infinitykit.repair_toolbox.shield")
                    .withStyle(ChatFormatting.GRAY));
            builder.accept(Component.translatable("item.infinitykit.repair_toolbox.smithing")
                    .withStyle(ChatFormatting.GRAY));
            builder.accept(Component.translatable("item.infinitykit.repair_toolbox.gold")
                    .withStyle(ChatFormatting.GRAY));
        }
    }
}
