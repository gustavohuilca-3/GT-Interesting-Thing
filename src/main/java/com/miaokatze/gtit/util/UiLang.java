// SPDX-License-Identifier: AGPL-3.0-only
// Additional terms: see AGPL-ADDITIONAL-TERMS.md in the project root.

package com.miaokatze.gtit.util;

import java.util.IllegalFormatException;

import net.minecraft.util.StatCollector;

/**
 * Localized UI text for the Neko Vending Machine, resolved from assets/gtit/lang.
 * <p>
 * Resolves with the language of the running JVM: text built on a dedicated server is in the server language (en_US).
 */
public final class UiLang {

    private UiLang() {}

    public static String tr(String key, Object... args) {
        // .lang files cannot hold real line breaks, so they are written as a literal \n
        String pattern = StatCollector.translateToLocal(key)
            .replace("\\n", "\n");
        try {
            return String.format(pattern, args);
        } catch (IllegalFormatException e) {
            return pattern;
        }
    }
}
