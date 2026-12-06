package me.wheelershigley.www.solace_jobs.data.jobs;

import me.wheelershigley.www.solace_jobs.IdentifierHelper;
import me.wheelershigley.www.solace_jobs.compatibility.DandelionCompatibility;
import me.wheelershigley.www.solace_jobs.compatibility.DandelionIcon;
import me.wheelershigley.www.solace_jobs.compatibility.FriendsAndFoesCompatibility;
import me.wheelershigley.www.solace_jobs.compatibility.LootrCompatibility;
import me.wheelershigley.www.solace_jobs.rewards.ActionReward;
import me.wheelershigley.www.solace_jobs.rewards.ActionType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Set;

import static me.wheelershigley.www.solace_jobs.IdentifierHelper.*;

public class DefaultJobs {
    private static final DandelionCompatibility      DANDELION_COMPATIBILITY        = new DandelionCompatibility()     ;
    private static final LootrCompatibility          LOOTR_COMPATIBILITY            = new LootrCompatibility()         ;
    private static final FriendsAndFoesCompatibility FRIENDS_AND_FOES_COMPATIBILITY = new FriendsAndFoesCompatibility();

    //TODO: fix items to be identifiers
    public static final JobDefinition HUNTER; static {
        HUNTER = new JobDefinition(
            solaceJobsIdentifier("hunter"),
            identifierOf( DANDELION_COMPATIBILITY.getOrDefault(DandelionIcon.SWORD, true, Items.DIAMOND_SWORD) ),
            identifierOf( DANDELION_COMPATIBILITY.getOrDefault(DandelionIcon.SWORD, false, Items.WOODEN_SWORD) ),
            new LinkedHashSet<>()
        );

        HUNTER.addReward(
            getIdentifiedReward(
                "common",
                Set.of(
                    EntityTypes.ZOMBIE, EntityTypes.ZOMBIE_VILLAGER, EntityTypes.ZOMBIE_HORSE,
                    EntityTypes.HUSK, EntityTypes.CAMEL_HUSK, EntityTypes.PARCHED,
                    EntityTypes.SKELETON, EntityTypes.BOGGED, EntityTypes.STRAY, EntityTypes.SKELETON_HORSE,
                    EntityTypes.SPIDER, EntityTypes.CAVE_SPIDER, EntityTypes.SILVERFISH,
                    EntityTypes.SLIME, EntityTypes.SULFUR_CUBE, EntityTypes.MAGMA_CUBE,
                    EntityTypes.CREEPER, EntityTypes.PHANTOM,
                    EntityTypes.BLAZE, EntityTypes.BREEZE,
                    EntityTypes.GHAST, EntityTypes.HOGLIN, EntityTypes.ZOGLIN,
                    EntityTypes.PIGLIN, EntityTypes.PIGLIN_BRUTE, EntityTypes.ZOMBIFIED_PIGLIN,
                    EntityTypes.WITHER_SKELETON,
                    EntityTypes.ENDERMAN, EntityTypes.ENDERMITE, EntityTypes.SHULKER
                ),
                ActionType.KILL,
                0, 7.4, 0.008
            )
        );
        HUNTER.addReward(
            getIdentifiedReward(
                "golem",
                Set.of(
                    EntityTypes.COPPER_GOLEM, EntityTypes.IRON_GOLEM, EntityTypes.SNOW_GOLEM,
                    EntityTypes.VILLAGER, EntityTypes.WANDERING_TRADER,
                    EntityTypes.ALLAY, EntityTypes.HAPPY_GHAST
                ),
                ActionType.KILL,
                0, 0.5, 0
            )
        );
        HUNTER.addReward(
            getIdentifiedReward(
                "raid",
                Set.of(
                    EntityTypes.WITCH,
                    EntityTypes.EVOKER, EntityTypes.PILLAGER,
                    EntityTypes.RAVAGER, EntityTypes.VEX, EntityTypes.VINDICATOR
                ),
                ActionType.KILL,
                0, 3, 0.05
            )
        );
        HUNTER.addReward(
            getIdentifiedReward(
                "boss",
                Set.of(
                    EntityTypes.WARDEN, EntityTypes.WITHER, EntityTypes.ENDER_DRAGON
                ),
                ActionType.KILL,
                7, 140, 0.2
            )
        );
    }

    public static final JobDefinition MINER; static {
        MINER = new JobDefinition(
            solaceJobsIdentifier("miner"),
            identifierOf( DANDELION_COMPATIBILITY.getOrDefault(DandelionIcon.PICKAXE, true, Items.DIAMOND_PICKAXE) ),
            identifierOf( DANDELION_COMPATIBILITY.getOrDefault(DandelionIcon.PICKAXE, false, Items.WOODEN_PICKAXE) ),
            new LinkedHashSet<>()
        );

        MINER.addReward(
            getIdentifiedBreakReward(
                "common_ores",
                Set.of(
                    Blocks.COAL_ORE, Blocks.IRON_ORE, Blocks.COPPER_ORE, Blocks.GOLD_ORE,
                    Blocks.NETHER_GOLD_ORE, Blocks.NETHER_QUARTZ_ORE
                ),
                0, 10, 0.06
            )
        );
        MINER.addReward(
            getIdentifiedBreakReward(
                "uncommon_ores",
                Set.of(
                    Blocks.REDSTONE_ORE, Blocks.EMERALD_ORE, Blocks.LAPIS_ORE, Blocks.GOLD_ORE,
                    Blocks.DEEPSLATE_IRON_ORE, Blocks.DEEPSLATE_REDSTONE_ORE, Blocks.DEEPSLATE_COPPER_ORE
                ),
                0, 20, 0.12
            )
        );
        MINER.addReward(
            getIdentifiedBreakReward(
                "rare_ores",
                Set.of(
                    Blocks.DEEPSLATE_LAPIS_ORE, Blocks.DEEPSLATE_DIAMOND_ORE, Blocks.DEEPSLATE_COAL_ORE, Blocks.ANCIENT_DEBRIS
                ),
                0, 40, 0.24
            )
        );
        MINER.addReward(
            getIdentifiedBreakReward(
                "very_rare_ores",
                Set.of(
                    Blocks.DEEPSLATE_EMERALD_ORE, Blocks.DIAMOND_ORE
                ),
                0, 80, 0.48
            )
        );
        MINER.addReward(
            getIdentifiedBreakReward(
                "simple_stones",
                Set.of(Blocks.STONE, Blocks.GRANITE, Blocks.DIORITE, Blocks.ANDESITE),
                0, 0.1, 0.001
            )
        );
        MINER.addReward(
            getIdentifiedBreakReward(
                "uncommon_stones",
                Set.of(
                    Blocks.CALCITE, Blocks.SMOOTH_BASALT,
                    Blocks.TUFF, Blocks.OBSIDIAN,
                    Blocks.DRIPSTONE_BLOCK, Blocks.POINTED_DRIPSTONE,
                    Blocks.CINNABAR, Blocks.SULFUR, Blocks.POTENT_SULFUR, Blocks.SULFUR_SPIKE
                ),
                0.03, 0.3, 0.002
            )
        );
        MINER.addReward(
            getIdentifiedBreakReward(
                "nether_stones",
                Set.of(
                    Blocks.NETHERRACK, Blocks.BLACKSTONE, Blocks.MAGMA_BLOCK, Blocks.BASALT,
                    Blocks.CRIMSON_NYLIUM, Blocks.WARPED_NYLIUM
                ),
                0.0004, 0.04, 0.0006
            )
        );
        MINER.addReward(
            getIdentifiedBreakReward(
                "end_stones",
                Set.of(Blocks.END_STONE),
                0.015, 2, 0.01
            )
        );
        MINER.addReward(
            getIdentifiedBreakReward(
                "sandstones",
                Set.of(Blocks.SANDSTONE, Blocks.RED_SANDSTONE),
                0.02, 0.7, 0.002
            )
        );
        MINER.addReward(
            getIdentifiedBreakReward(
                "ices",
                Set.of(Blocks.ICE, Blocks.PACKED_ICE, Blocks.BLUE_ICE),
                0.002, 0.3, 0.001
            )
        );
        MINER.addReward(
            getIdentifiedBreakReward(
                "corals",
                Set.of(Blocks.TUBE_CORAL, Blocks.BRAIN_CORAL, Blocks.BUBBLE_CORAL, Blocks.FIRE_CORAL, Blocks.HORN_CORAL),
                0.05, 1.2, 0.01
            )
        );
        MINER.addReward(
            getIdentifiedBreakReward(
                "amethysts",
                Set.of(
                    Blocks.AMETHYST_BLOCK, Blocks.BUDDING_AMETHYST,
                    Blocks.SMALL_AMETHYST_BUD, Blocks.MEDIUM_AMETHYST_BUD, Blocks.LARGE_AMETHYST_BUD, Blocks.AMETHYST_CLUSTER
                ),
                0.04, 0.4, 0.005
            )
        );
    }

    public static final JobDefinition LUMBERJACK; static {
        LUMBERJACK = new JobDefinition(
            solaceJobsIdentifier("lumberjack"),
            identifierOf( DANDELION_COMPATIBILITY.getOrDefault(DandelionIcon.AXE, true, Items.DIAMOND_AXE) ),
            identifierOf( DANDELION_COMPATIBILITY.getOrDefault(DandelionIcon.AXE, false, Items.WOODEN_AXE) ),
            new LinkedHashSet<>()
        );

        LUMBERJACK.addReward(
            getIdentifiedBreakReward(
                "logs",
                Set.of(
                    Blocks.OAK_LOG, Blocks.BIRCH_LOG, Blocks.SPRUCE_LOG, Blocks.JUNGLE_LOG,
                    Blocks.DARK_OAK_LOG, Blocks.ACACIA_LOG,
                    Blocks.MANGROVE_LOG, Blocks.CHERRY_LOG, Blocks.PALE_OAK_LOG
                ),
                0.004, 1.3, 0.013
            )
        );
    }

    public static final JobDefinition EXCAVATOR; static {
        EXCAVATOR = new JobDefinition(
            solaceJobsIdentifier("excavator"),
            identifierOf( DANDELION_COMPATIBILITY.getOrDefault(DandelionIcon.SHOVEL, true, Items.DIAMOND_SHOVEL) ),
            identifierOf( DANDELION_COMPATIBILITY.getOrDefault(DandelionIcon.SHOVEL, false, Items.WOODEN_SHOVEL) ),
            new LinkedHashSet<>()
        );

        EXCAVATOR.addReward(
            getIdentifiedBreakReward(
                "grasses",
                Set.of(Blocks.GRASS_BLOCK, Blocks.MYCELIUM, Blocks.PODZOL),
                0.02, 0.16, 0.0016
            )
        );
        EXCAVATOR.addReward(
            getIdentifiedBreakReward(
                "dirts",
                Set.of(Blocks.DIRT, Blocks.DIRT_PATH, Blocks.COARSE_DIRT, Blocks.ROOTED_DIRT, Blocks.FARMLAND),
                0.01, 0.25, 0.00264
            )
        );
        EXCAVATOR.addReward(
            getIdentifiedBreakReward(
                "clays",
                Set.of(Blocks.CLAY, Blocks.MUD, Blocks.MUDDY_MANGROVE_ROOTS),
                0.04, 2, 0.005
            )
        );
        EXCAVATOR.addReward(
            getIdentifiedBreakReward(
                "sands",
                Set.of(Blocks.SAND, Blocks.RED_SAND, Blocks.GRAVEL),
                0.01, 5, 0.00245
            )
        );
        EXCAVATOR.addReward(
            getIdentifiedBreakReward(
                "snow",
                Set.of(Blocks.SNOW, Blocks.SNOW_BLOCK),
                0.002, 0.2, 0.0001
            )
        );
        EXCAVATOR.addReward(
            getIdentifiedBreakReward(
                "souls",
                Set.of(Blocks.SOUL_SAND, Blocks.SOUL_SOIL),
                0.1, 2.5, 0.0015
            )
        );
    }

    public static final JobDefinition FARMER; static {
        FARMER = new JobDefinition(
            solaceJobsIdentifier("farmer"),
            identifierOf( DANDELION_COMPATIBILITY.getOrDefault(DandelionIcon.HOE, true, Items.DIAMOND_HOE) ),
            identifierOf( DANDELION_COMPATIBILITY.getOrDefault(DandelionIcon.HOE, false, Items.WOODEN_HOE) ),
            new LinkedHashSet<>()
        );

        FARMER.addReward(
            getIdentifiedBreakReward(
                "harvest",
                Set.of(
                    Blocks.WHEAT, Blocks.CARROTS, Blocks.POTATOES, Blocks.BEETROOTS,
                    Blocks.SUGAR_CANE, Blocks.CACTUS
                ),
                0.2, 9, 0.01
            )
        );
        FARMER.addReward(
            getIdentifiedBreakReward(
                "stemmed_harvest",
                Set.of(Blocks.PUMPKIN, Blocks.MELON),
                0.2, 4, 0.004
            )
        );
        FARMER.addReward(
            getIdentifiedReward(
                "disinfection",
                Set.of(
                    EntityTypes.MOOSHROOM
                ),
                ActionType.SHEAR,
                2.2, 26.7, 2.6666
            )
        );
        FRIENDS_AND_FOES_COMPATIBILITY.addFarmerReward();

        Set<Object> farmlikeAnimals = Set.of(
            EntityTypes.COW, EntityTypes.SHEEP, EntityTypes.CHICKEN, EntityTypes.PIG, EntityTypes.MOOSHROOM,
            EntityTypes.HORSE, EntityTypes.MULE, EntityTypes.DONKEY, EntityTypes.CAMEL,
            EntityTypes.LLAMA, EntityTypes.TRADER_LLAMA, EntityTypes.GOAT,
            EntityTypes.WOLF, EntityTypes.CAT, EntityTypes.OCELOT,
            EntityTypes.PANDA, EntityTypes.POLAR_BEAR,
            EntityTypes.RABBIT, EntityTypes.FOX, EntityTypes.ARMADILLO, EntityTypes.SNIFFER,
            EntityTypes.TURTLE, EntityTypes.AXOLOTL, EntityTypes.FROG, EntityTypes.TADPOLE,
            EntityTypes.STRIDER
        );
        FARMER.addReward(
            getIdentifiedReward(
                "husbandry",
                farmlikeAnimals,
                ActionType.BREED,
                0, 20, 0.05
            )
        );
        FARMER.addReward(
            getIdentifiedReward(
                "butchery",
                farmlikeAnimals,
                ActionType.KILL,
                0, 8, 0.088
            )
        );
    }

    public static final JobDefinition FISHER; static {
        FISHER = new JobDefinition(
            solaceJobsIdentifier("fisher"),
            identifierOf( DANDELION_COMPATIBILITY.getOrDefault(DandelionIcon.FISHING_ROD, true, Items.BREEZE_ROD) ),
            identifierOf( DANDELION_COMPATIBILITY.getOrDefault(DandelionIcon.FISHING_ROD, false, Items.STICK    ) ),
            new LinkedHashSet<>()
        );

        FISHER.addReward(
            getIdentifiedReward(
                "fishes",
                Set.of(
                    Items.COD, Items.SALMON, Items.PUFFERFISH, Items.TROPICAL_FISH,
                    Items.NAUTILUS_SHELL
                ),
                ActionType.FISH,
                0, 36, 0.345
            )
        );
        FISHER.addReward(
            getIdentifiedReward(
                "manual",
                Set.of(
                    EntityTypes.COD, EntityTypes.SALMON, EntityTypes.PUFFERFISH, EntityTypes.TROPICAL_FISH,
                    EntityTypes.DOLPHIN, EntityTypes.SQUID, EntityTypes.GLOW_SQUID,
                    EntityTypes.NAUTILUS, EntityTypes.ZOMBIE_NAUTILUS
                ),
                ActionType.KILL,
                0, 1, 0.088
            )
        );
        FISHER.addReward(
            getIdentifiedReward(
                "defense",
                Set.of(
                    EntityTypes.GUARDIAN, EntityTypes.ELDER_GUARDIAN,
                    EntityTypes.DROWNED
                ),
                ActionType.KILL,
                0, 0.2, 0.005
            )
        );
    }

    public static final JobDefinition EXPLORER; static {
        EXPLORER = new JobDefinition(
            solaceJobsIdentifier("explorer"),
            identifierOf( DANDELION_COMPATIBILITY.getOrDefault(DandelionIcon.BRUSH, true, Items.BONE  ) ),
            identifierOf( DANDELION_COMPATIBILITY.getOrDefault(DandelionIcon.BRUSH, false, Items.STICK) ),
            new LinkedHashSet<>()
        );

        // Overworld

        EXPLORER.addReward(
            getIdentifiedReward(
                "brushables",
                Set.of(
                    Blocks.SUSPICIOUS_GRAVEL, Blocks.SUSPICIOUS_SAND
                ),
                ActionType.BRUSH,
                1.2, 6, 0.07
            )
        );
        LOOTR_COMPATIBILITY.addBrushablesReward();

        EXPLORER.addReward(
            getIdentifiedReward(
                "dungeon",
                Set.of(Blocks.MOSSY_COBBLESTONE, Blocks.SPAWNER),
                ActionType.BREAK,
                0.2, 5, 0.03
            )
        );
        EXPLORER.addReward(
            getIdentifiedReward(
                "mineshaft",
                Set.of(
                    Blocks.OAK_PLANKS, Blocks.OAK_FENCE,
                    Blocks.DARK_OAK_PLANKS, Blocks.DARK_OAK_FENCE
                ),
                ActionType.BREAK,
                0.1, 2, 0.01
            )
        );
        EXPLORER.addReward(
            getIdentifiedReward(
                "trail_ruins",
                Set.of(
                    Blocks.MUD_BRICKS, Blocks.MUD_BRICK_STAIRS, Blocks.MUD_BRICK_SLAB,
                    Blocks.BRICKS, Blocks.BRICK_STAIRS, Blocks.BRICK_SLAB,
                    Blocks.GLAZED_TERRACOTTA.yellow(), Blocks.GLAZED_TERRACOTTA.lightGray(),
                    Blocks.GLAZED_TERRACOTTA.orange(), Blocks.GLAZED_TERRACOTTA.lightBlue(), Blocks.GLAZED_TERRACOTTA.black()
                ),
                ActionType.BREAK,
                0.2, 2.4, 0.24
            )
        );
        EXPLORER.addReward(
            getIdentifiedReward(
                "stronghold",
                Set.of(
                    Blocks.STONE_BRICKS, Blocks.MOSSY_STONE_BRICKS, Blocks.CRACKED_STONE_BRICKS,
                    Blocks.INFESTED_STONE_BRICKS, Blocks.INFESTED_CHISELED_STONE_BRICKS, Blocks.INFESTED_CRACKED_STONE_BRICKS,
                    Blocks.SMOOTH_STONE_SLAB, Blocks.COBBLESTONE_STAIRS, Blocks.IRON_DOOR, Blocks.IRON_BARS,
                    Blocks.BOOKSHELF
                ),
                ActionType.BREAK,
                0.06, 1, 0.01
            )
        );
        EXPLORER.addReward(
            getIdentifiedReward(
                "trial_chamber",
                Set.of(
                    Blocks.COPPER_BLOCK.waxed().unaffected(), Blocks.COPPER_BLOCK.waxed().oxidized(),
                    Blocks.CHISELED_COPPER.waxed().unaffected(), Blocks.CHISELED_COPPER.waxed().oxidized(),
                    Blocks.CUT_COPPER_STAIRS.waxed().unaffected(), Blocks.CUT_COPPER_STAIRS.waxed().oxidized(),
                    Blocks.CUT_COPPER_SLAB.waxed().unaffected(),
                    Blocks.COPPER_GRATE.waxed().unaffected(), Blocks.COPPER_GRATE.waxed().oxidized(),
                    Blocks.CUT_COPPER.waxed().oxidized(),
                    Blocks.COPPER_BULB.waxed().unaffected(), Blocks.COPPER_BULB.waxed().oxidized(),
                    Blocks.COPPER_DOOR.waxed().unaffected(), Blocks.COPPER_TRAPDOOR.waxed().oxidized(),
                    Blocks.TUFF_BRICKS, Blocks.POLISHED_TUFF, Blocks.CHISELED_TUFF, Blocks.CHISELED_TUFF_BRICKS,
                    Blocks.VAULT, Blocks.TRIAL_SPAWNER
                ),
                ActionType.BREAK,
                0.1, 1, 0.005
            )
        );
        //TODO?: Woodland mansion
        EXPLORER.addReward(
            getIdentifiedReward(
                "ancient_city_blocks",
                Set.of(
                    Blocks.CHISELED_DEEPSLATE, Blocks.CRACKED_DEEPSLATE_BRICKS, Blocks.CRACKED_DEEPSLATE_TILES,
                    Blocks.COBBLED_DEEPSLATE, Blocks.COBBLED_DEEPSLATE_SLAB, Blocks.COBBLED_DEEPSLATE_STAIRS, Blocks.COBBLED_DEEPSLATE_WALL,
                    Blocks.POLISHED_DEEPSLATE, Blocks.POLISHED_DEEPSLATE_SLAB, Blocks.POLISHED_DEEPSLATE_STAIRS, Blocks.POLISHED_DEEPSLATE_WALL,
                    Blocks.DEEPSLATE_BRICKS, Blocks.DEEPSLATE_BRICK_SLAB, Blocks.DEEPSLATE_BRICK_STAIRS, Blocks.DEEPSLATE_BRICK_WALL,
                    Blocks.DEEPSLATE_TILES, Blocks.DEEPSLATE_TILE_SLAB, Blocks.DEEPSLATE_TILE_STAIRS, Blocks.DEEPSLATE_TILE_WALL,
                    Blocks.REINFORCED_DEEPSLATE
                ),
                ActionType.BREAK,
                0.4, 0.2, 0.01
            )
        );
        EXPLORER.addReward(
            getIdentifiedReward(
                "ancient_city_infection",
                Set.of(
                    Blocks.SCULK,
                    Blocks.SCULK_CATALYST,
                    Blocks.SCULK_SENSOR,
                    Blocks.SCULK_SHRIEKER,
                    Blocks.SCULK_VEIN
                ),
                ActionType.BREAK,
                0, 0.1, 0.001
            )
        );
        EXPLORER.addReward(
            getIdentifiedReward(
                "ocean_monument",
                Set.of(
                    Blocks.PRISMARINE, Blocks.PRISMARINE_BRICKS, Blocks.DARK_PRISMARINE, Blocks.SEA_LANTERN,
                    Blocks.SPONGE, Blocks.WET_SPONGE
                ),
                ActionType.BREAK,
                0.05, 0.05, 0.005
            )
        );
        //TODO?: Ocean Ruins
        //TODO?: Shipwrecks

        // Nether

        EXPLORER.addReward(
            getIdentifiedReward(
                "bastion",
                Set.of(
                    Blocks.POLISHED_BLACKSTONE_BRICKS, Blocks.POLISHED_BLACKSTONE_STAIRS,
                    Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS,
                    Blocks.CHISELED_POLISHED_BLACKSTONE, Blocks.BLACKSTONE_STAIRS, Blocks.BLACKSTONE_SLAB,
                    Blocks.GILDED_BLACKSTONE
                ),
                ActionType.BREAK,
                0.02, 0.02, 0.002
            )
        );
        EXPLORER.addReward(
            getIdentifiedReward(
                "nether_fortress",
                Set.of(
                    Blocks.NETHER_BRICKS, Blocks.NETHER_BRICK_FENCE
                ),
                ActionType.BREAK,
                0.005, 0.005, 0.001
            )
        );

        //TODO?: Ruined Portal

        // End

        EXPLORER.addReward(
            getIdentifiedReward(
                "end_city",
                Set.of(
                    Blocks.PURPUR_BLOCK, Blocks.PURPUR_PILLAR, Blocks.PURPUR_STAIRS, Blocks.PURPUR_SLAB,
                    Blocks.END_STONE_BRICKS,
                    Blocks.END_ROD
                ),
                ActionType.BREAK,
                0.04, 0.04, 0.01
            )
        );

        // Features

        EXPLORER.addReward(
            getIdentifiedReward(
                "fossil",
                Set.of(Blocks.BONE_BLOCK),
                ActionType.BREAK,
                2.4, 8, 0.05
            )
        );
        //TODO?: Geode
        //TODO?: End Spike

    }

    private static IdentifiableReward getIdentifiedBreakReward(
        String name,
        Set<Object> set,
        double experience, double job_experience, double currency
    ) {
        return new IdentifiableReward(
            new IdentifiableSource<>(
                IdentifierHelper.solaceJobsIdentifier(name),
                getIdentifiers(set)
            ),
            new ActionReward(experience, job_experience, currency)
        );
    }
    public static IdentifiableReward getIdentifiedReward(
            String name,
            Set<Object> set,
            ActionType actionType,
            double experience, double job_experience, double currency
    ) {
        return new IdentifiableReward(
            new IdentifiableSource<>(
                IdentifierHelper.solaceJobsIdentifier(name),
                actionType,
                getIdentifiers(set)
            ),
            new ActionReward(experience, job_experience, currency)
        );
    }
    private static Set<Identifier> getIdentifiers(Set<Object> set) {
        Set<Identifier> result = new HashSet<>();
        for(Object element : set) {
            if(element instanceof Block) {
                result.add(
                    BuiltInRegistries.BLOCK.getKey( (Block)element )
                );
            }
            if(element instanceof Item) {
                result.add(
                    BuiltInRegistries.ITEM.getKey( (Item)element )
                );
            }
            if(element instanceof EntityType<?>) {
                result.add(
                    BuiltInRegistries.ENTITY_TYPE.getKey( (EntityType<?>)element )
                );
            }
        }
        return result;
    }
}
