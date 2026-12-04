package com.celikgames.srcol

/** Seviye, unvan, rozet ve gün hesapları (oyunlaştırma) */
object Oyun {
    /** n. seviyeye ulaşmak için gereken toplam XP: 100 · n(n−1)/2 → 0, 100, 300, 600, 1000 ... */
    fun seviyeEsik(n: Int): Int = 100 * n * (n - 1) / 2

    fun seviye(xp: Int): Int { var n = 1; while (seviyeEsik(n + 1) <= xp) n++; return n }

    /** Seviye içindeki ilerleme 0..1 */
    fun seviyeOran(xp: Int): Float {
        val n = seviye(xp); val a = seviyeEsik(n); val b = seviyeEsik(n + 1)
        return (xp - a).toFloat() / (b - a)
    }

    fun unvan(seviye: Int): String = when {
        seviye < 3 -> "Acemi Şoför"
        seviye < 5 -> "Çırak Kaptan"
        seviye < 8 -> "Yol Arkadaşı"
        seviye < 12 -> "Konu Avcısı"
        seviye < 16 -> "Direksiyon Ustası"
        seviye < 20 -> "Kaptan"
        seviye < 25 -> "Belgeye Hazır"
        else -> "Yolların Efsanesi"
    }

    /* ---------- tarih: gün numarası (1970-01-01 = 0) ---------- */

    fun gunNo(y: Int, a: Int, g: Int): Int {
        // Gregoryen takvimden gün sayısı (Howard Hinnant algoritması)
        val yy = if (a <= 2) y - 1 else y
        val era = (if (yy >= 0) yy else yy - 399) / 400
        val yoe = yy - era * 400
        val doy = (153 * (a + (if (a > 2) -3 else 9)) + 2) / 5 + g - 1
        val doe = yoe * 365 + yoe / 4 - yoe / 100 + doy
        return era * 146097 + doe - 719468
    }

    fun bugun(): Int { val t = yerelTarih(simdiMs()); return gunNo(t[0], t[1], t[2]) }

    /** gün no → [yıl, ay, gün] */
    fun tarih(gun: Int): IntArray {
        val z = gun + 719468
        val era = (if (z >= 0) z else z - 146096) / 146097
        val doe = z - era * 146097
        val yoe = (doe - doe / 1460 + doe / 36524 - doe / 146096) / 365
        val doy = doe - (365 * yoe + yoe / 4 - yoe / 100)
        val mp = (5 * doy + 2) / 153
        val g = doy - (153 * mp + 2) / 5 + 1
        val a = mp + if (mp < 10) 3 else -9
        return intArrayOf(yoe + era * 400 + if (a <= 2) 1 else 0, a, g)
    }

    val AYLAR = listOf("Ocak", "Şubat", "Mart", "Nisan", "Mayıs", "Haziran", "Temmuz", "Ağustos", "Eylül", "Ekim", "Kasım", "Aralık")
    val GUNLER = listOf("Pzt", "Sal", "Çar", "Per", "Cum", "Cmt", "Paz")

    fun tarihYazi(gun: Int): String { val t = tarih(gun); return "${t[2]} ${AYLAR[t[1] - 1]} ${t[0]}" }

    /** gün no → haftanın günü 0=Pzt..6=Paz (1970-01-01 Perşembe) */
    fun haftaGunu(gun: Int): Int = ((gun % 7) + 7 + 3) % 7

    /* ---------- rozetler ---------- */

    class Rozet(val id: String, val emoji: String, val ad: String, val aciklama: String, val kosul: (Ilerleme) -> Boolean)

    private fun cozulen(i: Ilerleme) = i.toplamDogru + i.toplamYanlis
    private fun dersDogru(i: Ilerleme, ders: String) = i.sorular.filterKeys { it.substringAfter('~').startsWith("$ders-") }.values.sumOf { it.d }

    val ROZETLER = listOf(
        Rozet("ilk", "🌱", "İlk Adım", "İlk sorunu çözdün") { cozulen(it) >= 1 },
        Rozet("s100", "💯", "Yüzlük", "100 soru çözdün") { cozulen(it) >= 100 },
        Rozet("s500", "🚀", "Roket", "500 soru çözdün") { cozulen(it) >= 500 },
        Rozet("s1000", "🏆", "Binlik Kulüp", "1000 soru çözdün") { cozulen(it) >= 1000 },
        Rozet("s5000", "👑", "Soru Kralı", "5000 soru çözdün") { cozulen(it) >= 5000 },
        Rozet("seri3", "🔥", "Isınma", "3 gün üst üste çalıştın") { it.enUzunSeri >= 3 },
        Rozet("seri7", "⚡", "Bir Hafta", "7 gün seri") { it.enUzunSeri >= 7 },
        Rozet("seri30", "🌋", "Durdurulamaz", "30 gün seri") { it.enUzunSeri >= 30 },
        Rozet("seri100", "💎", "Elmas Seri", "100 gün seri") { it.enUzunSeri >= 100 },
        Rozet("kusursuz", "🎯", "Tam İsabet", "Bir testte hiç yanlış yapmadın (10+ soru)") { it.kusursuzTest >= 1 },
        Rozet("kusursuz10", "🏹", "Keskin Nişancı", "10 kusursuz test") { it.kusursuzTest >= 10 },
        Rozet("deneme1", "📝", "Prova", "İlk denemeni bitirdin") { it.denemeler.isNotEmpty() },
        Rozet("deneme10", "🎓", "Deneme Ustası", "10 deneme bitirdin") { it.denemeler.size >= 10 },
        Rozet("net40", "📈", "Geçer Not", "Bir sınav provasında 70 ve üstü puan") { d -> d.denemeler.any { it.soru > 0 && it.dogru * 100 / it.soru >= 70 } },
        Rozet("mev", "📜", "Mevzuat Bilgini", "100 mevzuat sorusu doğru") { dersDogru(it, "mev") >= 100 },
        Rozet("sur", "⏱️", "Takograf Ustası", "100 çalışma süresi sorusu doğru") { dersDogru(it, "sur") >= 100 },
        Rozet("tek", "🔧", "Usta Teknisyen", "100 araç tekniği sorusu doğru") { dersDogru(it, "tek") >= 100 },
        Rozet("emn", "🪢", "Sağlam Bağ", "100 yük ve yolcu güvenliği sorusu doğru") { dersDogru(it, "emn") >= 100 },
        Rozet("ulu", "🌍", "Sınır Ötesi", "100 uluslararası taşımacılık sorusu doğru") { dersDogru(it, "ulu") >= 100 },
        Rozet("kart", "🃏", "Kart Ustası", "50 bilgi kartını öğrendin") { d -> d.kartlar.values.count { it.kutu >= 3 } >= 50 },
        Rozet("ozet", "📚", "Kitap Kurdu", "50 konu özeti kartı okudun") { d -> d.okunan.values.sum() >= 50 },
        Rozet("yildiz", "⭐", "Yıldız Toplayıcı", "10 konuda 3 yıldız") { d -> d.yildiz.values.count { it >= 3 } >= 10 },
        Rozet("seviye10", "🦸", "Kahraman", "10. seviyeye ulaştın") { seviye(it.xp) >= 10 },
        Rozet("gece", "🦉", "Gece Kuşu", "Gece yarısından sonra çalıştın") { false },
        Rozet("sabah", "🐓", "Erkenci", "Sabah 7'den önce çalıştın") { false },
    )
}
