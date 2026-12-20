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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val SOZLER = listOf(
    "Başarı, her gün tekrarlanan küçük çabaların toplamıdır.",
    "Bugün çözdüğün her soru, sınavda bir puan.",
    "Yorulunca dinlen, ama asla bırakma.",
    "Az ama her gün, çok ama bir gün'den iyidir.",
    "Hedefe giden yol tekrar etmekten geçer.",
    "Sen çalış, gerisini seri halletsin. 🔥",
    "Belge cebinde, yol önünde.",
    "Yanlışların, en iyi öğretmenlerin.",
    "Bir konu daha, bir adım daha.",
    "Bugünün emeği, yarının kadrosu.",
)

@Composable
fun AnaEkran(d: UygulamaDurum) {
    val il = d.il
    val ic = d.icerik ?: return
    val bugun = d.bugunKayit
    val seviye = Oyun.seviye(il.xp)
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // ---- üst kart: selam, seri, seviye ----
        item {
            GecisKart(Renk.anaGecis) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(selam() + if (il.ad.isNotBlank()) ", ${il.ad}" else "", color = Color.White.copy(alpha = 0.9f), fontSize = 15.sp)
                        Text(Oyun.unvan(seviye), color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Black)
                    }
                    SeriRozeti(il.seri)
                }
                Spacer(Modifier.height(14.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Seviye $seviye", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Spacer(Modifier.width(10.dp))
                    Cubuk(Oyun.seviyeOran(il.xp), Color.White, Modifier.weight(1f), zemin = Color.White.copy(alpha = 0.3f))
                    Spacer(Modifier.width(10.dp))
                    Text("${il.xp - Oyun.seviyeEsik(seviye)}/${Oyun.seviyeEsik(seviye + 1) - Oyun.seviyeEsik(seviye)} XP", color = Color.White, fontSize = 12.sp)
                }
                d.sinavaKalan?.let { k ->
                    Spacer(Modifier.height(12.dp))
                    Row(Modifier.clip(CircleShape).background(Color.White.copy(alpha = 0.2f)).padding(horizontal = 12.dp, vertical = 6.dp)) {
                        Text("⏳ Sınava $k gün", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }
        }
        // ---- hatırlatma teklifi (bir kez) ----
        if (!il.hatirlatma && !il.hatirlatmaSoruldu && il.toplamDogru + il.toplamYanlis >= 5) item {
            Kart {
                Text("🔔 Her gün hatırlatayım mı?", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Soluk("Akşam 20.00'de kısa bir bildirim: o gün hedefini tamamladıysan gelmez. Saati Ayarlar'dan değiştirebilirsin.", boyut = 13.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(top = 10.dp)) {
                    BuyukDugme("Evet, hatırlat", modifier = Modifier.weight(1f)) { d.hatirlatmaAyarla(true, 20 * 60) }
                    IkinciDugme("Hayır", Modifier.weight(1f)) { d.ayarla { it.copy(hatirlatmaSoruldu = true) } }
                }
            }
        }
        // ---- günlük hedef ----
        item {
            val oran = bugun.soru.toFloat() / il.gunlukHedef
            Kart {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Halka(oran, 92.dp, 11.dp, if (oran >= 1f) Renk.Yesil else Renk.Pembe) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("${bugun.soru}", fontWeight = FontWeight.Black, fontSize = 24.sp)
                            Text("/${il.gunlukHedef}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    Spacer(Modifier.width(16.dp))
                    Column(Modifier.weight(1f)) {
                        Baslik(if (oran >= 1f) "Hedef tamam! 🎉" else "Günlük hedef", boyut = 18.sp)
                        Soluk(
                            when {
                                oran >= 1f -> "Bugün ${bugun.soru} soru, ${bugun.dogru} doğru. Seri güvende 🔥"
                                bugun.soru == 0 -> "Bugün henüz başlamadın. Serini korumak için 1 soru bile yeter!"
                                else -> "Hedefe ${il.gunlukHedef - bugun.soru} soru kaldı. ${bugun.dogru} doğru yaptın."
                            },
                        )
                        Spacer(Modifier.height(10.dp))
                        Box(Modifier.clip(RoundedCornerShape(12.dp)).background(Renk.anaGecis).clickable { d.hizli10() }.padding(horizontal = 16.dp, vertical = 9.dp)) {
                            Text(if (bugun.soru == 0) "Başla ▶" else "Devam et ▶", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
        // ---- hızlı işlemler ----
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    IslemKarti("⚡", "Hızlı 10", "Karışık 10 soru", Renk.atesGecis, Modifier.weight(1f)) { d.hizli10() }
                    IslemKarti("📝", "Mini Deneme", "20 soru · süreli", Renk.morGecis, Modifier.weight(1f)) { d.miniDeneme() }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    val y = d.yanlislar().size
                    IslemKarti("🔁", "Yanlışlarım", if (y == 0) "Hiç yanlış yok" else "$y soru bekliyor", Renk.yesilGecis, Modifier.weight(1f)) { d.yanlislariTekrarla() }
                    IslemKarti("🃏", "Bilgi Kartları", "Hızlı tekrar", Renk.maviGecis, Modifier.weight(1f)) { d.sekme = Sekme.Kartlar }
                }
            }
        }
        // ---- günün görevleri ----
        item {
            Kart {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Baslik("Günün görevleri", Modifier.weight(1f), boyut = 18.sp)
                    val tamam = listOf(bugun.soru >= il.gunlukHedef, bugun.oz >= 3, bugun.kt >= 10).count { it }
                    Etiket("$tamam/3", if (tamam == 3) Renk.Yesil else MaterialTheme.colorScheme.primary)
                }
                Spacer(Modifier.height(8.dp))
                Gorev("🎯", "${il.gunlukHedef} soru çöz", bugun.soru, il.gunlukHedef) { d.hizli10() }
                Gorev("📖", "3 konu özeti kartı oku", bugun.oz, 3) { d.sekme = Sekme.Dersler }
                Gorev("🃏", "10 bilgi kartı çalış", bugun.kt, 10) { d.sekme = Sekme.Kartlar }
            }
        }
        // ---- günün sorusu ----
        d.gununSorusu()?.let { s ->
            item {
                val g = dersGorunum(s.ders)
                Kart(onClick = { d.testBaslat("Günün Sorusu", listOf(s), TestModu.Pratik, s.ders) }) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        EmojiKutu("💡", g.renk.copy(alpha = 0.18f), 40.dp)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text("Günün sorusu", fontWeight = FontWeight.Bold)
                            Soluk(ic.konuDers[s.konu]?.ad ?: "", boyut = 12.sp, renk = g.koyu)
                        }
                        Text("Çöz ›", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(s.metin, maxLines = 3, overflow = TextOverflow.Ellipsis, fontSize = 15.sp)
                }
            }
        }
        // ---- dersler ----
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Baslik("Dersler", Modifier.weight(1f), boyut = 18.sp)
                Text("Tümü ›", Modifier.clickable { d.sekme = Sekme.Dersler }, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(10.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(ic.dersler) { ders ->
                    val g = dersGorunum(ders.id)
                    Box(Modifier.width(140.dp).clip(RoundedCornerShape(20.dp)).background(g.gecis).clickable { d.git(Ekran.DersE(ders.id)) }.padding(14.dp)) {
                        Column {
                            Text(g.emoji, fontSize = 28.sp)
                            Spacer(Modifier.height(8.dp))
                            Text(ders.ad, color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp, maxLines = 1)
                            Spacer(Modifier.height(8.dp))
                            val o = d.dersIlerleme(ders.id)
                            Cubuk(o, Color.White, yukseklik = 6.dp, zemin = Color.White.copy(alpha = 0.3f))
                            Spacer(Modifier.height(4.dp))
                            Text("%${(o * 100).toInt()}", color = Color.White, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
        // ---- söz ----
        item {
            Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(MaterialTheme.colorScheme.primaryContainer).padding(16.dp)) {
                Text("“${SOZLER[Oyun.bugun().mod(SOZLER.size)]}”", color = MaterialTheme.colorScheme.onPrimaryContainer, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
            }
        }
    }
}

private fun selam(): String = when (yerelTarih(simdiMs())[3]) {
    in 5..11 -> "Günaydın"
    in 12..17 -> "İyi günler"
    in 18..22 -> "İyi akşamlar"
    else -> "İyi geceler"
}

@Composable
private fun IslemKarti(emoji: String, baslik: String, alt: String, firca: Brush, modifier: Modifier, tik: () -> Unit) {
    Box(modifier.clip(RoundedCornerShape(22.dp)).background(firca).clickable(onClick = tik).padding(16.dp)) {
        Column {
            Text(emoji, fontSize = 30.sp)
            Spacer(Modifier.height(10.dp))
            Text(baslik, color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp)
            Text(alt, color = Color.White.copy(alpha = 0.88f), fontSize = 13.sp, maxLines = 1)
        }
    }
}

@Composable
private fun Gorev(emoji: String, metin: String, yapilan: Int, hedef: Int, tik: () -> Unit) {
    val tamam = yapilan >= hedef
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).clickable(onClick = tik).padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(36.dp).clip(CircleShape).background(if (tamam) Renk.Yesil else MaterialTheme.colorScheme.surfaceVariant), contentAlignment = Alignment.Center) {
            Text(if (tamam) "✓" else emoji, color = if (tamam) Color.White else Color.Unspecified, fontWeight = FontWeight.Black)
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(metin, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
            Spacer(Modifier.height(4.dp))
            Cubuk(yapilan.toFloat() / hedef, if (tamam) Renk.Yesil else MaterialTheme.colorScheme.primary, yukseklik = 6.dp)
        }
        Spacer(Modifier.width(12.dp))
        Text("${minOf(yapilan, hedef)}/$hedef", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
