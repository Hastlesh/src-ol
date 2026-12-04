package com.celikgames.srcol

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Snackbar
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

@Composable
fun App(d: UygulamaDurum) {
    KpssTema(d.il.tema) {
        Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
            if (d.icerik == null) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                return@Box
            }
            Column(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
                Box(Modifier.weight(1f)) {
                    AnimatedContent(d.ekran to d.sekme, transitionSpec = { fadeIn() togetherWith fadeOut() }, label = "ekran") { (e, s) ->
                        when (e) {
                            is Ekran.Karsilama -> KarsilamaEkrani(d)
                            is Ekran.Ana -> when (s) {
                                Sekme.Ana -> AnaEkran(d)
                                Sekme.Dersler -> DerslerEkrani(d)
                                Sekme.Kartlar -> KartlarEkrani(d)
                                Sekme.Profil -> ProfilEkrani(d)
                            }
                            is Ekran.DersE -> DersEkrani(d, e.dersId)
                            is Ekran.Ozet -> OzetEkrani(d, e.konuId)
                            is Ekran.Test -> TestEkrani(d, e.oturum)
                            is Ekran.Sonuc -> SonucEkrani(d, e.s)
                            is Ekran.Inceleme -> IncelemeEkrani(d, e.oturum)
                            is Ekran.KartCalis -> KartCalismaEkrani(d, e.deste)
                            is Ekran.Ayarlar -> AyarlarEkrani(d)
                            is Ekran.Rozetler -> RozetlerEkrani(d)
                            is Ekran.Kayitli -> KayitliEkrani(d)
                        }
                    }
                    d.mesaj?.let { m ->
                        LaunchedEffect(m) { delay(3200); d.mesaj = null }
                        Snackbar(Modifier.align(Alignment.BottomCenter).padding(12.dp)) { Text(m) }
                    }
                }
                if (d.ekran is Ekran.Ana) {
                    // Reklam yalnız ana sekmelerde; testlerde ve kart çalışırken hiç yok
                    if (d.sekme != Sekme.Kartlar) Box(Modifier.fillMaxWidth()) { ReklamSeridi() }
                    NavigationBar(containerColor = MaterialTheme.colorScheme.surface, tonalElevation = 0.dp) {
                        Sekme.entries.forEach { s ->
                            NavigationBarItem(
                                selected = d.sekme == s, onClick = { d.sekme = s },
                                label = { Text(s.ad, maxLines = 1) },
                                colors = NavigationBarItemDefaults.colors(indicatorColor = MaterialTheme.colorScheme.primaryContainer),
                                icon = {
                                    Icon(when (s) {
                                        Sekme.Ana -> Icons.Rounded.Home; Sekme.Dersler -> Icons.Rounded.MenuBook
                                        Sekme.Kartlar -> Icons.Rounded.Style; Sekme.Profil -> Icons.Rounded.Person
                                    }, null)
                                },
                            )
                        }
                    }
                }
            }
            if (d.cikisSor) {
                AlertDialog(
                    onDismissRequest = { d.cikisSor = false },
                    title = { Text("Testten çıkılsın mı?") },
                    text = { Text("Şimdiye kadar verdiğin cevaplar kaydedildi. Testi bitirip sonucu görebilir ya da devam edebilirsin.") },
                    confirmButton = {
                        TextButton({
                            d.cikisSor = false
                            (d.ekran as? Ekran.Test)?.oturum?.let { d.bitir(it) }
                        }) { Text("Bitir") }
                    },
                    dismissButton = { TextButton({ d.cikisSor = false }) { Text("Devam et") } },
                )
            }
        }
    }
}
