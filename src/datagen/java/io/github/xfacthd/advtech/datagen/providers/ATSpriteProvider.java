package io.github.xfacthd.advtech.datagen.providers;

import com.google.common.hash.Hashing;
import com.google.common.hash.HashingOutputStream;
import com.mojang.blaze3d.platform.NativeImage;
import io.github.xfacthd.advtech.common.ATContent;
import io.github.xfacthd.advtech.common.data.material.Material;
import io.github.xfacthd.advtech.common.data.material.MaterialCollection;
import io.github.xfacthd.advtech.common.data.material.MaterialShape;
import io.github.xfacthd.advtech.common.util.Utils;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.ARGB;
import net.minecraft.util.Util;
import net.neoforged.fml.util.ObfuscationReflectionHelper;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.lang.reflect.InvocationTargetException;
import java.nio.ByteBuffer;
import java.nio.channels.WritableByteChannel;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public final class ATSpriteProvider implements DataProvider {
    private final PackOutput.PathProvider pathProvider;
    private final ResourceManager resources;
    private final List<SpriteEntry> sprites = new ArrayList<>();

    public ATSpriteProvider(PackOutput output, ResourceManager resources) {
        this.pathProvider = output.createPathProvider(PackOutput.Target.RESOURCE_PACK, "textures");
        this.resources = resources;
    }

    private void registerSprites() {
        MaterialCollection.forEachKeyFiltered(ATContent.BLOCKS_ORE, material ->
                entry(Utils.id("block/material/" + MaterialShape.ORE_BLOCK.buildName(material)), List.of(new SpriteModifier.Tinted(
                        Utils.id("block/ore"), material.getTintColor()
                )))
        );
        MaterialCollection.forEachKeyFiltered(ATContent.BLOCKS_RAW_ORE, material ->
                entry(Utils.id("block/material/" + MaterialShape.RAW_ORE_BLOCK.buildName(material)), List.of(new SpriteModifier.Tinted(
                        Utils.id("block/raw_ore"), material.getTintColor()
                )))
        );
        MaterialCollection.forEachKeyFiltered(ATContent.BLOCKS_STORAGE, material ->
                entry(Utils.id("block/material/" + MaterialShape.STORAGE_BLOCK.buildName(material)), List.of(new SpriteModifier.Tinted(
                        Utils.id(material.isMetal() ? "block/metal" : "block/storage"), material.getTintColor()
                )))
        );

        MaterialCollection.forEachKeyFiltered(ATContent.ITEMS_RAW_ORE_CHUNK, material ->
                entry(Utils.id("item/material/" + MaterialShape.RAW_ORE_CHUNK.buildName(material)), List.of(new SpriteModifier.Tinted(
                        Utils.id("item/raw_ore"), material.getTintColor()
                )))
        );
        MaterialCollection.forEachKeyFiltered(ATContent.ITEMS_POWDERED, material ->
                entry(Utils.id("item/material/" + MaterialShape.POWDERED.buildName(material)), List.of(new SpriteModifier.Tinted(
                        Utils.id("item/powder"), material.getTintColor()
                )))
        );
        MaterialCollection.forEachKeyFiltered(ATContent.ITEMS_INGOT, material -> {
            if (material == Material.COKE) {
                entry(Utils.id("item/material/" + MaterialShape.INGOT.buildName(material)), List.of(new SpriteModifier.Tinted(
                        Utils.id("item/coke"), material.getTintColor()
                )));
            }
            if (!material.isMetal()) {
                return;
            }

            entry(Utils.id("item/material/" + MaterialShape.INGOT.buildName(material)), List.of(new SpriteModifier.Tinted(
                    Utils.id("minecraft", "item/iron_ingot"), material.getTintColor()
            )));
        });
        MaterialCollection.forEachKeyFiltered(ATContent.ITEMS_NUGGET, material ->
                entry(Utils.id("item/material/" + MaterialShape.NUGGET.buildName(material)), List.of(new SpriteModifier.Tinted(
                        Utils.id("item/nugget"), material.getTintColor()
                )))
        );
        MaterialCollection.forEachKeyFiltered(ATContent.ITEMS_GEAR, material ->
                entry(Utils.id("item/material/" + MaterialShape.GEAR.buildName(material)), List.of(new SpriteModifier.Tinted(
                        Utils.id("item/gear"), material.getTintColor()
                )))
        );
        MaterialCollection.forEachKeyFiltered(ATContent.ITEMS_PLATE, material ->
                entry(Utils.id("item/material/" + MaterialShape.PLATE.buildName(material)), List.of(new SpriteModifier.Tinted(
                        Utils.id("item/plate"), material.getTintColor()
                )))
        );

        ATContent.ITEMS_MACHINE_UPGRADE.forEach((level, item) ->
                entry(Utils.id("item/tool/" + Utils.getKeyOrThrow(item).identifier().getPath()), List.of(
                        new SpriteModifier.Tinted(Utils.id("item/machine_upgrade"), level.getTintColor())
                ))
        );
    }

    private void entry(Identifier outputPath, List<SpriteModifier> modifiers) {
        sprites.add(new SpriteEntry(modifiers, outputPath));
    }

    @Override
    @SuppressWarnings({ "deprecation", "UnstableApiUsage" })
    public CompletableFuture<?> run(CachedOutput cache) {
        registerSprites();

        List<CompletableFuture<?>> futures = new ArrayList<>(sprites.size());
        for (SpriteEntry sprite : sprites) {
            Path path = pathProvider.file(sprite.outputTexture, "png");
            futures.add(CompletableFuture.runAsync(() -> {
                try {
                    ByteArrayOutputStream bytes = new ByteArrayOutputStream();
                    HashingOutputStream hashedBytes = new HashingOutputStream(Hashing.sha1(), bytes);
                    sprite.build(hashedBytes, resources);
                    cache.writeIfNeeded(path, bytes.toByteArray(), hashedBytes.hash());
                } catch (IOException e) {
                    LOGGER.error("Failed to save file to {}", path, e);
                }
            }, Util.backgroundExecutor()));
        }
        return CompletableFuture.allOf(futures.toArray(CompletableFuture[]::new));
    }

    @Override
    public String getName() {
        return "AdvancedTechnology - Sprites";
    }

    private record SpriteEntry(List<SpriteModifier> modifiers, Identifier outputTexture) {
        void build(OutputStream outputStream, ResourceManager resources) throws IOException {
            try (NativeImage image = new NativeImage(16, 16, true)) {
                for (SpriteModifier modifier : modifiers) {
                    modifier.apply(image, resources);
                }
                try (WritableByteChannel channel = new OutputStreamWritableByteChannel(outputStream)) {
                    ObfuscationReflectionHelper.findMethod(NativeImage.class, "writeToChannel", WritableByteChannel.class)
                            .invoke(image, channel);
                } catch (InvocationTargetException | IllegalAccessException e) {
                    throw new RuntimeException(e);
                }
            }
        }
    }

    private sealed interface SpriteModifier {
        void apply(NativeImage target, ResourceManager resources) throws IOException;

        record Basic(Identifier texture) implements SpriteModifier {
            @Override
            public void apply(NativeImage target, ResourceManager resources) throws IOException {
                try (NativeImage image = load(resources, texture)) {
                    transfer(image, target);
                }
            }
        }

        record Tinted(Identifier texture, int colorMultiplier) implements SpriteModifier {
            @Override
            public void apply(NativeImage target, ResourceManager resources) throws IOException {
                try (NativeImage image = load(resources, texture)) {
                    try (NativeImage tintedImage = image.mappedCopy(color -> ARGB.multiply(color, colorMultiplier))) {
                        transfer(tintedImage, target);
                    }
                }
            }
        }

        static NativeImage load(ResourceManager resources, Identifier path) throws IOException {
            boolean vanilla = path.getNamespace().equals(Identifier.DEFAULT_NAMESPACE);
            Identifier filePath = path.withPrefix(vanilla ? "textures/" : "textures/templates/").withSuffix(".png");
            return NativeImage.read(resources.getResourceOrThrow(filePath).open());
        }

        static void transfer(NativeImage source, NativeImage target) {
            for (int y = 0; y < source.getHeight(); y++) {
                for (int x = 0; x < source.getWidth(); x++) {
                    int pixel = source.getPixel(x, y);
                    if (ARGB.alpha(pixel) > 0) {
                        target.setPixel(x, y, pixel);
                    }
                }
            }
        }
    }

    private record OutputStreamWritableByteChannel(OutputStream outputStream) implements WritableByteChannel {
            @Override
            public int write(ByteBuffer src) throws IOException {
                int remaining;
                int written = 0;
                byte[] bytes = new byte[1024];
                while ((remaining = src.remaining()) > 0) {
                    int toTransfer = Math.min(bytes.length, remaining);
                    src.get(bytes, 0, toTransfer);
                    outputStream.write(bytes, 0, toTransfer);
                    written += toTransfer;
                }
                return written;
            }

            @Override
            public boolean isOpen() {
                return true;
            }

            @Override
            public void close() throws IOException {
                outputStream.close();
            }
        }
}
