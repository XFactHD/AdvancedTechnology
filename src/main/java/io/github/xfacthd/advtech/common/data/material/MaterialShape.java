package io.github.xfacthd.advtech.common.data.material;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import org.jspecify.annotations.Nullable;

import java.util.Set;

public enum MaterialShape {
    ORE_BLOCK           (Type.BLOCK, null, "ore", "ores"),
    DEEPSLATE_ORE_BLOCK (Type.BLOCK, "deepslate", "ore", "ores"),
    RAW_ORE_BLOCK       (Type.BLOCK, "raw", "block", "storage_blocks/raw_"),
    STORAGE_BLOCK       (Type.BLOCK, NameBuilder.of(null, "block"), TagKeyBuilder.storageBlock()),
    RAW_ORE_CHUNK       (Type.ITEM,  "raw", null, "raw_materials"),
    POWDERED            (Type.ITEM,  "powdered", null, "dusts"),
    INGOT               (Type.ITEM,  NameBuilder.ingot(), TagKeyBuilder.ingot()),
    NUGGET              (Type.ITEM,  null, "nugget", "nuggets"),
    GEAR                (Type.ITEM,  null, "gear", "gears"),
    PLATE               (Type.ITEM,  null, "plate", "plates"),
    FLUID               (Type.FLUID, null, null, "")
    ;

    private final Type type;
    private final NameBuilder nameBuilder;
    private final TagKeyBuilder tagKeyBuilder;

    MaterialShape(Type type, @Nullable String prefix, @Nullable String suffix, String tagPrefix) {
        this(type, NameBuilder.of(prefix, suffix), TagKeyBuilder.of(tagPrefix));
    }

    MaterialShape(Type type, NameBuilder nameBuilder, TagKeyBuilder tagKeyBuilder) {
        this.type = type;
        this.nameBuilder = nameBuilder;
        this.tagKeyBuilder = tagKeyBuilder;
    }

    public Type getType() {
        return type;
    }

    public String buildName(Material material) {
        return nameBuilder.buildName(material);
    }

    public <T> TagKey<T> buildGroupTagKey(ResourceKey<? extends Registry<T>> registry) {
        type.assertValidRegistry(this, registry);
        return tagKeyBuilder.buildGroupTagKey(registry);
    }

    public <T> TagKey<T> buildMaterialTagKey(ResourceKey<? extends Registry<T>> registry, Material material) {
        type.assertValidRegistry(this, registry);
        return tagKeyBuilder.buildMaterialTagKey(registry, material);
    }

    void assertType(Type type) {
        if (type != this.type) {
            throw new IllegalArgumentException("MaterialShape " + this + " is a " + this.type + ", not a " + type);
        }
    }

    public enum Type {
        BLOCK(Registries.BLOCK, Registries.ITEM),
        ITEM(Registries.ITEM),
        FLUID(Registries.FLUID, NeoForgeRegistries.Keys.FLUID_TYPES, Registries.BLOCK, Registries.ITEM),
        ;

        private final Set<ResourceKey<? extends Registry<?>>> validTagRegistries;

        @SafeVarargs
        Type(ResourceKey<? extends Registry<?>>... validTagRegistries) {
            this.validTagRegistries = Set.of(validTagRegistries);
        }

        void assertValidRegistry(MaterialShape shape, ResourceKey<? extends Registry<?>> registry) {
            if (!validTagRegistries.contains(registry)) {
                throw new IllegalArgumentException("MaterialShape " + shape + " does not support tags for registry " + registry.identifier());
            }
        }
    }

    @FunctionalInterface
    private interface NameBuilder {
        String buildName(Material material);

        static NameBuilder of(@Nullable String prefix, @Nullable String suffix) {
            if (prefix == null && suffix == null) {
                return Material::getSerializedName;
            }
            if (prefix == null) {
                return material -> material.getSerializedName() + "_" + suffix;
            }
            if (suffix == null) {
                return material -> prefix + "_" + material.getSerializedName();
            }
            return material -> prefix + "_" + material.getSerializedName() + "_" + suffix;
        }

        static NameBuilder ingot() {
            return material -> {
                if (material.isMetal()) {
                    return material.getSerializedName() + "_ingot";
                } else {
                    return material.getSerializedName();
                }
            };
        }
    }

    private interface TagKeyBuilder {
        <T> TagKey<T> buildGroupTagKey(ResourceKey<? extends Registry<T>> registry);

        <T> TagKey<T> buildMaterialTagKey(ResourceKey<? extends Registry<T>> registry, Material material);

        static TagKeyBuilder of(String prefix) {
            String groupPrefix;
            String materialPrefix;
            if (prefix.contains("/")) {
                groupPrefix = prefix.substring(0, prefix.indexOf('/'));
                materialPrefix = prefix;
            } else {
                groupPrefix = prefix;
                materialPrefix = prefix + "/";
            }

            return new TagKeyBuilder() {
                @Override
                public <T> TagKey<T> buildGroupTagKey(ResourceKey<? extends Registry<T>> registry) {
                    return TagKey.create(registry, Identifier.fromNamespaceAndPath("c", groupPrefix));
                }

                @Override
                public <T> TagKey<T> buildMaterialTagKey(ResourceKey<? extends Registry<T>> registry, Material material) {
                    return TagKey.create(registry, Identifier.fromNamespaceAndPath("c", materialPrefix + material.getSerializedName()));
                }
            };
        }

        static TagKeyBuilder storageBlock() {
            TagKeyBuilder defaultBuilder = TagKeyBuilder.of("storage_blocks");
            return new TagKeyBuilder() {
                @Override
                public <T> TagKey<T> buildGroupTagKey(ResourceKey<? extends Registry<T>> registry) {
                    return defaultBuilder.buildGroupTagKey(registry);
                }

                @Override
                public <T> TagKey<T> buildMaterialTagKey(ResourceKey<? extends Registry<T>> registry, Material material) {
                    return switch (material) {
                        case GLOWSTONE -> TagKey.create(registry, Identifier.fromNamespaceAndPath("c", "glowstone_blocks"));
                        case OBSIDIAN -> TagKey.create(registry, Identifier.fromNamespaceAndPath("c", "obsidians"));
                        default -> defaultBuilder.buildMaterialTagKey(registry, material);
                    };
                }
            };
        }

        static TagKeyBuilder ingot() {
            TagKeyBuilder defaultBuilder = TagKeyBuilder.of("ingots");
            return new TagKeyBuilder() {
                @Override
                public <T> TagKey<T> buildGroupTagKey(ResourceKey<? extends Registry<T>> registry) {
                    return defaultBuilder.buildGroupTagKey(registry);
                }

                @Override
                public <T> TagKey<T> buildMaterialTagKey(ResourceKey<? extends Registry<T>> registry, Material material) {
                    if (material.isMetal()) {
                        return defaultBuilder.buildMaterialTagKey(registry, material);
                    }
                    return switch (material) {
                        case COAL -> TagKey.create(registry, Identifier.fromNamespaceAndPath("c", "coals"));
                        case CHARCOAL -> TagKey.create(registry, Identifier.fromNamespaceAndPath("c", "charcoals"));
                        case COKE -> TagKey.create(registry, Identifier.fromNamespaceAndPath("c", "cokes"));
                        default -> throw new IllegalArgumentException("Unrecognized non-metalic ingot material: " + material);
                    };
                }
            };
        }
    }
}
