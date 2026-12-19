package net.scruffy.dermicraft.item.custom;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.scruffy.dermicraft.module.WardProtection;

import java.util.List;

/**
 * A Ward Module. It does nothing itself (the host reads the {@code ward_module} data map); this only lists, in the tooltip, the
 * protections the data map says it grants, so a module with several (the Environmental Ward) needs no special name or text.
 */
public class WardModuleItem extends Item {

    public WardModuleItem(Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        List<WardProtection> granted = WardProtection.getGranted(stack);
        if (granted.isEmpty()) return;
        tooltip.add(Component.translatable("tooltip.dermicraft.ward_module.protects").withStyle(ChatFormatting.GRAY));
        for (WardProtection protection : granted) {
            tooltip.add(Component.literal("  ").append(protection.getDisplayName()).withStyle(ChatFormatting.DARK_AQUA));
        }
    }
}
