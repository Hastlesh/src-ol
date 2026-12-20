package com.celikgames.srcol

import kotlinx.serialization.Serializable

/** Telefona kurulacak tek bir hatırlatma bildirimi (yerel saat) */
@Serializable
data class Planli(val no: Int, val yil: Int, val ay: Int, val gun: Int, val dakika: Int, val baslik: String, val metin: String)

/** Yerel bildirimler (sunucu yok): Android AlarmManager · iPhone UNUserNotificationCenter */
expect object Bildirim {
    /** İzin iste (Android 13+ / iPhone); sonuç ana iş parçacığında */
    fun izinIste(sonuc: (Boolean) -> Unit)
    /** Eskileri silip bu listeyi kurar */
    fun kur(liste: List<Planli>)
}

/** Seçilebilen hatırlatma saatleri (gün içi dakika) */
val HATIRLATMA_SAATLERI = listOf(9 * 60, 13 * 60, 18 * 60, 20 * 60, 21 * 60 + 30)

fun saatYazi(dk: Int): String = "${(dk / 60).toString().padStart(2, '0')}.${(dk % 60).toString().padStart(2, '0')}"

/** Saatin bulunma eki: 20.00'de, 21.30'da, 13.00'te */
fun saatEki(dk: Int): String {
    val n = if (dk % 60 != 0) dk % 60 else dk / 60
    val ek = if (n % 10 != 0) listOf("", "de", "de", "te", "te", "te", "da", "de", "de", "da")[n % 10]
    else mapOf(10 to "da", 20 to "de", 30 to "da", 40 to "ta", 50 to "de", 0 to "da")[n % 100 / 10 * 10] ?: "de"
    return saatYazi(dk) + "'" + ek
}

/**
 * Önümüzdeki 14 günün çalışma hatırlatmaları. Bugün hedef tamamlandıysa ya da saat geçtiyse bugüne kurulmaz.
 * Her ilerleme kaydında yeniden kurulur, böylece çalışılan gün sessiz kalır.
 */
fun hatirlatmaPlani(il: Ilerleme, bugunCozulen: Int, simdiDakika: Int): List<Planli> {
    if (!il.hatirlatma) return emptyList()
    val bugun = Oyun.bugun()
    val genel = listOf(
        "Bugünkü ${il.gunlukHedef} soruyu çözmeye 10 dakikan var mı? 📚",
        "Kısa bir test seni sınava bir adım daha yaklaştırır. ✍️",
        "Dünkü yanlışlarını tekrar etmek için iyi bir an. 🔁",
        "Her gün biraz: bugün de hedefini tamamla. 🎯",
    )
    val liste = mutableListOf<Planli>()
    for (k in 0 until 14) {
        val g = bugun + k
        if (k == 0 && (bugunCozulen >= il.gunlukHedef || simdiDakika >= il.hatirlatmaDakika - 1)) continue
        val kalan = if (il.sinavGunu > 0) il.sinavGunu - g else -1
        if (il.sinavGunu > 0 && kalan < 0) break
        val metin = when {
            kalan == 0 -> "Bugün sınav günü! Başarılar dileriz. 🍀"
            k == 0 && il.seri > 0 -> "🔥 ${il.seri} günlük serin var. Bugün de çalış, seri bozulmasın!"
            kalan in 1..60 -> "⏳ Sınava $kalan gün kaldı. Bugünkü ${il.gunlukHedef} soruya ne dersin?"
            else -> genel[g % genel.size]
        }
        val t = Oyun.tarih(g)
        liste += Planli(liste.size, t[0], t[1], t[2], il.hatirlatmaDakika, "SRC Ol", metin)
    }
    return liste
}
