package com.celikgames.srcol

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Kartlar sekmesi: deste seçimi */
@Composable
fun KartlarEkrani(d: UygulamaDurum) {
    val ic = d.icerik ?: return
    val simdi = simdiMs()
    fun bekleyen(ders: String?): Int = ic.kartlar.count { (id, _) ->
        (ders == null || id.substringBefore('-') == ders) && (d.il.kartlar[id]?.let { it.kutu < 3 || simdi - it.son > 4 * 86_400_000L } ?: true)
    }
    fun ogrenilen(ders: String?): Int = ic.kartlar.count { (id, _) -> (ders == null || id.substringBefore('-') == ders) && (d.il.kartlar[id]?.kutu ?: 0) >= 3 }
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Baslik("Bilgi Kartları", boyut = 26.sp); Soluk("Kartı çevir, bildiysen ✓ bas. Bilmediklerin daha sık karşına çıkar.") }
        item {
            GecisKart(Renk.anaGecis, onClick = { d.kartDestesi(null)?.let { d.git(Ekran.KartCalis(it)) } }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("🃏", fontSize = 40.sp); Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Karışık deste", color = Color.White, fontWeight = FontWeight.Black, fontSize = 20.sp)
                        Text("${bekleyen(null)} kart tekrar bekliyor · ${ogrenilen(null)}/${ic.kartlar.size} öğrenildi", color = Color.White.copy(alpha = 0.9f), fontSize = 13.sp)
                    }
                    Text("▶", color = Color.White, fontSize = 22.sp)
                }
            }
        }
        items(ic.dersler.filter { ders -> ic.kartlar.any { it.first.startsWith(ders.id + "-") } }) { ders ->
            val g = dersGorunum(ders.id)
            val toplam = ic.kartlar.count { it.first.startsWith(ders.id + "-") }
            Kart(onClick = { d.kartDestesi(ders.id)?.let { d.git(Ekran.KartCalis(it)) } }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    EmojiKutu(g.emoji, g.renk.copy(alpha = 0.18f), 48.dp)
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text(ders.ad, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                        Soluk("$toplam kart · ${bekleyen(ders.id)} bekliyor", boyut = 13.sp)
                        Spacer(Modifier.height(6.dp))
                        Cubuk(ogrenilen(ders.id).toFloat() / maxOf(1, toplam), g.renk, yukseklik = 6.dp)
                    }
                }
            }
        }
    }
}

/** Kart çalışma: çevirmeli kart */
@Composable
fun KartCalismaEkrani(d: UygulamaDurum, deste: KartDestesi) {
    val g = dersGorunum(deste.dersId ?: "")
    val renkGecis = if (deste.dersId == null) Renk.anaGecis else g.gecis
    Column(Modifier.fillMaxSize()) {
        UstCubuk(deste.baslik, { d.geri() }) { Text("${minOf(deste.sira + 1, deste.kartlar.size)}/${deste.kartlar.size}  ", fontWeight = FontWeight.Bold) }
        Cubuk(deste.sira.toFloat() / deste.kartlar.size, g.renk, Modifier.padding(horizontal = 16.dp), yukseklik = 8.dp)
        if (deste.sira >= deste.kartlar.size) {
            Column(Modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                Text("🎉", fontSize = 72.sp)
                Baslik("Deste bitti!", boyut = 28.sp)
                Spacer(Modifier.height(8.dp))
                Text("✓ ${deste.bildi} biliyordun · 🔁 ${deste.tekrar} tekrar", fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(28.dp))
                BuyukDugme("Yeni deste ▶", renkGecis) { d.geri(); d.kartDestesi(deste.dersId)?.let { d.git(Ekran.KartCalis(it)) } }
                Spacer(Modifier.height(10.dp))
                IkinciDugme("Kartlara dön") { d.geri() }
            }
            return
        }
        val (_, kart) = deste.kartlar[deste.sira]
        val aci by animateFloatAsState(if (deste.ters) 180f else 0f, tween(450), label = "cevir")
        Box(Modifier.weight(1f).fillMaxWidth().padding(20.dp), contentAlignment = Alignment.Center) {
            Box(
                Modifier.fillMaxSize().graphicsLayer { rotationY = aci; cameraDistance = 14f * density }
                    .clip(RoundedCornerShape(30.dp)).background(if (aci <= 90f) renkGecis else androidx.compose.ui.graphics.Brush.linearGradient(listOf(MaterialTheme.colorScheme.surface, MaterialTheme.colorScheme.surface)))
                    .clickable { deste.ters = !deste.ters },
                contentAlignment = Alignment.Center,
            ) {
                if (aci <= 90f) {
                    Column(Modifier.padding(26.dp).verticalScroll(rememberScrollState()), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("❓", fontSize = 40.sp)
                        Spacer(Modifier.height(12.dp))
                        Text(kart.o, color = Color.White, fontWeight = FontWeight.Black, fontSize = 24.sp, textAlign = TextAlign.Center, lineHeight = 31.sp)
                        Spacer(Modifier.height(20.dp))
                        Text("Çevirmek için dokun", color = Color.White.copy(alpha = 0.8f), fontSize = 13.sp)
                    }
                } else {
                    Column(Modifier.graphicsLayer { rotationY = 180f }.padding(26.dp).verticalScroll(rememberScrollState()), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("💡", fontSize = 40.sp)
                        Spacer(Modifier.height(12.dp))
                        Text(kalinYap(kart.a, g.koyu), fontWeight = FontWeight.Bold, fontSize = 21.sp, textAlign = TextAlign.Center, lineHeight = 29.sp)
                    }
                }
            }
        }
        Row(Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            if (!deste.ters) {
                BuyukDugme("Cevabı gör", renkGecis) { deste.ters = true }
            } else {
                Box(Modifier.weight(1f).height(60.dp).clip(RoundedCornerShape(18.dp)).background(Renk.Kirmizi.copy(alpha = 0.14f)).clickable { d.kartCevap(deste, false) },
                    contentAlignment = Alignment.Center) { Text("🔁 Tekrar", color = Renk.Kirmizi, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp) }
                Box(Modifier.weight(1f).height(60.dp).clip(RoundedCornerShape(18.dp)).background(Renk.yesilGecis).clickable { d.kartCevap(deste, true) },
                    contentAlignment = Alignment.Center) { Text("✓ Biliyorum", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp) }
            }
        }
    }
}
