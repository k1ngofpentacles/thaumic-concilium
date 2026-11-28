package dev.movingcastle.thaumicconcilium.registry;

import dev.movingcastle.thaumicconcilium.ThaumicConcilium;
import dev.movingcastle.thaumicconcilium.block.DestabilizedCrystalBlock;
import dev.movingcastle.thaumicconcilium.block.DestabilizedCrystalBlockEntity;
import dev.movingcastle.thaumicconcilium.block.HexBlock;
import dev.movingcastle.thaumicconcilium.block.HexBlockEntity;
import dev.movingcastle.thaumicconcilium.block.VisCondenserBlock;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Blocks and block entities (phase 6a: the rift workshop). Block items are in {@link TCItems}. */
public final class TCBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(ThaumicConcilium.MODID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, ThaumicConcilium.MODID);

    /** Original: 0.7 hardness, 100 resistance, light 0.5 (7 of 15), stone sounds. */
    public static final DeferredBlock<HexBlock> HEX = BLOCKS.register("hex_of_predictability",
            () -> new HexBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).strength(0.7F, 100.0F).lightLevel(s -> 7)
                    .sound(SoundType.STONE).noLootTable().noOcclusion()));

    public static final DeferredBlock<DestabilizedCrystalBlock> DESTABILIZED_CRYSTAL = BLOCKS.register("destabilized_crystal",
            () -> new DestabilizedCrystalBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_PURPLE).strength(0.3F)
                    .lightLevel(s -> 8).sound(SoundType.AMETHYST_CLUSTER).noLootTable().noOcclusion()));

    public static final DeferredBlock<VisCondenserBlock> VIS_CONDENSER = BLOCKS.register("vis_condenser",
            () -> new VisCondenserBlock(BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(2.0F, 10.0F)
                    .sound(SoundType.STONE).noOcclusion()));

    /** Original: 3.0 hardness, 17 resistance, metal sounds. Made by a Quicksilver Elemental, not crafted. */
    public static final DeferredBlock<dev.movingcastle.thaumicconcilium.block.QuicksilverReactorBlock> QUICKSILVER_REACTOR = BLOCKS.register(
            "quicksilver_reactor", () -> new dev.movingcastle.thaumicconcilium.block.QuicksilverReactorBlock(
                    BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(3.0F, 17.0F).sound(SoundType.METAL).noOcclusion()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<dev.movingcastle.thaumicconcilium.block.QuicksilverReactorBlockEntity>> QUICKSILVER_REACTOR_BLOCK_ENTITY =
            BLOCK_ENTITIES.register("quicksilver_reactor", () -> BlockEntityType.Builder.of(
                    dev.movingcastle.thaumicconcilium.block.QuicksilverReactorBlockEntity::new, QUICKSILVER_REACTOR.get()).build(null));

    /** Original: 3.0 hardness, 17 resistance, metal sounds. Infused from a Quicksilver Reactor. */
    public static final DeferredBlock<dev.movingcastle.thaumicconcilium.block.FleshCrucibleBlock> FLESH_CRUCIBLE = BLOCKS.register(
            "flesh_crucible", () -> new dev.movingcastle.thaumicconcilium.block.FleshCrucibleBlock(
                    BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(3.0F, 17.0F).sound(SoundType.METAL).noOcclusion()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<dev.movingcastle.thaumicconcilium.block.FleshCrucibleBlockEntity>> FLESH_CRUCIBLE_BLOCK_ENTITY =
            BLOCK_ENTITIES.register("flesh_crucible", () -> BlockEntityType.Builder.of(
                    dev.movingcastle.thaumicconcilium.block.FleshCrucibleBlockEntity::new, FLESH_CRUCIBLE.get()).build(null));

    /** Phase 5c placeholder: a broken hex's ring stone, landed 8 to 12 blocks out. Hard, no loot. */
    public static final DeferredBlock<dev.movingcastle.thaumicconcilium.block.AnchorBlock> ANCHOR = BLOCKS.register("vessel_anchor",
            () -> new dev.movingcastle.thaumicconcilium.block.AnchorBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK)
                    .strength(25.0F, 1200.0F).sound(SoundType.STONE).lightLevel(s -> 4).noLootTable().noOcclusion()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<HexBlockEntity>> HEX_BLOCK_ENTITY = BLOCK_ENTITIES.register(
            "hex_of_predictability", () -> BlockEntityType.Builder.of(HexBlockEntity::new, HEX.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<DestabilizedCrystalBlockEntity>> DESTABILIZED_CRYSTAL_BLOCK_ENTITY =
            BLOCK_ENTITIES.register("destabilized_crystal",
                    () -> BlockEntityType.Builder.of(DestabilizedCrystalBlockEntity::new, DESTABILIZED_CRYSTAL.get()).build(null));

    /** Original: 3.0 hardness, 17 resistance, metal sounds. Built over a bed with a wand, also craftable as an item. */
    public static final DeferredBlock<dev.movingcastle.thaumicconcilium.block.LithographerBlock> LITHOGRAPHER = BLOCKS.register("lithographer",
            () -> new dev.movingcastle.thaumicconcilium.block.LithographerBlock(BlockBehaviour.Properties.of().mapColor(MapColor.GOLD)
                    .strength(3.0F, 17.0F).sound(SoundType.METAL).noOcclusion()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<dev.movingcastle.thaumicconcilium.block.LithographerBlockEntity>> LITHOGRAPHER_BLOCK_ENTITY =
            BLOCK_ENTITIES.register("lithographer", () -> BlockEntityType.Builder.of(
                    dev.movingcastle.thaumicconcilium.block.LithographerBlockEntity::new, LITHOGRAPHER.get()).build(null));

    /** Original: unbreakable, resistance 6000, cloth sounds. The Causal Bouillon's floor. */
    public static final DeferredBlock<net.minecraft.world.level.block.Block> VOID_REALITY = BLOCKS.register("void_reality",
            () -> new net.minecraft.world.level.block.Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK)
                    .strength(-1.0F, 6000.0F).sound(SoundType.WOOL).noLootTable()));

    /** Our own design (the idea is Thaumcraft 4's lifter): a greatwood and brass chamber, a full block. */
    public static final DeferredBlock<dev.movingcastle.thaumicconcilium.block.ArcaneLevitatorBlock> ARCANE_LEVITATOR = BLOCKS.register("arcane_levitator",
            () -> new dev.movingcastle.thaumicconcilium.block.ArcaneLevitatorBlock(BlockBehaviour.Properties.of().mapColor(MapColor.WOOD)
                    .strength(2.0F, 6.0F).sound(SoundType.WOOD)));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<dev.movingcastle.thaumicconcilium.block.ArcaneLevitatorBlockEntity>> ARCANE_LEVITATOR_BLOCK_ENTITY =
            BLOCK_ENTITIES.register("arcane_levitator", () -> BlockEntityType.Builder.of(
                    dev.movingcastle.thaumicconcilium.block.ArcaneLevitatorBlockEntity::new, ARCANE_LEVITATOR.get()).build(null));

    /** Phase 5d: placed on a subdued Vessel's anchor shard, feeds it Botania mana. Registered always, inert without Botania (no class of Botania's is touched here). */
    public static final DeferredBlock<dev.movingcastle.thaumicconcilium.block.VerdantCapitalBlock> VERDANT_CAPITAL = BLOCKS.register("verdant_capital",
            () -> new dev.movingcastle.thaumicconcilium.block.VerdantCapitalBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GREEN)
                    .strength(3.0F, 12.0F).sound(SoundType.WOOD).noOcclusion())); // cycle 4b: the model is a collar, an axle and a turning rotor

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<dev.movingcastle.thaumicconcilium.block.VerdantCapitalBlockEntity>> VERDANT_CAPITAL_BLOCK_ENTITY =
            BLOCK_ENTITIES.register("verdant_capital", () -> BlockEntityType.Builder.of(
                    dev.movingcastle.thaumicconcilium.block.VerdantCapitalBlockEntity::new, VERDANT_CAPITAL.get()).build(null));

    /** Phase 5d cycle 3: the grove's mana pond (still source-only fluid, no bucket, light 12). Fluids register before blocks, so the fluid is ready here. */
    public static final DeferredBlock<dev.movingcastle.thaumicconcilium.block.ManaPondBlock> MANA_POND = BLOCKS.register("mana_pond",
            () -> new dev.movingcastle.thaumicconcilium.block.ManaPondBlock(TCFluids.MANA_POND.get(),
                    BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_BLUE).noCollission().strength(100.0F).noLootTable()
                            .lightLevel(s -> TCFluids.LIGHT).liquid().pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY)));

    /** Phase 8-4: original hardness 0, resistance 6000, stone sounds; drops itself. */
    public static final DeferredBlock<dev.movingcastle.thaumicconcilium.block.SolidVoidBlock> SOLID_VOID = BLOCKS.register("solid_void",
            () -> new dev.movingcastle.thaumicconcilium.block.SolidVoidBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK)
                    .strength(0.0F, 6000.0F).sound(SoundType.STONE)));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<dev.movingcastle.thaumicconcilium.block.SolidVoidBlockEntity>> SOLID_VOID_BLOCK_ENTITY =
            BLOCK_ENTITIES.register("solid_void", () -> BlockEntityType.Builder.of(
                    dev.movingcastle.thaumicconcilium.block.SolidVoidBlockEntity::new, SOLID_VOID.get()).build(null));

    /**
     * U-2. Original: flesh material, hardness 0.7, resistance 1.0, light 7, "gore" sound (here the honey block's, the squelchiest host
     * type), no occlusion. The brain is drawn by the block entity renderer; particles use Thaumaturge's flesh block.
     */
    public static final DeferredBlock<dev.movingcastle.thaumicconcilium.block.RedPoweredMindBlock> RED_POWERED_MIND = BLOCKS.register(
            "red_powered_mind", () -> new dev.movingcastle.thaumicconcilium.block.RedPoweredMindBlock(
                    BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_RED).strength(0.7F, 1.0F).lightLevel(s -> 7)
                            .sound(SoundType.HONEY_BLOCK).noOcclusion()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<dev.movingcastle.thaumicconcilium.block.RedPoweredMindBlockEntity>> RED_POWERED_MIND_BLOCK_ENTITY =
            BLOCK_ENTITIES.register("red_powered_mind", () -> BlockEntityType.Builder.of(
                    dev.movingcastle.thaumicconcilium.block.RedPoweredMindBlockEntity::new, RED_POWERED_MIND.get()).build(null));

    private TCBlocks() {
    }
}
