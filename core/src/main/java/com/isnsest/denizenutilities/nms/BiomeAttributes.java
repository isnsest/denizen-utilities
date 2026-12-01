package com.isnsest.denizenutilities.nms;

import com.denizenscript.denizen.nms.abstracts.BiomeNMS;
import com.denizenscript.denizencore.objects.ObjectTag;
import com.denizenscript.denizencore.objects.core.ColorTag;
import com.denizenscript.denizencore.objects.core.ElementTag;
import com.denizenscript.denizencore.utilities.CoreUtilities;
import com.denizenscript.denizencore.utilities.debugging.Debug;
import net.minecraft.world.attribute.EnvironmentAttribute;
import net.minecraft.world.attribute.EnvironmentAttributes;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.joml.Vector4f;
import org.joml.Vector4fc;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

public final class BiomeAttributes {

    private static final Map<String, EnvironmentAttribute<?>> BY_NAME = new HashMap<>();

    static {
        for (Field field : EnvironmentAttributes.class.getFields()) {
            if (field.getType() == EnvironmentAttribute.class) {
                try {
                    BY_NAME.put(field.getName(), (EnvironmentAttribute<?>) field.get(null));
                } catch (IllegalAccessException e) {
                    Debug.echoError(e);
                }
            }
        }
    }

    private BiomeAttributes() {}

    public static ObjectTag get(BiomeNMS biome, String name) throws ReflectiveOperationException {
        EnvironmentAttribute<?> attribute = BY_NAME.get(CoreUtilities.toUpperCase(name));
        if (attribute == null) {
            return null;
        }
        Object value = biome.getClass().getMethod("getEnvironmentAttribute", EnvironmentAttribute.class).invoke(biome, attribute);
        return switch (value) {
            case Float number -> new ElementTag(number);
            case Boolean flag -> new ElementTag(flag);
            case Integer argb -> ColorTag.fromARGB(argb);
            case Vector3fc rgb -> new ColorTag(channel(rgb.x()), channel(rgb.y()), channel(rgb.z()));
            case Vector4fc rgba -> new ColorTag(channel(rgba.x()), channel(rgba.y()), channel(rgba.z()), channel(rgba.w()));
            case null, default -> null;
        };
    }

    @SuppressWarnings("unchecked")
    public static void set(BiomeNMS biome, String name, ObjectTag value) throws ReflectiveOperationException {
        EnvironmentAttribute<Object> attribute = (EnvironmentAttribute<Object>) BY_NAME.get(CoreUtilities.toUpperCase(name));
        if (attribute == null) {
            Debug.echoError("Environment attribute '" + name + "' does not exist.");
            return;
        }
        Object defaultValue = attribute.defaultValue();
        ElementTag element = value.asElement();
        Object converted = switch (defaultValue) {
            case Float ignored -> element.isFloat() ? element.asFloat() : null;
            case Boolean ignored -> element.isBoolean() ? element.asBoolean() : null;
            default -> {
                ColorTag color = isColor(defaultValue) ? ColorTag.valueOf(element.asString(), null) : null;
                yield color == null ? null : toColorValue(defaultValue, color);
            }
        };
        if (converted == null) {
            String expected = isColor(defaultValue) ? "ColorTag" : defaultValue.getClass().getSimpleName();
            Debug.echoError("Invalid value for attribute '" + name + "'. Expected " + expected + ", but got '" + value + "'.");
            return;
        }
        biome.getClass().getMethod("setEnvironmentAttribute", EnvironmentAttribute.class, Object.class)
                .invoke(biome, attribute, attribute.sanitizeValue(converted));
    }

    private static boolean isColor(Object value) {
        return value instanceof Integer || value instanceof Vector3fc || value instanceof Vector4fc;
    }

    private static Object toColorValue(Object defaultValue, ColorTag color) {
        return switch (defaultValue) {
            case Integer ignored -> color.asARGB();
            case Vector3fc ignored -> new Vector3f(color.red / 255f, color.green / 255f, color.blue / 255f);
            default -> new Vector4f(color.red / 255f, color.green / 255f, color.blue / 255f, color.alpha / 255f);
        };
    }

    private static int channel(float value) {
        return Math.round(Math.clamp(value, 0f, 1f) * 255);
    }
}
