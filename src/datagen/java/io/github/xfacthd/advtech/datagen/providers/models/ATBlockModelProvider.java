package io.github.xfacthd.advtech.datagen.providers.models;

import io.github.xfacthd.advtech.client.model.tint.BlockAndItemTintSources;
import io.github.xfacthd.advtech.client.render.item.debug.CreativeFluidSourceBlockItemRenderer;
import io.github.xfacthd.advtech.client.render.item.debug.CreativeItemSourceBlockItemRenderer;
import io.github.xfacthd.advtech.common.ATContent;
import io.github.xfacthd.advtech.common.data.PropertyHolder;
import io.github.xfacthd.advtech.common.data.machine.Machine;
import io.github.xfacthd.advtech.common.data.machine.sideconfig.Side;
import io.github.xfacthd.advtech.common.data.material.MaterialCollection;
import io.github.xfacthd.advtech.common.util.Utils;
import net.minecraft.client.color.item.ItemTintSource;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.blockstates.MultiVariantGenerator;
import net.minecraft.client.data.models.model.ItemModelUtils;
import net.minecraft.client.data.models.model.ModelTemplate;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.client.data.models.model.TextureMapping;
import net.minecraft.client.data.models.model.TextureSlot;
import net.minecraft.client.data.models.model.TexturedModel;
import net.minecraft.client.renderer.item.CuboidItemModelWrapper;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.client.model.generators.template.ExtendedModelTemplateBuilder;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Stream;

public final class ATBlockModelProvider extends ATModelProvider {
    private static final TexturedModel.Provider CUBE_DEBUG = TexturedModel.createDefault(block -> createCubeMapping(block, "debug/"), ModelTemplates.CUBE_ALL);
    private static final TexturedModel.Provider CUBE_DEBUG_HOLLOW = CUBE_DEBUG.updateTemplate(
            template -> template.extend().parent(Utils.id("block/debug/cube_hollow")).build()
    );
    private static final Material TEX_MACHINE_BOTTOM = new Material(Utils.id("block/machine/casing_bottom"));
    private static final Material TEX_MACHINE_TOP = new Material(Utils.id("block/machine/casing_top"));
    private static final Material TEX_MACHINE_SIDE = new Material(Utils.id("block/machine/casing_side"));
    private static final Material TEX_MACHINE_LEVEL = new Material(Utils.id("block/machine/level_overlay"));
    private static final Material TEX_MACHINE_PORT = new Material(Utils.id("block/machine/port_overlay"));
    private static final TextureSlot SLOT_MACHINE_LEVEL = TextureSlot.create("level");
    private static final TextureSlot SLOT_MACHINE_PORT = TextureSlot.create("port");
    private static final ModelTemplate TEMPLATE_MACHINE_FRONT = makeFrontMachineTemplate(false, false);
    private static final ModelTemplate TEMPLATE_MACHINE_FRONT_LEVELABLE = makeFrontMachineTemplate(true, false);
    private static final ModelTemplate TEMPLATE_MACHINE_FRONT_PORTS = makeFrontMachineTemplate(false, true);
    private static final ModelTemplate TEMPLATE_MACHINE_FRONT_LEVELABLE_PORTS = makeFrontMachineTemplate(true, true);
    private static final TexturedModel.Provider MACHINE_FRONT = TexturedModel.createDefault(_ -> new TextureMapping(), TEMPLATE_MACHINE_FRONT_LEVELABLE_PORTS);

    public ATBlockModelProvider(PackOutput output) {
        super(output, "Block");
    }

    @Override
    protected void registerModels() {
        MaterialCollection.forEachValueFiltered(ATContent.BLOCKS_ORE, block -> createTrivialCube(block, "material/"));
        MaterialCollection.forEachValueFiltered(ATContent.BLOCKS_DEEPSLATE_ORE, block -> createTrivialCube(block, "material/"));
        MaterialCollection.forEachValueFiltered(ATContent.BLOCKS_RAW_ORE, block -> createTrivialCube(block, "material/"));
        MaterialCollection.forEachValueFiltered(ATContent.BLOCKS_STORAGE, block -> createTrivialCube(block, "material/"));

        createTrivialBlock(ATContent.BLOCK_CREATIVE_ITEM_SOURCE.value(), "debug/", CUBE_DEBUG_HOLLOW, modelId -> {
            ItemModel.Unbaked renderer = ItemModelUtils.specialModel(modelId, CreativeItemSourceBlockItemRenderer.Unbaked.INSTANCE);
            return ItemModelUtils.composite(ItemModelUtils.plainModel(modelId), renderer);
        });
        createTrivialBlock(ATContent.BLOCK_CREATIVE_FLUID_SOURCE.value(), "debug/", CUBE_DEBUG_HOLLOW, modelId -> {
            ItemModel.Unbaked renderer = ItemModelUtils.specialModel(modelId, CreativeFluidSourceBlockItemRenderer.Unbaked.INSTANCE);
            return ItemModelUtils.composite(ItemModelUtils.plainModel(modelId), renderer);
        });
        createTrivialBlock(ATContent.BLOCK_CREATIVE_ENERGY_SOURCE.value(), "debug/", CUBE_DEBUG);

        createFrontMachineBaseModel(false, false);
        createFrontMachineBaseModel(false, true);
        createFrontMachineBaseModel(true, false);
        createFrontMachineBaseModel(true, true);

        createTrivialBlock(ATContent.BLOCK_MACHINE_CASING.value(), "machine/", _ -> {
            TextureMapping mapping = new TextureMapping()
                    .put(TextureSlot.BOTTOM, TEX_MACHINE_BOTTOM)
                    .put(TextureSlot.TOP, TEX_MACHINE_TOP)
                    .put(TextureSlot.SIDE, TEX_MACHINE_SIDE);
            return new TexturedModel(mapping, ModelTemplates.CUBE_BOTTOM_TOP);
        });
    }

    private void createFrontMachineBaseModel(boolean levelable, boolean ports) {
        ExtendedModelTemplateBuilder builder = ExtendedModelTemplateBuilder.builder()
                .parent(ModelTemplates.CUBE_ORIENTABLE_TOP_BOTTOM.model.orElseThrow());
        TextureMapping mapping = new TextureMapping();
        {
            builder.requiredTextureSlot(TextureSlot.BOTTOM)
                    .requiredTextureSlot(TextureSlot.TOP)
                    .requiredTextureSlot(TextureSlot.SIDE)
                    .requiredTextureSlot(TextureSlot.PARTICLE)
                    .element(elem -> elem
                            .cube(TextureSlot.SIDE)
                            .face(Direction.NORTH, face -> face.texture(TextureSlot.FRONT))
                            .face(Direction.DOWN, face -> face.texture(TextureSlot.BOTTOM))
                            .face(Direction.UP, face -> face.texture(TextureSlot.TOP))
                    );
            mapping.put(TextureSlot.BOTTOM, TEX_MACHINE_BOTTOM)
                    .put(TextureSlot.TOP, TEX_MACHINE_TOP)
                    .put(TextureSlot.SIDE, TEX_MACHINE_SIDE)
                    .copySlot(TextureSlot.SIDE, TextureSlot.PARTICLE);
        }
        if (levelable) {
            builder.requiredTextureSlot(SLOT_MACHINE_LEVEL)
                    .element(elem -> elem
                            .cube(SLOT_MACHINE_LEVEL)
                            .faces((_, face) -> face.tintindex(ports ? 7 : 1))
                    );
            mapping.put(SLOT_MACHINE_LEVEL, TEX_MACHINE_LEVEL);
        }
        if (ports) {
            builder.requiredTextureSlot(SLOT_MACHINE_PORT)
                    .element(elem -> elem
                            .allFacesExcept((dir, face) -> face.cullface(dir), Set.of(Direction.NORTH))
                            .texture(SLOT_MACHINE_PORT)
                            .faces((dir, face) -> face.tintindex(Side.getSideForDefaultOrientation(dir).ordinal() + 1))
                    );
            mapping.put(SLOT_MACHINE_PORT, TEX_MACHINE_PORT);
        }
        builder.build().create(selectFrontMachineTemplate(levelable, ports).model.orElseThrow(), mapping, blockModels().modelOutput);
    }

    private void createFrontMachineBlock(Machine machine) {
        Block block = ATContent.BLOCKS_MACHINE.getValue(machine);
        Identifier frontTexture = machine.getFrontTexture();

        boolean levelable = machine.hasLevels();
        boolean ports = machine.getInterfaceSpec().hasAnyPort();
        TexturedModel.Provider provider = MACHINE_FRONT.updateTemplate(_ -> selectFrontMachineTemplate(levelable, ports));
        if (levelable) {
            provider = provider.updateTexture(setTexture(SLOT_MACHINE_LEVEL, TEX_MACHINE_LEVEL));
        }
        if (ports) {
            provider = provider.updateTexture(setTexture(SLOT_MACHINE_PORT, TEX_MACHINE_PORT));
        }
        Identifier model = generateTrivialBlock(block, "machine/", provider.updateTexture(setTexture(TextureSlot.FRONT, frontTexture)));

        MultiVariantGenerator generator;
        if (machine.hasActiveState()) {
            Identifier frontTextureOn = frontTexture.withSuffix("_on");
            Identifier modelOn = generateTrivialBlock(block, "machine/", "_on", provider.updateTexture(setTexture(TextureSlot.FRONT, frontTextureOn)));

            generator = MultiVariantGenerator.dispatch(block)
                    .with(BlockModelGenerators.createBooleanModelDispatch(
                            PropertyHolder.ACTIVE,
                            BlockModelGenerators.plainVariant(modelOn),
                            BlockModelGenerators.plainVariant(model)
                    ))
                    .with(BlockModelGenerators.ROTATION_HORIZONTAL_FACING);
        } else {
            generator = MultiVariantGenerator.dispatch(block, BlockModelGenerators.plainVariant(model))
                    .with(BlockModelGenerators.ROTATION_HORIZONTAL_FACING);
        }
        blockModels().blockStateOutput.accept(generator);

        List<ItemTintSource> tintSources = BlockAndItemTintSources.buildMachineItemSources(machine);
        itemModels().itemModelOutput.accept(block.asItem(), new CuboidItemModelWrapper.Unbaked(model, Optional.empty(), tintSources));
    }

    private static ModelTemplate makeFrontMachineTemplate(boolean levelable, boolean ports) {
        Identifier parent = Utils.id("block/machine_front");
        if (levelable) {
            parent = parent.withSuffix("_levelable");
        }
        if (ports) {
            parent = parent.withSuffix("_ports");
        }
        return new ModelTemplate(Optional.of(parent), Optional.empty(), TextureSlot.FRONT);
    }

    private static ModelTemplate selectFrontMachineTemplate(boolean levelable, boolean ports) {
        if (levelable && ports) {
            return TEMPLATE_MACHINE_FRONT_LEVELABLE_PORTS;
        } else  if (levelable) {
            return TEMPLATE_MACHINE_FRONT_LEVELABLE;
        } else if (ports) {
            return TEMPLATE_MACHINE_FRONT_PORTS;
        } else {
            return TEMPLATE_MACHINE_FRONT;
        }
    }

    @Override
    protected Stream<? extends Holder<Item>> getKnownItems() {
        return super.getKnownItems().filter(item -> item.value() instanceof BlockItem);
    }
}
