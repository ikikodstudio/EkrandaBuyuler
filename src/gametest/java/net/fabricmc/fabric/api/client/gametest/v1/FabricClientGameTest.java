package net.fabricmc.fabric.api.client.gametest.v1;

import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;

/**
 * YALNIZCA 1.21–1.21.3 OYUN TESTİ İÇİN uyum katmanı (jar'a girmez; 1.21.4+ düğümlerde derlenmez, orada Fabric'in
 * kendi API'si var). Fabric'in istemci oyun testi API'si 1.21.4'te geldi; aynı testlerin bu sürümlerde de
 * değiştirilmeden çalışması için kullandığımız kadarı aynı adlarla, gametest/legacy/LegacyHarness üzerinde yazıldı.
 * Fabric'in kodu değil; davranış belgelenen API'ye göre (oyun serbest akar, bekleme koşulları tik sonunda denetlenir).
 */
public interface FabricClientGameTest {
    void runTest(ClientGameTestContext context);
}
