package com.celikgames.srcol

import kotlin.math.abs
import kotlin.random.Random

/**
 * Matematik soru üreteci: her seferinde yeni sayılarla, cevabı hesaplanmış ve çözümü yazılı soru.
 * Kimlik "~konu#n" biçiminde (telefonda tek tek saklanmaz, konu başına toplam tutulur).
 */
object Uretec {
    private var sayac = 0
    private val r = Random(simdiMs())

    val konular = setOf(
        "mat-temel", "mat-bolme", "mat-ebob", "mat-rasyonel", "mat-uslu", "mat-koklu", "mat-oran", "mat-yuzde",
        "mat-sayi", "mat-yas", "mat-isci", "mat-hareket", "mat-kume", "mat-olasilik", "mat-mantik", "mat-geo",
    )

    fun uret(konu: String): Soru = runCatching { uretIc(konu) }.getOrElse { temel("mat-temel") }

    private fun uretIc(konu: String): Soru = when (konu) {
        "mat-temel" -> temel(konu)
        "mat-bolme" -> bolme(konu)
        "mat-ebob" -> ebob(konu)
        "mat-rasyonel" -> rasyonel(konu)
        "mat-uslu" -> uslu(konu)
        "mat-koklu" -> koklu(konu)
        "mat-oran" -> oran(konu)
        "mat-yuzde" -> yuzde(konu)
        "mat-sayi" -> sayiProblemi(konu)
        "mat-yas" -> yas(konu)
        "mat-isci" -> isci(konu)
        "mat-hareket" -> hareket(konu)
        "mat-kume" -> kume(konu)
        "mat-olasilik" -> olasilik(konu)
        "mat-mantik" -> mantik(konu)
        "mat-geo" -> geometri(konu)
        else -> temel("mat-temel")
    }

    /* ---------- yardımcılar ---------- */

    private fun ri(a: Int, b: Int) = r.nextInt(a, b + 1)
    private fun <T> sec(vararg x: T): T = x[r.nextInt(x.size)]

    /** Doğru sayısal cevap + 4 makul çeldirici → karışık 5 şık */
    private fun sayiSoru(konu: String, metin: String, cevap: Int, aciklama: String, celdiriciler: List<Int> = emptyList()): Soru {
        val kume = linkedSetOf(cevap)
        celdiriciler.filter { it != cevap && it >= 0 }.forEach { if (kume.size < 5) kume += it }
        val adim = maxOf(1, abs(cevap) / 10)
        var deneme = 0
        while (kume.size < 5 && deneme < 100) {
            deneme++
            val f = sec(-3, -2, -1, 1, 2, 3, 4) * sec(1, adim, adim * 2)
            val v = cevap + f
            if (v >= 0 || cevap < 0) kume += v
        }
        return siklarla(konu, metin, kume.map { it.toString() }, aciklama)
    }

    private fun metinSoru(konu: String, metin: String, dogru: String, yanlislar: List<String>, aciklama: String): Soru {
        val kume = linkedSetOf(dogru)
        yanlislar.forEach { if (kume.size < 5) kume += it }
        return siklarla(konu, metin, kume.toList(), aciklama)
    }

    /** İlk eleman doğru kabul edilir; şıklar karıştırılır (sayısal şıklar küçükten büyüğe dizilir, KPSS'deki gibi) */
    private fun siklarla(konu: String, metin: String, liste: List<String>, aciklama: String): Soru {
        val dogru = liste.first()
        val sayisal = liste.all { it.toIntOrNull() != null }
        val sira = if (sayisal) liste.sortedBy { it.toInt() } else liste.shuffled(r)
        sayac++
        return Soru("~$konu#$sayac", konu, metin, sira, sira.indexOf(dogru), aciklama)
    }

    private fun ebobH(a: Int, b: Int): Int = if (b == 0) a else ebobH(b, a % b)
    private fun ekokH(a: Int, b: Int): Int = a / ebobH(a, b) * b

    private fun kesir(p: Int, q: Int): String {
        val g = ebobH(abs(p), abs(q)).coerceAtLeast(1)
        val a = p / g; val b = q / g
        return if (b == 1) "$a" else "$a/$b"
    }

    /* ---------- konular ---------- */

    private fun temel(k: String): Soru = when (ri(0, 3)) {
        0 -> {
            val bas = ri(1, 20); val n = ri(5, 15)
            val son = bas + n - 1
            val top = (bas + son) * n / 2
            sayiSoru(k, "$bas'den $son'e kadar olan ardışık tam sayıların toplamı kaçtır?", top,
                "Terim sayısı = $son − $bas + 1 = $n. Toplam = (ilk + son) × terim sayısı / 2 = ($bas + $son) × $n / 2 = $top.",
                listOf(top - n, top + son, top - bas, top + n))
        }
        1 -> {
            val a = ri(2, 9); val b = ri(0, 9); val c0 = ri(1, 9)
            val c = if (c0 == a) a % 9 + 1 else c0   // c ≠ a ve c ≠ 0
            val s1 = 100 * a + 10 * b + c; val s2 = 100 * c + 10 * b + a
            val fark = abs(s1 - s2)
            sayiSoru(k, "Üç basamaklı $s1 sayısının rakamlarının yerleri ters çevrildiğinde elde edilen sayı ile $s1 arasındaki fark kaçtır?", fark,
                "Ters sayı $s2'dir. |$s1 − $s2| = $fark. (Kısa yol: |a − c| × 99 = ${abs(a - c)} × 99 = $fark)",
                listOf(fark + 9, fark - 9, fark + 99, abs(a - c) * 90))
        }
        2 -> {
            val x = ri(3, 12); val y = ri(2, 9); val z = ri(2, 6)
            val cevap = x * y - z * z + x
            sayiSoru(k, "$x · $y − $z² + $x işleminin sonucu kaçtır?", cevap,
                "Önce üs, sonra çarpma, en son toplama/çıkarma: $x·$y = ${x * y}, $z² = ${z * z}; ${x * y} − ${z * z} + $x = $cevap.",
                listOf(x * y - z * 2 + x, (x * y - z) * z + x, cevap + 2 * x, cevap - x))
        }
        else -> {
            val tek = ri(5, 20)
            val top = tek * tek
            sayiSoru(k, "İlk $tek pozitif tek sayının toplamı kaçtır?", top,
                "İlk n tek sayının toplamı n²'dir: $tek² = $top.", listOf(tek * (tek + 1), top - tek, top + 2 * tek, tek * (tek + 1) / 2))
        }
    }

    private fun bolme(k: String): Soru = when (ri(0, 2)) {
        0 -> {
            val bolen = ri(6, 15); val bolum = ri(8, 40); val kalan = ri(1, bolen - 1)
            val bolunen = bolen * bolum + kalan
            sayiSoru(k, "Bir A sayısı $bolen'e bölündüğünde bölüm $bolum, kalan $kalan'dir. A kaçtır?", bolunen,
                "Bölünen = Bölen × Bölüm + Kalan = $bolen × $bolum + $kalan = $bolunen.",
                listOf(bolen * bolum - kalan, bolen * (bolum + 1), bolunen + bolen, bolen * bolum))
        }
        1 -> {
            val a = ri(1, 9); val c = ri(0, 9)
            // 4a3b... : 9 ile bölünebilme — boşluk rakamı
            val bilinen = a + 4 + c
            val x = (9 - bilinen % 9) % 9
            val sayi = "${a}4${c}x"
            sayiSoru(k, "Dört basamaklı $sayi sayısı 9 ile tam bölünebildiğine göre x rakamı en az kaçtır?", x,
                "9 ile bölünebilme: rakamlar toplamı 9'un katı olmalı. $a + 4 + $c + x = $bilinen + x → en küçük x = $x.",
                listOf((x + 3) % 10, (x + 1) % 10, (x + 9) % 10 + if (x == 0) 9 else 0, (x + 5) % 10))
        }
        else -> {
            val m = sec(3, 5, 7); val us = ri(10, 40)
            var v = 1
            repeat(us) { v = (v * 2) % m }
            val donem = when (m) { 3 -> 2; 5 -> 4; else -> 3 }
            sayiSoru(k, "2^$us sayısının $m ile bölümünden kalan kaçtır?", v,
                "2'nin kuvvetlerinin $m ile bölümünden kalanlar $donem adımda bir tekrar eder. $us'ün $donem ile bölümünden kalan ${us % donem} olduğundan 2^$us ≡ 2^${if (us % donem == 0) donem else us % donem} ≡ $v (mod $m).",
                (0 until m).toList())
        }
    }

    private fun ebob(k: String): Soru = when (ri(0, 2)) {
        0 -> {
            val g = ri(2, 12); val a = g * ri(2, 7); var b = g * ri(2, 9)
            if (a == b) b += g
            val e = ebobH(a, b); val l = ekokH(a, b)
            sayiSoru(k, "$a ve $b sayılarının EKOK'u ile EBOB'unun toplamı kaçtır?", e + l,
                "EBOB($a, $b) = $e, EKOK($a, $b) = $l. Toplam = ${e + l}. (EBOB × EKOK = $a × $b = ${a * b})",
                listOf(l, e * l / maxOf(1, e), l - e, a + b))
        }
        1 -> {
            val a = sec(12, 15, 18, 20, 24); val b = sec(30, 36, 40, 45, 48)
            val l = ekokH(a, b)
            sayiSoru(k, "İki zil sırasıyla $a ve $b dakikada bir çalıyor. Saat 09.00'da birlikte çaldıklarına göre ilk kez kaç dakika sonra yeniden birlikte çalarlar?", l,
                "Birlikte çalma süresi EKOK($a, $b) = $l dakikadır.", listOf(a * b, ebobH(a, b), l / 2, l + a))
        }
        else -> {
            val g = sec(6, 8, 9, 10, 12, 15); val a = g * ri(3, 8); val b = g * ri(3, 8) + g
            val e = ebobH(a, b)
            val parca = a / e + b / e
            sayiSoru(k, "Kenarları $a m ve $b m olan dikdörtgen bir bahçenin çevresine, köşelere de gelecek şekilde eşit aralıklarla en az kaç fidan dikilir?", 2 * parca,
                "Aralık en büyük ortak bölen olmalı: EBOB($a, $b) = $e m. Çevre = 2 × ($a + $b) = ${2 * (a + b)} m; fidan sayısı = çevre / aralık = ${2 * parca} (kapalı şekilde aralık sayısı = fidan sayısı).",
                listOf(2 * parca + 4, parca, 2 * parca - 4, 2 * parca + 2))
        }
    }

    private fun rasyonel(k: String): Soru {
        val a = ri(1, 5); val b = ri(a + 1, 9); val c = ri(1, 5); val d = ri(c + 1, 9)
        return when (ri(0, 1)) {
            0 -> {
                val p = a * d + c * b; val q = b * d
                val dogru = kesir(p, q)
                metinSoru(k, "$a/$b + $c/$d işleminin sonucu kaçtır?", dogru,
                    listOf(kesir(a + c, b + d), kesir(p + 1, q), kesir(a * c, b * d), kesir(p, q + d), kesir(a * d - c * b + q, q)).filter { it != dogru },
                    "Paydalar eşitlenir: $a/$b = ${a * d}/$q, $c/$d = ${c * b}/$q. Toplam = $p/$q = $dogru.")
            }
            else -> {
                val p = a * d; val q = b * c
                val dogru = kesir(p, q)
                metinSoru(k, "($a/$b) : ($c/$d) işleminin sonucu kaçtır?", dogru,
                    listOf(kesir(a * c, b * d), kesir(q, p), kesir(p + 1, q), kesir(a + d, b + c), kesir(p, q + 1)).filter { it != dogru },
                    "Bölmede ikinci kesir ters çevrilip çarpılır: $a/$b × $d/$c = $p/$q = $dogru.")
            }
        }
    }

    private fun uslu(k: String): Soru = when (ri(0, 2)) {
        0 -> {
            val t = sec(2, 3); val m = ri(2, 6); val n = ri(2, 5); val p = ri(1, 4)
            val us = m + n - p
            sayiSoru(k, "($t^$m · $t^$n) / $t^$p ifadesi $t'ün kaçıncı kuvvetine eşittir?", us,
                "Aynı tabanlı çarpımda üsler toplanır, bölmede çıkarılır: $m + $n − $p = $us.",
                listOf(m * n - p, m + n + p, m * n / maxOf(1, p), us + 1))
        }
        1 -> {
            val n = ri(2, 5)
            val deger = 1 shl n
            val toplam = 4 * deger
            sayiSoru(k, "2^$n + 2^$n + 2^$n + 2^$n toplamı 2'nin kaçıncı kuvvetidir?", n + 2,
                "4 tane 2^$n = 4 · 2^$n = 2² · 2^$n = 2^${n + 2} (= $toplam).", listOf(4 * n, n + 4, n * 2, n + 1))
        }
        else -> {
            val a = ri(2, 5)
            val c = a * a * a
            sayiSoru(k, "x³ = $c olduğuna göre x² + x kaçtır?", a * a + a,
                "$c = $a³ olduğundan x = $a. x² + x = ${a * a} + $a = ${a * a + a}.",
                listOf(a * a, a * a * a, 2 * a, a * a + 2 * a))
        }
    }

    private fun koklu(k: String): Soru = when (ri(0, 1)) {
        0 -> {
            val a = ri(2, 6); val b = ri(2, 6); val s = sec(2, 3, 5)
            val top = a + b
            sayiSoru(k, "√${a * a * s} + √${b * b * s} toplamı kaç √$s'tir? (Cevap: katsayı)", top,
                "√${a * a * s} = $a√$s, √${b * b * s} = $b√$s. Toplam = $top√$s.",
                listOf(a * b, top + s, a * a + b * b, top - 1))
        }
        else -> {
            val a = ri(2, 9); val b = ri(2, 9)
            sayiSoru(k, "√${a * a} · √${b * b} + √${a * a * b * b} işleminin sonucu kaçtır?", 2 * a * b,
                "√${a * a} = $a, √${b * b} = $b, √${a * a * b * b} = ${a * b}. $a · $b + ${a * b} = ${2 * a * b}.",
                listOf(a * b, a + b + a * b, a * a + b, 2 * a * b + 1))
        }
    }

    private fun oran(k: String): Soru = when (ri(0, 1)) {
        0 -> {
            val x = ri(2, 5); val y = ri(x + 1, 9); val kat = ri(3, 12)
            val toplam = (x + y) * kat
            sayiSoru(k, "İki sayının oranı $x/$y ve toplamları $toplam'dir. Büyük sayı kaçtır?", y * kat,
                "Sayılar ${x}k ve ${y}k olsun. ${x + y}k = $toplam → k = $kat. Büyük sayı = $y × $kat = ${y * kat}.",
                listOf(x * kat, toplam - x, y * kat + kat, (y - x) * kat))
        }
        else -> {
            val isci = ri(3, 8); val kat = ri(2, 3); val gun = kat * ri(3, 8); val yeni = isci * kat
            val is_ = isci * gun
            sayiSoru(k, "$isci işçi bir işi $gun günde bitiriyor. Aynı hızda çalışan $yeni işçi bu işi kaç günde bitirir?", is_ / yeni,
                "İşçi sayısı ile süre ters orantılıdır: $isci × $gun = $yeni × t → t = ${is_ / yeni}.",
                listOf(gun * kat, gun - (yeni - isci), is_ / yeni + 2, gun + kat))
        }
    }

    private fun yuzde(k: String): Soru = when (ri(0, 2)) {
        0 -> {
            val maliyet = ri(4, 30) * 50; val kar = sec(10, 20, 25, 30, 40, 50)
            val satis = maliyet * (100 + kar) / 100
            sayiSoru(k, "Maliyeti $maliyet TL olan bir ürün %$kar kârla satılıyor. Satış fiyatı kaç TL'dir?", satis,
                "Satış = Maliyet × (100 + kâr)/100 = $maliyet × ${100 + kar}/100 = $satis TL.",
                listOf(maliyet + kar, maliyet * kar / 100, satis + 50, maliyet * (100 - kar) / 100))
        }
        1 -> {
            val fiyat = ri(4, 20) * 100; val ind1 = sec(10, 20); val ind2 = sec(10, 20, 25)
            val son = fiyat * (100 - ind1) / 100 * (100 - ind2) / 100
            sayiSoru(k, "$fiyat TL'lik bir ürüne önce %$ind1, sonra kalan fiyat üzerinden %$ind2 indirim yapılıyor. Son fiyat kaç TL'dir?", son,
                "Ardışık indirimler toplanmaz: $fiyat × ${100 - ind1}/100 = ${fiyat * (100 - ind1) / 100}; × ${100 - ind2}/100 = $son TL.",
                listOf(fiyat * (100 - ind1 - ind2) / 100, son + 20, son - 20, fiyat - ind1 - ind2))
        }
        else -> {
            val sayi = ri(2, 30) * 20; val yz = sec(15, 25, 35, 45, 60, 75)
            sayiSoru(k, "$sayi sayısının %$yz'i kaçtır?", sayi * yz / 100,
                "$sayi × $yz / 100 = ${sayi * yz / 100}.", listOf(sayi * yz / 10, sayi - yz, sayi * (100 - yz) / 100, sayi * yz / 100 + 5))
        }
    }

    private fun sayiProblemi(k: String): Soru = when (ri(0, 1)) {
        0 -> {
            val x = ri(5, 40); val a = ri(2, 5); val b = ri(3, 20)
            val sag = a * x + b
            sayiSoru(k, "Bir sayının $a katının $b fazlası $sag'dir. Bu sayı kaçtır?", x,
                "${a}x + $b = $sag → ${a}x = ${sag - b} → x = $x.", listOf(x + 1, x - 1, (sag + b) / a, sag / a))
        }
        else -> {
            val kucuk = ri(10, 50); val fark = ri(4, 20)
            val top = 2 * kucuk + fark
            sayiSoru(k, "Toplamları $top, farkları $fark olan iki sayıdan büyüğü kaçtır?", kucuk + fark,
                "Büyük = (toplam + fark) / 2 = ($top + $fark)/2 = ${kucuk + fark}.", listOf(kucuk, top - fark, kucuk + fark + 2, top / 2))
        }
    }

    private fun yas(k: String): Soru {
        val cocuk = ri(4, 15); val kat = sec(3, 4, 5)
        val baba = cocuk * kat
        val yil = ri(3, 10)
        return sayiSoru(k, "Bir babanın yaşı oğlunun yaşının $kat katıdır. İkisinin yaşları toplamı ${baba + cocuk} olduğuna göre $yil yıl sonra babanın yaşı kaç olur?", baba + yil,
            "Oğul x, baba ${kat}x: ${kat + 1}x = ${baba + cocuk} → x = $cocuk, baba = $baba. $yil yıl sonra $baba + $yil = ${baba + yil}.",
            listOf(baba, cocuk + yil, baba + 2 * yil, baba - yil))
    }

    private fun isci(k: String): Soru {
        val a = sec(6, 10, 12, 15, 20); val b = sec(12, 15, 20, 30, 60)
        if (a == b) return isci(k)
        val t = a * b / (a + b).toDouble()
        if (t != t.toInt().toDouble()) return isci(k)
        val c = t.toInt()
        return sayiSoru(k, "Bir işi Ali tek başına $a günde, Veli $b günde bitiriyor. İkisi birlikte bu işi kaç günde bitirir?", c,
            "1/$a + 1/$b = 1/t → t = ($a × $b)/($a + $b) = ${a * b}/${a + b} = $c gün.",
            listOf((a + b) / 2, abs(a - b), c + 2, minOf(a, b) - 1))
    }

    private fun hareket(k: String): Soru = when (ri(0, 1)) {
        0 -> {
            val v1 = ri(4, 9) * 10; val v2 = ri(3, 8) * 10; val t = ri(2, 5)
            sayiSoru(k, "Aralarında ${(v1 + v2) * t} km bulunan iki araç saatte $v1 km ve $v2 km hızla birbirlerine doğru aynı anda yola çıkıyor. Kaç saat sonra karşılaşırlar?", t,
                "Karşılaşma süresi = yol / (hızlar toplamı) = ${(v1 + v2) * t} / ${v1 + v2} = $t saat.",
                listOf(t + 1, t + 2, (v1 + v2) * t / maxOf(1, abs(v1 - v2)), t * 2))
        }
        else -> {
            val v = ri(5, 12) * 10; val t = ri(2, 6)
            sayiSoru(k, "Saatte ortalama $v km hızla giden bir otobüs $t saatte kaç km yol alır?", v * t,
                "Yol = Hız × Zaman = $v × $t = ${v * t} km.", listOf(v * t + v, v + t, v * t - 10, v * (t - 1)))
        }
    }

    private fun kume(k: String): Soru {
        val a = ri(15, 40); val b = ri(12, 35); val ortak = ri(3, minOf(a, b) - 2)
        val hic = ri(2, 10)
        val toplam = a + b - ortak + hic
        return when (ri(0, 1)) {
            0 -> sayiSoru(k, "$toplam kişilik bir sınıfta $a kişi İngilizce, $b kişi Almanca biliyor. $hic kişi iki dili de bilmiyor. İki dili de bilen kaç kişidir?", ortak,
                "s(İ ∪ A) = $toplam − $hic = ${toplam - hic}. s(İ ∩ A) = $a + $b − ${toplam - hic} = $ortak.",
                listOf(ortak + hic, a + b - toplam, ortak + 2, ortak - 1))
            else -> sayiSoru(k, "$a elemanlı A kümesi ile $b elemanlı B kümesinin $ortak ortak elemanı vardır. A ∪ B kümesi kaç elemanlıdır?", a + b - ortak,
                "s(A ∪ B) = s(A) + s(B) − s(A ∩ B) = $a + $b − $ortak = ${a + b - ortak}.",
                listOf(a + b, a + b - 2 * ortak, a + b + ortak, a + b - ortak - 1))
        }
    }

    private fun faktoriyel(n: Int): Int = (1..n).fold(1) { a, b -> a * b }

    private fun olasilik(k: String): Soru = when (ri(0, 2)) {
        0 -> {
            val n = ri(4, 7)
            sayiSoru(k, "$n farklı kitap bir rafa kaç farklı şekilde dizilebilir?", faktoriyel(n),
                "n farklı nesnenin sıralanışı n! kadardır: $n! = ${faktoriyel(n)}.",
                listOf(n * n, faktoriyel(n - 1), n * (n - 1), faktoriyel(n) / 2))
        }
        1 -> {
            val n = ri(5, 9); val sec = 2
            val c = n * (n - 1) / 2
            sayiSoru(k, "$n kişilik bir gruptan 2 kişilik bir temsilci ekibi kaç farklı şekilde seçilebilir?", c,
                "Sıra önemsiz olduğundan kombinasyon: C($n, 2) = $n·${n - 1}/2 = $c.",
                listOf(n * (n - 1), n * sec, c + n, c - 1))
        }
        else -> {
            val kirmizi = ri(2, 8); val mavi = ri(2, 8)
            val dogru = kesir(kirmizi, kirmizi + mavi)
            metinSoru(k, "Bir torbada $kirmizi kırmızı ve $mavi mavi top vardır. Rastgele çekilen bir topun kırmızı olma olasılığı kaçtır?", dogru,
                listOf(kesir(mavi, kirmizi + mavi), kesir(kirmizi, mavi), kesir(1, kirmizi + mavi), kesir(kirmizi, kirmizi + mavi + 1), "1/2").filter { it != dogru },
                "İstenen durum / tüm durumlar = $kirmizi / ${kirmizi + mavi} = $dogru.")
        }
    }

    private fun mantik(k: String): Soru = when (ri(0, 1)) {
        0 -> {
            val bas = ri(1, 9); val fark = ri(2, 7)
            val dizi = List(5) { bas + it * fark }
            sayiSoru(k, "${dizi.joinToString(", ")}, ? dizisinde soru işareti yerine hangi sayı gelmelidir?", bas + 5 * fark,
                "Her terim bir öncekinden $fark fazladır: ${dizi.last()} + $fark = ${bas + 5 * fark}.",
                listOf(bas + 5 * fark + 1, dizi.last() + fark + 2, dizi.last() * 2, bas + 6 * fark))
        }
        else -> {
            val bas = ri(1, 4); val kat = sec(2, 3)
            val dizi = List(5) { bas * pow(kat, it) }
            sayiSoru(k, "${dizi.joinToString(", ")}, ? dizisinde soru işareti yerine hangi sayı gelmelidir?", bas * pow(kat, 5),
                "Her terim bir öncekinin $kat katıdır: ${dizi.last()} × $kat = ${bas * pow(kat, 5)}.",
                listOf(dizi.last() + dizi[3], dizi.last() * kat + kat, dizi.last() + kat, bas * pow(kat, 6)))
        }
    }

    private fun pow(a: Int, b: Int): Int = (0 until b).fold(1) { x, _ -> x * a }

    private fun geometri(k: String): Soru = when (ri(0, 3)) {
        0 -> {
            val a = ri(30, 80); val b = ri(30, 150 - a)
            sayiSoru(k, "Bir üçgenin iki iç açısı $a° ve $b°'dir. Üçüncü iç açı kaç derecedir?", 180 - a - b,
                "Üçgenin iç açıları toplamı 180°'dir: 180 − $a − $b = ${180 - a - b}°.",
                listOf(360 - a - b, 180 - a, a + b - 90, 180 - a - b + 10))
        }
        1 -> {
            val (x, y, z) = sec(Triple(3, 4, 5), Triple(6, 8, 10), Triple(5, 12, 13), Triple(9, 12, 15), Triple(8, 15, 17))
            sayiSoru(k, "Dik kenarları $x cm ve $y cm olan dik üçgenin hipotenüsü kaç cm'dir?", z,
                "Pisagor: $x² + $y² = ${x * x + y * y} = $z² → hipotenüs $z cm.",
                listOf(x + y, z + 1, z - 1, (x + y) / 2 + 1))
        }
        2 -> {
            val a = ri(4, 15); val b = ri(3, 12)
            sayiSoru(k, "Kenar uzunlukları $a cm ve $b cm olan dikdörtgenin alanı ile çevresinin toplamı kaçtır?", a * b + 2 * (a + b),
                "Alan = $a × $b = ${a * b}; Çevre = 2($a + $b) = ${2 * (a + b)}. Toplam = ${a * b + 2 * (a + b)}.",
                listOf(a * b, a * b + a + b, 2 * (a + b), a * b + 4 * (a + b)))
        }
        else -> {
            val n = sec(5, 6, 8, 9, 10, 12)
            sayiSoru(k, "Düzgün $n-genin bir iç açısı kaç derecedir?", 180 * (n - 2) / n,
                "İç açılar toplamı (n − 2)·180 = ${(n - 2) * 180}°. Düzgün çokgende bir iç açı = ${(n - 2) * 180}/$n = ${180 * (n - 2) / n}°.",
                listOf(360 / n, 180 * (n - 2), 180 - 360 / n + 10, 180 * (n - 2) / n - 10))
        }
    }
}
