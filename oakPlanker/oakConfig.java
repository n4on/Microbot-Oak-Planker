package net.runelite.client.plugins.microbot.oakPlanker;

import net.runelite.client.config.*;

@ConfigGroup("oakPlanker")
@ConfigInformation(
        "• This plugin will cut oak trees and craft planks at the sawmill<br />" +
        "• Ensure you have logs in the bank, an axe & enough GP for sawmill costs <br />" +
        "• Please start the bot inside the woodcutting guild <br />"
)
public interface oakConfig extends Config {

    @ConfigSection(
            name = "General settings",
            description = "Configure general plugin settings.",
            position = 0
    )
    String generalSection = "general";

    @ConfigSection(
            name = "Developer settings",
            description = "Configure Developer plugin settings.",
            position = 1
    )
    String developerSection = "developer";


    @ConfigItem(
            keyName = "Axe",
            name = "Axe",
            description = "The axe you want to use.",
            position = 0,
            section = generalSection
    )
    default oakAxes getAxe() { return oakAxes.BRONZE; }


    @ConfigItem(
            keyName = "override",
            name = "Override state",
            description = "If you want to override the bot's state.",
            position = 0,
            section = developerSection
    )
    default boolean overrideState() { return false; }

    @ConfigItem(
            keyName = "state",
            name = "Select state",
            description = "Custom set the bots state",
            position = 1,
            section = developerSection
    )
    default oakState getState() { return oakState.BANKING; }
}