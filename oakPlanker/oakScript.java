package net.runelite.client.plugins.microbot.oakPlanker;

import net.runelite.api.GameObject;
import net.runelite.api.coords.WorldPoint;
import net.runelite.client.plugins.microbot.Microbot;
import net.runelite.client.plugins.microbot.Script;
import net.runelite.client.plugins.microbot.util.antiban.Rs2Antiban;
import net.runelite.client.plugins.microbot.util.antiban.Rs2AntibanSettings;
import net.runelite.client.plugins.microbot.util.bank.Rs2Bank;
import net.runelite.client.plugins.microbot.util.bank.enums.BankLocation;
import net.runelite.client.plugins.microbot.util.combat.Rs2Combat;
import net.runelite.client.plugins.microbot.util.depositbox.Rs2DepositBox;
import net.runelite.client.plugins.microbot.util.dialogues.Rs2Dialogue;
import net.runelite.client.plugins.microbot.util.equipment.Rs2Equipment;
import net.runelite.client.plugins.microbot.util.gameobject.Rs2GameObject;
import net.runelite.client.plugins.microbot.util.inventory.Rs2Inventory;
import net.runelite.client.plugins.microbot.util.npc.Rs2Npc;
import net.runelite.client.plugins.microbot.util.player.Rs2Player;
import net.runelite.client.plugins.microbot.util.walker.Rs2Walker;
import net.runelite.client.plugins.microbot.util.woodcutting.Rs2Woodcutting;

import java.util.concurrent.TimeUnit;

public class oakScript extends Script {

    public static final String version = "1.0.0";
    static oakState state = oakState.BANKING;
    public static int planksMade;

    public boolean run(oakConfig config) {
        initialPlayerLocation = null;
        Rs2Antiban.resetAntibanSettings();
        Rs2Antiban.antibanSetupTemplates.applyWoodcuttingSetup();
        Rs2AntibanSettings.simulateMistakes = true;
        Rs2AntibanSettings.takeMicroBreaks = true;
        Rs2AntibanSettings.microBreakDurationLow = 1;
        Rs2AntibanSettings.microBreakDurationHigh = 2;
        Rs2AntibanSettings.microBreakChance = 0.05;
        Rs2AntibanSettings.actionCooldownChance = 0.50;


        if (config.overrideState()) {
            state = config.getState();
        }

        mainScheduledFuture = scheduledExecutorService.scheduleWithFixedDelay(() -> {
            try {
                if (!super.run()) return;
                if (!Microbot.isLoggedIn()) return;
                if (Rs2AntibanSettings.actionCooldownActive) return;
                if (initialPlayerLocation == null) {
                    initialPlayerLocation = Rs2Player.getWorldLocation();
                }

                switch (state) {
                    case BANKING:
                        handleBanking(config);
                        break;

                    case GOING_TO_OAK:
                        handleGoingToOak();
                        break;

                    case CUTTING_OAK:
                        handleCutting();
                        break;

                    case MAKING_PLANKS:
                        handleMakingPlanks();
                        break;

                    case DEPOSITING:
                        handleDepositing();
                        break;
                }

            } catch (Exception ex) {
                Microbot.log(ex.getMessage());
            }


        }, 0, 600, TimeUnit.MILLISECONDS);
        return true;
    }

    @Override
    public void shutdown(){
        Rs2Antiban.resetAntibanSettings();
        super.shutdown();
    }

    public void handleBanking(oakConfig config) {

        if (Rs2Equipment.isWearing("axe", false)) {
            if (Rs2Inventory.hasItem("coins")) {
                state = oakState.GOING_TO_OAK;
                return;
            }

            Microbot.log("You don't have coins! Getting them.");
        }

        Microbot.log("You don't have an axe! Getting it.");

        Rs2Bank.walkToBankAndUseBank(BankLocation.WOODCUTTING_GUILD);

        if (Rs2Bank.isOpen()) {
            if (!config.getAxe().hasRequiredLevel()) {
                Microbot.log("You do not have the required woodcutting level to use this axe, please select another one.");
                shutdown();
            }

            if (!config.getAxe().hasRequiredLevelToEquip()) {
                Microbot.log("You don't have the level to equip this axe, just withdrawing.");

                if (!Rs2Bank.withdrawItem(config.getAxe().getName())) {
                    Microbot.log("You don't have this axe in your bank.");
                    shutdown();
                }

            } else {

                if (!Rs2Bank.withdrawAndEquip(config.getAxe().getName())) {
                    Microbot.log("You don't have this axe in your bank.");
                    shutdown();
                }
            }

            if (!Rs2Bank.withdrawAll("Coins")) {
                Microbot.log("You don't have any coins in your bank.");
                shutdown();
            }

            Rs2Bank.closeBank();

            state = oakState.GOING_TO_OAK;
        }
    }

    public void handleGoingToOak() {
        Rs2Walker.walkNextTo(Rs2GameObject.getGameObject(new WorldPoint(1617, 3509, 0)));

        state = oakState.CUTTING_OAK;
    }

    public void handleCutting() {
        if (Rs2Inventory.isFull()) {
            Rs2Antiban.takeMicroBreakByChance();

            state = oakState.MAKING_PLANKS;
            return;
        }

        if (Rs2Woodcutting.isWearingAxeWithSpecialAttack()) {
            Rs2Combat.setSpecState(true, 1000);
        }

        GameObject tree = Rs2GameObject.getGameObject("Oak tree", Rs2Player.getWorldLocation(), 10); // was using -- new WorldPoint(1619, 3511, 0)

        if (tree != null) {
            if (Rs2GameObject.interact(tree, "Chop down")) {
                Rs2Player.waitForAnimation();
                Rs2Antiban.actionCooldown();
            }
        }
    }

    public void handleMakingPlanks() {
        if (!Rs2Inventory.hasItem("Oak plank") && !Rs2Player.isMoving()) {

            if (!Rs2Dialogue.hasCombinationDialogue()) {
                Rs2Npc.interact(3101, "Buy-plank");
            }

            Rs2Dialogue.sleepUntilHasCombinationDialogue();

            Rs2Dialogue.clickCombinationOption("Oak - 250gp");

        } else {
            if (Rs2Inventory.hasItem("Oak plank")) {
                planksMade += Rs2Inventory.count("Oak plank");

                state = oakState.DEPOSITING;
            }
        }
    }

    public void handleDepositing() {
        if (Rs2Inventory.isFull()) {

            Rs2Walker.walkTo(new WorldPoint(1649, 3498, 0)); // deposit box location

            Rs2GameObject.interact(26254, "Deposit");

            if (Rs2DepositBox.isOpen()) {
                Rs2DepositBox.depositAll("Oak plank");
                Rs2Inventory.waitForInventoryChanges(1800);
            }
            Rs2DepositBox.closeDepositBox();
            sleepUntil(() -> !Rs2DepositBox.isOpen());

            if (!Rs2Inventory.hasItem("Oak plank")) {
                Rs2Walker.walkTo(new WorldPoint(1617, 3509, 0)); // oak tree location
            }

        } else {
            if (!Rs2Inventory.hasItem("Oak plank") && !Rs2DepositBox.isOpen()) {
                Rs2Antiban.takeMicroBreakByChance();

                state = oakState.CUTTING_OAK;
            }
        }
    }
}













