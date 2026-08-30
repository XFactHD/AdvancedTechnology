package io.github.xfacthd.advtech.common.data.material;

import static io.github.xfacthd.advtech.common.data.material.MaterialShape.DEEPSLATE_ORE_BLOCK;
import static io.github.xfacthd.advtech.common.data.material.MaterialShape.ORE_BLOCK;
import static io.github.xfacthd.advtech.common.data.material.MaterialShape.RAW_ORE_BLOCK;
import static io.github.xfacthd.advtech.common.data.material.MaterialShape.STORAGE_BLOCK;
import static io.github.xfacthd.advtech.common.data.material.MaterialShape.RAW_ORE_CHUNK;
import static io.github.xfacthd.advtech.common.data.material.MaterialShape.POWDERED;
import static io.github.xfacthd.advtech.common.data.material.MaterialShape.INGOT;
import static io.github.xfacthd.advtech.common.data.material.MaterialShape.NUGGET;
import static io.github.xfacthd.advtech.common.data.material.MaterialShape.GEAR;
import static io.github.xfacthd.advtech.common.data.material.MaterialShape.PLATE;

import net.minecraft.util.ARGB;
import net.minecraft.util.StringRepresentable;

import java.util.EnumSet;
import java.util.Locale;
import java.util.Set;

public enum Material implements StringRepresentable {
    IRON        (0xB6B6B6,  true, ORE_BLOCK, DEEPSLATE_ORE_BLOCK, RAW_ORE_BLOCK, STORAGE_BLOCK, RAW_ORE_CHUNK, POWDERED, INGOT, NUGGET, GEAR, PLATE),
    GOLD        (0xDEDE00,  true, ORE_BLOCK, DEEPSLATE_ORE_BLOCK, RAW_ORE_BLOCK, STORAGE_BLOCK, RAW_ORE_CHUNK, POWDERED, INGOT, NUGGET, GEAR, PLATE),
    COPPER      (0xB4713D,  true, ORE_BLOCK, DEEPSLATE_ORE_BLOCK, RAW_ORE_BLOCK, STORAGE_BLOCK, RAW_ORE_CHUNK, POWDERED, INGOT, NUGGET, GEAR, PLATE),
    TIN         (0xE8E8E8,  true, ORE_BLOCK, DEEPSLATE_ORE_BLOCK, RAW_ORE_BLOCK, STORAGE_BLOCK, RAW_ORE_CHUNK, POWDERED, INGOT, NUGGET, GEAR, PLATE),
    SILVER      (0xDBF0F3,  true, ORE_BLOCK, DEEPSLATE_ORE_BLOCK, RAW_ORE_BLOCK, STORAGE_BLOCK, RAW_ORE_CHUNK, POWDERED, INGOT, NUGGET, GEAR, PLATE),
    LEAD        (0x818EBE,  true, ORE_BLOCK, DEEPSLATE_ORE_BLOCK, RAW_ORE_BLOCK, STORAGE_BLOCK, RAW_ORE_CHUNK, POWDERED, INGOT, NUGGET, GEAR, PLATE),
    ALUMINUM    (0xCADBDC,  true, ORE_BLOCK, DEEPSLATE_ORE_BLOCK, RAW_ORE_BLOCK, STORAGE_BLOCK, RAW_ORE_CHUNK, POWDERED, INGOT, NUGGET, GEAR, PLATE),
    NICKEL      (0xD3D8EC,  true, ORE_BLOCK, DEEPSLATE_ORE_BLOCK, RAW_ORE_BLOCK, STORAGE_BLOCK, RAW_ORE_CHUNK, POWDERED, INGOT, NUGGET, GEAR, PLATE),
    PLATINUM    (0xB3E9F7,  true, ORE_BLOCK, DEEPSLATE_ORE_BLOCK, RAW_ORE_BLOCK, STORAGE_BLOCK, RAW_ORE_CHUNK, POWDERED, INGOT, NUGGET, GEAR, PLATE),
    ZIRCONIUM   (0x958878,  true, ORE_BLOCK, DEEPSLATE_ORE_BLOCK, RAW_ORE_BLOCK, STORAGE_BLOCK, RAW_ORE_CHUNK, POWDERED, INGOT, NUGGET, GEAR, PLATE),

    STEEL       (0xA4A4A4,  true, STORAGE_BLOCK, POWDERED, INGOT, NUGGET, GEAR, PLATE),
    ELECTRUM    (0xF3E656,  true, STORAGE_BLOCK, POWDERED, INGOT, NUGGET, GEAR, PLATE),
    BRONZE      (0xC89042,  true, STORAGE_BLOCK, POWDERED, INGOT, NUGGET, GEAR, PLATE),
    CONSTANTAN  (0xE7B165,  true, STORAGE_BLOCK, POWDERED, INGOT, NUGGET, GEAR, PLATE),

    COAL        (0x2B2B2B, false, ORE_BLOCK, DEEPSLATE_ORE_BLOCK, STORAGE_BLOCK, INGOT, POWDERED),
    CHARCOAL    (0x37342B, false, STORAGE_BLOCK, INGOT, POWDERED),
    GLOWSTONE   (0xFBDA74, false, STORAGE_BLOCK, POWDERED),
    COKE        (0x4F4F4F, false, STORAGE_BLOCK, INGOT, POWDERED),
    SULFUR      (0x9FA100, false, STORAGE_BLOCK, POWDERED),
    OBSIDIAN    (0x8500CB, false, STORAGE_BLOCK, POWDERED),
    ;

    private final String name = toString().toLowerCase(Locale.ROOT);
    private final int tintColor;
    private final boolean metal;
    private final Set<MaterialShape> shapes;

    Material(int tintColor, boolean metal, MaterialShape... shapes) {
        this.tintColor = ARGB.opaque(tintColor);
        this.metal = metal;
        this.shapes = EnumSet.copyOf(Set.of(shapes));
    }

    public int getTintColor() {
        return tintColor;
    }

    public boolean isMetal() {
        return metal;
    }

    Set<MaterialShape> getShapes() {
        return shapes;
    }

    @Override
    public String getSerializedName() {
        return name;
    }

    public static String getOreNameOverride(Material material, String defaultName) {
        if (material == ALUMINUM) {
            return "Bauxite";
        }
        return defaultName;
    }

    public static String getIngotNameOverride(Material material, String defaultName) {
        if (material == COKE) {
            return "Coke";
        }
        return defaultName;
    }
}
