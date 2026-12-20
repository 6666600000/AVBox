/*
 * Ported from alantang1977/tangtv (GPL-3.0), HLS ad-block implementation.
 * Logic, constants and thresholds are kept identical to the original;
 * only package names and host-app dependencies are adapted.
 */
package com.github.avbox.osc.adblock;

import com.github.avbox.osc.util.KV;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.Map;

public final class HlsRuleStateStore {

    private static final String PREF_KEY = "builtin_hls_rule_overrides";
    private static final Type MAP_TYPE = new TypeToken<Map<String, Boolean>>() {}.getType();

    private HlsRuleStateStore() {}

    public static synchronized Map<String, Boolean> load() {
        try {
            Map<String, Boolean> value = new com.google.gson.Gson().fromJson(KV.get(PREF_KEY, "{}"), MAP_TYPE);
            return value == null ? new HashMap<>() : new HashMap<>(value);
        } catch (Throwable e) {
            return new HashMap<>();
        }
    }

    public static synchronized void setEnabled(String stateKey, boolean enabled) {
        if (stateKey == null || stateKey.isBlank()) return;
        Map<String, Boolean> states = load();
        states.put(stateKey, enabled);
        KV.put(PREF_KEY, new com.google.gson.Gson().toJson(states));
        HlsRuleConfig.invalidate();
    }

    public static synchronized void clearOverride(String stateKey) {
        Map<String, Boolean> states = load();
        if (states.remove(stateKey) != null) {
            KV.put(PREF_KEY, new com.google.gson.Gson().toJson(states));
            HlsRuleConfig.invalidate();
        }
    }
}
