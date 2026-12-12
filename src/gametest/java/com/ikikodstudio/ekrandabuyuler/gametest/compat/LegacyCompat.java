package com.ikikodstudio.ekrandabuyuler.gametest.compat;

import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.level.GameRules;

/**
 * 1.21–1.21.3 oyun testi düzeneğinin (gametest/legacy) sürüme özel parçaları. Yalnızca 1.21.4'ten eski düğümlerde
 * derlenir (build.gradle.kts).
 */
public final class LegacyCompat {
    private LegacyCompat() {}

    public static GameRules gameRules() {
        // 1.21.2: GameRules özellik bayraklarını ister
        //? if >=1.21.2 {
        return new GameRules(FeatureFlags.DEFAULT_FLAGS);
        //?} else {
        /*return new GameRules();
        *///?}
    }
}
