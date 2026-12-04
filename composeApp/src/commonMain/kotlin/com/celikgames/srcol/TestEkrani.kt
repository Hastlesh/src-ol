package com.celikgames.srcol

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

private val HARFLER = listOf("A", "B", "C", "D", "E")

@Composable
fun TestEkrani(d: UygulamaDurum, o: TestOturumu) {
    val ic = d.icerik ?: return
    val s = o.soru
    val g = dersGorunum(o.dersId ?: s.ders)
    val kontrol = o.kontrol[o.sira] == true
    val secili = o.cevaplar[o.sira]
    val kaydirma = rememberScrollState()
    LaunchedEffect(o.sira) { kaydirma.scrollTo(0) }

    // süre (deneme)
    var kalan by remember { mutableIntStateOf(o.sure) }
    if (o.sure > 0) LaunchedEffect(o) {
        while (!o.bitti) {
            delay(1000)
            kalan = o.sure - ((simdiMs() - o.baslangic) / 1000).toInt()
            if (kalan <= 0) { d.bitir(o); break }
        }
    }

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            // ---- üst: kapat, ilerleme, seri/süre ----
            Row(Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton({ if (o.cevaplar.isEmpty()) d.geri() else d.cikisSor = true }) { Icon(Icons.Rounded.Close, "Kapat") }
                Column(Modifier.weight(1f)) {
                    Cubuk((o.sira + if (kontrol) 1 else 0).toFloat() / o.sorular.size, g.renk, yukseklik = 12.dp)
                }
                Spacer(Modifier.width(10.dp))
                if (o.sure > 0) {
                    val dk = maxOf(0, kalan) / 60; val sn = maxOf(0, kalan) % 60
                    Etiket("⏱ $dk:${sn.toString().padStart(2, '0')}", if (kalan < 60) Renk.Kirmizi else MaterialTheme.colorScheme.primary)
                } else {
                    Row(Modifier.clip(CircleShape).background(if (o.seri >= 3) Renk.Ates.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surfaceVariant).padding(horizontal = 10.dp, vertical = 4.dp)) {
                        Text(if (o.seri >= 3) "🔥 ${o.seri}" else "${o.sira + 1}/${o.sorular.size}", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                }
                Spacer(Modifier.width(6.dp))
            }
            // ---- soru ----
            Column(Modifier.weight(1f).verticalScroll(kaydirma).padding(horizontal = 16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Etiket(ic.konular[s.konu]?.ad ?: ic.konuDers[s.konu]?.ad ?: "", g.renk)
                    Spacer(Modifier.weight(1f))
                    if (o.mod == TestModu.Deneme) Text("Soru ${o.sira + 1}/${o.sorular.size}", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    if (!s.id.startsWith("~")) IconButton({ d.kaydetDegistir(s.id) }) {
                        Icon(if (s.id in d.il.kayitli) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder, "Kaydet", tint = g.koyu)
                    }
                }
                Spacer(Modifier.height(8.dp))
                s.paragraf?.let { p ->
                    Text(p, Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(MaterialTheme.colorScheme.surfaceVariant).padding(14.dp), fontSize = 15.sp, lineHeight = 22.sp)
                    Spacer(Modifier.height(10.dp))
                }
                Text(kalinYap(s.metin, g.koyu), fontSize = 18.sp, lineHeight = 26.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(16.dp))
                s.siklar.forEachIndexed { i, sik ->
                    val durum = when {
                        o.mod == TestModu.Deneme -> if (secili == i) 3 else 0
                        !kontrol -> 0
                        i == s.dogru -> 1
                        i == secili -> 2
                        else -> 4
                    }
                    SikSatiri(HARFLER[i], sik, durum, g.renk) { if (!kontrol) d.cevapla(o, i) }
                    Spacer(Modifier.height(10.dp))
                }
                // ---- açıklama (pratik) ----
                AnimatedVisibility(kontrol, enter = fadeIn() + slideInVertically { it / 3 }) {
                    val dogruMu = secili == s.dogru
                    Column(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp))
                            .background((if (dogruMu) Renk.Yesil else Renk.Kirmizi).copy(alpha = 0.1f)).padding(16.dp),
                    ) {
                        Text(if (dogruMu) dogruSozu(o.seri) else "Doğru cevap: ${HARFLER[s.dogru]}", fontWeight = FontWeight.ExtraBold,
                            color = if (dogruMu) Renk.Yesil else Renk.Kirmizi, fontSize = 17.sp)
                        if (s.aciklama.isNotBlank()) {
                            Spacer(Modifier.height(6.dp))
                            Text(kalinYap(s.aciklama, g.koyu), fontSize = 15.sp, lineHeight = 22.sp)
                        }
                    }
                }
                Spacer(Modifier.height(20.dp))
            }
            // ---- alt düğmeler ----
            if (o.mod == TestModu.Pratik) {
                Box(Modifier.padding(16.dp)) {
                    BuyukDugme(if (o.sira == o.sorular.lastIndex) "Bitir" else "Devam", if (kontrol) g.gecis else Renk.anaGecis, etkin = kontrol) { d.sonraki(o) }
                }
            } else DenemeAlt(d, o, g.renk)
        }
        XpUcus(d)
    }
}

private fun dogruSozu(seri: Int) = when {
    seri >= 10 -> "Efsane! $seri doğru üst üste 🔥🔥🔥"
    seri >= 5 -> "Durdurulamıyorsun! $seri seri 🔥"
    seri >= 3 -> "Harika, $seri doğru üst üste! 🔥"
    else -> listOf("Doğru! 🎉", "Süper! ✨", "Aynen öyle! 👏", "Tam isabet! 🎯", "Bravo! 💪").random()
}

/** durum: 0 normal, 1 doğru, 2 yanlış seçilen, 3 seçili (deneme), 4 soluk */
@Composable
private fun SikSatiri(harf: String, metin: String, durum: Int, renk: Color, tik: () -> Unit) {
    val olcek = remember { Animatable(1f) }
    LaunchedEffect(durum) {
        if (durum == 1 || durum == 2) { olcek.animateTo(1.04f, tween(120)); olcek.animateTo(1f, tween(160)) }
    }
    val (zemin, cerceve, harfZemin) = when (durum) {
        1 -> Triple(Renk.Yesil.copy(alpha = 0.14f), Renk.Yesil, Renk.Yesil)
        2 -> Triple(Renk.Kirmizi.copy(alpha = 0.12f), Renk.Kirmizi, Renk.Kirmizi)
        3 -> Triple(renk.copy(alpha = 0.14f), renk, renk)
        else -> Triple(MaterialTheme.colorScheme.surface, MaterialTheme.colorScheme.outline, MaterialTheme.colorScheme.surfaceVariant)
    }
    Row(
        Modifier.fillMaxWidth().scale(olcek.value).alpha(if (durum == 4) 0.55f else 1f).clip(RoundedCornerShape(16.dp)).background(zemin)
            .border(2.dp, cerceve, RoundedCornerShape(16.dp)).clickable(onClick = tik).padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(34.dp).clip(CircleShape).background(harfZemin), contentAlignment = Alignment.Center) {
            Text(when (durum) { 1 -> "✓"; 2 -> "✗"; else -> harf }, fontWeight = FontWeight.Black,
                color = if (durum in 1..3) Color.White else MaterialTheme.colorScheme.onSurface)
        }
        Spacer(Modifier.width(12.dp))
        Text(metin, fontSize = 16.sp, lineHeight = 22.sp, modifier = Modifier.weight(1f))
    }
}

@Composable
private fun DenemeAlt(d: UygulamaDurum, o: TestOturumu, renk: Color) {
    val liste = rememberLazyListState()
    LaunchedEffect(o.sira) { liste.animateScrollToItem(maxOf(0, o.sira - 3)) }
    Column(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface).padding(vertical = 10.dp)) {
        LazyRow(state = liste, contentPadding = PaddingValues(horizontal = 12.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            itemsIndexed(o.sorular) { i, _ ->
                val cevapli = o.cevaplar[i] != null
                Box(
                    Modifier.size(34.dp).clip(CircleShape)
                        .background(if (i == o.sira) renk else if (cevapli) renk.copy(alpha = 0.25f) else MaterialTheme.colorScheme.surfaceVariant)
                        .clickable { o.sira = i },
                    contentAlignment = Alignment.Center,
                ) { Text("${i + 1}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = if (i == o.sira) Color.White else MaterialTheme.colorScheme.onSurface) }
            }
        }
        Spacer(Modifier.height(10.dp))
        Row(Modifier.padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            IkinciDugme("‹ Önceki", Modifier.weight(1f)) { if (o.sira > 0) o.sira-- }
            if (o.sira < o.sorular.lastIndex) IkinciDugme("Sonraki ›", Modifier.weight(1f)) { o.sira++ }
            else Box(Modifier.weight(1f)) { BuyukDugme("Bitir", Renk.anaGecis) { d.bitir(o) } }
        }
        if (o.sira < o.sorular.lastIndex) {
            Text("Denemeyi bitir (${o.cevaplar.size}/${o.sorular.size} cevaplandı)", Modifier.fillMaxWidth().clickable { d.cikisSor = true }.padding(top = 10.dp),
                textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }
    }
}

/** Doğru cevapta yukarı uçan "+10 XP" */
@Composable
private fun XpUcus(d: UygulamaDurum) {
    val u = d.xpUcus ?: return
    val y = remember(u) { Animatable(0f) }
    LaunchedEffect(u) { y.animateTo(1f, tween(900)); if (d.xpUcus == u) d.xpUcus = null }
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text("+${u.first} XP", Modifier.offset(y = (-120 * y.value).dp).alpha(1f - y.value), color = Renk.Turuncu, fontWeight = FontWeight.Black, fontSize = 30.sp)
    }
}

/* ---------------- sonuç ---------------- */

@Composable
fun SonucEkrani(d: UygulamaDurum, r: TestSonucu) {
    val o = r.oturum
    val toplam = o.sorular.size
    val oran = if (toplam == 0) 0f else r.dogru.toFloat() / toplam
    val (emoji, baslik) = when {
        oran >= 0.9f -> "🏆" to "Muhteşem!"
        oran >= 0.7f -> "🌟" to "Çok iyi!"
        oran >= 0.5f -> "👍" to "Güzel gidiyorsun!"
        else -> "💪" to "Pes etmek yok!"
    }
    Box(Modifier.fillMaxSize()) {
        LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            item {
                GecisKart(Renk.anaGecis) {
                    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(contentAlignment = Alignment.Center) {
                            Parilti(Color.White, Modifier.size(150.dp))
                            Text(emoji, fontSize = 64.sp)
                        }
                        Text(baslik, color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Black)
                        Text(o.baslik, color = Color.White.copy(alpha = 0.9f))
                        Spacer(Modifier.height(10.dp))
                        if (o.konuId != null) Yildizlar(r.yildiz, 30.sp)
                        Spacer(Modifier.height(10.dp))
                        Row(Modifier.clip(CircleShape).background(Color.White.copy(alpha = 0.22f)).padding(horizontal = 16.dp, vertical = 8.dp)) {
                            Text("+${r.xp} XP", color = Color.White, fontWeight = FontWeight.Black, fontSize = 20.sp)
                        }
                    }
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Sayac("Doğru", "${r.dogru}", Renk.Yesil, Modifier.weight(1f))
                    Sayac("Yanlış", "${r.yanlis}", Renk.Kirmizi, Modifier.weight(1f))
                    if (o.mod == TestModu.Deneme) Sayac("Boş", "${r.bos}", MaterialTheme.colorScheme.onSurfaceVariant, Modifier.weight(1f))
                    Sayac("Puan", "${r.puan}", if (r.puan >= 70) Renk.Yesil else MaterialTheme.colorScheme.primary, Modifier.weight(1f))
                }
            }
            if (o.mod == TestModu.Deneme) item {
                Kart {
                    Text(if (r.puan >= 70) "✅ Geçtin! (geçme puanı 70)" else "❌ Bu sefer olmadı — geçme puanı 70", fontWeight = FontWeight.Bold)
                    Soluk("Süre: ${r.sureSn / 60} dk ${r.sureSn % 60} sn · Puan = doğru sayısı / soru sayısı × 100 (yanlış doğruyu götürmez)", boyut = 13.sp)
                }
            }
            if (o.enIyiSeri >= 3) item { Bilgi("🔥", "En uzun serin: ${o.enIyiSeri} doğru üst üste", Renk.Ates) }
            r.seviyeAtladi?.let { sv -> item { Bilgi("🆙", "Seviye atladın! Artık Seviye $sv · ${Oyun.unvan(sv)}", Renk.Mor) } }
            if (r.hedefTamam) item { Bilgi("🎯", "Günlük hedefini tamamladın! +30 XP bonus", Renk.Yesil) }
            if (d.il.seri > 0) item { Bilgi("🔥", "Serin: ${d.il.seri} gün — yarın da gel, zinciri kırma!", Renk.Turuncu) }
            if (r.yeniRozetler.isNotEmpty()) item {
                Kart {
                    Baslik("Yeni rozet! 🏅", boyut = 18.sp)
                    r.yeniRozetler.forEach { z ->
                        Row(Modifier.padding(top = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                            EmojiKutu(z.emoji, Renk.Sari.copy(alpha = 0.25f), 46.dp)
                            Spacer(Modifier.width(12.dp))
                            Column { Text(z.ad, fontWeight = FontWeight.Bold); Soluk(z.aciklama, boyut = 13.sp) }
                        }
                    }
                }
            }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (r.yanlis + r.bos > 0 || o.mod == TestModu.Deneme) IkinciDugme("🔍 Soruları incele") { d.git(Ekran.Inceleme(o)) }
                    BuyukDugme("Yeni test ▶", Renk.anaGecis) {
                        d.geri()
                        when {
                            o.konuId != null -> d.konuTesti(o.konuId)
                            o.baslik == "Hızlı 10" -> d.hizli10()
                            o.mod == TestModu.Deneme && o.dersId == null -> d.miniDeneme(o.sorular.size > 30)
                            o.mod == TestModu.Deneme && o.dersId != null -> d.dersDenemesi(o.dersId)
                            o.dersId != null -> d.dersTesti(o.dersId)
                            else -> d.hizli10()
                        }
                    }
                    IkinciDugme("Ana sayfa") { d.anaya(); d.sekme = Sekme.Ana }
                }
            }
        }
        if (oran >= 0.5f) Konfeti()
    }
}

fun netYaz(n: Double): String {
    val t = (n * 100).toInt()
    val tam = t / 100; val kus = kotlin.math.abs(t % 100)
    return if (kus == 0) "$tam" else "$tam,${kus.toString().padStart(2, '0').trimEnd('0')}"
}

@Composable
private fun Sayac(ad: String, deger: String, renk: Color, modifier: Modifier) {
    Column(modifier.clip(RoundedCornerShape(18.dp)).background(renk.copy(alpha = 0.12f)).padding(vertical = 14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(deger, fontWeight = FontWeight.Black, fontSize = 24.sp, color = renk)
        Text(ad, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun Bilgi(emoji: String, metin: String, renk: Color) {
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(renk.copy(alpha = 0.13f)).padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(emoji, fontSize = 24.sp); Spacer(Modifier.width(12.dp))
        Text(metin, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
    }
}

/* ---------------- inceleme ---------------- */

@Composable
fun IncelemeEkrani(d: UygulamaDurum, o: TestOturumu) {
    Column(Modifier.fillMaxSize()) {
        UstCubuk("Soruları incele", { d.geri() })
        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            itemsIndexed(o.sorular) { i, s -> SoruKarti(d, s, o.cevaplar[i], "${i + 1}") }
        }
    }
}

/** Soru + verilen cevap + doğru cevap + açıklama (inceleme ve kayıtlılar) */
@Composable
fun SoruKarti(d: UygulamaDurum, s: Soru, cevap: Int?, no: String) {
    val g = dersGorunum(s.ders)
    Kart {
        Row(verticalAlignment = Alignment.CenterVertically) {
            val (e, r) = when (cevap) { null -> "— Boş" to MaterialTheme.colorScheme.onSurfaceVariant; s.dogru -> "✓ Doğru" to Renk.Yesil; else -> "✗ Yanlış" to Renk.Kirmizi }
            Text("$no.", fontWeight = FontWeight.Black, color = g.koyu); Spacer(Modifier.width(8.dp))
            Text(e, color = r, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            if (!s.id.startsWith("~")) IconButton({ d.kaydetDegistir(s.id) }, Modifier.size(32.dp)) {
                Icon(if (s.id in d.il.kayitli) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder, "Kaydet", tint = g.koyu)
            }
        }
        s.paragraf?.let { Soluk(it, Modifier.padding(top = 6.dp), boyut = 14.sp) }
        Spacer(Modifier.height(6.dp))
        Text(kalinYap(s.metin, g.koyu), fontWeight = FontWeight.SemiBold, fontSize = 15.sp, lineHeight = 21.sp)
        Spacer(Modifier.height(8.dp))
        s.siklar.forEachIndexed { i, c ->
            val renk = when (i) { s.dogru -> Renk.Yesil; cevap -> Renk.Kirmizi; else -> MaterialTheme.colorScheme.onSurfaceVariant }
            Text("${HARFLER[i]}) $c", color = renk, fontWeight = if (i == s.dogru || i == cevap) FontWeight.Bold else FontWeight.Normal, fontSize = 14.sp,
                modifier = Modifier.padding(vertical = 2.dp))
        }
        if (s.aciklama.isNotBlank()) {
            Spacer(Modifier.height(8.dp))
            Text(kalinYap(s.aciklama, g.koyu), Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(g.renk.copy(alpha = 0.1f)).padding(12.dp), fontSize = 14.sp, lineHeight = 20.sp)
        }
    }
}
