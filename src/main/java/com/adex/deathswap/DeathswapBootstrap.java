package com.adex.deathswap;

import com.adex.deathswap.command.CommandManager;
import com.adex.deathswap.config.SettingsManager;
import io.papermc.paper.datapack.DatapackRegistrar;
import io.papermc.paper.plugin.bootstrap.BootstrapContext;
import io.papermc.paper.plugin.bootstrap.PluginBootstrap;
import io.papermc.paper.plugin.lifecycle.event.registrar.RegistrarEvent;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;

@SuppressWarnings("UnstableApiUsage")
public class DeathswapBootstrap implements PluginBootstrap {

    @Override
    public void bootstrap(BootstrapContext context) {
        context.getLifecycleManager().registerEventHandler(LifecycleEvents.COMMANDS,
                event -> CommandManager.register(event.registrar(), SettingsManager::getInstance));

        context.getLifecycleManager().registerEventHandler(LifecycleEvents.DATAPACK_DISCOVERY, this::discoverDatapacks);
    }

    private void discoverDatapacks(RegistrarEvent<DatapackRegistrar> event) {
        try {
            @SuppressWarnings("DataFlowIssue")
            final URI uri = this.getClass().getResource("/deathswap_datapack").toURI();
            event.registrar().discoverPack(uri, "provided");
        } catch (URISyntaxException | IOException | NullPointerException e) {
            throw new RuntimeException(e);
        }
    }
}
