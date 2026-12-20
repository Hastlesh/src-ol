package com.celikgames.srcol

import android.Manifest
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.lifecycleScope
import java.lang.ref.WeakReference

class MainActivity : ComponentActivity() {
    private lateinit var durum: UygulamaDurum
    private var izinSonuc: ((Boolean) -> Unit)? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        AndroidBaglam.ctx = applicationContext
        AndroidBaglam.etkinlik = WeakReference(this)
        AdMob.baslat(this)
        // Android 13+ bildirim izni (hatırlatma açılırken istenir)
        val izin = registerForActivityResult(ActivityResultContracts.RequestPermission()) { ok -> izinSonuc?.invoke(ok); izinSonuc = null }
        Bildirim.izinIsteyici = { s -> izinSonuc = s; izin.launch(Manifest.permission.POST_NOTIFICATIONS) }
        durum = UygulamaDurum(lifecycleScope)
        durum.bildirimKur()
        // Geri tuşu: uygulama içi ekran yığını; en baştaysa uygulamadan çık
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (!durum.geri()) { isEnabled = false; onBackPressedDispatcher.onBackPressed(); isEnabled = true }
            }
        })
        setContent { App(durum) }
    }

    override fun onResume() { super.onResume(); AndroidBaglam.etkinlik = WeakReference(this) }
    override fun onPause() { super.onPause(); durum.hemenKaydet() }
}
