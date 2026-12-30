package dev.cjber.duskward.gametest.neoforge;

//? if >=1.21.11 {
/*import com.mojang.serialization.MapCodec;
import java.util.function.Consumer;
import net.minecraft.core.Holder;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.GameTestInstance;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Rotation;
*///?}
import dev.cjber.duskward.gametest.DuskwardGameTests;
import java.util.Set;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;

@Mod("duskward_test")
public final class NeoForgeTestMod {
    public NeoForgeTestMod(IEventBus modBus) {
        DuskwardGameTests.enableDropCancellation();
        modBus.addListener(this::onRegisterGameTests);
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGH, (LivingDropsEvent event) -> {
            if (tags(event.getEntity()).contains(DuskwardGameTests.CANCEL_DROPS_TAG)) {
                event.setCanceled(true);
                event.getEntity().addTag(DuskwardGameTests.DROPS_CANCELLED_TAG);
            }
        });
        NeoForge.EVENT_BUS.addListener(EventPriority.LOW, (LivingDropsEvent event) -> {
            if (tags(event.getEntity()).contains(DuskwardGameTests.CANCEL_DROPS_LATE_TAG)) {
                if (event.getDrops().stream().anyMatch(drop -> drop.getItem().is(Items.AMETHYST_SHARD))) {
                    event.getEntity().addTag(DuskwardGameTests.BONUS_SEEN_IN_DROPS_TAG);
                }
                event.setCanceled(true);
                event.getEntity().addTag(DuskwardGameTests.DROPS_CANCELLED_TAG);
            }
        });
    }

    private static Set<String> tags(Entity entity) {
//? if >=26.3 {
/*        return entity.entityTags();
*///?} else {
        return entity.getTags();
//?}
    }

//? if <1.21.11 {
    private void onRegisterGameTests(RegisterGameTestsEvent event) {
        event.register(NeoForgeGameTests.class);
    }
//?} else {
/*    @SuppressWarnings({"rawtypes", "unchecked"})
    private void onRegisterGameTests(RegisterGameTestsEvent event) {
        Holder environment = environment(event, "default");
        NeoForgeGameTests test = new NeoForgeGameTests();
        register(event, environment, "ingredientsteachrecipes", 100, test::ingredientsTeachRecipes);
        register(event, environment, "dimensionexists", 100, test::dimensionExists);
        register(event, environment, "portalframelights", 100, test::portalFrameLights);
        register(event, environment, "portalgoesoutwhenframebreaks", 100, test::portalGoesOutWhenFrameBreaks);
        register(event, environment, "portalfillsframeholdingtallseagrass", 100, test::portalFillsFrameHoldingTallSeagrass);
        register(event, environment, "framerefusaltellsplayerwhatitneeds", 100, test::frameRefusalTellsPlayerWhatItNeeds);
        register(event, environment(event, "portal"), "arrivalportalgoesoutandrestores", 2000, test::arrivalPortalGoesOutAndRestores);
        register(event, environment, "arrivalplatformisbuilt", 100, test::arrivalPlatformIsBuilt);
        register(event, environment, "arrivalcolumnfindsdryland", 100, test::arrivalColumnFindsDryLand);
        register(event, environment, "arrivalcolumnstaysinsideworldborder", 100, test::arrivalColumnStaysInsideWorldBorder);
        register(event, environment, "sleepinduskwardkeepsspawnbutnotnight", 100, test::sleepInDuskwardKeepsSpawnButNotNight);
        register(event, environment, "simultaneousarrivalplacesplayersapart", 100, test::simultaneousArrivalPlacesPlayersApart);
        register(event, environment, "returnlandingfindssupportedfloor", 100, test::returnLandingFindsSupportedFloor);
        register(event, environment, "spawnerscalesanddawnclears", 100, test::spawnerScalesAndDawnClears);
        register(event, environment, "wavespawnsundertheroof", 100, true, test::waveSpawnsUnderTheRoof);
        register(event, environment, "waveskeeptotheirnearbylimits", 100, test::wavesKeepToTheirNearbyLimits);
        register(event, environment, "streaktracksnightsandleavingresets", 100, test::streakTracksNightsAndLeavingResets);
        register(event, environment(event, "spectator"), "spectatorforfeitsnightwithoutlosingstreak", 2000, test::spectatorForfeitsNightWithoutLosingStreak);
        register(event, environment, "disconnectremovesparticipantandkeepscompletednights", 100, test::disconnectRemovesParticipantAndKeepsCompletedNights);
        register(event, environment, "duskslatebuildingsetcraftsandregisters", 100, test::duskslateBuildingSetCraftsAndRegisters);
        register(event, environment(event, "late_mobs"), "latemobsspawnandbonuslootdrops", 2000, test::lateMobsSpawnAndBonusLootDrops);
        register(event, environment, "nightbossbartracksnightandclears", 100, test::nightBossBarTracksNightAndClears);
        register(event, environment, "advancementsloadandawardwithstreaks", 100, test::advancementsLoadAndAwardWithStreaks);
        register(event, environment, "deathondawntickdoesnotawardanothernight", 100, test::deathOnDawnTickDoesNotAwardAnotherNight);
        register(event, environment, "mineddawnlanternkeepsitscharge", 100, test::minedDawnLanternKeepsItsCharge);
        register(event, environment(event, "lantern_burn"), "movingadawnlanterndoesnotdelayitsburn", 1400, test::movingADawnLanternDoesNotDelayItsBurn);
        register(event, environment, "dawnlanternchargesdrainsandwards", 100, test::dawnLanternChargesDrainsAndWards);
        register(event, environment, "waystonebuildsfloorandlightslantern", 100, test::waystoneBuildsFloorAndLightsLantern);
        register(event, environment, "duskwraithspawnsblindsanddropsessence", 100, test::duskwraithSpawnsBlindsAndDropsEssence);
        register(event, environment, "chargeddawnlanternwardsnewdarkness", 100, test::chargedDawnLanternWardsNewDarkness);
        register(event, environment(event, "wraith_walls"), "duskwraithpassesthroughwalls", 2000, test::duskwraithPassesThroughWalls);
        register(event, environment(event, "wraith_prey"), "duskwraithkeepstoitsprey", 2000, test::duskwraithKeepsToItsPrey);
        register(event, environment(event, "idle_wraith"), "idleplayerisfoundbyduskwraith", 2000, test::idlePlayerIsFoundByDuskwraith);
        register(event, environment, "gloamhoundslowsanddropsloot", 100, test::gloamhoundSlowsAndDropsLoot);
        register(event, environment, "dimensionhasitsownsurface", 100, test::dimensionHasItsOwnSurface);
        register(event, environment, "duskbloomgrowsonlyonturf", 100, test::duskbloomGrowsOnlyOnTurf);
    }

    private static Holder<?> environment(RegisterGameTestsEvent event, String name) {
        return event.registerEnvironment(
                Identifier.fromNamespaceAndPath("duskward_test", name),
                new TestEnvironmentDefinition.AllOf());
    }

    private static void register(RegisterGameTestsEvent event, Holder<?> environment, String name,
            int maxTicks, Consumer<GameTestHelper> body) {
        register(event, environment, name, maxTicks, false, body);
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static void register(RegisterGameTestsEvent event, Holder<?> environment, String name,
            int maxTicks, boolean skyAccess, Consumer<GameTestHelper> body) {
        Identifier empty = Identifier.fromNamespaceAndPath("minecraft", "empty");
*///?}
//? if >=26.3 {
/*        TestData data = new TestData(environment, net.minecraft.world.level.Level.OVERWORLD,
                empty, maxTicks, 0, true, Rotation.NONE, false, 1, 1, skyAccess, 0);
*///?} elif >=1.21.11 {
/*        TestData data = new TestData(environment, empty, maxTicks, 0, true, Rotation.NONE,
                false, 1, 1, skyAccess);
*///?}
//? if >=1.21.11 {
/*        event.registerTest(
                Identifier.fromNamespaceAndPath("duskward_test", name),
                testData -> new MethodGameTest(testData, body), data);
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static final class MethodGameTest extends GameTestInstance {
        private final Consumer<GameTestHelper> body;

        private MethodGameTest(TestData data, Consumer<GameTestHelper> body) {
            super(data);
            this.body = body;
        }

        @Override
        public void run(GameTestHelper helper) {
            body.accept(helper);
        }

        @Override
        public MapCodec<? extends GameTestInstance> codec() {
            return FunctionGameTestInstance.CODEC;
        }

        @Override
        protected MutableComponent typeDescription() {
            return Component.literal("Duskward game test");
        }
    }
*///?}
}
