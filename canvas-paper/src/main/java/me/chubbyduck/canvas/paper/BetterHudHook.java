package me.chubbyduck.canvas.paper;

import java.lang.reflect.Array;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.List;
import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;
import org.jspecify.annotations.NullMarked;

/**
 * Optional soft-hook into BetterHud's {@code ShaderManager} so Canvas sub-row Y-offset decoding is injected
 * automatically whenever BetterHud builds or reloads its text vertex shaders.
 */
@NullMarked
final class BetterHudHook {

    private static final List<String> SUB_ROW_OFFSET_GLSL = List.of(
        "if (ProjMat[3].x == -1) {",
        "    int cvR = int(Color.r * 255.0 + 0.5);",
        "    int cvG = int(Color.g * 255.0 + 0.5);",
        "    int cvB = int(Color.b * 255.0 + 0.5);",
        "    if ((cvR & 7) == 3 && (cvG & 6) == 2 && (cvB & 4) == 4) {",
        "        pos.y += float((((cvG & 1) << 2) | (cvB & 3)) + 1);",
        "    }",
        "}"
    );

    private BetterHudHook() {
    }

    static void register(final Plugin plugin) {
        final Plugin betterHud = Bukkit.getPluginManager().getPlugin("BetterHud");
        if (betterHud == null || !betterHud.isEnabled()) {
            return;
        }
        try {
            final ClassLoader loader = betterHud.getClass().getClassLoader();
            final Class<?> apiClass = Class.forName("kr.toxicity.hud.api.BetterHudAPI", true, loader);
            final Object inst = apiClass.getMethod("inst").invoke(null);
            final Object shaderManager = inst.getClass().getMethod("getShaderManager").invoke(inst);

            final Class<?> shaderTypeClass = Class.forName("kr.toxicity.hud.api.manager.ShaderManager$ShaderType", true, loader);
            final Object textVertex = shaderTypeClass.getMethod("valueOf", String.class).invoke(null, "TEXT_VERTEX");
            final Class<?> supplierClass = Class.forName("kr.toxicity.hud.api.manager.ShaderManager$ShaderTagSupplier", true, loader);
            final Class<?> shaderManagerClass = Class.forName("kr.toxicity.hud.api.manager.ShaderManager", true, loader);
            final Method newTag = shaderManagerClass.getMethod("newTag");
            final Method addTag = Class.forName("kr.toxicity.hud.api.manager.ShaderManager$ShaderTag", true, loader)
                .getMethod("add", String.class, List.class);

            final Object supplier = Proxy.newProxyInstance(
                loader,
                new Class<?>[]{supplierClass},
                (proxy, method, args) -> {
                    if ("get".equals(method.getName())) {
                        final Object tag = newTag.invoke(null);
                        addTag.invoke(tag, "GenerateOtherMainMethod", SUB_ROW_OFFSET_GLSL);
                        return tag;
                    }
                    if ("plus".equals(method.getName()) && args != null && args.length == 1) {
                        return proxy;
                    }
                    return null;
                }
            );

            shaderManagerClass.getMethod("addTagSupplier", shaderTypeClass, supplierClass)
                .invoke(shaderManager, textVertex, supplier);

            final Class<?> flagClass = Class.forName("kr.toxicity.hud.api.plugin.ReloadFlagType", true, loader);
            final Object emptyFlags = Array.newInstance(flagClass, 0);
            inst.getClass().getMethod("reload", emptyFlags.getClass()).invoke(inst, emptyFlags);
            plugin.getLogger().info("Hooked into BetterHud text shader for sub-row offsets.");
        } catch (final ReflectiveOperationException | RuntimeException exception) {
            plugin.getLogger().warning("Failed to hook BetterHud shader API: " + exception.getMessage());
        }
    }
}
