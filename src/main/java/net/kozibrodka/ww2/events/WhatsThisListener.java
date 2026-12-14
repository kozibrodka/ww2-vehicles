package net.kozibrodka.ww2.events;

import net.danygames2014.whatsthis.event.BlockProbeInfoProviderRegistryEvent;
import net.danygames2014.whatsthis.event.EntityProbeInfoProviderRegistryEvent;
import net.kozibrodka.ww2.compat.whatsthis.WW2ProbeInfoEntityProvider;
import net.mine_diver.unsafeevents.listener.EventListener;

public class WhatsThisListener {
    @EventListener
    public void registerEntityProbeInfoProviders(EntityProbeInfoProviderRegistryEvent event) {
        event.registerProvider(new WW2ProbeInfoEntityProvider());
    }
}
