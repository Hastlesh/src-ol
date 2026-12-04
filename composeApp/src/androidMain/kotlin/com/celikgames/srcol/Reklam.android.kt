package com.celikgames.srcol

import android.app.Activity
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.viewinterop.AndroidView
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import java.lang.ref.WeakReference

/**
 * AdMob "SRC Ol" (~2838533160). Deneme derlemesinde (REKLAM_TEST=true) Google'ın test birimleri, yayında gerçek birimler (build.gradle.kts).
 * Kural: yalnız ana sekmelerde alt şerit; tam ekran reklam yalnız deneme bitince ve en fazla 10 dakikada bir.
 */
object AdMob {
    val SERIT = if (BuildConfig.REKLAM_TEST) "ca-app-pub-3940256099942544/9214589741" else BuildConfig.SERIT_BIRIMI
    val GECIS = if (BuildConfig.REKLAM_TEST) "ca-app-pub-3940256099942544/1033173712" else BuildConfig.GECIS_BIRIMI
    private const val GECIS_ARALIK = 10 * 60 * 1000L

    private var etkinlik = WeakReference<Activity>(null)
    private var gecis: InterstitialAd? = null
    private var hazir = false
    private var sonGecis = 0L

    fun baslat(a: Activity) {
        etkinlik = WeakReference(a)
        if (hazir) return
        runCatching { MobileAds.initialize(a) { hazir = true; gecisYukle() } }
    }

    fun gecisYukle() {
        val a = etkinlik.get() ?: return
        runCatching {
            InterstitialAd.load(a, GECIS, AdRequest.Builder().build(), object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: InterstitialAd) { gecis = ad }
                override fun onAdFailedToLoad(e: LoadAdError) { gecis = null }
            })
        }
    }

    fun gecisGoster(): Boolean {
        val a = etkinlik.get() ?: return false
        if (System.currentTimeMillis() - sonGecis < GECIS_ARALIK) return false
        val ad = gecis ?: run { gecisYukle(); return false }
        gecis = null; sonGecis = System.currentTimeMillis()
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() { gecisYukle() }
            override fun onAdFailedToShowFullScreenContent(e: AdError) { gecisYukle() }
        }
        ad.show(a); return true
    }
}

actual object GecisReklami { actual fun goster(): Boolean = AdMob.gecisGoster() }

@Composable
actual fun ReklamSeridi() {
    val genislik = LocalConfiguration.current.screenWidthDp
    AndroidView(
        modifier = Modifier.fillMaxWidth(),
        factory = { c ->
            AdView(c).apply {
                setAdSize(AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(c, genislik))
                adUnitId = AdMob.SERIT
                runCatching { loadAd(AdRequest.Builder().build()) }
            }
        },
        onRelease = { it.destroy() },
    )
}
