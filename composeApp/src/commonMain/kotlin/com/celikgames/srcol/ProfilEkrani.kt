package com.celikgames.srcol

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

const val SURUM = "1.0"

@Composable
fun ProfilEkrani(d: UygulamaDurum) {
    val il = d.il
    val ic = d.icerik ?: return
    val seviye = Oyun.seviye(il.xp)
    val cozulen = il.toplamDogru + il.toplamYanlis
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item {
            GecisKart(Renk.anaGecis) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.width(64.dp).height(64.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.25f)), contentAlignment = Alignment.Center) {
                        Text("$seviye", color = Color.White, fontWeight = FontWeight.Black, fontSize = 28.sp)
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text(il.ad.ifBlank { "Aday" }, color = Color.White, fontWeight = FontWeight.Black, fontSize = 22.sp)
                        Text("${Oyun.unvan(seviye)} · ${il.xp} XP", color = Color.White.copy(alpha = 0.9f))
                        Text(SINAV_TURLERI.firstOrNull { it.first == il.sinavTuru }?.second ?: "", color = Color.White.copy(alpha = 0.8f), fontSize = 13.sp)
                    }
                }
                Spacer(Modifier.height(12.dp))
                Cubuk(Oyun.seviyeOran(il.xp), Color.White, zemin = Color.White.copy(alpha = 0.3f))
                Spacer(Modifier.height(4.dp))
                Text("Seviye ${seviye + 1} için ${Oyun.seviyeEsik(seviye + 1) - il.xp} XP", color = Color.White.copy(alpha = 0.9f), fontSize = 12.sp)
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Istat("🔥", "${il.seri}", "Gün seri", Modifier.weight(1f))
                Istat("✏️", "$cozulen", "Soru", Modifier.weight(1f))
                Istat("🎯", if (cozulen == 0) "–" else "%${il.toplamDogru * 100 / cozulen}", "Başarı", Modifier.weight(1f))
            }
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Istat("🏅", "${il.enUzunSeri}", "En uzun seri", Modifier.weight(1f))
                Istat("📝", "${il.denemeler.size}", "Deneme", Modifier.weight(1f))
                Istat("🧊", "${il.dondurucu}", "Dondurucu", Modifier.weight(1f))
            }
        }
        // ---- son 7 gün ----
        item {
            Kart {
                Baslik("Son 7 gün", boyut = 18.sp)
                Soluk("Günlük çözdüğün soru · turuncu = hedef tamam", boyut = 12.sp)
                Spacer(Modifier.height(12.dp))
                val b = Oyun.bugun()
                val gunler = (6 downTo 0).map { b - it }
                HaftaGrafik(gunler.map { il.gunler[it]?.soru ?: 0 }, gunler.map { if (it == b) "Bugün" else Oyun.GUNLER[Oyun.haftaGunu(it)] }, MaterialTheme.colorScheme.primary, il.gunlukHedef)
            }
        }
        // ---- ders başarısı ----
        item {
            Kart {
                Baslik("Ders başarısı", boyut = 18.sp)
                Spacer(Modifier.height(6.dp))
                ic.dersler.forEach { ders ->
                    val g = dersGorunum(ders.id)
                    val (dg, yn) = d.dersIstatistik(ders.id)
                    Row(Modifier.padding(vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(g.emoji, fontSize = 20.sp); Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Row { Text(ders.ad, Modifier.weight(1f), fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                Text(if (dg + yn == 0) "–" else "%${dg * 100 / (dg + yn)} · ${dg + yn} soru", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                            Spacer(Modifier.height(4.dp))
                            Cubuk(if (dg + yn == 0) 0f else dg.toFloat() / (dg + yn), g.renk, yukseklik = 7.dp)
                        }
                    }
                }
                val zayif = ic.dersler.map { it to d.dersIstatistik(it.id) }.filter { it.second.first + it.second.second >= 10 }
                    .minByOrNull { it.second.first.toFloat() / (it.second.first + it.second.second) }
                zayif?.let { (ders, _) ->
                    Spacer(Modifier.height(8.dp))
                    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Renk.Turuncu.copy(alpha = 0.13f)).clickable { d.git(Ekran.DersE(ders.id)) }.padding(12.dp)) {
                        Text("💡 En çok ${ders.ad} çalışmalısın. Dokun, hemen başla!", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                    }
                }
            }
        }
        // ---- denemeler ----
        if (il.denemeler.isNotEmpty()) item {
            Kart {
                Baslik("Son denemeler", boyut = 18.sp)
                il.denemeler.takeLast(5).reversed().forEach { dn ->
                    val t = yerelTarih(dn.t)
                    Row(Modifier.padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("${t[2]} ${Oyun.AYLAR[t[1] - 1].take(3)}", Modifier.width(64.dp), fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("${dn.soru} soru · ${dn.dogru}D ${dn.yanlis}Y", Modifier.weight(1f), fontSize = 14.sp)
                        val p = if (dn.soru > 0) dn.dogru * 100 / dn.soru else 0
                        Etiket("$p puan", if (p >= 70) Renk.Yesil else MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }
        // ---- rozetler ----
        item {
            Kart(onClick = { d.git(Ekran.Rozetler) }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Baslik("Rozetler", Modifier.weight(1f), boyut = 18.sp)
                    Text("${il.rozetler.size}/${Oyun.ROZETLER.size} ›", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Oyun.ROZETLER.sortedByDescending { it.id in il.rozetler }.take(6).forEach { z ->
                        Box(Modifier.weight(1f).height(48.dp).clip(RoundedCornerShape(14.dp)).background(if (z.id in il.rozetler) Renk.Sari.copy(alpha = 0.25f) else MaterialTheme.colorScheme.surfaceVariant)
                            .alpha(if (z.id in il.rozetler) 1f else 0.4f), contentAlignment = Alignment.Center) { Text(z.emoji, fontSize = 22.sp) }
                    }
                }
            }
        }
        // ---- menü ----
        item {
            Kart {
                MenuSatiri(Icons.Rounded.Bookmark, "Kaydettiğim sorular", "${il.kayitli.size}") { d.git(Ekran.Kayitli) }
                MenuSatiri(Icons.Rounded.Settings, "Ayarlar") { d.git(Ekran.Ayarlar) }
                MenuSatiri(Icons.Rounded.Share, "Arkadaşına öner") { paylas("SRC sınavına hazırlanıyorsan SRC Ol'a bak: 1000'den fazla açıklamalı soru ve sınav provası, ücretsiz ve internetsiz. https://hastlesh.github.io/src-ol/") }
                MenuSatiri(Icons.Rounded.Star, "Uygulamayı değerlendir") { magazaSayfasiAc() }
            }
        }
        item { Soluk("SRC Ol $SURUM · Celik Games · Resmî bir MEB uygulaması değildir.", Modifier.fillMaxWidth(), boyut = 12.sp, hiza = TextAlign.Center) }
    }
}

@Composable
private fun Istat(emoji: String, deger: String, ad: String, modifier: Modifier) {
    Column(modifier.clip(RoundedCornerShape(18.dp)).background(MaterialTheme.colorScheme.surface).padding(vertical = 12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(emoji, fontSize = 20.sp)
        Text(deger, fontWeight = FontWeight.Black, fontSize = 20.sp)
        Text(ad, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun MenuSatiri(ikon: ImageVector, ad: String, sag: String = "", tik: () -> Unit) {
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).clickable(onClick = tik).padding(vertical = 12.dp, horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(ikon, null, tint = MaterialTheme.colorScheme.primary); Spacer(Modifier.width(14.dp))
        Text(ad, Modifier.weight(1f), fontWeight = FontWeight.SemiBold)
        if (sag.isNotEmpty()) Soluk(sag)
        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun RozetlerEkrani(d: UygulamaDurum) {
    Column(Modifier.fillMaxSize()) {
        UstCubuk("Rozetler", { d.geri() })
        LazyVerticalGrid(GridCells.Fixed(3), contentPadding = PaddingValues(16.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(Oyun.ROZETLER) { z ->
                val var_ = z.id in d.il.rozetler
                Column(
                    Modifier.clip(RoundedCornerShape(18.dp)).background(if (var_) Renk.Sari.copy(alpha = 0.22f) else MaterialTheme.colorScheme.surface).padding(10.dp).height(130.dp),
                    horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center,
                ) {
                    Text(z.emoji, fontSize = 34.sp, modifier = Modifier.alpha(if (var_) 1f else 0.3f))
                    Spacer(Modifier.height(4.dp))
                    Text(z.ad, fontWeight = FontWeight.Bold, fontSize = 13.sp, textAlign = TextAlign.Center)
                    Text(z.aciklama, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center, lineHeight = 14.sp)
                }
            }
        }
    }
}

@Composable
fun KayitliEkrani(d: UygulamaDurum) {
    val ic = d.icerik ?: return
    val sorular = d.il.kayitli.mapNotNull { ic.soruId[it] }
    Column(Modifier.fillMaxSize()) {
        UstCubuk("Kaydettiğim sorular", { d.geri() })
        if (sorular.isEmpty()) {
            Column(Modifier.fillMaxSize().padding(32.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                Text("🔖", fontSize = 56.sp)
                Soluk("Soru çözerken sağ üstteki işarete dokunarak soruyu buraya kaydedebilirsin.", hiza = TextAlign.Center)
            }
            return
        }
        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item { BuyukDugme("Hepsini çöz (${sorular.size})", Renk.anaGecis) { d.testBaslat("Kaydettiklerim", sorular.shuffled(), TestModu.Pratik, null) } }
            items(sorular) { s -> SoruKarti(d, s, null, "🔖") }
        }
    }
}

@Composable
fun AyarlarEkrani(d: UygulamaDurum) {
    val il = d.il
    var sifirla by remember { mutableStateOf(false) }
    var ad by remember { mutableStateOf(il.ad) }
    Column(Modifier.fillMaxSize()) {
        UstCubuk("Ayarlar", { d.ayarla { it.copy(ad = ad.trim().take(20)) }; d.geri() })
        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                Kart {
                    Text("Adın", fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    OutlinedTextField(ad, { ad = it.take(20); d.ayarla { s -> s.copy(ad = it.trim().take(20)) } }, Modifier.fillMaxWidth(), singleLine = true, placeholder = { Text("İsteğe bağlı") })
                }
            }
            item {
                Kart {
                    Text("Sınav türü", fontWeight = FontWeight.Bold)
                    SINAV_TURLERI.forEach { (k, a) -> SecimHap(a, il.sinavTuru == k) { d.ayarla { it.copy(sinavTuru = k) } } }
                }
            }
            item {
                Kart {
                    Text("Sınav tarihi", fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        val g = if (il.sinavGunu > 0) il.sinavGunu else Oyun.bugun() + 280
                        TextButton({ d.ayarla { it.copy(sinavGunu = maxOf(Oyun.bugun() + 1, g - 30)) } }) { Text("−30") }
                        TextButton({ d.ayarla { it.copy(sinavGunu = maxOf(Oyun.bugun() + 1, g - 1)) } }) { Text("−1") }
                        Text(if (il.sinavGunu > 0) Oyun.tarihYazi(il.sinavGunu) else "Belli değil", Modifier.weight(1f), textAlign = TextAlign.Center, fontWeight = FontWeight.Bold)
                        TextButton({ d.ayarla { it.copy(sinavGunu = g + 1) } }) { Text("+1") }
                        TextButton({ d.ayarla { it.copy(sinavGunu = g + 30) } }) { Text("+30") }
                    }
                    if (il.sinavGunu > 0) TextButton({ d.ayarla { it.copy(sinavGunu = 0) } }) { Text("Tarihi kaldır") }
                }
            }
            item {
                Kart {
                    Text("Günlük hedef", fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 8.dp)) {
                        listOf(10, 20, 30, 50, 80).forEach { n ->
                            Box(Modifier.weight(1f).clip(RoundedCornerShape(12.dp)).background(if (il.gunlukHedef == n) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant)
                                .clickable { d.ayarla { it.copy(gunlukHedef = n) } }.padding(vertical = 10.dp), contentAlignment = Alignment.Center) {
                                Text("$n", fontWeight = FontWeight.Bold, color = if (il.gunlukHedef == n) Color.White else MaterialTheme.colorScheme.onSurface)
                            }
                        }
                    }
                }
            }
            item {
                Kart {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("Günlük hatırlatma", fontWeight = FontWeight.Bold)
                            Soluk(if (il.hatirlatma) "Her gün ${saatEki(il.hatirlatmaDakika)}; hedefini tamamladığın gün gelmez" else "Kapalı", boyut = 13.sp)
                        }
                        Switch(il.hatirlatma, { v -> d.hatirlatmaAyarla(v) })
                    }
                    if (il.hatirlatma) Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(top = 8.dp)) {
                        HATIRLATMA_SAATLERI.forEach { dk ->
                            val sec = il.hatirlatmaDakika == dk
                            Box(Modifier.weight(1f).clip(RoundedCornerShape(12.dp)).background(if (sec) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant)
                                .clickable { d.ayarla { it.copy(hatirlatmaDakika = dk) } }.padding(vertical = 10.dp), contentAlignment = Alignment.Center) {
                                Text(saatYazi(dk), fontWeight = FontWeight.Bold, fontSize = 13.sp, color = if (sec) Color.White else MaterialTheme.colorScheme.onSurface)
                            }
                        }
                    }
                }
            }
            item {
                Kart {
                    Text("Görünüm", fontWeight = FontWeight.Bold)
                    listOf("" to "Telefona uy", "acik" to "Açık", "koyu" to "Koyu").forEach { (k, a) -> SecimHap(a, il.tema == k) { d.ayarla { it.copy(tema = k) } } }
                    Row(Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("Titreşim", Modifier.weight(1f))
                        Switch(il.titresim, { v -> d.ayarla { it.copy(titresim = v) } })
                    }
                }
            }
            item {
                Kart {
                    Text("Gizlilik", fontWeight = FontWeight.Bold)
                    Soluk("Üyelik yok. İlerlemen yalnızca bu telefonda saklanır, bize gönderilmez. Uygulama silinirse ilerleme de silinir. " +
                        "Ana ekranlarda Google AdMob reklamları gösterilir; testlerde ve kart çalışırken reklam yoktur.", boyut = 13.sp)
                    Soluk("Sorular ve konu özetleri Celik Games tarafından hazırlanmıştır. SRC Ol resmî bir Millî Eğitim Bakanlığı uygulaması değildir; güncel mevzuat için resmî kaynakları esas al.", boyut = 13.sp)
                }
            }
            item { IkinciDugme("İlerlemeyi sıfırla", renk = Renk.Kirmizi) { sifirla = true } }
        }
    }
    if (sifirla) AlertDialog(
        onDismissRequest = { sifirla = false },
        title = { Text("İlerleme silinsin mi?") },
        text = { Text("XP, seri, rozetler, istatistikler ve kayıtlı sorular silinir. Bu geri alınamaz.") },
        confirmButton = { TextButton({ sifirla = false; d.ilerlemeyiSifirla() }) { Text("Sil", color = Renk.Kirmizi) } },
        dismissButton = { TextButton({ sifirla = false }) { Text("Vazgeç") } },
    )
}

@Composable
private fun SecimHap(ad: String, secili: Boolean, tik: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(top = 8.dp).clip(RoundedCornerShape(12.dp))
        .background(if (secili) MaterialTheme.colorScheme.primaryContainer else Color.Transparent).clickable(onClick = tik).padding(12.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Text(ad, Modifier.weight(1f), fontWeight = if (secili) FontWeight.Bold else FontWeight.Normal)
        if (secili) Text("✓", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Black)
    }
}
