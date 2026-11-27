package com.kasper.mounthud.forge;

import java.lang.reflect.Method;

/**
 * AppleSkin on Forge 1.17.1 - 1.20.1 skips its exhaustion, saturation and food-restoration overlays whenever
 * {@code player.getVehicle() instanceof LivingEntity}. When Mount HUD draws the hunger bar while riding, it invokes
 * AppleSkin's public overlay methods around {@code renderFood} so exhaustion renders underneath hunger and saturation
 * and food previews render on top of it.
 */
final class AppleSkinCompat {
    private static final Method RENDER_EXHAUSTION;
    private static final Method RENDER_FOOD_OVERLAY;
    private static final Object FOOD_TYPE;

    static {
        Method exhaustion = null;
        Method foodOverlay = null;
        Object foodType = null;
        try {
            Class<?> handler = Class.forName("squeek.appleskin.client.HUDOverlayHandler",
                    false, AppleSkinCompat.class.getClassLoader());
            for (Method method : handler.getMethods()) {
                if ("renderExhaustion".equals(method.getName()) && method.getParameterCount() == 5) {
                    exhaustion = method;
                } else if ("renderFoodOrHealthOverlay".equals(method.getName()) && method.getParameterCount() == 6) {
                    foodOverlay = method;
                    Object[] constants = method.getParameterTypes()[5].getEnumConstants();
                    if (constants != null) {
                        for (Object constant : constants) {
                            if ("FOOD".equals(((Enum<?>) constant).name())) {
                                foodType = constant;
                                break;
                            }
                        }
                    }
                }
            }
        } catch (ClassNotFoundException ignored) {
            // AppleSkin is not installed.
        } catch (RuntimeException | LinkageError ignored) {
        }
        if (exhaustion == null || foodOverlay == null || foodType == null) {
            exhaustion = null;
            foodOverlay = null;
            foodType = null;
        }
        RENDER_EXHAUSTION = exhaustion;
        RENDER_FOOD_OVERLAY = foodOverlay;
        FOOD_TYPE = foodType;
    }

    private AppleSkinCompat() {
    }

    static void beforeFood(Object gui, Object graphics, float partialTick, int width, int height) {
        if (RENDER_EXHAUSTION != null) {
            try {
                RENDER_EXHAUSTION.invoke(null, gui, graphics, partialTick, width, height);
            } catch (ReflectiveOperationException | RuntimeException ignored) {
            }
        }
    }

    static void afterFood(Object gui, Object graphics, float partialTick, int width, int height) {
        if (RENDER_FOOD_OVERLAY != null) {
            try {
                RENDER_FOOD_OVERLAY.invoke(null, gui, graphics, partialTick, width, height, FOOD_TYPE);
            } catch (ReflectiveOperationException | RuntimeException ignored) {
            }
        }
    }
}
