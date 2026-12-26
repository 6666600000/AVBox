package com.github.avbox.osc.data.settings

import com.github.avbox.osc.util.DefaultThemeSeedArgb
import com.github.avbox.osc.util.KV
import com.github.avbox.osc.util.KVKeys
import com.github.avbox.osc.util.ThemeMode
import com.github.avbox.osc.util.ThemeSource
import com.github.avbox.osc.util.ThemeSpecVersion
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class ThemeSettingsStoreTest {

    private lateinit var store: InMemoryKeyValueStore

    @Before
    fun setUp() {
        store = InMemoryKeyValueStore()
        KV.install(store)
        ThemeSettingsStore.reloadForTest()
    }

    @Test
    fun defaultsMatchPureSpecValues() {
        val snapshot = ThemeSettingsStore.current

        assertEquals(ThemeSource.SYSTEM, snapshot.source)
        assertEquals(ThemeMode.FOLLOW_SYSTEM, snapshot.mode)
        assertEquals(DefaultThemeSeedArgb, snapshot.seedArgb)
        assertEquals("Fidelity", snapshot.styleName)
        assertEquals(0, snapshot.contrast)
        assertEquals(ThemeSpecVersion.SPEC_2021, snapshot.specVersion)
        assertEquals(0, store.writes.size)
    }

    @Test
    fun eachSetterWritesOnlyItsOwnKey() {
        ThemeSettingsStore.setSource(ThemeSource.CUSTOM)
        assertEquals(listOf(KVKeys.THEME_SOURCE), store.writes)

        store.writes.clear()
        ThemeSettingsStore.setMode(ThemeMode.DARK)
        assertEquals(listOf(KVKeys.THEME_MODE), store.writes)

        store.writes.clear()
        ThemeSettingsStore.setSeed(0xFF00FF00.toInt())
        assertEquals(listOf(KVKeys.THEME_SEED), store.writes)

        store.writes.clear()
        ThemeSettingsStore.setStyle("Vibrant")
        assertEquals(listOf(KVKeys.THEME_PALETTE_STYLE), store.writes)

        store.writes.clear()
        ThemeSettingsStore.setContrast(2)
        assertEquals(listOf(KVKeys.THEME_CONTRAST), store.writes)

        store.writes.clear()
        ThemeSettingsStore.setSpecVersion(ThemeSpecVersion.SPEC_2021)
        assertEquals(listOf(KVKeys.THEME_SPEC_VERSION), store.writes)
    }

    @Test
    fun settersPersistAndPublishSnapshot() {
        ThemeSettingsStore.setSource(ThemeSource.CUSTOM)
        ThemeSettingsStore.setMode(ThemeMode.LIGHT)
        ThemeSettingsStore.setSeed(0xFF123456.toInt())
        ThemeSettingsStore.setStyle("Expressive")
        ThemeSettingsStore.setContrast(1)
        ThemeSettingsStore.setSpecVersion(ThemeSpecVersion.SPEC_2025)

        assertEquals(ThemeSource.CUSTOM, KV.get(KVKeys.THEME_SOURCE, ThemeSource.SYSTEM))
        assertEquals(ThemeMode.LIGHT, KV.get(KVKeys.THEME_MODE, ThemeMode.FOLLOW_SYSTEM))
        assertEquals(0xFF123456.toInt(), KV.get(KVKeys.THEME_SEED, DefaultThemeSeedArgb))
        assertEquals("Expressive", KV.get(KVKeys.THEME_PALETTE_STYLE, ""))
        assertEquals(1, KV.get(KVKeys.THEME_CONTRAST, 0))
        assertEquals(ThemeSpecVersion.SPEC_2025, KV.get(KVKeys.THEME_SPEC_VERSION, 0))

        val snapshot = ThemeSettingsStore.current
        assertEquals(ThemeSource.CUSTOM, snapshot.source)
        assertEquals(ThemeMode.LIGHT, snapshot.mode)
        assertEquals(0xFF123456.toInt(), snapshot.seedArgb)
        assertEquals("Expressive", snapshot.styleName)
        assertEquals(1, snapshot.contrast)
        assertEquals(ThemeSpecVersion.SPEC_2025, snapshot.specVersion)
    }

    @Test
    fun isDarkFollowsStoredMode() {
        assertTrue(ThemeSettingsStore.current.isDark(true))
        assertFalse(ThemeSettingsStore.current.isDark(false))

        ThemeSettingsStore.setMode(ThemeMode.LIGHT)
        assertFalse(ThemeSettingsStore.current.isDark(true))

        ThemeSettingsStore.setMode(ThemeMode.DARK)
        assertTrue(ThemeSettingsStore.current.isDark(false))
    }

    @Test
    fun dirtySpecVersionFallsBackToSpec2021() {
        KV.put(KVKeys.THEME_SPEC_VERSION, 1999)
        ThemeSettingsStore.reloadForTest()

        assertEquals(ThemeSpecVersion.SPEC_2021, ThemeSettingsStore.current.specVersion)
    }

    @Test
    fun switchingToSpec2025AutoSwitchesUnsupportedStyleToTonalSpot() {
        // 默认保真仅 SPEC_2021 真生效，切 2025 自动切 TonalSpot 并双键持久化。
        ThemeSettingsStore.setSpecVersion(ThemeSpecVersion.SPEC_2025)

        assertEquals(ThemeSpecVersion.SPEC_2025, ThemeSettingsStore.current.specVersion)
        assertEquals("TonalSpot", ThemeSettingsStore.current.styleName)
        assertEquals(
            listOf(KVKeys.THEME_SPEC_VERSION, KVKeys.THEME_PALETTE_STYLE),
            store.writes,
        )
        assertEquals("TonalSpot", KV.get(KVKeys.THEME_PALETTE_STYLE, ""))
    }

    @Test
    fun switchingToSpec2025KeepsSupportedStyle() {
        ThemeSettingsStore.setStyle("Expressive")
        store.writes.clear()
        ThemeSettingsStore.setSpecVersion(ThemeSpecVersion.SPEC_2025)

        assertEquals("Expressive", ThemeSettingsStore.current.styleName)
        assertEquals(listOf(KVKeys.THEME_SPEC_VERSION), store.writes)
    }

    @Test
    fun storedSpec2025WithUnsupportedStyleLoadsAsTonalSpot() {
        KV.put(KVKeys.THEME_SPEC_VERSION, ThemeSpecVersion.SPEC_2025)
        KV.put(KVKeys.THEME_PALETTE_STYLE, "Fidelity")
        ThemeSettingsStore.reloadForTest()

        assertEquals("TonalSpot", ThemeSettingsStore.current.styleName)
    }

    @Test
    fun switchingSpecAutoSwitchesStylePerTable() {
        // 默认保真+2021 切 2026 → CMF；切回 2021 → 保真。
        ThemeSettingsStore.setSpecVersion(ThemeSpecVersion.SPEC_2026)
        assertEquals("Cmf", ThemeSettingsStore.current.styleName)
        assertEquals("Cmf", KV.get(KVKeys.THEME_PALETTE_STYLE, ""))

        ThemeSettingsStore.setSpecVersion(ThemeSpecVersion.SPEC_2021)
        assertEquals("Fidelity", ThemeSettingsStore.current.styleName)

        // CMF 切 2025 → TonalSpot。
        ThemeSettingsStore.setSpecVersion(ThemeSpecVersion.SPEC_2026)
        ThemeSettingsStore.setSpecVersion(ThemeSpecVersion.SPEC_2025)
        assertEquals("TonalSpot", ThemeSettingsStore.current.styleName)
    }

    @Test
    fun storedSpec2026NonCmfMigratesToEffectiveSpecKeepingStyle() {
        // 旧版 2026+保真实际按 2021 生成，迁移降 2021 保风格。
        KV.put(KVKeys.THEME_SPEC_VERSION, ThemeSpecVersion.SPEC_2026)
        KV.put(KVKeys.THEME_PALETTE_STYLE, "Fidelity")
        ThemeSettingsStore.reloadForTest()
        assertEquals(ThemeSpecVersion.SPEC_2021, ThemeSettingsStore.current.specVersion)
        assertEquals("Fidelity", ThemeSettingsStore.current.styleName)

        // 旧版 2026+色调点实际按 2025 生成，迁移降 2025 保风格。
        KV.put(KVKeys.THEME_SPEC_VERSION, ThemeSpecVersion.SPEC_2026)
        KV.put(KVKeys.THEME_PALETTE_STYLE, "TonalSpot")
        ThemeSettingsStore.reloadForTest()
        assertEquals(ThemeSpecVersion.SPEC_2025, ThemeSettingsStore.current.specVersion)
        assertEquals("TonalSpot", ThemeSettingsStore.current.styleName)
    }

    @Test
    fun secondarySeedPersists() {
        ThemeSettingsStore.setSecondarySeed(0xFFE53935.toInt())
        assertEquals(listOf(KVKeys.THEME_SECONDARY_SEED), store.writes)
        assertEquals(0xFFE53935.toInt(), ThemeSettingsStore.current.secondarySeedArgb)
    }

    @Test
    fun styleNameRoundTripsThroughStorage() {
        KV.put(KVKeys.THEME_PALETTE_STYLE, "FruitSalad")
        ThemeSettingsStore.reloadForTest()

        assertEquals("FruitSalad", ThemeSettingsStore.current.styleName)
    }

}
