package com.celikgames.srcol

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.celikgames.srcol.kaynak.Res
import com.celikgames.srcol.kaynak.logo
import org.jetbrains.compose.resources.painterResource

val SINAV_TURLERI = listOf(
    "src4" to "SRC 4 · Yurt içi yük (kamyon, tır)",
    "src2" to "SRC 2 · Yurt içi yolcu (otobüs, minibüs)",
    "src3" to "SRC 3 · Uluslararası yük",
    "src1" to "SRC 1 · Uluslararası yolcu",
)

/** İlk açılış: 4 adımlı tanışma (giriş/hesap YOK) */
@Composable
fun KarsilamaEkrani(d: UygulamaDurum) {
    var adim by remember { mutableIntStateOf(0) }
    var ad by remember { mutableStateOf("") }
    var tur by remember { mutableStateOf("src4") }
    var sinavGunu by remember { mutableIntStateOf(Oyun.bugun() + 30) }
    var tarihBelli by remember { mutableStateOf(true) }
    var hedef by remember { mutableIntStateOf(30) }

    Column(Modifier.fillMaxSize().background(Renk.anaGecis)) {
        // adım noktaları
        Row(Modifier.fillMaxWidth().padding(top = 18.dp), horizontalArrangement = Arrangement.Center) {
            repeat(4) { i ->
                Box(Modifier.padding(4.dp).height(8.dp).width(if (i == adim) 26.dp else 8.dp).clip(CircleShape)
                    .background(Color.White.copy(alpha = if (i <= adim) 1f else 0.4f)))
            }
        }
        AnimatedContent(adim, Modifier.weight(1f), label = "adim") { a ->
            Column(
                Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center,
            ) {
                when (a) {
                    0 -> {
                        Image(painterResource(Res.drawable.logo), null, Modifier.size(132.dp).clip(RoundedCornerShape(32.dp)))
                        Spacer(Modifier.height(20.dp))
                        Text("SRC Ol", color = Color.White, fontSize = 40.sp, fontWeight = FontWeight.Black)
                        Text("SRC belgeni ilk sınavda al.", color = Color.White.copy(alpha = 0.9f), fontSize = 17.sp, textAlign = TextAlign.Center)
                        Spacer(Modifier.height(28.dp))
                        listOf(
                            "🚛" to "SRC 1-2-3-4 sınavının tüm konuları",
                            "🎯" to "Her sorunun açıklamalı çözümü",
                            "⏱️" to "Gerçek gibi süreli sınav provası",
                            "🃏" to "Takograf, süre ve belge bilgi kartları",
                            "📶" to "İnternetsiz çalışır, üyelik yok, reklam yok",
                        ).forEach { (e, m) ->
                            Row(Modifier.fillMaxWidth().padding(vertical = 6.dp).clip(RoundedCornerShape(16.dp)).background(Color.White.copy(alpha = 0.16f)).padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically) {
                                Text(e, fontSize = 22.sp); Spacer(Modifier.width(12.dp))
                                Text(m, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                            }
                        }
                    }
                    1 -> {
                        Text("👋", fontSize = 56.sp)
                        Text("Tanışalım", color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Black)
                        Spacer(Modifier.height(18.dp))
                        Text("Sana nasıl seslenelim? (isteğe bağlı)", color = Color.White, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(
                            ad, { ad = it.take(20) }, Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(Color.White),
                            placeholder = { Text("Adın") }, singleLine = true,
                            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Done),
                        )
                        Spacer(Modifier.height(22.dp))
                        Text("Hangi SRC belgesini alacaksın?", color = Color.White, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(8.dp))
                        SINAV_TURLERI.forEach { (k, ad2) -> SecimSatiri(ad2, tur == k) { tur = k } }
                        Soluk("Ortak dersler tüm türlerde aynıdır; SRC 1 ve 3'te uluslararası taşımacılık konuları da sorulur.", renk = Color.White.copy(alpha = 0.85f), boyut = 13.sp, hiza = TextAlign.Center)
                    }
                    2 -> {
                        Text("📅", fontSize = 56.sp)
                        Text("Sınav ne zaman?", color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Black)
                        Soluk("Geri sayım ve günlük plan için. Sonra değiştirebilirsin.", renk = Color.White.copy(alpha = 0.9f), hiza = TextAlign.Center)
                        Spacer(Modifier.height(20.dp))
                        if (tarihBelli) {
                            val t = Oyun.tarih(sinavGunu)
                            Row(Modifier.clip(RoundedCornerShape(20.dp)).background(Color.White).padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                IconButton({ sinavGunu = maxOf(Oyun.bugun() + 1, sinavGunu - 30) }) { Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, "1 ay geri", tint = Renk.Mor) }
                                IconButton({ sinavGunu = maxOf(Oyun.bugun() + 1, sinavGunu - 1) }) { Text("−", fontSize = 24.sp, color = Renk.Mor, fontWeight = FontWeight.Bold) }
                                Column(Modifier.width(130.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("${t[2]}", fontSize = 34.sp, fontWeight = FontWeight.Black, color = Color(0xFF1B1530))
                                    Text("${Oyun.AYLAR[t[1] - 1]} ${t[0]}", fontWeight = FontWeight.Bold, color = Color(0xFF615A78))
                                }
                                IconButton({ sinavGunu += 1 }) { Text("+", fontSize = 24.sp, color = Renk.Mor, fontWeight = FontWeight.Bold) }
                                IconButton({ sinavGunu += 30 }) { Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, "1 ay ileri", tint = Renk.Mor) }
                            }
                            Spacer(Modifier.height(10.dp))
                            Text("${sinavGunu - Oyun.bugun()} gün kaldı", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                        }
                        Spacer(Modifier.height(14.dp))
                        SecimSatiri("Tarih henüz belli değil", !tarihBelli) { tarihBelli = !tarihBelli }
                    }
                    else -> {
                        Text("🎯", fontSize = 56.sp)
                        Text("Günlük hedefin", color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Black)
                        Soluk("Her gün hedefini tamamla, serini büyüt!", renk = Color.White.copy(alpha = 0.9f), hiza = TextAlign.Center)
                        Spacer(Modifier.height(18.dp))
                        listOf(Triple(10, "😌", "Rahat"), Triple(20, "🙂", "Düzenli"), Triple(30, "💪", "Ciddi"), Triple(50, "🚀", "Çılgın"))
                            .forEach { (n, e, ad3) -> SecimSatiri("$e  $ad3 — günde $n soru", hedef == n) { hedef = n } }
                    }
                }
            }
        }
        Box(Modifier.padding(20.dp)) {
            BuyukDugme(if (adim < 3) "Devam" else "Hadi başlayalım! 🚀", firca = Renk.morGecis) {
                if (adim < 3) adim++ else d.karsilamaBitir(ad, tur, if (tarihBelli) sinavGunu else 0, hedef)
            }
        }
    }
}

@Composable
private fun SecimSatiri(metin: String, secili: Boolean, tik: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 5.dp).clip(RoundedCornerShape(16.dp))
            .background(if (secili) Color.White else Color.White.copy(alpha = 0.16f))
            .border(2.dp, if (secili) Color.White else Color.Transparent, RoundedCornerShape(16.dp))
            .clickable(onClick = tik).padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(metin, Modifier.weight(1f), color = if (secili) Renk.Mor else Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        if (secili) Text("✓", color = Renk.Mor, fontWeight = FontWeight.Black, fontSize = 18.sp)
    }
}
