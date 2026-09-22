package io.github.xfacthd.advtech.common.data;

import io.github.xfacthd.advtech.common.ATContent;
import io.github.xfacthd.advtech.common.util.Utils;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.common.tooltip.TooltipAppender;
import net.neoforged.neoforge.event.RegisterTooltipAppendersEvent;

import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Supplier;

public final class Tooltips {
    public static final String LABEL_ITEM_RESOURCE = Utils.translationKey("label", "component.item_resource");
    public static final String LABEL_FLUID_RESOURCE = Utils.translationKey("label", "component.fluid_resource");

    public static void onRegisterTooltipAppenders(RegisterTooltipAppendersEvent event) {
        event.registerComponentAppenderBeforeAll(
                ATContent.DC_TYPE_ENHANCEMENT,
                appender(ATContent.DC_TYPE_ENHANCEMENT, (enhancement, builder) ->
                        builder.accept(enhancement.getDescription())
                )
        );
        event.registerComponentAppenderBeforeAll(
                ATContent.DC_TYPE_ITEM_RESOURCE,
                appender(ATContent.DC_TYPE_ITEM_RESOURCE, (resource, builder) ->
                        builder.accept(Component.translatable(LABEL_ITEM_RESOURCE, resource.getHoverName()))
                )
        );
        event.registerComponentAppenderBeforeAll(
                ATContent.DC_TYPE_FLUID_RESOURCE,
                appender(ATContent.DC_TYPE_FLUID_RESOURCE, (resource, builder) ->
                        builder.accept(Component.translatable(LABEL_FLUID_RESOURCE, resource.getHoverName()))
                )
        );
    }

    private static <T> TooltipAppender appender(Supplier<DataComponentType<T>> type,  BiConsumer<T, Consumer<Component>> provider) {
        return TooltipAppender.createComponentAppender(type.get(), value -> (_, builder, _, _) ->
                provider.accept(value, builder)
        );
    }

    private Tooltips() { }
}
