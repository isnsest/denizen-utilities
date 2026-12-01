package com.isnsest.denizenutilities;

import com.denizenscript.denizen.paper.PaperModule;
import net.kyori.adventure.text.Component;
import net.md_5.bungee.api.ChatColor;

public abstract class Compatibility {

    private static final Compatibility DEFAULT = new Compatibility() {
        @Override
        public Component parse(String text) {
            return defaultParse(text);
        }
    };

    private static Compatibility instance = DEFAULT;

    public static void init() {
        try {
            Class<?> clazz = Class.forName("com.isnsest.denizenutilities.CompatibilityImpl");
            Object obj = clazz.getDeclaredConstructor().newInstance();

            clazz.getMethod("init").invoke(obj);
            instance = (Compatibility) obj;
        } catch (Throwable ignored) {
        }
    }

    public static Compatibility get() {
        return instance;
    }

    public abstract Component parse(String text);

    public boolean isDenizenM() {
        return false;
    }

    public static Component defaultParse(String text) {
        return PaperModule.parseFormattedText(text, ChatColor.WHITE);
    }
}