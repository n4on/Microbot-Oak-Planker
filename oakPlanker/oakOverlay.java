package net.runelite.client.plugins.microbot.oakPlanker;

import net.runelite.client.plugins.microbot.Microbot;
import net.runelite.client.plugins.microbot.util.misc.TimeUtils;
import net.runelite.client.ui.overlay.OverlayPanel;
import net.runelite.client.ui.overlay.OverlayPosition;
import net.runelite.client.ui.overlay.components.LineComponent;
import net.runelite.client.ui.overlay.components.TitleComponent;

import javax.inject.Inject;
import java.awt.*;
import java.time.Instant;

public class oakOverlay extends OverlayPanel {
    private final oakPlugin plugin;

    @Inject
    oakOverlay(oakPlugin plugin) {
        super(plugin);
        this.plugin = plugin;
        setPosition(OverlayPosition.TOP_LEFT);
        setNaughty();
    }

    @Override
    public Dimension render(Graphics2D graphics) {
        try {
            panelComponent.setPreferredSize(new Dimension(200, 300));
            panelComponent.getChildren().add(TitleComponent.builder()
                    .text("Oak Planker V" + oakScript.version)
                    .color(Color.RED)
                    .build());

            panelComponent.getChildren().add(LineComponent.builder().build());

            panelComponent.getChildren().add(LineComponent.builder()
                    .left("State:")
                    .right(" " + oakScript.state)
                    .build());

            panelComponent.getChildren().add(LineComponent.builder().build());

            panelComponent.getChildren().add(LineComponent.builder()
                    .left("Run time:")
                    .right(TimeUtils.getFormattedDurationBetween(plugin.getStartTime(), Instant.now()))
                    .build());

            panelComponent.getChildren().add(LineComponent.builder()
                    .left("Planks made:")
                    .right(" " + oakScript.planksMade)
                    .build());

        } catch (Exception ex) {
            System.out.println(ex.getMessage());
        }

        return super.render(graphics);
    }
}