package net.runelite.client.plugins.microbot.oakPlanker;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.runelite.api.Skill;
import net.runelite.client.plugins.microbot.util.player.Rs2Player;

@Getter
@RequiredArgsConstructor
public enum oakAxes {
    CRYSTAL("Crystal axe", 71, 70),
    DRAGON("Dragon axe", 61, 60),
    RUNE("Rune axe", 41, 40),
    ADAMANT("Adamant axe", 31, 30),
    MITHRIL("Mithril axe", 21, 20),
    BLACK("Black axe", 11, 10),
    STEEL("Steel axe", 6, 5),
    IRON("Iron axe", 1, 1),
    BRONZE("Bronze axe", 1, 1);

    private final String name;
    private final int levelToUse;
    private final int levelToEquip;

    @Override
    public String toString() {
        return name;
    }

    public boolean hasRequiredLevel() {
        return Rs2Player.getSkillRequirement(Skill.WOODCUTTING, this.levelToUse);
    }

    public boolean hasRequiredLevelToEquip() {
        return Rs2Player.getSkillRequirement(Skill.ATTACK, this.levelToEquip);
    }
}
