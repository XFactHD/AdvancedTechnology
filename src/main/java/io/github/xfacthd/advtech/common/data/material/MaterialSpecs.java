package io.github.xfacthd.advtech.common.data.material;

import com.google.common.collect.Sets;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.jspecify.annotations.Nullable;

import java.util.Arrays;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

final class MaterialSpecs {
    private static final Map<Material, Map<MaterialShape, ResolvableSpec>> MATERIAL_SPECS = Map.ofEntries(
            materialSpec(
                    Material.IRON,
                    VanillaMaterial.block(MaterialShape.ORE_BLOCK, Blocks.IRON_ORE, Items.IRON_ORE),
                    VanillaMaterial.block(MaterialShape.DEEPSLATE_ORE_BLOCK, Blocks.DEEPSLATE_IRON_ORE, Items.DEEPSLATE_IRON_ORE),
                    VanillaMaterial.block(MaterialShape.RAW_ORE_BLOCK, Blocks.RAW_IRON_BLOCK, Items.RAW_IRON_BLOCK),
                    VanillaMaterial.block(MaterialShape.STORAGE_BLOCK, Blocks.IRON_BLOCK, Items.IRON_BLOCK),
                    VanillaMaterial.item(MaterialShape.RAW_ORE_CHUNK, Items.RAW_IRON),
                    CustomMaterial.item(MaterialShape.POWDERED),
                    VanillaMaterial.item(MaterialShape.INGOT, Items.IRON_INGOT),
                    VanillaMaterial.item(MaterialShape.NUGGET, Items.IRON_NUGGET),
                    CustomMaterial.item(MaterialShape.GEAR),
                    CustomMaterial.item(MaterialShape.PLATE)
            ),
            materialSpec(
                    Material.GOLD,
                    VanillaMaterial.block(MaterialShape.ORE_BLOCK, Blocks.GOLD_ORE, Items.GOLD_ORE),
                    VanillaMaterial.block(MaterialShape.DEEPSLATE_ORE_BLOCK, Blocks.DEEPSLATE_GOLD_ORE, Items.DEEPSLATE_GOLD_ORE),
                    VanillaMaterial.block(MaterialShape.RAW_ORE_BLOCK, Blocks.RAW_GOLD_BLOCK, Items.RAW_GOLD_BLOCK),
                    VanillaMaterial.block(MaterialShape.STORAGE_BLOCK, Blocks.GOLD_BLOCK, Items.GOLD_BLOCK),
                    VanillaMaterial.item(MaterialShape.RAW_ORE_CHUNK, Items.RAW_GOLD),
                    CustomMaterial.item(MaterialShape.POWDERED),
                    VanillaMaterial.item(MaterialShape.INGOT, Items.GOLD_INGOT),
                    VanillaMaterial.item(MaterialShape.NUGGET, Items.GOLD_NUGGET),
                    CustomMaterial.item(MaterialShape.GEAR),
                    CustomMaterial.item(MaterialShape.PLATE)
            ),
            materialSpec(
                    Material.COPPER,
                    VanillaMaterial.block(MaterialShape.ORE_BLOCK, Blocks.COPPER_ORE, Items.COPPER_ORE),
                    VanillaMaterial.block(MaterialShape.DEEPSLATE_ORE_BLOCK, Blocks.DEEPSLATE_COPPER_ORE, Items.DEEPSLATE_COPPER_ORE),
                    VanillaMaterial.block(MaterialShape.RAW_ORE_BLOCK, Blocks.RAW_COPPER_BLOCK, Items.RAW_COPPER_BLOCK),
                    VanillaMaterial.block(MaterialShape.STORAGE_BLOCK, Blocks.COPPER_BLOCK.weathering().unaffected(), Items.COPPER_BLOCK.weathering().unaffected()),
                    VanillaMaterial.item(MaterialShape.RAW_ORE_CHUNK, Items.RAW_COPPER),
                    CustomMaterial.item(MaterialShape.POWDERED),
                    VanillaMaterial.item(MaterialShape.INGOT, Items.COPPER_INGOT),
                    VanillaMaterial.item(MaterialShape.NUGGET, Items.COPPER_NUGGET),
                    CustomMaterial.item(MaterialShape.GEAR),
                    CustomMaterial.item(MaterialShape.PLATE)
            ),
            materialSpec(
                    Material.TIN,
                    CustomMaterial.block(MaterialShape.ORE_BLOCK, 3F, 3F, MapColor.STONE, BlockSoundSets.STONE),
                    CustomMaterial.block(MaterialShape.DEEPSLATE_ORE_BLOCK, 4.5F, 3F, MapColor.DEEPSLATE, BlockSoundSets.DEEPSLATE),
                    CustomMaterial.block(MaterialShape.RAW_ORE_BLOCK, 5F, 6F, MapColor.COLOR_LIGHT_GRAY, BlockSoundSets.STONE),
                    CustomMaterial.block(MaterialShape.STORAGE_BLOCK, 3F, 6F, MapColor.COLOR_LIGHT_GRAY, BlockSoundSets.METAL),
                    CustomMaterial.item(MaterialShape.RAW_ORE_CHUNK),
                    CustomMaterial.item(MaterialShape.POWDERED),
                    CustomMaterial.item(MaterialShape.INGOT),
                    CustomMaterial.item(MaterialShape.NUGGET),
                    CustomMaterial.item(MaterialShape.GEAR),
                    CustomMaterial.item(MaterialShape.PLATE)
            ),
            materialSpec(
                    Material.SILVER,
                    CustomMaterial.block(MaterialShape.ORE_BLOCK, 3F, 3F, MapColor.STONE, BlockSoundSets.STONE),
                    CustomMaterial.block(MaterialShape.DEEPSLATE_ORE_BLOCK, 4.5F, 3F, MapColor.DEEPSLATE, BlockSoundSets.DEEPSLATE),
                    CustomMaterial.block(MaterialShape.RAW_ORE_BLOCK, 5F, 6F, MapColor.METAL, BlockSoundSets.STONE),
                    CustomMaterial.block(MaterialShape.STORAGE_BLOCK, 3F, 6F, MapColor.METAL, BlockSoundSets.METAL),
                    CustomMaterial.item(MaterialShape.RAW_ORE_CHUNK),
                    CustomMaterial.item(MaterialShape.POWDERED),
                    CustomMaterial.item(MaterialShape.INGOT),
                    CustomMaterial.item(MaterialShape.NUGGET),
                    CustomMaterial.item(MaterialShape.GEAR),
                    CustomMaterial.item(MaterialShape.PLATE)
            ),
            materialSpec(
                    Material.LEAD,
                    CustomMaterial.block(MaterialShape.ORE_BLOCK, 3F, 3F, MapColor.STONE, BlockSoundSets.STONE),
                    CustomMaterial.block(MaterialShape.DEEPSLATE_ORE_BLOCK, 4.5F, 3F, MapColor.DEEPSLATE, BlockSoundSets.DEEPSLATE),
                    CustomMaterial.block(MaterialShape.RAW_ORE_BLOCK, 5F, 6F, MapColor.COLOR_GRAY, BlockSoundSets.STONE),
                    CustomMaterial.block(MaterialShape.STORAGE_BLOCK, 6F, 9F, MapColor.COLOR_GRAY, BlockSoundSets.METAL),
                    CustomMaterial.item(MaterialShape.RAW_ORE_CHUNK),
                    CustomMaterial.item(MaterialShape.POWDERED),
                    CustomMaterial.item(MaterialShape.INGOT),
                    CustomMaterial.item(MaterialShape.NUGGET),
                    CustomMaterial.item(MaterialShape.GEAR),
                    CustomMaterial.item(MaterialShape.PLATE)
            ),
            materialSpec(
                    Material.ALUMINUM,
                    CustomMaterial.block(MaterialShape.ORE_BLOCK, 3F, 3F, MapColor.STONE, BlockSoundSets.STONE),
                    CustomMaterial.block(MaterialShape.DEEPSLATE_ORE_BLOCK, 4.5F, 3F, MapColor.DEEPSLATE, BlockSoundSets.DEEPSLATE),
                    CustomMaterial.block(MaterialShape.RAW_ORE_BLOCK, 5F, 6F, MapColor.RAW_IRON, BlockSoundSets.STONE),
                    CustomMaterial.block(MaterialShape.STORAGE_BLOCK, 3F, 6F, MapColor.METAL, BlockSoundSets.METAL),
                    CustomMaterial.item(MaterialShape.RAW_ORE_CHUNK),
                    CustomMaterial.item(MaterialShape.POWDERED),
                    CustomMaterial.item(MaterialShape.INGOT),
                    CustomMaterial.item(MaterialShape.NUGGET),
                    CustomMaterial.item(MaterialShape.GEAR),
                    CustomMaterial.item(MaterialShape.PLATE)
            ),
            materialSpec(
                    Material.NICKEL,
                    CustomMaterial.block(MaterialShape.ORE_BLOCK, 3F, 3F, MapColor.STONE, BlockSoundSets.STONE),
                    CustomMaterial.block(MaterialShape.DEEPSLATE_ORE_BLOCK, 4.5F, 3F, MapColor.DEEPSLATE, BlockSoundSets.DEEPSLATE),
                    CustomMaterial.block(MaterialShape.RAW_ORE_BLOCK, 5F, 6F, MapColor.RAW_IRON, BlockSoundSets.STONE),
                    CustomMaterial.block(MaterialShape.STORAGE_BLOCK, 5F, 6F, MapColor.METAL, BlockSoundSets.METAL),
                    CustomMaterial.item(MaterialShape.RAW_ORE_CHUNK),
                    CustomMaterial.item(MaterialShape.POWDERED),
                    CustomMaterial.item(MaterialShape.INGOT),
                    CustomMaterial.item(MaterialShape.NUGGET),
                    CustomMaterial.item(MaterialShape.GEAR),
                    CustomMaterial.item(MaterialShape.PLATE)
            ),
            materialSpec(
                    Material.PLATINUM,
                    CustomMaterial.block(MaterialShape.ORE_BLOCK, 3F, 3F, MapColor.STONE, BlockSoundSets.STONE),
                    CustomMaterial.block(MaterialShape.DEEPSLATE_ORE_BLOCK, 4.5F, 3F, MapColor.DEEPSLATE, BlockSoundSets.DEEPSLATE),
                    CustomMaterial.block(MaterialShape.RAW_ORE_BLOCK, 5F, 6F, MapColor.COLOR_LIGHT_BLUE, BlockSoundSets.STONE),
                    CustomMaterial.block(MaterialShape.STORAGE_BLOCK, 5F, 6F, MapColor.COLOR_LIGHT_BLUE, BlockSoundSets.METAL),
                    CustomMaterial.item(MaterialShape.RAW_ORE_CHUNK),
                    CustomMaterial.item(MaterialShape.POWDERED),
                    CustomMaterial.item(MaterialShape.INGOT),
                    CustomMaterial.item(MaterialShape.NUGGET),
                    CustomMaterial.item(MaterialShape.GEAR),
                    CustomMaterial.item(MaterialShape.PLATE)
            ),
            materialSpec(
                    Material.ZIRCONIUM,
                    CustomMaterial.block(MaterialShape.ORE_BLOCK, 3F, 3F, MapColor.STONE, BlockSoundSets.STONE),
                    CustomMaterial.block(MaterialShape.DEEPSLATE_ORE_BLOCK, 4.5F, 3F, MapColor.DEEPSLATE, BlockSoundSets.DEEPSLATE),
                    CustomMaterial.block(MaterialShape.RAW_ORE_BLOCK, 5F, 6F, MapColor.RAW_IRON, BlockSoundSets.STONE),
                    CustomMaterial.block(MaterialShape.STORAGE_BLOCK, 6F, 7F, MapColor.METAL, BlockSoundSets.METAL),
                    CustomMaterial.item(MaterialShape.RAW_ORE_CHUNK),
                    CustomMaterial.item(MaterialShape.POWDERED),
                    CustomMaterial.item(MaterialShape.INGOT),
                    CustomMaterial.item(MaterialShape.NUGGET),
                    CustomMaterial.item(MaterialShape.GEAR),
                    CustomMaterial.item(MaterialShape.PLATE)
            ),
            materialSpec(
                    Material.STEEL,
                    CustomMaterial.block(MaterialShape.STORAGE_BLOCK, 10F, 12F, MapColor.METAL, BlockSoundSets.METAL),
                    CustomMaterial.item(MaterialShape.POWDERED),
                    CustomMaterial.item(MaterialShape.INGOT),
                    CustomMaterial.item(MaterialShape.NUGGET),
                    CustomMaterial.item(MaterialShape.GEAR),
                    CustomMaterial.item(MaterialShape.PLATE)
            ),
            materialSpec(
                    Material.ELECTRUM,
                    CustomMaterial.block(MaterialShape.STORAGE_BLOCK, 3F, 6F, MapColor.COLOR_YELLOW, BlockSoundSets.METAL),
                    CustomMaterial.item(MaterialShape.POWDERED),
                    CustomMaterial.item(MaterialShape.INGOT),
                    CustomMaterial.item(MaterialShape.NUGGET),
                    CustomMaterial.item(MaterialShape.GEAR),
                    CustomMaterial.item(MaterialShape.PLATE)
            ),
            materialSpec(
                    Material.BRONZE,
                    CustomMaterial.block(MaterialShape.STORAGE_BLOCK, 3F, 6F, MapColor.COLOR_ORANGE, BlockSoundSets.METAL),
                    CustomMaterial.item(MaterialShape.POWDERED),
                    CustomMaterial.item(MaterialShape.INGOT),
                    CustomMaterial.item(MaterialShape.NUGGET),
                    CustomMaterial.item(MaterialShape.GEAR),
                    CustomMaterial.item(MaterialShape.PLATE)
            ),
            materialSpec(
                    Material.CONSTANTAN,
                    CustomMaterial.block(MaterialShape.STORAGE_BLOCK, 4F, 6F, MapColor.METAL, BlockSoundSets.METAL),
                    CustomMaterial.item(MaterialShape.POWDERED),
                    CustomMaterial.item(MaterialShape.INGOT),
                    CustomMaterial.item(MaterialShape.NUGGET),
                    CustomMaterial.item(MaterialShape.GEAR),
                    CustomMaterial.item(MaterialShape.PLATE)
            ),
            materialSpec(
                    Material.COAL,
                    VanillaMaterial.block(MaterialShape.ORE_BLOCK, Blocks.COAL_ORE, Items.COAL_ORE),
                    VanillaMaterial.block(MaterialShape.DEEPSLATE_ORE_BLOCK, Blocks.DEEPSLATE_COAL_ORE, Items.DEEPSLATE_COAL_ORE),
                    VanillaMaterial.block(MaterialShape.STORAGE_BLOCK, Blocks.COAL_BLOCK, Items.COAL_BLOCK),
                    VanillaMaterial.item(MaterialShape.INGOT, Items.COAL),
                    CustomMaterial.item(MaterialShape.POWDERED)
            ),
            materialSpec(
                    Material.CHARCOAL,
                    CustomMaterial.block(MaterialShape.STORAGE_BLOCK, 5F, 6F, MapColor.COLOR_BLACK, BlockSoundSets.STONE),
                    VanillaMaterial.item(MaterialShape.INGOT, Items.CHARCOAL),
                    CustomMaterial.item(MaterialShape.POWDERED)
            ),
            materialSpec(
                    Material.GLOWSTONE,
                    VanillaMaterial.block(MaterialShape.STORAGE_BLOCK, Blocks.GLOWSTONE, Items.GLOWSTONE),
                    VanillaMaterial.item(MaterialShape.POWDERED, Items.GLOWSTONE_DUST)
            ),
            materialSpec(
                    Material.COKE,
                    CustomMaterial.block(MaterialShape.STORAGE_BLOCK, 5F, 6F, MapColor.COLOR_BLACK, BlockSoundSets.STONE),
                    CustomMaterial.item(MaterialShape.INGOT),
                    CustomMaterial.item(MaterialShape.POWDERED)
            ),
            materialSpec(
                    Material.SULFUR,
                    VanillaMaterial.block(MaterialShape.STORAGE_BLOCK, Blocks.SULFUR, Items.SULFUR),
                    CustomMaterial.item(MaterialShape.POWDERED)
            ),
            materialSpec(
                    Material.OBSIDIAN,
                    VanillaMaterial.block(MaterialShape.STORAGE_BLOCK, Blocks.OBSIDIAN, Items.OBSIDIAN),
                    CustomMaterial.item(MaterialShape.POWDERED)
            )
    );

    private static Map.Entry<Material, Map<MaterialShape, ResolvableSpec>> materialSpec(Material material, ResolvableSpec... entries) {
        Set<MaterialShape> shapes = Arrays.stream(entries).map(ResolvableSpec::shape).collect(Collectors.toSet());
        Set<MaterialShape> missing = Sets.difference(material.getShapes(), shapes);
        if (!missing.isEmpty()) {
            throw new IllegalArgumentException("Missing shapes for material " + material + ": " + missing);
        }
        Set<MaterialShape> unsupported = Sets.difference(shapes, material.getShapes());
        if (!unsupported.isEmpty()) {
            throw new IllegalArgumentException("Unsupported shapes for material " + material + ": " + unsupported);
        }
        return Map.entry(material, Arrays.stream(entries).collect(Collectors.toMap(ResolvableSpec::shape, Function.identity())));
    }

    static @Nullable ResolvableSpec getSpec(Material material, MaterialShape shape) {
        return MATERIAL_SPECS.get(material).get(shape);
    }

    sealed interface ResolvableSpec {
        MaterialShape shape();

        Holder<Block> resolveBlock(Material material, DeferredRegister.Blocks register);

        Holder<Item> resolveItem(Material material, DeferredRegister.Items register);
    }

    private record VanillaMaterial(MaterialShape shape, @Nullable Block block, Item item) implements ResolvableSpec {
        static VanillaMaterial block(MaterialShape shape, Block block, Item item) {
            shape.assertType(MaterialShape.Type.BLOCK);
            return new VanillaMaterial(shape, block, item);
        }

        static VanillaMaterial item(MaterialShape shape, Item item) {
            shape.assertType(MaterialShape.Type.ITEM);
            return new VanillaMaterial(shape, null, item);
        }

        @Override
        public Holder<Block> resolveBlock(Material material, DeferredRegister.Blocks register) {
            if (block == null) {
                throw new IllegalArgumentException("MaterialShape " + shape + " does not have a block");
            }
            return BuiltInRegistries.BLOCK.wrapAsHolder(block);
        }

        @Override
        public Holder<Item> resolveItem(Material material, DeferredRegister.Items register) {
            return BuiltInRegistries.ITEM.wrapAsHolder(item);
        }
    }

    private record CustomMaterial(
            MaterialShape shape,
            @Nullable Function<BlockBehaviour.Properties, Block> blockFactory,
            Function<Item.Properties, Item> itemFactory
    ) implements ResolvableSpec {
        static CustomMaterial block(MaterialShape shape, float destroyTime, float explosionResistance, MapColor mapColor, ResourceKey<BlockSoundSet> blockSoundSet) {
            shape.assertType(MaterialShape.Type.BLOCK);
            var blockFactory = new Function<BlockBehaviour.Properties, Block>() {
                @Nullable
                private Block block;

                @Override
                public Block apply(BlockBehaviour.Properties properties) {
                    return block = new Block(properties.strength(destroyTime, explosionResistance).mapColor(mapColor).sound(blockSoundSet).requiresCorrectToolForDrops());
                }
            };
            return new CustomMaterial(shape, blockFactory, props -> new BlockItem(Objects.requireNonNull(blockFactory.block), props.useBlockDescriptionPrefix()));
        }

        static CustomMaterial item(MaterialShape shape) {
            shape.assertType(MaterialShape.Type.ITEM);
            return new CustomMaterial(shape, null, Item::new);
        }

        @Override
        public Holder<Block> resolveBlock(Material material, DeferredRegister.Blocks register) {
            if (blockFactory == null) {
                throw new IllegalArgumentException("MaterialShape " + shape + " does not have a block");
            }
            return register.registerBlock(shape.buildName(material), blockFactory);
        }

        @Override
        public Holder<Item> resolveItem(Material material, DeferredRegister.Items register) {
            return register.registerItem(shape.buildName(material), itemFactory);
        }
    }

    private MaterialSpecs() { }
}
