package io.github.xfacthd.advtech.datagen.providers;

import io.github.xfacthd.advtech.AdvancedTechnology;
import net.minecraft.data.PackOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentContents;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.common.data.LanguageProvider;
import org.jetbrains.annotations.UnknownNullability;

import java.util.Objects;

public final class ATLanguageProvider extends LanguageProvider {
    public ATLanguageProvider(PackOutput output) {
        super(output, AdvancedTechnology.MOD_ID, "en_us");
    }

    @Override
    protected void addTranslations() {
    }

    private void add(Component key, String value) {
        ComponentContents contents = key.getContents();
        if (contents instanceof TranslatableContents translatable) {
            add(translatable.getKey(), value);
        } else {
            add(key.getString(), value);
        }
    }

    private void addConfigCategory(String key, String catValue, String catButtonValue, String catTooltipValue) {
        add(key, catValue);
        add(key + ".button", catButtonValue);
        add(key + ".tooltip", catTooltipValue);
    }

    private void addConfigValue(ModConfigSpec.@UnknownNullability ConfigValue<?> configValue, String value) {
        Objects.requireNonNull(configValue);
        String translationKey = Objects.requireNonNull(configValue.getSpec().getTranslationKey());
        add(translationKey, value);
        add(translationKey + ".tooltip", Objects.requireNonNull(configValue.getSpec().getComment()));
    }
}
