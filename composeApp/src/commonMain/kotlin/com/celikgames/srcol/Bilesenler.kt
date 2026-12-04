package com.celikgames.srcol

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/** Beyaz/yüzey kart, yuvarlak köşe */
@Composable
fun Kart(modifier: Modifier = Modifier, onClick: (() -> Unit)? = null, renk: Color = MaterialTheme.colorScheme.surface, icerik: @Composable ColumnScope.() -> Unit) {
    Surface(
        modifier = modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).let { if (onClick != null) it.clickable(onClick = onClick) else it },
        color = renk, shape = RoundedCornerShape(22.dp), tonalElevation = 0.dp, shadowElevation = 1.dp,
    ) { Column(Modifier.padding(16.dp), content = icerik) }
}

/** Renk geçişli büyük kart */
@Composable
fun GecisKart(firca: Brush, modifier: Modifier = Modifier, onClick: (() -> Unit)? = null, icerik: @Composable ColumnScope.() -> Unit) {
    Box(
        modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(firca)
            .let { if (onClick != null) it.clickable(onClick = onClick) else it },
    ) { Column(Modifier.padding(18.dp), content = icerik) }
}

@Composable
fun Soluk(metin: String, modifier: Modifier = Modifier, boyut: TextUnit = 14.sp, renk: Color = MaterialTheme.colorScheme.onSurfaceVariant, hiza: TextAlign? = null) =
    Text(metin, modifier, color = renk, fontSize = boyut, textAlign = hiza, lineHeight = boyut * 1.35f)

@Composable
fun Baslik(metin: String, modifier: Modifier = Modifier, boyut: TextUnit = 20.sp) =
    Text(metin, modifier, fontWeight = FontWeight.ExtraBold, fontSize = boyut)

/** Üst çubuk: geri + başlık + sağ öğeler */
@Composable
fun UstCubuk(baslik: String, geri: (() -> Unit)?, sag: @Composable () -> Unit = {}) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        if (geri != null) IconButton(onClick = geri) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Geri") }
        else Spacer(Modifier.width(12.dp))
        Text(baslik, Modifier.weight(1f), fontWeight = FontWeight.Bold, fontSize = 19.sp, maxLines = 1)
        sag()
    }
}

/** Yuvarlak ilerleme halkası (ortada içerik) */
@Composable
fun Halka(oran: Float, boyut: Dp, kalinlik: Dp, renk: Color, zemin: Color = renk.copy(alpha = 0.18f), icerik: @Composable BoxScope.() -> Unit = {}) {
    val a by animateFloatAsState(oran.coerceIn(0f, 1f), tween(900))
    Box(Modifier.size(boyut), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val k = kalinlik.toPx()
            val s = Size(size.width - k, size.height - k)
            val o = Offset(k / 2, k / 2)
            drawArc(zemin, 0f, 360f, false, o, s, style = Stroke(k))
            drawArc(renk, -90f, 360f * a, false, o, s, style = Stroke(k, cap = StrokeCap.Round))
        }
        icerik()
    }
}

/** Yatay ilerleme çubuğu (yuvarlak) */
@Composable
fun Cubuk(oran: Float, renk: Color, modifier: Modifier = Modifier, yukseklik: Dp = 10.dp, zemin: Color = renk.copy(alpha = 0.18f)) {
    val a by animateFloatAsState(oran.coerceIn(0f, 1f), tween(700))
    Box(modifier.fillMaxWidth().height(yukseklik).clip(CircleShape).background(zemin)) {
        Box(Modifier.fillMaxWidth(a).height(yukseklik).clip(CircleShape).background(renk))
    }
}

/** Yuvarlak renkli simge kutusu */
@Composable
fun SimgeKutu(ikon: ImageVector, renk: Color, boyut: Dp = 44.dp, yaziRengi: Color = Color.White) {
    Box(Modifier.size(boyut).clip(RoundedCornerShape(14.dp)).background(renk), contentAlignment = Alignment.Center) {
        Icon(ikon, null, tint = yaziRengi, modifier = Modifier.size(boyut * 0.55f))
    }
}

/** Emoji kutusu */
@Composable
fun EmojiKutu(emoji: String, zemin: Color, boyut: Dp = 44.dp) {
    Box(Modifier.size(boyut).clip(RoundedCornerShape(14.dp)).background(zemin), contentAlignment = Alignment.Center) {
        Text(emoji, fontSize = (boyut.value * 0.5f).sp)
    }
}

/** Hap/etiket */
@Composable
fun Etiket(metin: String, renk: Color, yazi: Color = Color.White) {
    Text(metin, Modifier.clip(CircleShape).background(renk).padding(horizontal = 10.dp, vertical = 4.dp), color = yazi, fontSize = 12.sp, fontWeight = FontWeight.Bold)
}

/** Büyük renk geçişli düğme */
@Composable
fun BuyukDugme(metin: String, firca: Brush = Renk.anaGecis, modifier: Modifier = Modifier, etkin: Boolean = true, tik: () -> Unit) {
    Box(
        modifier.fillMaxWidth().height(56.dp).clip(RoundedCornerShape(18.dp))
            .background(if (etkin) firca else Brush.linearGradient(listOf(Color.Gray.copy(alpha = 0.4f), Color.Gray.copy(alpha = 0.4f))))
            .clickable(enabled = etkin, onClick = tik),
        contentAlignment = Alignment.Center,
    ) { Text(metin, color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp) }
}

/** Çerçeveli ikincil düğme */
@Composable
fun IkinciDugme(metin: String, modifier: Modifier = Modifier, renk: Color = MaterialTheme.colorScheme.primary, tik: () -> Unit) {
    Box(
        modifier.fillMaxWidth().height(52.dp).clip(RoundedCornerShape(18.dp)).border(2.dp, renk.copy(alpha = 0.5f), RoundedCornerShape(18.dp))
            .clickable(onClick = tik),
        contentAlignment = Alignment.Center,
    ) { Text(metin, color = renk, fontWeight = FontWeight.Bold, fontSize = 16.sp) }
}

/** Konfeti yağmuru (sonuç ekranı) */
@Composable
fun Konfeti(modifier: Modifier = Modifier, adet: Int = 90) {
    val renkler = listOf(Renk.Turuncu, Renk.Pembe, Renk.Mor, Renk.Yesil, Renk.Sari, Color(0xFF4D96FF))
    val parcalar = remember {
        List(adet) {
            floatArrayOf(Random.nextFloat(), -Random.nextFloat() * 0.6f, 0.25f + Random.nextFloat() * 0.5f, Random.nextFloat() * 360f,
                (Random.nextFloat() - 0.5f) * 0.3f, Random.nextInt(renkler.size).toFloat(), 6f + Random.nextFloat() * 8f)
        }
    }
    val t = remember { Animatable(0f) }
    LaunchedEffect(Unit) { t.animateTo(1f, tween(3200, easing = LinearEasing)) }
    Canvas(modifier.fillMaxSize()) {
        val z = t.value
        if (z >= 1f) return@Canvas
        parcalar.forEach { p ->
            val y = (p[1] + z * (1.3f + p[2])) * size.height
            val x = (p[0] + p[4] * z + 0.03f * sin(z * 12f + p[3])) * size.width
            val boy = p[6].dp.toPx()
            rotate(p[3] + z * 720f * (if (p[4] > 0) 1 else -1), Offset(x, y)) {
                drawRect(renkler[p[5].toInt()].copy(alpha = (1f - z * 0.6f)), Offset(x - boy / 2, y - boy / 4), Size(boy, boy / 2))
            }
        }
    }
}

/** Yıldızlar (0-3) */
@Composable
fun Yildizlar(sayi: Int, boyut: TextUnit = 16.sp) {
    Row(horizontalArrangement = Arrangement.spacedBy(1.dp)) {
        repeat(3) { Text(if (it < sayi) "⭐" else "☆", fontSize = boyut, color = if (it < sayi) Color.Unspecified else MaterialTheme.colorScheme.outline) }
    }
}

/** Ateş + sayı (seri) */
@Composable
fun SeriRozeti(seri: Int, acik: Boolean = true) {
    Row(
        Modifier.clip(CircleShape).background(if (acik) Color.White.copy(alpha = 0.22f) else MaterialTheme.colorScheme.surfaceVariant).padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(if (seri > 0) "🔥" else "🌑", fontSize = 16.sp)
        Spacer(Modifier.width(4.dp))
        Text("$seri", fontWeight = FontWeight.ExtraBold, color = if (acik) Color.White else MaterialTheme.colorScheme.onSurface)
    }
}

/** Basit çubuk grafik (son 7 gün) */
@Composable
fun HaftaGrafik(degerler: List<Int>, etiketler: List<String>, renk: Color, hedef: Int) {
    val enCok = maxOf(hedef, degerler.maxOrNull() ?: 0, 1)
    Row(Modifier.fillMaxWidth().height(150.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Bottom) {
        degerler.forEachIndexed { i, v ->
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                if (v > 0) Text("$v", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                val oran by animateFloatAsState(v.toFloat() / enCok, tween(800))
                Box(
                    Modifier.padding(horizontal = 6.dp).fillMaxWidth().height((80 * oran).dp.coerceAtLeast(4.dp)).clip(RoundedCornerShape(8.dp))
                        .background(if (v >= hedef) Brush.verticalGradient(listOf(Renk.Turuncu, Renk.Pembe)) else Brush.verticalGradient(listOf(renk.copy(alpha = 0.55f), renk.copy(alpha = 0.35f)))),
                )
                Spacer(Modifier.height(4.dp))
                Text(etiketler[i], fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

/** Dairesel parıltı efekti (sonuç ekranı başlığı) */
@Composable
fun Parilti(renk: Color, modifier: Modifier = Modifier) {
    val t = remember { Animatable(0f) }
    LaunchedEffect(Unit) { t.animateTo(1f, tween(1400)) }
    Canvas(modifier) {
        val c = center
        repeat(12) { i ->
            val aci = i * PI / 6 + t.value
            val r1 = size.minDimension * 0.32f; val r2 = size.minDimension * (0.42f + 0.06f * t.value)
            drawLine(renk.copy(alpha = 0.5f * (1 - t.value * 0.5f)), Offset(c.x + r1 * cos(aci).toFloat(), c.y + r1 * sin(aci).toFloat()),
                Offset(c.x + r2 * cos(aci).toFloat(), c.y + r2 * sin(aci).toFloat()), strokeWidth = 6f, cap = StrokeCap.Round)
        }
    }
}
