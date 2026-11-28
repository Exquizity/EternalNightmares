package com.eternalnightmares.compat.nomoon;

import net.minecraft.world.level.LevelAccessor;
import net.neoforged.fml.ModList;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

public final class NoMoonCompat {
    // no_moons compat stops you from sleeping during chaotic nights
    public static final String MODID = "no_moon";

    private static final String VARIABLES_CLASS = "net.mcreator.nomoon.network.NoMoonModVariables$WorldVariables";

    private static boolean resolved;
    private static boolean available;
    private static Method getVariables;
    private static Field chaoticNight;
    private static Field chaoticNightComing;

    private NoMoonCompat() {
    }

    public static boolean IsModLoaded() {
        return ModList.get().isLoaded(MODID);
    }

    public static boolean IsChaoticNight(LevelAccessor level) {
        if (!IsModLoaded() || !Resolve()) {
            return false;
        }

        try {
            Object variables = getVariables.invoke(null, level);
            if (variables == null) {
                return false;
            }

            return chaoticNight.getBoolean(variables) || chaoticNightComing.getBoolean(variables);
        } catch (ReflectiveOperationException | LinkageError e) {
            return false;
        }
    }

    private static boolean Resolve() {
        if (resolved) {
            return available;
        }

        resolved = true;

        try {
            Class<?> variablesClass = Class.forName(VARIABLES_CLASS);
            getVariables = variablesClass.getMethod("get", LevelAccessor.class);
            chaoticNight = variablesClass.getField("Chaotic_Night");
            chaoticNightComing = variablesClass.getField("Chaotic_Night_Coming");
            available = true;
        } catch (ReflectiveOperationException | LinkageError e) {
            available = false;
        }

        return available;
    }
}
