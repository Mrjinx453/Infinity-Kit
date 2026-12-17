package uk.infinitesummergaming.infinitykit;
import java.util.function.Consumer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
public final class GearItem extends Item {
    public GearItem(Properties p){super(p);}
    @Override public void appendHoverText(ItemStack s, TooltipContext c, TooltipDisplay d,
            Consumer<Component> out, TooltipFlag f){
        out.accept(Component.translatable("item.infinitykit.gear.tooltip"));
        out.accept(Component.translatable("item.infinitykit.gear.leather"));
    }
}
