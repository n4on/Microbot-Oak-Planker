package net.runelite.client.plugins.microbot.oakPlanker;

import com.google.inject.Provides;
import lombok.Getter;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.ui.overlay.OverlayManager;

import javax.inject.Inject;
import java.awt.*;
import java.time.Instant;

@PluginDescriptor(
        name = PluginDescriptor.Default + "Oak Planker",
        description = "Cuts oak logs, turns them into planks, banks them.",
        tags = {"woodcutting", "skilling", "planks", "oak", "oak planks"},
        enabledByDefault = false
)
public class oakPlugin extends Plugin {
    @Inject
    private oakConfig config;
    @Provides
    oakConfig provideConfig(ConfigManager configManager) {
        return configManager.getConfig(oakConfig.class);
    }

    @Inject
    private OverlayManager overlayManager;
    @Inject
    private oakOverlay oakOverlay;

    @Inject
    oakScript oakScript;

    @Getter
    public Instant startTime;

    @Override
    protected void  startUp() throws AWTException {
        startTime = Instant.now();
        if (overlayManager != null) {
            overlayManager.add(oakOverlay);
        }
        oakScript.run(config);
    }

    protected void shutDown() {
        oakScript.shutdown();
        overlayManager.remove(oakOverlay);
    }
}