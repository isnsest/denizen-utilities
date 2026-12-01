package com.isnsest.denizenutilities.nms;

import com.denizenscript.denizencore.utilities.debugging.Debug;
import com.isnsest.denizenutilities.nms.helpers.BiomeHelper;
import org.bukkit.Bukkit;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public abstract class NMSHandler {

    public static NMSHandler instance;

    public static Object entityHelper;
    public static BiomeHelper biomeHelper;

    private static final List<String> SUPPORTED_VERSIONS = List.of("1.21", "26.1", "26.2", "26.3");

    private static final Pattern MAJOR_MINOR = Pattern.compile("^(\\d+\\.\\d+)");

    static String getMajorMinor(String bukkitVersion) {
        Matcher matcher = MAJOR_MINOR.matcher(bukkitVersion);
        return matcher.find() ? matcher.group(1) : null;
    }

    public static boolean initialize() {
        String bukkitVersion = Bukkit.getBukkitVersion();
        String version = getMajorMinor(bukkitVersion);

        if (version == null || !SUPPORTED_VERSIONS.contains(version)) {
            Debug.log("denizen-utilities", "Server version " + bukkitVersion + " is not supported by this build. "
                    + "Version-specific features (biome attributes, fakeinternaldata fix) are disabled, everything else works normally.");
            return false;
        }

        String packageVersion = "v" + version.replace('.', '_');
        try {
            Class<?> clazz = Class.forName("com.isnsest.denizenutilities.nms." + packageVersion + ".Handler");
            if (NMSHandler.class.isAssignableFrom(clazz)) {
                instance = (NMSHandler) clazz.getDeclaredConstructor().newInstance();
                return true;
            }
        } catch (Throwable t) {
            Debug.echoError("denizen-utilities: failed to load version-specific support for " + bukkitVersion
                    + ". Version-specific features are disabled, everything else works normally.");
            Debug.echoError(t);
        }

        return false;
    }

    public abstract void patchEntityHelper();
}
