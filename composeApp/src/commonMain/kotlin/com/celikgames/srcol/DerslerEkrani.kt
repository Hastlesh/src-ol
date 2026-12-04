package com.celikgames.srcol

import androidx.compose.foundation.ExperimentalFoundationApi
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

/** Dersler sekmesi: renkli ders kartları */
@Composable
fun DerslerEkrani(d: UygulamaDurum) {
    val ic = d.icerik ?: return
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Baslik("Dersler", boyut = 26.sp); Soluk("Konu özetini oku, testi çöz, yıldızları topla ⭐") }
        listOf("ortak" to "Ortak Dersler (tüm SRC türleri)", "ulus" to "Uluslararası (SRC 1 ve SRC 3)").forEach { (b, ad) ->
            item { Spacer(Modifier.height(4.dp)); Text(ad, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant) }
            items(ic.dersler.filter { it.bolum == b }) { ders ->
                val g = dersGorunum(ders.id)
                val o = d.dersIlerleme(ders.id)
                val (dg, yn) = d.dersIstatistik(ders.id)
                val yildiz = ders.konular.sumOf { d.il.yildiz[it.id] ?: 0 }
                Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(g.gecis).clickable { d.git(Ekran.DersE(ders.id)) }.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(56.dp).clip(RoundedCornerShape(18.dp)).background(Color.White.copy(alpha = 0.22f)), contentAlignment = Alignment.Center) {
                            Text(g.emoji, fontSize = 28.sp)
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(Modifier.weight(1f)) {
                            Text(ders.ad, color = Color.White, fontWeight = FontWeight.Black, fontSize = 20.sp)
                            Text("${ders.konular.size} konu · ⭐ $yildiz/${ders.konular.size * 3}" + if (dg + yn > 0) " · %${dg * 100 / (dg + yn)} başarı" else "",
                                color = Color.White.copy(alpha = 0.9f), fontSize = 13.sp)
                            Spacer(Modifier.height(8.dp))
                            Cubuk(o, Color.White, yukseklik = 7.dp, zemin = Color.White.copy(alpha = 0.3f))
                        }
                        Spacer(Modifier.width(10.dp))
                        Text("%${(o * 100).toInt()}", color = Color.White, fontWeight = FontWeight.Black, fontSize = 18.sp)
                    }
                }
            }
        }
        item {
            Spacer(Modifier.height(4.dp))
            GecisKart(Renk.morGecis, onClick = { d.miniDeneme(tam = true) }) {
                Text("🏁 Sınav Provası", color = Color.White, fontWeight = FontWeight.Black, fontSize = 20.sp)
                Text("40 soru · 60 dakika · geçme puanı 70", color = Color.White.copy(alpha = 0.9f), fontSize = 13.sp)
            }
        }
    }
}

/** Ders sayfası: konular, her konuda özet + test */
@Composable
fun DersEkrani(d: UygulamaDurum, dersId: String) {
    val ic = d.icerik ?: return
    val ders = ic.ders(dersId) ?: return
    val g = dersGorunum(dersId)
    Column(Modifier.fillMaxSize()) {
        UstCubuk(ders.ad, { d.geri() })
        LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp, 4.dp, 16.dp, 24.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            item {
                GecisKart(g.gecis) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(g.emoji, fontSize = 40.sp)
                        Spacer(Modifier.width(14.dp))
                        Column(Modifier.weight(1f)) {
                            val (dg, yn) = d.dersIstatistik(dersId)
                            Text("${dg + yn} soru çözdün", color = Color.White, fontWeight = FontWeight.Black, fontSize = 18.sp)
                            Text(if (dg + yn == 0) "Hadi ilk testi çöz!" else "$dg doğru · $yn yanlış", color = Color.White.copy(alpha = 0.9f))
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Box(Modifier.weight(1f).clip(RoundedCornerShape(14.dp)).background(Color.White).clickable { d.dersTesti(dersId) }.padding(12.dp), contentAlignment = Alignment.Center) {
                            Text("Karışık test", color = g.koyu, fontWeight = FontWeight.ExtraBold)
                        }
                        Box(Modifier.weight(1f).clip(RoundedCornerShape(14.dp)).background(Color.White.copy(alpha = 0.22f)).clickable { d.dersDenemesi(dersId) }.padding(12.dp), contentAlignment = Alignment.Center) {
                            Text("Ders denemesi", color = Color.White, fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
            }
            items(ders.konular) { k ->
                val o = d.konuIlerleme(k.id)
                val n = ic.soruSayisi(k.id)
                Kart {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(k.ad, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Soluk(
                                listOfNotNull(
                                    if (n < 0) "∞ soru" else if (n > 0) "$n soru" else null,
                                    if (k.hap.isNotEmpty()) "${k.hap.size} özet kartı" else null,
                                ).joinToString(" · "), boyut = 12.sp,
                            )
                        }
                        Yildizlar(d.il.yildiz[k.id] ?: 0, 14.sp)
                    }
                    Spacer(Modifier.height(8.dp))
                    Cubuk(o, g.renk, yukseklik = 6.dp)
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        if (k.hap.isNotEmpty()) {
                            val okunan = d.il.okunan[k.id] ?: 0
                            Box(Modifier.weight(1f).clip(RoundedCornerShape(12.dp)).background(g.renk.copy(alpha = 0.14f)).clickable { d.git(Ekran.Ozet(k.id)) }.padding(10.dp), contentAlignment = Alignment.Center) {
                                Text(if (okunan >= k.hap.size) "📖 Özet ✓" else "📖 Konu özeti", color = g.koyu, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            }
                        }
                        if (n != 0) {
                            Box(Modifier.weight(1f).clip(RoundedCornerShape(12.dp)).background(g.gecis).clickable { d.konuTesti(k.id) }.padding(10.dp), contentAlignment = Alignment.Center) {
                                Text("✏️ Test çöz", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

/** Konu özeti: kaydırmalı hap kartlar */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun OzetEkrani(d: UygulamaDurum, konuId: String) {
    val ic = d.icerik ?: return
    val k = ic.konular[konuId] ?: return
    val g = dersGorunum(konuId.substringBefore('-'))
    val sayfa = rememberPagerState { k.hap.size + 1 }
    val kapsam = rememberCoroutineScope()
    LaunchedEffect(sayfa.currentPage) { if (sayfa.currentPage < k.hap.size) d.ozetOkundu(konuId, sayfa.currentPage) }
    Column(Modifier.fillMaxSize()) {
        UstCubuk(k.ad, { d.geri() })
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            repeat(k.hap.size) { i ->
                Box(Modifier.weight(1f).height(5.dp).clip(CircleShape).background(if (i <= sayfa.currentPage) g.renk else g.renk.copy(alpha = 0.2f)))
            }
        }
        HorizontalPager(sayfa, Modifier.weight(1f).fillMaxWidth(), contentPadding = PaddingValues(16.dp), pageSpacing = 12.dp) { p ->
            if (p < k.hap.size) {
                val h = k.hap[p]
                Column(
                    Modifier.fillMaxSize().clip(RoundedCornerShape(26.dp)).background(MaterialTheme.colorScheme.surface).verticalScroll(rememberScrollState()),
                ) {
                    Box(Modifier.fillMaxWidth().background(g.gecis).padding(20.dp)) {
                        Column {
                            Text("${p + 1}/${k.hap.size}", color = Color.White.copy(alpha = 0.85f), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            Text(h.b, color = Color.White, fontWeight = FontWeight.Black, fontSize = 22.sp)
                        }
                    }
                    MetinBicimli(h.m, g.koyu, Modifier.padding(20.dp))
                }
            } else {
                Column(Modifier.fillMaxSize().clip(RoundedCornerShape(26.dp)).background(g.gecis).padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                    Text("🎉", fontSize = 64.sp)
                    Text("Özeti bitirdin!", color = Color.White, fontWeight = FontWeight.Black, fontSize = 26.sp)
                    Soluk("Şimdi öğrendiklerini test et, yıldızları topla.", renk = Color.White.copy(alpha = 0.9f))
                    Spacer(Modifier.height(24.dp))
                    Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Color.White).clickable { d.geri(); d.konuTesti(konuId) }.padding(16.dp), contentAlignment = Alignment.Center) {
                        Text("✏️ Konu testini çöz", color = g.koyu, fontWeight = FontWeight.Black, fontSize = 17.sp)
                    }
                    Spacer(Modifier.height(10.dp))
                    Text("Baştan oku", Modifier.clickable { kapsam.launch { sayfa.animateScrollToPage(0) } }.padding(8.dp), color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
        Soluk("← kaydırarak ilerle →", Modifier.fillMaxWidth().padding(bottom = 10.dp), boyut = 12.sp, hiza = androidx.compose.ui.text.style.TextAlign.Center)
    }
}

/** Basit biçim: "• " ile başlayan satırlar madde, **kalın** vurgular */
@Composable
fun MetinBicimli(metin: String, vurgu: Color, modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        metin.split("\n").filter { it.isNotBlank() }.forEach { satir ->
            val madde = satir.trimStart().startsWith("•")
            Row {
                if (madde) { Text("●", color = vurgu, fontSize = 10.sp, modifier = Modifier.padding(top = 5.dp, end = 8.dp)) }
                Text(kalinYap(satir.trimStart().removePrefix("•").trim(), vurgu), fontSize = 16.sp, lineHeight = 23.sp)
            }
        }
    }
}

fun kalinYap(s: String, renk: Color) = androidx.compose.ui.text.buildAnnotatedString {
    val parcalar = s.split("**")
    parcalar.forEachIndexed { i, p ->
        if (i % 2 == 1) pushStyle(androidx.compose.ui.text.SpanStyle(fontWeight = FontWeight.ExtraBold, color = renk))
        append(p)
        if (i % 2 == 1) pop()
    }
}
