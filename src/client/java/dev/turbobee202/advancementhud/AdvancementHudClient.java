package dev.turbobee202.advancementhud;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Locale;
import java.util.Optional;

public final class AdvancementHudClient implements ClientModInitializer {
    public static final String MOD_ID = "advancement_hud_tracker";
    private static final Logger LOGGER = LoggerFactory.getLogger("Advancement HUD Tracker");

    @Override
    public void onInitializeClient() {
        TrackerConfig.load();
        LOGGER.info("Advancement HUD Tracker initialized. Saved pin: {}",
                TrackerConfig.INSTANCE.pinnedAdvancement.isBlank() ? "none" : TrackerConfig.INSTANCE.pinnedAdvancement);

        // Register after every screen has created its normal widgets. Detect the
        // Advancements Reloaded replacement screen by its class hierarchy rather
        // than one exact class name: AR can wrap/subclass its screen across builds.
        ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
            if (isAdvancementScreen(screen)) {
                addPinButton(screen, scaledWidth, scaledHeight);
            }
        });

        ClientTickEvents.END_CLIENT_TICK.register(AdvancementTracker::tick);

        // addLast avoids inheriting the render condition of the CHAT layer. The
        // renderer itself respects the user's HUD-hidden setting.
        HudElementRegistry.addLast(
                Identifier.fromNamespaceAndPath(MOD_ID, "advancement_tracker"),
                AdvancementHudRenderer::render
        );
        LOGGER.info("Registered advancement HUD element.");
    }

    private static boolean isAdvancementScreen(Screen screen) {
        if (screen == null) return false;
        for (Class<?> type = screen.getClass(); type != null && type != Object.class; type = type.getSuperclass()) {
            String simpleName = type.getSimpleName().toLowerCase(Locale.ROOT);
            String fullName = type.getName().toLowerCase(Locale.ROOT);
            if ((simpleName.contains("advancement") && simpleName.contains("screen"))
                    || fullName.contains("advancements_reloaded")
                    || fullName.contains("advr")) {
                return true;
            }
        }
        return false;
    }

    private static void addPinButton(Screen screen, int scaledWidth, int scaledHeight) {
        TrackerConfig config = TrackerConfig.INSTANCE;
        if (!config.showPinButton) return;

        int width = Math.min(config.pinButtonWidth, Math.max(80, scaledWidth - 16));
        int height = config.pinButtonHeight;
        // Place it in the upper-right header, to the left of the usual settings
        // control. This is intentionally independent of AR's internal layout.
        int x = Math.max(4, scaledWidth - width - config.pinButtonMarginX - 30);
        int y = Math.max(4, config.pinButtonMarginY);

        Button pinButton = Button.builder(Component.literal(config.pinButtonLabel), ignored -> {
            AdvancementHolder selected = getSelectedAdvancement(screen);
            if (selected == null) {
                LOGGER.warn("Pin button was clicked, but no selected advancement holder could be read from screen class {}.",
                        screen.getClass().getName());
                return;
            }
            AdvancementTracker.toggle(selected);
            LOGGER.info("{} advancement {}.", AdvancementTracker.isPinned(selected) ? "Pinned" : "Unpinned", selected.id());
        }).bounds(x, y, width, height).build();

        Screens.getWidgets(screen).add(pinButton);
        LOGGER.info("Added pin button to advancement screen {}.", screen.getClass().getName());
    }

    /**
     * Reads the selected node without a hard compile-time dependency on
     * Advancements Reloaded. Public methods are preferred; declared methods and
     * fields are also checked for minor API/layout changes between AR versions.
     */
    private static AdvancementHolder getSelectedAdvancement(Object screen) {
        Object selected = invokeNoArgs(screen,
                "getSelectedWidget", "selectedWidget", "getSelectedAdvancement", "selectedAdvancement");
        if (selected == null) {
            selected = readField(screen, "selectedWidget", "selected", "selectedAdvancement", "currentSelection");
        }
        selected = unwrapOptional(selected);
        if (selected instanceof AdvancementHolder holder) return holder;
        if (selected == null) return null;

        Object holder = invokeNoArgs(selected,
                "holder", "getHolder", "getAdvancementHolder", "advancement", "getAdvancement");
        holder = unwrapOptional(holder);
        if (holder instanceof AdvancementHolder advancementHolder) return advancementHolder;

        // Some UI widgets keep the node in a field rather than a record accessor.
        holder = readField(selected, "holder", "advancementHolder", "advancement", "node");
        holder = unwrapOptional(holder);
        return holder instanceof AdvancementHolder advancementHolder ? advancementHolder : null;
    }

    private static Object unwrapOptional(Object value) {
        return value instanceof Optional<?> optional ? optional.orElse(null) : value;
    }

    private static Object invokeNoArgs(Object target, String... names) {
        if (target == null) return null;
        for (String name : names) {
            for (Class<?> type = target.getClass(); type != null && type != Object.class; type = type.getSuperclass()) {
                try {
                    Method method = type.getDeclaredMethod(name);
                    method.setAccessible(true);
                    return method.invoke(target);
                } catch (NoSuchMethodException ignored) {
                    // Try the next superclass/name.
                } catch (ReflectiveOperationException | RuntimeException exception) {
                    LOGGER.debug("Unable to invoke {} on {}", name, target.getClass().getName(), exception);
                    break;
                }
            }
        }
        return null;
    }

    private static Object readField(Object target, String... names) {
        if (target == null) return null;
        for (String name : names) {
            for (Class<?> type = target.getClass(); type != null && type != Object.class; type = type.getSuperclass()) {
                try {
                    Field field = type.getDeclaredField(name);
                    field.setAccessible(true);
                    return field.get(target);
                } catch (NoSuchFieldException ignored) {
                    // Try the next superclass/name.
                } catch (ReflectiveOperationException | RuntimeException exception) {
                    LOGGER.debug("Unable to read field {} on {}", name, target.getClass().getName(), exception);
                    break;
                }
            }
        }
        return null;
    }
}
