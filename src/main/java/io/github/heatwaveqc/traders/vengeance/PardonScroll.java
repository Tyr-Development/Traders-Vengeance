package io.github.heatwaveqc.traders.vengeance;

import io.github.heatwaveqc.traders.vengeance.state.TraderBlacklist;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

final class PardonScroll extends Item {
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(TradersVengeance.MOD_ID);
    private static final DeferredItem<PardonScroll> SCROLL = ITEMS.registerItem("pardon_scroll", PardonScroll::new);

    private PardonScroll(Properties properties) {
        super(properties);
    }

    static void register(IEventBus modBus) {
        ITEMS.register(modBus);
        modBus.addListener((BuildCreativeModeTabContentsEvent event) -> {
            if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) event.accept(SCROLL.get());
        });
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player instanceof FakePlayer) return InteractionResultHolder.fail(stack);
        if (level instanceof ServerLevel server) {
            if (!TraderBlacklist.get(server).pardon(player.getUUID())) {
                player.sendSystemMessage(Component.translatable("message.traders_vengeance.no_vendetta"));
                return InteractionResultHolder.fail(stack);
            }
            stack.shrink(1);
            player.sendSystemMessage(Component.translatable("message.traders_vengeance.scroll_used"));
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }
}
