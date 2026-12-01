package com.isnsest.denizenutilities.extensions.properties;

import com.denizenscript.denizencore.objects.ObjectTag;
import com.denizenscript.denizencore.objects.core.ElementTag;
import com.denizenscript.denizencore.objects.core.MapTag;
import com.denizenscript.denizencore.utilities.debugging.Debug;
import com.denizenscript.denizencore.utilities.text.StringHolder;
import com.isnsest.denizenutilities.Compatibility;
import com.isnsest.denizenutilities.nms.BiomeAttributes;

import java.util.Map;

import static com.denizenscript.denizen.objects.BiomeTag.tagProcessor;

public class BiomeExtensions {

    private static final String UNSUPPORTED = "Biome attributes are not supported on this server version (denizen-utilities).";

    public static void register() {
        if (Compatibility.get().isDenizenM()) {
            return;
        }

        // <--[tag]
        // @attribute <BiomeTag.attribute[<name>]>
        // @returns ObjectTag
        // @plugin denizen-utilities
        // @description
        // Returns the value of the specified environment attribute for this biome.
        //
        // See: <@link url https://minecraft.wiki/w/Environment_attribute>
        //
        // Example: <player.location.biome.attribute[sky_color]>
        // -->
        tagProcessor.registerTag(ObjectTag.class, ElementTag.class, "attribute", (attribute, object, input) -> {
            try {
                return BiomeAttributes.get(object.getBiome(), input.asString());
            } catch (ReflectiveOperationException | LinkageError e) {
                attribute.echoError(UNSUPPORTED);
                Debug.echoError(e);
                return null;
            }
        });

        // <--[mechanism]
        // @object BiomeTag
        // @name attribute
        // @input MapTag
        // @plugin denizen-utilities
        // @description
        // Sets one or more environment attributes for this biome.
        // The input must be a MapTag where the keys are the attribute names and the values are the new data.
        //
        // See: <@link url https://minecraft.wiki/w/Environment_attribute>
        //
        // Example:
        // # Changes the plains biome to have a red sky and green fog.
        // - adjust <biome[plains]> attribute:[sky_color=red;fog_color=<color[green]>]
        // -->
        tagProcessor.registerMechanism("attribute", false, MapTag.class, (object, mechanism, input) -> {
            try {
                for (Map.Entry<StringHolder, ObjectTag> entry : input.entrySet()) {
                    BiomeAttributes.set(object.getBiome(), entry.getKey().str, entry.getValue());
                }
            } catch (ReflectiveOperationException | LinkageError e) {
                mechanism.echoError(UNSUPPORTED);
                Debug.echoError(e);
            }
        });
    }
}
