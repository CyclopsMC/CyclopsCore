package org.cyclops.cyclopscore.advancement.criterion;

import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.entity.player.PlayerEvent;
import org.cyclops.cyclopscore.RegistryEntriesCommon;

/**
 * @author rubensworks
 */
public class ModItemObtainedTriggerEventHooksForge {

    public ModItemObtainedTriggerEventHooksForge() {
        PlayerEvent.ItemPickupEvent.BUS.addListener(this::onPickup);
        PlayerEvent.ItemCraftedEvent.BUS.addListener(this::onCrafted);
        PlayerEvent.ItemSmeltedEvent.BUS.addListener(this::onSmelted);
    }

    public void onPickup(PlayerEvent.ItemPickupEvent event) {
        if (event.getEntity() != null && event.getEntity() instanceof ServerPlayer) {
            RegistryEntriesCommon.CRITERION_TRIGGER_MOD_ITEM_OBTAINED.value().trigger((ServerPlayer) event.getEntity(),
                    (i) -> i.test((ServerPlayer) event.getEntity(), event.getStack()));
        }
    }

    public void onCrafted(PlayerEvent.ItemCraftedEvent event) {
        if (event.getEntity() != null && event.getEntity() instanceof ServerPlayer) {
            RegistryEntriesCommon.CRITERION_TRIGGER_MOD_ITEM_OBTAINED.value().trigger((ServerPlayer) event.getEntity(),
                    (i) -> i.test((ServerPlayer) event.getEntity(), event.getCrafting()));
        }
    }

    public void onSmelted(PlayerEvent.ItemSmeltedEvent event) {
        if (event.getEntity() != null && event.getEntity() instanceof ServerPlayer) {
            RegistryEntriesCommon.CRITERION_TRIGGER_MOD_ITEM_OBTAINED.value().trigger((ServerPlayer) event.getEntity(),
                    (i) -> i.test((ServerPlayer) event.getEntity(), event.getSmelting()));
        }
    }

}
