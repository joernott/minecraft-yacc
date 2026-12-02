package de.joernott.yacc.gametest;

import de.joernott.yacc.Yacc;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;

/**
 * Registers the GameTests: NeoForge finds this class by its annotation, Fabric by the entry point
 * {@code fabric-gametest} (sprint 14).
 */
//? if neoforge {
@net.neoforged.neoforge.gametest.GameTestHolder(Yacc.MOD_ID)
@net.neoforged.neoforge.gametest.PrefixGameTestTemplate(false)
//?}
public class YaccGameTests {
    /** The empty structure of the tests: NeoForge adds the namespace of the mod, Fabric doesn't. */
    //? if neoforge {
    private static final String EMPTY = "empty";
    //?} else {
    /*private static final String EMPTY = Yacc.MOD_ID + ":empty";
    *///?}

    @GameTest(template = EMPTY)
    public static void modIsInitialized(GameTestHelper helper) {
        SmokeTests.modIsInitialized(helper);
    }

    @GameTest(template = EMPTY)
    public static void fullBlocksAreAllowedAsSkins(GameTestHelper helper) {
        SkinTests.fullBlocksAreAllowedAsSkins(helper);
    }

    @GameTest(template = EMPTY)
    public static void configurationChangesTheAllowedSkins(GameTestHelper helper) {
        SkinTests.configurationChangesTheAllowedSkins(helper);
    }

    @GameTest(template = EMPTY)
    public static void rightClickWithABlockAppliesTheSkinOfTheFace(GameTestHelper helper) {
        SkinTests.rightClickWithABlockAppliesTheSkinOfTheFace(helper);
    }

    @GameTest(template = EMPTY)
    public static void slotsTurnWithTheBlock(GameTestHelper helper) {
        SkinTests.slotsTurnWithTheBlock(helper);
    }

    @GameTest(template = EMPTY)
    public static void texturesAndBlocksRotate(GameTestHelper helper) {
        SkinTests.texturesAndBlocksRotate(helper);
    }

    @GameTest(template = EMPTY)
    public static void wrenchesRotate(GameTestHelper helper) {
        SkinTests.wrenchesRotate(helper);
    }

    @GameTest(template = EMPTY)
    public static void brokenBlockDropsItsSkins(GameTestHelper helper) {
        SkinTests.brokenBlockDropsItsSkins(helper);
    }

    @GameTest(template = EMPTY)
    public static void dialogOnlyAcceptsAllowedSkins(GameTestHelper helper) {
        SkinTests.dialogOnlyAcceptsAllowedSkins(helper);
    }

    @GameTest(template = EMPTY)
    public static void skinsAreSaved(GameTestHelper helper) {
        SkinTests.skinsAreSaved(helper);
    }

    @GameTest(template = EMPTY)
    public static void glowingSkinsEmitLight(GameTestHelper helper) {
        SkinTests.glowingSkinsEmitLight(helper);
    }

    @GameTest(template = EMPTY)
    public static void alloyAndWrenchRecipesExist(GameTestHelper helper) {
        SkinTests.alloyAndWrenchRecipesExist(helper);
    }

    @GameTest(template = EMPTY)
    public static void configConditionFollowsTheConfiguration(GameTestHelper helper) {
        var original = Yacc.config();
        try {
            var config = de.joernott.yacc.core.config.YaccConfig.defaults();
            config.read(new java.io.StringReader("enableWrench=false\n"));
            Yacc.useConfig(config);
            helper.assertFalse(
                    Yacc.configEnabled("enableWrench"),
                    "enableWrench=false");
            helper.assertTrue(
                    Yacc.configEnabled("enableStoneAlloy"),
                    "enableStoneAlloy");
            helper.assertFalse(
                    Yacc.configEnabled("maxDoorSize"),
                    "not a boolean option");
        } catch (java.io.IOException e) {
            throw new java.io.UncheckedIOException(e);
        } finally {
            Yacc.useConfig(original);
        }
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void outerCornersFormLikeStairs(GameTestHelper helper) {
        RoofTests.outerCornersFormLikeStairs(helper);
    }

    @GameTest(template = EMPTY)
    public static void innerCornersFormLikeStairs(GameTestHelper helper) {
        RoofTests.innerCornersFormLikeStairs(helper);
    }

    @GameTest(template = EMPTY)
    public static void roofsOfDifferentHalvesDontJoin(GameTestHelper helper) {
        RoofTests.roofsOfDifferentHalvesDontJoin(helper);
    }

    @GameTest(template = EMPTY)
    public static void aRoofInARowStaysStraight(GameTestHelper helper) {
        RoofTests.aRoofInARowStaysStraight(helper);
    }

    @GameTest(template = EMPTY)
    public static void shapeFollowsFacingAndHalf(GameTestHelper helper) {
        RoofTests.shapeFollowsFacingAndHalf(helper);
    }

    @GameTest(template = EMPTY)
    public static void roofsCanBeWaterlogged(GameTestHelper helper) {
        RoofTests.roofsCanBeWaterlogged(helper);
    }

    @GameTest(template = EMPTY)
    public static void theSlopeOfARoofTakesTheSlopeSkin(GameTestHelper helper) {
        RoofTests.theSlopeOfARoofTakesTheSlopeSkin(helper);
    }

    @GameTest(template = EMPTY)
    public static void roofRecipesExist(GameTestHelper helper) {
        RoofTests.roofRecipesExist(helper);
    }

    @GameTest(template = EMPTY)
    public static void windowRoofHasAGlassSkin(GameTestHelper helper) {
        RoofTests.windowRoofHasAGlassSkin(helper);
    }

    @GameTest(template = EMPTY)
    public static void aGlowingUndersideLightsTheSpaceBelow(GameTestHelper helper) {
        RoofTests.aGlowingUndersideLightsTheSpaceBelow(helper);
    }

    @GameTest(template = EMPTY)
    public static void lightFallsThroughTheWindow(GameTestHelper helper) {
        RoofTests.lightFallsThroughTheWindow(helper);
    }

    @GameTest(template = EMPTY)
    public static void windowRoofsJoinRoofsButStayStraight(GameTestHelper helper) {
        RoofTests.windowRoofsJoinRoofsButStayStraight(helper);
    }

    @GameTest(template = EMPTY)
    public static void ridgeFollowsTheRoofsBelow(GameTestHelper helper) {
        TopRoofTests.ridgeFollowsTheRoofsBelow(helper);
    }

    @GameTest(template = EMPTY)
    public static void pyramidOnFourRoofs(GameTestHelper helper) {
        TopRoofTests.pyramidOnFourRoofs(helper);
    }

    @GameTest(template = EMPTY)
    public static void roofsFacingAwayDontLeadUp(GameTestHelper helper) {
        TopRoofTests.roofsFacingAwayDontLeadUp(helper);
    }

    @GameTest(template = EMPTY)
    public static void upsideDownCapFollowsTheRoofsAbove(GameTestHelper helper) {
        TopRoofTests.upsideDownCapFollowsTheRoofsAbove(helper);
    }

    @GameTest(template = EMPTY)
    public static void innerCornersLeadUpOnBothSides(GameTestHelper helper) {
        TopRoofTests.innerCornersLeadUpOnBothSides(helper);
    }

    @GameTest(template = EMPTY)
    public static void diagonalInnerCornerMakesALowCorner(GameTestHelper helper) {
        TopRoofTests.diagonalInnerCornerMakesALowCorner(helper);
    }

    @GameTest(template = EMPTY)
    public static void capOnOneSidedRoofHasARidge(GameTestHelper helper) {
        TopRoofTests.capOnOneSidedRoofHasARidge(helper);
    }

    @GameTest(template = EMPTY)
    public static void capCornerWithoutOuterRoofs(GameTestHelper helper) {
        TopRoofTests.capCornerWithoutOuterRoofs(helper);
    }

    @GameTest(template = EMPTY)
    public static void steepHalvesFormCornersWithTheirOwnHalf(GameTestHelper helper) {
        SteepRoofTests.steepHalvesFormCornersWithTheirOwnHalf(helper);
    }

    @GameTest(template = EMPTY)
    public static void theUpperHalfTakesTheFacingOfTheLowerHalf(GameTestHelper helper) {
        SteepRoofTests.theUpperHalfTakesTheFacingOfTheLowerHalf(helper);
    }

    @GameTest(template = EMPTY)
    public static void steepCapIsAFullBlockHigh(GameTestHelper helper) {
        SteepRoofTests.steepCapIsAFullBlockHigh(helper);
    }

    @GameTest(template = EMPTY)
    public static void theUpperHalfTakesTheFacingOfTheLowerHalfNextToIt(GameTestHelper helper) {
        WideRoofTests.theUpperHalfTakesTheFacingOfTheLowerHalfNextToIt(helper);
    }

    @GameTest(template = EMPTY)
    public static void outerCornersOfBothRings(GameTestHelper helper) {
        WideRoofTests.outerCornersOfBothRings(helper);
    }

    @GameTest(template = EMPTY)
    public static void wideCapBetweenLowerHalvesIsRaised(GameTestHelper helper) {
        WideRoofTests.wideCapBetweenLowerHalvesIsRaised(helper);
    }

    @GameTest(template = EMPTY)
    public static void wideCapAboveUpperHalves(GameTestHelper helper) {
        WideRoofTests.wideCapAboveUpperHalves(helper);
    }

    @GameTest(template = EMPTY)
    public static void eavesPartsFormMixedCorners(GameTestHelper helper) {
        MixedCornerTests.eavesPartsFormMixedCorners(helper);
    }

    @GameTest(template = EMPTY)
    public static void upperHalvesFormNoMixedCorners(GameTestHelper helper) {
        MixedCornerTests.upperHalvesFormNoMixedCorners(helper);
    }

    @GameTest(template = EMPTY)
    public static void aWindowRoofLeadsToAMixedCorner(GameTestHelper helper) {
        MixedCornerTests.aWindowRoofLeadsToAMixedCorner(helper);
    }

    @GameTest(template = EMPTY)
    public static void shingledAndPlainRoofsFormCorners(GameTestHelper helper) {
        ShingleTests.shingledAndPlainRoofsFormCorners(helper);
    }

    @GameTest(template = EMPTY)
    public static void shingledCapFollowsTheRoofsBelow(GameTestHelper helper) {
        ShingleTests.shingledCapFollowsTheRoofsBelow(helper);
    }

    @GameTest(template = EMPTY)
    public static void shinglesStandOutOfTheSlope(GameTestHelper helper) {
        ShingleTests.shinglesStandOutOfTheSlope(helper);
    }

    @GameTest(template = EMPTY)
    public static void creativePlayersGetTheReplacedSkinBack(GameTestHelper helper) {
        SkinTests.creativePlayersGetTheReplacedSkinBack(helper);
    }

    @GameTest(template = EMPTY)
    public static void clearSkinsHideNothing(GameTestHelper helper) {
        SkinTests.clearSkinsHideNothing(helper);
    }

    @GameTest(template = EMPTY)
    public static void extensionsInLineWithTheHingeShowItsKnuckles(GameTestHelper helper) {
        DoorTests.extensionsInLineWithTheHingeShowItsKnuckles(helper);
    }

    @GameTest(template = EMPTY)
    public static void redstoneReachesConnectedFilterBlocks(GameTestHelper helper) {
        FilterTests.redstoneReachesConnectedFilterBlocks(helper);
    }

    @GameTest(template = EMPTY)
    public static void extensionsNeedAHinge(GameTestHelper helper) {
        DoorTests.extensionsNeedAHinge(helper);
    }

    @GameTest(template = EMPTY)
    public static void extensionsJoinNeighbouringDoorBlocks(GameTestHelper helper) {
        DoorTests.extensionsJoinNeighbouringDoorBlocks(helper);
    }

    @GameTest(template = EMPTY)
    public static void hehHasTwoHinges(GameTestHelper helper) {
        DoorTests.hehHasTwoHinges(helper);
    }

    @GameTest(template = EMPTY)
    public static void invalidHingesAreRefused(GameTestHelper helper) {
        DoorTests.invalidHingesAreRefused(helper);
    }

    @GameTest(template = EMPTY)
    public static void breakingHinges(GameTestHelper helper) {
        DoorTests.breakingHinges(helper);
    }

    @GameTest(template = EMPTY)
    public static void joiningAndSplittingDoors(GameTestHelper helper) {
        DoorTests.joiningAndSplittingDoors(helper);
    }

    @GameTest(template = EMPTY)
    public static void turningTheWholeDoor(GameTestHelper helper) {
        DoorTests.turningTheWholeDoor(helper);
    }

    @GameTest(template = EMPTY)
    public static void openingAndClosingByHand(GameTestHelper helper) {
        DoorTests.openingAndClosingByHand(helper);
    }

    @GameTest(template = EMPTY)
    public static void blockedDoorsStayClosed(GameTestHelper helper) {
        DoorTests.blockedDoorsStayClosed(helper);
    }

    @GameTest(template = EMPTY)
    public static void irregularDoorsOpenInsideWalls(GameTestHelper helper) {
        DoorTests.irregularDoorsOpenInsideWalls(helper);
    }

    @GameTest(template = EMPTY)
    public static void redstoneOpensAndCloses(GameTestHelper helper) {
        DoorTests.redstoneOpensAndCloses(helper);
    }

    @GameTest(template = EMPTY)
    public static void hehSplitsTheMiddleBlock(GameTestHelper helper) {
        DoorTests.hehSplitsTheMiddleBlock(helper);
    }

    @GameTest(template = EMPTY)
    public static void garageDoorsSwingUp(GameTestHelper helper) {
        DoorTests.garageDoorsSwingUp(helper);
    }

    @GameTest(template = EMPTY)
    public static void doorSlotsAcceptDoorSkins(GameTestHelper helper) {
        DoorTests.doorSlotsAcceptDoorSkins(helper);
    }

    @GameTest(template = EMPTY)
    public static void doorSkinsShowTheUpperHalfAbove(GameTestHelper helper) {
        DoorTests.doorSkinsShowTheUpperHalfAbove(helper);
    }

    @GameTest(template = EMPTY)
    public static void onlyBabyCowsPass(GameTestHelper helper) {
        FilterTests.onlyBabyCowsPass(helper);
    }

    @GameTest(template = EMPTY)
    public static void onlyBabyZombiesAreStopped(GameTestHelper helper) {
        FilterTests.onlyBabyZombiesAreStopped(helper);
    }

    @GameTest(template = EMPTY)
    public static void kindsOfEntities(GameTestHelper helper) {
        FilterTests.kindsOfEntities(helper);
    }

    @GameTest(template = EMPTY)
    public static void mobsSeeASolidBlock(GameTestHelper helper) {
        FilterTests.mobsSeeASolidBlock(helper);
    }

    @GameTest(template = EMPTY)
    public static void redstoneInvertsTheFilter(GameTestHelper helper) {
        FilterTests.redstoneInvertsTheFilter(helper);
    }

    @GameTest(template = EMPTY)
    public static void onlyTheOwnerMayEdit(GameTestHelper helper) {
        FilterTests.onlyTheOwnerMayEdit(helper);
    }

    @GameTest(template = EMPTY)
    public static void connectedBlocksTogether(GameTestHelper helper) {
        FilterTests.connectedBlocksTogether(helper);
    }

    @GameTest(template = EMPTY)
    public static void lightLikeTheSkin(GameTestHelper helper) {
        FilterTests.lightLikeTheSkin(helper);
    }

    /**
     * The version in the code is the version of the jar. The active Stonecutter node compiles from {@code src}, where
     * the version only changes with "Refresh active project"; release 0.1.0 nearly logged 0.0.1 (task 9.4).
     */
    @GameTest(template = EMPTY)
    public static void versionInTheCodeIsTheModVersion(GameTestHelper helper) {
        String loaded = de.joernott.yacc.platform.Platform.INSTANCE.modVersion(Yacc.MOD_ID);
        helper.assertTrue(
                loaded.equals(Yacc.VERSION),
                "Yacc.VERSION is " + Yacc.VERSION + ", the mod is " + loaded + ": run the Gradle task \"Refresh active project\"");
        helper.succeed();
    }
}
