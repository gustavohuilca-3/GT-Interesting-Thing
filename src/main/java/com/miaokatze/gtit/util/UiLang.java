// SPDX-License-Identifier: AGPL-3.0-only
// Additional terms: see AGPL-ADDITIONAL-TERMS.md in the project root.

package com.miaokatze.gtit.util;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.IllegalFormatException;
import java.util.Map;

import net.minecraft.util.StatCollector;

/**
 * Localized UI text for the Neko Vending Machine, resolved from assets/gtit/lang.
 * <p>
 * Resolves with the language of the running JVM: text built on a dedicated server is in the server language (en_US).
 * When a key is not loaded (headless tests, missing lang file) the original zh_CN text is used, so behaviour
 * matches the untranslated mod.
 */
public final class UiLang {

    private static final String FALLBACK_LANG = "/assets/gtit/lang/zh_CN.lang";
    private static volatile Map<String, String> fallback;

    private UiLang() {}

    public static String tr(String key, Object... args) {
        // .lang files cannot hold real line breaks, so they are written as a literal \n
        String pattern = lookup(key).replace("\\n", "\n");
        try {
            return String.format(pattern, args);
        } catch (IllegalFormatException e) {
            return pattern;
        }
    }

    /**
     * Translates names of bundled content (tabs, presets) stored in JSON configs by their original text.
     * Names edited by the player have no key and are shown unchanged.
     */
    public static String content(String name) {
        if (name == null || name.isEmpty()) return name;
        String key = "gtit.content." + name;
        try {
            if (StatCollector.canTranslate(key)) return StatCollector.translateToLocal(key);
        } catch (Throwable ignored) {}
        return name;
    }

    private static String lookup(String key) {
        try {
            if (StatCollector.canTranslate(key)) return StatCollector.translateToLocal(key);
        } catch (Throwable ignored) {}
        String original = fallback().get(key);
        return original != null ? original : key;
    }

    private static Map<String, String> fallback() {
        Map<String, String> map = fallback;
        if (map != null) return map;
        map = new HashMap<>();
        try (InputStream in = UiLang.class.getResourceAsStream(FALLBACK_LANG)) {
            if (in != null) {
                BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
                String line;
                while ((line = reader.readLine()) != null) {
                    int eq = line.indexOf('=');
                    if (eq > 0 && !line.startsWith("#")) map.put(line.substring(0, eq), line.substring(eq + 1));
                }
            }
        } catch (Exception ignored) {}
        fallback = map;
        return map;
    }
}
