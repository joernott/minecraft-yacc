package de.joernott.yacc.gametest.neoforge;

//? if neoforge {
import de.joernott.yacc.Yacc;
import de.joernott.yacc.gametest.DoorTests;
import de.joernott.yacc.gametest.FilterTests;
import de.joernott.yacc.gametest.MixedCornerTests;
import de.joernott.yacc.gametest.RoofTests;
import de.joernott.yacc.gametest.ShingleTests;
import de.joernott.yacc.gametest.SkinTests;
import de.joernott.yacc.gametest.SmokeTests;
import de.joernott.yacc.gametest.SteepRoofTests;
import de.joernott.yacc.gametest.TopRoofTests;
import de.joernott.yacc.gametest.WideRoofTests;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Registers the GameTests with NeoForge, which finds this class by its annotation. */
@GameTestHolder(Yacc.MOD_ID)
@PrefixGameTestTemplate(false)
public class NeoForgeGameTests {
    @GameTest(template = "empty")
    public static void modIsInitialized(GameTestHelper helper) {
        SmokeTests.modIsInitialized(helper);
    }

    @GameTest(template = "empty")
    public static void fullBlocksAreAllowedAsSkins(GameTestHelper helper) {
        SkinTests.fullBlocksAreAllowedAsSkins(helper);
    }

    @GameTest(template = "empty")
    public static void configurationChangesTheAllowedSkins(GameTestHelper helper) {
        SkinTests.configurationChangesTheAllowedSkins(helper);
    }

    @GameTest(template = "empty")
    public static void rightClickWithABlockAppliesTheSkinOfTheFace(GameTestHelper helper) {
        SkinTests.rightClickWithABlockAppliesTheSkinOfTheFace(helper);
    }

    @GameTest(template = "empty")
    public static void slotsTurnWithTheBlock(GameTestHelper helper) {
        SkinTests.slotsTurnWithTheBlock(helper);
    }

    @GameTest(template = "empty")
    public static void texturesAndBlocksRotate(GameTestHelper helper) {
        SkinTests.texturesAndBlocksRotate(helper);
    }

    @GameTest(template = "empty")
    public static void wrenchesRotate(GameTestHelper helper) {
        SkinTests.wrenchesRotate(helper);
    }

    @GameTest(template = "empty")
    public static void brokenBlockDropsItsSkins(GameTestHelper helper) {
        SkinTests.brokenBlockDropsItsSkins(helper);
    }

    @GameTest(template = "empty")
    public static void dialogOnlyAcceptsAllowedSkins(GameTestHelper helper) {
        SkinTests.dialogOnlyAcceptsAllowedSkins(helper);
    }

    @GameTest(template = "empty")
    public static void skinsAreSaved(GameTestHelper helper) {
        SkinTests.skinsAreSaved(helper);
    }

    @GameTest(template = "empty")
    public static void glowingSkinsEmitLight(GameTestHelper helper) {
        SkinTests.glowingSkinsEmitLight(helper);
    }

    @GameTest(template = "empty")
    public static void alloyAndWrenchRecipesExist(GameTestHelper helper) {
        SkinTests.alloyAndWrenchRecipesExist(helper);
    }

    @GameTest(template = "empty")
    public static void configConditionFollowsTheConfiguration(GameTestHelper helper) {
        var original = Yacc.config();
        try {
            var config = de.joernott.yacc.core.config.YaccConfig.defaults();
            config.read(new java.io.StringReader("enableWrench=false\n"));
            Yacc.useConfig(config);
            helper.assertFalse(
                    new de.joernott.yacc.platform.neoforge.ConfigCondition("enableWrench").test(null),
                    "enableWrench=false");
            helper.assertTrue(
                    new de.joernott.yacc.platform.neoforge.ConfigCondition("enableStoneAlloy").test(null),
                    "enableStoneAlloy");
            helper.assertFalse(
                    new de.joernott.yacc.platform.neoforge.ConfigCondition("maxDoorSize").test(null),
                    "not a boolean option");
        } catch (java.io.IOException e) {
            throw new java.io.UncheckedIOException(e);
        } finally {
            Yacc.useConfig(original);
        }
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void outerCornersFormLikeStairs(GameTestHelper helper) {
        RoofTests.outerCornersFormLikeStairs(helper);
    }

    @GameTest(template = "empty")
    public static void innerCornersFormLikeStairs(GameTestHelper helper) {
        RoofTests.innerCornersFormLikeStairs(helper);
    }

    @GameTest(template = "empty")
    public static void roofsOfDifferentHalvesDontJoin(GameTestHelper helper) {
        RoofTests.roofsOfDifferentHalvesDontJoin(helper);
    }

    @GameTest(template = "empty")
    public static void aRoofInARowStaysStraight(GameTestHelper helper) {
        RoofTests.aRoofInARowStaysStraight(helper);
    }

    @GameTest(template = "empty")
    public static void shapeFollowsFacingAndHalf(GameTestHelper helper) {
        RoofTests.shapeFollowsFacingAndHalf(helper);
    }

    @GameTest(template = "empty")
    public static void roofsCanBeWaterlogged(GameTestHelper helper) {
        RoofTests.roofsCanBeWaterlogged(helper);
    }

    @GameTest(template = "empty")
    public static void theSlopeOfARoofTakesTheSlopeSkin(GameTestHelper helper) {
        RoofTests.theSlopeOfARoofTakesTheSlopeSkin(helper);
    }

    @GameTest(template = "empty")
    public static void roofRecipesExist(GameTestHelper helper) {
        RoofTests.roofRecipesExist(helper);
    }

    @GameTest(template = "empty")
    public static void windowRoofHasAGlassSkin(GameTestHelper helper) {
        RoofTests.windowRoofHasAGlassSkin(helper);
    }

    @GameTest(template = "empty")
    public static void aGlowingUndersideLightsTheSpaceBelow(GameTestHelper helper) {
        RoofTests.aGlowingUndersideLightsTheSpaceBelow(helper);
    }

    @GameTest(template = "empty")
    public static void lightFallsThroughTheWindow(GameTestHelper helper) {
        RoofTests.lightFallsThroughTheWindow(helper);
    }

    @GameTest(template = "empty")
    public static void windowRoofsJoinRoofsButStayStraight(GameTestHelper helper) {
        RoofTests.windowRoofsJoinRoofsButStayStraight(helper);
    }

    @GameTest(template = "empty")
    public static void ridgeFollowsTheRoofsBelow(GameTestHelper helper) {
        TopRoofTests.ridgeFollowsTheRoofsBelow(helper);
    }

    @GameTest(template = "empty")
    public static void pyramidOnFourRoofs(GameTestHelper helper) {
        TopRoofTests.pyramidOnFourRoofs(helper);
    }

    @GameTest(template = "empty")
    public static void roofsFacingAwayDontLeadUp(GameTestHelper helper) {
        TopRoofTests.roofsFacingAwayDontLeadUp(helper);
    }

    @GameTest(template = "empty")
    public static void upsideDownCapFollowsTheRoofsAbove(GameTestHelper helper) {
        TopRoofTests.upsideDownCapFollowsTheRoofsAbove(helper);
    }

    @GameTest(template = "empty")
    public static void innerCornersLeadUpOnBothSides(GameTestHelper helper) {
        TopRoofTests.innerCornersLeadUpOnBothSides(helper);
    }

    @GameTest(template = "empty")
    public static void diagonalInnerCornerMakesALowCorner(GameTestHelper helper) {
        TopRoofTests.diagonalInnerCornerMakesALowCorner(helper);
    }

    @GameTest(template = "empty")
    public static void capOnOneSidedRoofHasARidge(GameTestHelper helper) {
        TopRoofTests.capOnOneSidedRoofHasARidge(helper);
    }

    @GameTest(template = "empty")
    public static void capCornerWithoutOuterRoofs(GameTestHelper helper) {
        TopRoofTests.capCornerWithoutOuterRoofs(helper);
    }

    @GameTest(template = "empty")
    public static void steepHalvesFormCornersWithTheirOwnHalf(GameTestHelper helper) {
        SteepRoofTests.steepHalvesFormCornersWithTheirOwnHalf(helper);
    }

    @GameTest(template = "empty")
    public static void theUpperHalfTakesTheFacingOfTheLowerHalf(GameTestHelper helper) {
        SteepRoofTests.theUpperHalfTakesTheFacingOfTheLowerHalf(helper);
    }

    @GameTest(template = "empty")
    public static void steepCapIsAFullBlockHigh(GameTestHelper helper) {
        SteepRoofTests.steepCapIsAFullBlockHigh(helper);
    }

    @GameTest(template = "empty")
    public static void theUpperHalfTakesTheFacingOfTheLowerHalfNextToIt(GameTestHelper helper) {
        WideRoofTests.theUpperHalfTakesTheFacingOfTheLowerHalfNextToIt(helper);
    }

    @GameTest(template = "empty")
    public static void outerCornersOfBothRings(GameTestHelper helper) {
        WideRoofTests.outerCornersOfBothRings(helper);
    }

    @GameTest(template = "empty")
    public static void wideCapBetweenLowerHalvesIsRaised(GameTestHelper helper) {
        WideRoofTests.wideCapBetweenLowerHalvesIsRaised(helper);
    }

    @GameTest(template = "empty")
    public static void wideCapAboveUpperHalves(GameTestHelper helper) {
        WideRoofTests.wideCapAboveUpperHalves(helper);
    }

    @GameTest(template = "empty")
    public static void eavesPartsFormMixedCorners(GameTestHelper helper) {
        MixedCornerTests.eavesPartsFormMixedCorners(helper);
    }

    @GameTest(template = "empty")
    public static void upperHalvesFormNoMixedCorners(GameTestHelper helper) {
        MixedCornerTests.upperHalvesFormNoMixedCorners(helper);
    }

    @GameTest(template = "empty")
    public static void aWindowRoofLeadsToAMixedCorner(GameTestHelper helper) {
        MixedCornerTests.aWindowRoofLeadsToAMixedCorner(helper);
    }

    @GameTest(template = "empty")
    public static void shingledAndPlainRoofsFormCorners(GameTestHelper helper) {
        ShingleTests.shingledAndPlainRoofsFormCorners(helper);
    }

    @GameTest(template = "empty")
    public static void shingledCapFollowsTheRoofsBelow(GameTestHelper helper) {
        ShingleTests.shingledCapFollowsTheRoofsBelow(helper);
    }

    @GameTest(template = "empty")
    public static void shinglesStandOutOfTheSlope(GameTestHelper helper) {
        ShingleTests.shinglesStandOutOfTheSlope(helper);
    }

    @GameTest(template = "empty")
    public static void creativePlayersGetTheReplacedSkinBack(GameTestHelper helper) {
        SkinTests.creativePlayersGetTheReplacedSkinBack(helper);
    }

    @GameTest(template = "empty")
    public static void clearSkinsHideNothing(GameTestHelper helper) {
        SkinTests.clearSkinsHideNothing(helper);
    }

    @GameTest(template = "empty")
    public static void extensionsInLineWithTheHingeShowItsKnuckles(GameTestHelper helper) {
        DoorTests.extensionsInLineWithTheHingeShowItsKnuckles(helper);
    }

    @GameTest(template = "empty")
    public static void redstoneReachesConnectedFilterBlocks(GameTestHelper helper) {
        FilterTests.redstoneReachesConnectedFilterBlocks(helper);
    }

    @GameTest(template = "empty")
    public static void extensionsNeedAHinge(GameTestHelper helper) {
        DoorTests.extensionsNeedAHinge(helper);
    }

    @GameTest(template = "empty")
    public static void extensionsJoinNeighbouringDoorBlocks(GameTestHelper helper) {
        DoorTests.extensionsJoinNeighbouringDoorBlocks(helper);
    }

    @GameTest(template = "empty")
    public static void hehHasTwoHinges(GameTestHelper helper) {
        DoorTests.hehHasTwoHinges(helper);
    }

    @GameTest(template = "empty")
    public static void invalidHingesAreRefused(GameTestHelper helper) {
        DoorTests.invalidHingesAreRefused(helper);
    }

    @GameTest(template = "empty")
    public static void breakingHinges(GameTestHelper helper) {
        DoorTests.breakingHinges(helper);
    }

    @GameTest(template = "empty")
    public static void joiningAndSplittingDoors(GameTestHelper helper) {
        DoorTests.joiningAndSplittingDoors(helper);
    }

    @GameTest(template = "empty")
    public static void turningTheWholeDoor(GameTestHelper helper) {
        DoorTests.turningTheWholeDoor(helper);
    }

    @GameTest(template = "empty")
    public static void openingAndClosingByHand(GameTestHelper helper) {
        DoorTests.openingAndClosingByHand(helper);
    }

    @GameTest(template = "empty")
    public static void blockedDoorsStayClosed(GameTestHelper helper) {
        DoorTests.blockedDoorsStayClosed(helper);
    }

    @GameTest(template = "empty")
    public static void irregularDoorsOpenInsideWalls(GameTestHelper helper) {
        DoorTests.irregularDoorsOpenInsideWalls(helper);
    }

    @GameTest(template = "empty")
    public static void redstoneOpensAndCloses(GameTestHelper helper) {
        DoorTests.redstoneOpensAndCloses(helper);
    }

    @GameTest(template = "empty")
    public static void hehSplitsTheMiddleBlock(GameTestHelper helper) {
        DoorTests.hehSplitsTheMiddleBlock(helper);
    }

    @GameTest(template = "empty")
    public static void garageDoorsSwingUp(GameTestHelper helper) {
        DoorTests.garageDoorsSwingUp(helper);
    }

    @GameTest(template = "empty")
    public static void doorSlotsAcceptDoorSkins(GameTestHelper helper) {
        DoorTests.doorSlotsAcceptDoorSkins(helper);
    }

    @GameTest(template = "empty")
    public static void doorSkinsShowTheUpperHalfAbove(GameTestHelper helper) {
        DoorTests.doorSkinsShowTheUpperHalfAbove(helper);
    }

    @GameTest(template = "empty")
    public static void onlyBabyCowsPass(GameTestHelper helper) {
        FilterTests.onlyBabyCowsPass(helper);
    }

    @GameTest(template = "empty")
    public static void onlyBabyZombiesAreStopped(GameTestHelper helper) {
        FilterTests.onlyBabyZombiesAreStopped(helper);
    }

    @GameTest(template = "empty")
    public static void kindsOfEntities(GameTestHelper helper) {
        FilterTests.kindsOfEntities(helper);
    }

    @GameTest(template = "empty")
    public static void mobsSeeASolidBlock(GameTestHelper helper) {
        FilterTests.mobsSeeASolidBlock(helper);
    }

    @GameTest(template = "empty")
    public static void redstoneInvertsTheFilter(GameTestHelper helper) {
        FilterTests.redstoneInvertsTheFilter(helper);
    }

    @GameTest(template = "empty")
    public static void onlyTheOwnerMayEdit(GameTestHelper helper) {
        FilterTests.onlyTheOwnerMayEdit(helper);
    }

    @GameTest(template = "empty")
    public static void connectedBlocksTogether(GameTestHelper helper) {
        FilterTests.connectedBlocksTogether(helper);
    }

    @GameTest(template = "empty")
    public static void lightLikeTheSkin(GameTestHelper helper) {
        FilterTests.lightLikeTheSkin(helper);
    }

    /**
     * The version in the code is the version of the jar. The active Stonecutter node compiles from {@code src}, where
     * the version only changes with "Refresh active project"; release 0.1.0 nearly logged 0.0.1 (task 9.4).
     */
    @GameTest(template = "empty")
    public static void versionInTheCodeIsTheModVersion(GameTestHelper helper) {
        String loaded = ModList.get()
                .getModContainerById(Yacc.MOD_ID)
                .orElseThrow()
                .getModInfo()
                .getVersion()
                .toString();
        helper.assertTrue(
                loaded.equals(Yacc.VERSION),
                "Yacc.VERSION is " + Yacc.VERSION + ", the mod is " + loaded + ": run the Gradle task \"Refresh active project\"");
        helper.succeed();
    }
}
//?}
