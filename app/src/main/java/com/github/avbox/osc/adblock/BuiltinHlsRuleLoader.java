/*
 * Ported from alantang1977/tangtv (GPL-3.0), HLS ad-block implementation.
 * Logic, constants and thresholds are kept identical to the original;
 * only package names and host-app dependencies are adapted.
 */
package com.github.avbox.osc.adblock;

import com.github.avbox.osc.util.AppContextHolder;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import java.util.List;

public final class BuiltinHlsRuleLoader {

    private static final String ASSET = "rules/hls_rules.json";
    private static volatile HlsRulePackage cached;

    private BuiltinHlsRuleLoader() {}

    public static HlsRulePackage getPackage() {
        HlsRulePackage value = cached;
        if (value != null) return value;
        synchronized (BuiltinHlsRuleLoader.class) {
            if (cached == null) cached = load();
            return cached;
        }
    }

    public static List<HlsAdRule> getRules() {
        return getPackage().getRules();
    }

    private static HlsRulePackage load() {
        try (InputStream in = AppContextHolder.context().getAssets().open(ASSET)) {
            return HlsRulePackage.parse(new String(in.readAllBytes(), StandardCharsets.UTF_8));
        } catch (Throwable e) {
            return HlsRulePackage.parse("");
        }
    }
}
