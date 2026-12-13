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
    public void modIsInitialized(GameTestHelper helper) {
        SmokeTests.modIsInitialized(helper);
    }

    @GameTest(template = EMPTY)
    public void fullBlocksAreAllowedAsSkins(GameTestHelper helper) {
        SkinTests.fullBlocksAreAllowedAsSkins(helper);
    }

    @GameTest(template = EMPTY)
    public void configurationChangesTheAllowedSkins(GameTestHelper helper) {
        SkinTests.configurationChangesTheAllowedSkins(helper);
    }

    @GameTest(template = EMPTY)
    public void rightClickWithABlockAppliesTheSkinOfTheFace(GameTestHelper helper) {
        SkinTests.rightClickWithABlockAppliesTheSkinOfTheFace(helper);
    }

    @GameTest(template = EMPTY)
    public void aLinkedBlockShowsTheFirstSkinEverywhere(GameTestHelper helper) {
        SkinTests.aLinkedBlockShowsTheFirstSkinEverywhere(helper);
    }

    @GameTest(template = EMPTY)
    public void linkingGivesTheOtherSkinsBack(GameTestHelper helper) {
        SkinTests.linkingGivesTheOtherSkinsBack(helper);
    }

    @GameTest(template = EMPTY)
    public void blocksOfOlderVersionsKeepTheirLook(GameTestHelper helper) {
        SkinTests.blocksOfOlderVersionsKeepTheirLook(helper);
    }

    @GameTest(template = EMPTY)
    public void theOffHandBlockBecomesTheSkin(GameTestHelper helper) {
        SkinTests.theOffHandBlockBecomesTheSkin(helper);
    }

    @GameTest(template = EMPTY)
    public void theOffHandIsUsedLastAndOnlyForSkins(GameTestHelper helper) {
        SkinTests.theOffHandIsUsedLastAndOnlyForSkins(helper);
    }

    @GameTest(template = EMPTY)
    public void theBrushCopiesTheCamouflage(GameTestHelper helper) {
        BrushTests.theBrushCopiesTheCamouflage(helper);
    }

    @GameTest(template = EMPTY)
    public void missingItemsLeaveTheSkins(GameTestHelper helper) {
        BrushTests.missingItemsLeaveTheSkins(helper);
    }

    @GameTest(template = EMPTY)
    public void theNeutralBrushRemovesTheCamouflage(GameTestHelper helper) {
        BrushTests.theNeutralBrushRemovesTheCamouflage(helper);
    }

    @GameTest(template = EMPTY)
    public void theEyedropperTakesOrdinaryBlocks(GameTestHelper helper) {
        BrushTests.theEyedropperTakesOrdinaryBlocks(helper);
    }

    @GameTest(template = EMPTY)
    public void sneakingFillsTheConnectedBlocksOfTheKind(GameTestHelper helper) {
        BrushTests.sneakingFillsTheConnectedBlocksOfTheKind(helper);
    }

    @GameTest(template = EMPTY)
    public void theBrushInTheOffHandPaintsPlacedBlocks(GameTestHelper helper) {
        BrushTests.theBrushInTheOffHandPaintsPlacedBlocks(helper);
    }

    @GameTest(template = EMPTY)
    public void theBrushPaintsCreateCopycats(GameTestHelper helper) {
        CreateTests.theBrushPaintsCreateCopycats(helper);
    }

    @GameTest(template = EMPTY)
    public void anchorSlabsCarryRodsAndLanterns(GameTestHelper helper) {
        SlabTests.anchorSlabsCarryRodsAndLanterns(helper);
    }

    @GameTest(template = EMPTY)
    public void elevatorsTakePlayersUpAndDown(GameTestHelper helper) {
        ElevatorTests.elevatorsTakePlayersUpAndDown(helper);
    }

    @GameTest(template = EMPTY)
    public void elevatorsWithoutRoomAreSkipped(GameTestHelper helper) {
        ElevatorTests.elevatorsWithoutRoomAreSkipped(helper);
    }

    @GameTest(template = EMPTY)
    public void elevatorsWorkAtTheBuildLimit(GameTestHelper helper) {
        ElevatorTests.elevatorsWorkAtTheBuildLimit(helper);
    }

    @GameTest(template = EMPTY)
    public void mountsComeAlong(GameTestHelper helper) {
        ElevatorTests.mountsComeAlong(helper);
    }

    @GameTest(template = EMPTY)
    public void doorBlocksTakeTheSkinOfTheirDoor(GameTestHelper helper) {
        DoorTests.doorBlocksTakeTheSkinOfTheirDoor(helper);
    }

    @GameTest(template = EMPTY)
    public void hingeStylesApplyToTheWholeDoor(GameTestHelper helper) {
        DoorTests.hingeStylesApplyToTheWholeDoor(helper);
    }

    @GameTest(template = EMPTY)
    public void rodsAreLightningRodsForLightning(GameTestHelper helper) {
        RodTests.rodsAreLightningRodsForLightning(helper);
    }

    @GameTest(template = EMPTY)
    public void lightningPowersTheRod(GameTestHelper helper) {
        RodTests.lightningPowersTheRod(helper);
    }

    @GameTest(template = EMPTY)
    public void lampsHangFromTheAnchor(GameTestHelper helper) {
        RoofTests.lampsHangFromTheAnchor(helper);
    }

    @GameTest(template = EMPTY)
    public void weatherVanesStandOnTheirSupport(GameTestHelper helper) {
        RodTests.weatherVanesStandOnTheirSupport(helper);
    }

    @GameTest(template = EMPTY)
    public void weatherVaneFiguresCanBeClicked(GameTestHelper helper) {
        RodTests.weatherVaneFiguresCanBeClicked(helper);
    }

    @GameTest(template = EMPTY)
    public void weatherVanesSwitchTheirFigure(GameTestHelper helper) {
        RodTests.weatherVanesSwitchTheirFigure(helper);
    }

    @GameTest(template = EMPTY)
    public void slotsTurnWithTheBlock(GameTestHelper helper) {
        SkinTests.slotsTurnWithTheBlock(helper);
    }

    @GameTest(template = EMPTY)
    public void texturesAndBlocksRotate(GameTestHelper helper) {
        SkinTests.texturesAndBlocksRotate(helper);
    }

    @GameTest(template = EMPTY)
    public void wrenchesRotate(GameTestHelper helper) {
        SkinTests.wrenchesRotate(helper);
    }

    @GameTest(template = EMPTY)
    public void brokenBlockDropsItsSkins(GameTestHelper helper) {
        SkinTests.brokenBlockDropsItsSkins(helper);
    }

    @GameTest(template = EMPTY)
    public void dialogOnlyAcceptsAllowedSkins(GameTestHelper helper) {
        SkinTests.dialogOnlyAcceptsAllowedSkins(helper);
    }

    @GameTest(template = EMPTY)
    public void skinsAreSaved(GameTestHelper helper) {
        SkinTests.skinsAreSaved(helper);
    }

    // The light engine works on its own thread; the test waits up to 10 seconds (task 16.3)
    @GameTest(template = EMPTY, timeoutTicks = 2400)
    public void glowingSkinsEmitLight(GameTestHelper helper) {
        SkinTests.glowingSkinsEmitLight(helper);
    }

    @GameTest(template = EMPTY)
    public void alloyAndWrenchRecipesExist(GameTestHelper helper) {
        SkinTests.alloyAndWrenchRecipesExist(helper);
    }

    @GameTest(template = EMPTY)
    public void configConditionFollowsTheConfiguration(GameTestHelper helper) {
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
    public void outerCornersFormLikeStairs(GameTestHelper helper) {
        RoofTests.outerCornersFormLikeStairs(helper);
    }

    @GameTest(template = EMPTY)
    public void innerCornersFormLikeStairs(GameTestHelper helper) {
        RoofTests.innerCornersFormLikeStairs(helper);
    }

    @GameTest(template = EMPTY)
    public void roofsOfDifferentHalvesDontJoin(GameTestHelper helper) {
        RoofTests.roofsOfDifferentHalvesDontJoin(helper);
    }

    @GameTest(template = EMPTY)
    public void aRoofInARowStaysStraight(GameTestHelper helper) {
        RoofTests.aRoofInARowStaysStraight(helper);
    }

    @GameTest(template = EMPTY)
    public void shapeFollowsFacingAndHalf(GameTestHelper helper) {
        RoofTests.shapeFollowsFacingAndHalf(helper);
    }

    @GameTest(template = EMPTY)
    public void roofsCanBeWaterlogged(GameTestHelper helper) {
        RoofTests.roofsCanBeWaterlogged(helper);
    }

    @GameTest(template = EMPTY)
    public void theSlopeOfARoofTakesTheSlopeSkin(GameTestHelper helper) {
        RoofTests.theSlopeOfARoofTakesTheSlopeSkin(helper);
    }

    @GameTest(template = EMPTY)
    public void roofRecipesExist(GameTestHelper helper) {
        RoofTests.roofRecipesExist(helper);
    }

    @GameTest(template = EMPTY)
    public void windowRoofHasAGlassSkin(GameTestHelper helper) {
        RoofTests.windowRoofHasAGlassSkin(helper);
    }

    // The light engine works on its own thread; the test waits up to 10 seconds (task 16.3)
    @GameTest(template = EMPTY, timeoutTicks = 2400)
    public void aGlowingUndersideLightsTheSpaceBelow(GameTestHelper helper) {
        RoofTests.aGlowingUndersideLightsTheSpaceBelow(helper);
    }

    // The light engine works asynchronously; Fabric gives tests only 20 ticks by default
    @GameTest(template = EMPTY, timeoutTicks = 100)
    public void lightFallsThroughTheWindow(GameTestHelper helper) {
        RoofTests.lightFallsThroughTheWindow(helper);
    }

    @GameTest(template = EMPTY)
    public void windowRoofsJoinRoofsButStayStraight(GameTestHelper helper) {
        RoofTests.windowRoofsJoinRoofsButStayStraight(helper);
    }

    @GameTest(template = EMPTY)
    public void ridgeFollowsTheRoofsBelow(GameTestHelper helper) {
        TopRoofTests.ridgeFollowsTheRoofsBelow(helper);
    }

    @GameTest(template = EMPTY)
    public void pyramidOnFourRoofs(GameTestHelper helper) {
        TopRoofTests.pyramidOnFourRoofs(helper);
    }

    @GameTest(template = EMPTY)
    public void roofsFacingAwayDontLeadUp(GameTestHelper helper) {
        TopRoofTests.roofsFacingAwayDontLeadUp(helper);
    }

    @GameTest(template = EMPTY)
    public void upsideDownCapFollowsTheRoofsAbove(GameTestHelper helper) {
        TopRoofTests.upsideDownCapFollowsTheRoofsAbove(helper);
    }

    @GameTest(template = EMPTY)
    public void innerCornersLeadUpOnBothSides(GameTestHelper helper) {
        TopRoofTests.innerCornersLeadUpOnBothSides(helper);
    }

    @GameTest(template = EMPTY)
    public void diagonalInnerCornerMakesALowCorner(GameTestHelper helper) {
        TopRoofTests.diagonalInnerCornerMakesALowCorner(helper);
    }

    @GameTest(template = EMPTY)
    public void capOnOneSidedRoofHasARidge(GameTestHelper helper) {
        TopRoofTests.capOnOneSidedRoofHasARidge(helper);
    }

    @GameTest(template = EMPTY)
    public void capCornerWithoutOuterRoofs(GameTestHelper helper) {
        TopRoofTests.capCornerWithoutOuterRoofs(helper);
    }

    @GameTest(template = EMPTY)
    public void steepHalvesFormCornersWithTheirOwnHalf(GameTestHelper helper) {
        SteepRoofTests.steepHalvesFormCornersWithTheirOwnHalf(helper);
    }

    @GameTest(template = EMPTY)
    public void theUpperHalfTakesTheFacingOfTheLowerHalf(GameTestHelper helper) {
        SteepRoofTests.theUpperHalfTakesTheFacingOfTheLowerHalf(helper);
    }

    @GameTest(template = EMPTY)
    public void steepCapIsAFullBlockHigh(GameTestHelper helper) {
        SteepRoofTests.steepCapIsAFullBlockHigh(helper);
    }

    @GameTest(template = EMPTY)
    public void theUpperHalfTakesTheFacingOfTheLowerHalfNextToIt(GameTestHelper helper) {
        WideRoofTests.theUpperHalfTakesTheFacingOfTheLowerHalfNextToIt(helper);
    }

    @GameTest(template = EMPTY)
    public void outerCornersOfBothRings(GameTestHelper helper) {
        WideRoofTests.outerCornersOfBothRings(helper);
    }

    @GameTest(template = EMPTY)
    public void wideCapBetweenLowerHalvesIsRaised(GameTestHelper helper) {
        WideRoofTests.wideCapBetweenLowerHalvesIsRaised(helper);
    }

    @GameTest(template = EMPTY)
    public void wideCapAboveUpperHalves(GameTestHelper helper) {
        WideRoofTests.wideCapAboveUpperHalves(helper);
    }

    @GameTest(template = EMPTY)
    public void eavesPartsFormMixedCorners(GameTestHelper helper) {
        MixedCornerTests.eavesPartsFormMixedCorners(helper);
    }

    @GameTest(template = EMPTY)
    public void upperHalvesFormNoMixedCorners(GameTestHelper helper) {
        MixedCornerTests.upperHalvesFormNoMixedCorners(helper);
    }

    @GameTest(template = EMPTY)
    public void aWindowRoofLeadsToAMixedCorner(GameTestHelper helper) {
        MixedCornerTests.aWindowRoofLeadsToAMixedCorner(helper);
    }

    @GameTest(template = EMPTY)
    public void shingledAndPlainRoofsFormCorners(GameTestHelper helper) {
        ShingleTests.shingledAndPlainRoofsFormCorners(helper);
    }

    @GameTest(template = EMPTY)
    public void shingledCapFollowsTheRoofsBelow(GameTestHelper helper) {
        ShingleTests.shingledCapFollowsTheRoofsBelow(helper);
    }

    @GameTest(template = EMPTY)
    public void shinglesStandOutOfTheSlope(GameTestHelper helper) {
        ShingleTests.shinglesStandOutOfTheSlope(helper);
    }

    @GameTest(template = EMPTY)
    public void shingledRoofsBackToBackCarryARidge(GameTestHelper helper) {
        ShingleTests.shingledRoofsBackToBackCarryARidge(helper);
    }

    @GameTest(template = EMPTY)
    public void anInnerCornerCarriesTwoRidges(GameTestHelper helper) {
        ShingleTests.anInnerCornerCarriesTwoRidges(helper);
    }

    @GameTest(template = EMPTY)
    public void rightClickLeavesASkinnedFaceAlone(GameTestHelper helper) {
        SkinTests.rightClickLeavesASkinnedFaceAlone(helper);
    }

    @GameTest(template = EMPTY)
    public void capsOfOlderVersionsGetTheirFormBack(GameTestHelper helper) {
        TopRoofTests.capsOfOlderVersionsGetTheirFormBack(helper);
    }

    @GameTest(template = EMPTY)
    public void blockStatesOfOlderVersionsLoad(GameTestHelper helper) {
        TopRoofTests.blockStatesOfOlderVersionsLoad(helper);
    }

    @GameTest(template = EMPTY)
    public void roofsHaveFewBlockStates(GameTestHelper helper) {
        TopRoofTests.roofsHaveFewBlockStates(helper);
    }

    @GameTest(template = EMPTY)
    public void roofsHaveTheHitBoxesOfStairsAndSlabs(GameTestHelper helper) {
        TopRoofTests.roofsHaveTheHitBoxesOfStairsAndSlabs(helper);
    }

    @GameTest(template = EMPTY)
    public void roofsAppearAsTheSkinTheyShow(GameTestHelper helper) {
        RoofTests.roofsAppearAsTheSkinTheyShow(helper);
    }

    @GameTest(template = EMPTY)
    public void theFillLeavesSkinnedBlocksAlone(GameTestHelper helper) {
        BrushTests.theFillLeavesSkinnedBlocksAlone(helper);
    }

    @GameTest(template = EMPTY)
    public void clearSkinsHideNothing(GameTestHelper helper) {
        SkinTests.clearSkinsHideNothing(helper);
    }

    @GameTest(template = EMPTY)
    public void extensionsInLineWithTheHingeShowItsKnuckles(GameTestHelper helper) {
        DoorTests.extensionsInLineWithTheHingeShowItsKnuckles(helper);
    }

    @GameTest(template = EMPTY)
    public void redstoneReachesConnectedFilterBlocks(GameTestHelper helper) {
        FilterTests.redstoneReachesConnectedFilterBlocks(helper);
    }

    @GameTest(template = EMPTY)
    public void extensionsNeedAHinge(GameTestHelper helper) {
        DoorTests.extensionsNeedAHinge(helper);
    }

    @GameTest(template = EMPTY)
    public void extensionsJoinNeighbouringDoorBlocks(GameTestHelper helper) {
        DoorTests.extensionsJoinNeighbouringDoorBlocks(helper);
    }

    @GameTest(template = EMPTY)
    public void hehHasTwoHinges(GameTestHelper helper) {
        DoorTests.hehHasTwoHinges(helper);
    }

    @GameTest(template = EMPTY)
    public void invalidHingesAreRefused(GameTestHelper helper) {
        DoorTests.invalidHingesAreRefused(helper);
    }

    @GameTest(template = EMPTY)
    public void breakingHinges(GameTestHelper helper) {
        DoorTests.breakingHinges(helper);
    }

    @GameTest(template = EMPTY)
    public void joiningAndSplittingDoors(GameTestHelper helper) {
        DoorTests.joiningAndSplittingDoors(helper);
    }

    @GameTest(template = EMPTY)
    public void turningTheWholeDoor(GameTestHelper helper) {
        DoorTests.turningTheWholeDoor(helper);
    }

    @GameTest(template = EMPTY)
    public void openingAndClosingByHand(GameTestHelper helper) {
        DoorTests.openingAndClosingByHand(helper);
    }

    @GameTest(template = EMPTY)
    public void blockedDoorsStayClosed(GameTestHelper helper) {
        DoorTests.blockedDoorsStayClosed(helper);
    }

    @GameTest(template = EMPTY)
    public void irregularDoorsOpenInsideWalls(GameTestHelper helper) {
        DoorTests.irregularDoorsOpenInsideWalls(helper);
    }

    @GameTest(template = EMPTY)
    public void redstoneOpensAndCloses(GameTestHelper helper) {
        DoorTests.redstoneOpensAndCloses(helper);
    }

    @GameTest(template = EMPTY)
    public void hehSplitsTheMiddleBlock(GameTestHelper helper) {
        DoorTests.hehSplitsTheMiddleBlock(helper);
    }

    @GameTest(template = EMPTY)
    public void garageDoorsSwingUp(GameTestHelper helper) {
        DoorTests.garageDoorsSwingUp(helper);
    }

    @GameTest(template = EMPTY)
    public void doorSlotsAcceptDoorSkins(GameTestHelper helper) {
        DoorTests.doorSlotsAcceptDoorSkins(helper);
    }

    @GameTest(template = EMPTY)
    public void doorSkinsShowTheUpperHalfAbove(GameTestHelper helper) {
        DoorTests.doorSkinsShowTheUpperHalfAbove(helper);
    }

    @GameTest(template = EMPTY)
    public void onlyBabyCowsPass(GameTestHelper helper) {
        FilterTests.onlyBabyCowsPass(helper);
    }

    @GameTest(template = EMPTY)
    public void onlyBabyZombiesAreStopped(GameTestHelper helper) {
        FilterTests.onlyBabyZombiesAreStopped(helper);
    }

    @GameTest(template = EMPTY)
    public void kindsOfEntities(GameTestHelper helper) {
        FilterTests.kindsOfEntities(helper);
    }

    @GameTest(template = EMPTY)
    public void mobsSeeASolidBlock(GameTestHelper helper) {
        FilterTests.mobsSeeASolidBlock(helper);
    }

    @GameTest(template = EMPTY)
    public void redstoneInvertsTheFilter(GameTestHelper helper) {
        FilterTests.redstoneInvertsTheFilter(helper);
    }

    @GameTest(template = EMPTY)
    public void onlyTheOwnerMayEdit(GameTestHelper helper) {
        FilterTests.onlyTheOwnerMayEdit(helper);
    }

    @GameTest(template = EMPTY)
    public void connectedBlocksTogether(GameTestHelper helper) {
        FilterTests.connectedBlocksTogether(helper);
    }

    @GameTest(template = EMPTY)
    public void lightLikeTheSkin(GameTestHelper helper) {
        FilterTests.lightLikeTheSkin(helper);
    }

    /**
     * The version in the code is the version of the jar. The active Stonecutter node compiles from {@code src}, where
     * the version only changes with "Refresh active project"; release 0.1.0 nearly logged 0.0.1 (task 9.4).
     */
    @GameTest(template = EMPTY)
    public void versionInTheCodeIsTheModVersion(GameTestHelper helper) {
        String loaded = de.joernott.yacc.platform.Platform.INSTANCE.modVersion(Yacc.MOD_ID);
        helper.assertTrue(
                loaded.equals(Yacc.VERSION),
                "Yacc.VERSION is " + Yacc.VERSION + ", the mod is " + loaded + ": run the Gradle task \"Refresh active project\"");
        helper.succeed();
    }
}
