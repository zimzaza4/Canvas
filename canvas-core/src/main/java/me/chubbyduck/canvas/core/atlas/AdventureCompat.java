package me.chubbyduck.canvas.core.atlas;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.util.function.Consumer;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.nbt.api.BinaryTagHolder;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.flattener.ComponentFlattener;
import net.kyori.adventure.text.format.Style;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

/**
 * Bridges Adventure 4.22+ (Paper 1.21.6+) and Adventure 5.x (Paper 26.x) API differences without
 * linking classes absent on older servers (such as {@code ObjectComponent} from 1.21.9+).
 */
@NullMarked
public final class AdventureCompat {

    private static final @Nullable Class<? extends Component> OBJECT_COMPONENT_CLASS = findObjectComponentClass();
    private static final @Nullable MethodHandle OBJECT_CONTENTS = findObjectContentsHandle(OBJECT_COMPONENT_CLASS);
    private static final @Nullable MethodHandle COMPONENT_OBJECT = findComponentObjectHandle();
    private static final CustomClickFactory CUSTOM_CLICK = findCustomClickFactory();

    private AdventureCompat() {
    }

    public static boolean supportsObjects() {
        return OBJECT_COMPONENT_CLASS != null && OBJECT_CONTENTS != null && COMPONENT_OBJECT != null;
    }

    public static boolean isObjectComponent(final Component component) {
        return OBJECT_COMPONENT_CLASS != null && OBJECT_COMPONENT_CLASS.isInstance(component);
    }

    public static void registerObjectMapper(
        final ComponentFlattener.Builder builder,
        final String replacement,
        final Consumer<Object> onContents
    ) {
        if (OBJECT_COMPONENT_CLASS == null || OBJECT_CONTENTS == null) {
            return;
        }
        registerMapper(builder, OBJECT_COMPONENT_CLASS, OBJECT_CONTENTS, replacement, onContents);
    }

    private static <T extends Component> void registerMapper(
        final ComponentFlattener.Builder builder,
        final Class<T> type,
        final MethodHandle contentsHandle,
        final String replacement,
        final Consumer<Object> onContents
    ) {
        builder.mapper(type, object -> {
            try {
                final Object contents = contentsHandle.invoke(object);
                if (contents != null) {
                    onContents.accept(contents);
                }
            } catch (final Throwable exception) {
                throw new IllegalStateException("Failed to read ObjectComponent contents", exception);
            }
            return replacement;
        });
    }

    public static Component objectComponent(final Object contents, final Style style) {
        if (COMPONENT_OBJECT == null) {
            throw new UnsupportedOperationException("ObjectComponent requires Adventure 4.25+ / Minecraft 1.21.9+");
        }
        try {
            final Component component = (Component) COMPONENT_OBJECT.invoke(contents);
            return component.style(style);
        } catch (final Throwable exception) {
            throw new IllegalStateException("Failed to construct ObjectComponent", exception);
        }
    }

    @SuppressWarnings("rawtypes")
    public static ClickEvent customClickEvent(final Key action, final String payload) {
        try {
            final Object arg = CUSTOM_CLICK.usesHolder ? BinaryTagHolder.binaryTagHolder(payload) : payload;
            return (ClickEvent) CUSTOM_CLICK.handle.invoke(action, arg);
        } catch (final Throwable exception) {
            throw new IllegalStateException("Failed to construct ClickEvent.custom", exception);
        }
    }

    @SuppressWarnings("unchecked")
    private static @Nullable Class<? extends Component> findObjectComponentClass() {
        try {
            final Class<?> raw = Class.forName("net.kyori.adventure.text.ObjectComponent");
            return Component.class.isAssignableFrom(raw) ? (Class<? extends Component>) raw : null;
        } catch (final ClassNotFoundException ignored) {
            return null;
        }
    }

    private static @Nullable MethodHandle findObjectContentsHandle(
        final @Nullable Class<? extends Component> objectComponentClass
    ) {
        if (objectComponentClass == null) {
            return null;
        }
        try {
            final Class<?> contentsClass = Class.forName("net.kyori.adventure.text.object.ObjectContents");
            return MethodHandles.publicLookup().findVirtual(
                objectComponentClass,
                "contents",
                MethodType.methodType(contentsClass)
            );
        } catch (final ReflectiveOperationException ignored) {
            return null;
        }
    }

    private static @Nullable MethodHandle findComponentObjectHandle() {
        try {
            final Class<?> contentsClass = Class.forName("net.kyori.adventure.text.object.ObjectContents");
            final Class<?> objectComponentClass = Class.forName("net.kyori.adventure.text.ObjectComponent");
            final MethodHandle direct = MethodHandles.publicLookup().findStatic(
                Component.class,
                "object",
                MethodType.methodType(objectComponentClass, contentsClass)
            );
            return direct.asType(MethodType.methodType(Component.class, Object.class));
        } catch (final ReflectiveOperationException ignored) {
            return null;
        }
    }

    private static CustomClickFactory findCustomClickFactory() {
        final MethodHandles.Lookup lookup = MethodHandles.publicLookup();
        try {
            final MethodHandle holderHandle = lookup.findStatic(
                ClickEvent.class,
                "custom",
                MethodType.methodType(ClickEvent.class, Key.class, BinaryTagHolder.class)
            );
            return new CustomClickFactory(holderHandle, true);
        } catch (final ReflectiveOperationException ignored) {
            try {
                final MethodHandle stringHandle = lookup.findStatic(
                    ClickEvent.class,
                    "custom",
                    MethodType.methodType(ClickEvent.class, Key.class, String.class)
                );
                return new CustomClickFactory(stringHandle, false);
            } catch (final ReflectiveOperationException exception) {
                throw new IllegalStateException("Neither ClickEvent.custom(Key, BinaryTagHolder) nor (Key, String) found", exception);
            }
        }
    }

    private record CustomClickFactory(MethodHandle handle, boolean usesHolder) {
    }
}
