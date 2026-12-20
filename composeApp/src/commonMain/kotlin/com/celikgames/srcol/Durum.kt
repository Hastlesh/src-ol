package com.celikgames.srcol

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

enum class Sekme(val ad: String) { Ana("Ana Sayfa"), Dersler("Dersler"), Kartlar("Kartlar"), Profil("Profil") }

sealed class Ekran {
    data object Karsilama : Ekran()
    data object Ana : Ekran()
    data class DersE(val dersId: String) : Ekran()
    data class Ozet(val konuId: String) : Ekran()
    data class Test(val oturum: TestOturumu) : Ekran()
    data class Sonuc(val s: TestSonucu) : Ekran()
    data class Inceleme(val oturum: TestOturumu) : Ekran()
    data class KartCalis(val deste: KartDestesi) : Ekran()
    data object Ayarlar : Ekran()
    data object Rozetler : Ekran()
    data object Kayitli : Ekran()
}

enum class TestModu { Pratik, Deneme }

/** Bir test/deneme oturumu (ekranda gösterilen durum) */
class TestOturumu(
    val baslik: String,
    val sorular: List<Soru>,
    val mod: TestModu,
    /** renk/ikon için ders (karışıksa null) */
    val dersId: String?,
    /** yıldız için konu (konu testiyse) */
    val konuId: String? = null,
    /** deneme süresi (sn); 0 = süresiz */
    val sure: Int = 0,
) {
    var sira by mutableIntStateOf(0)
    val cevaplar = mutableStateMapOf<Int, Int>()
    /** pratik modunda cevap kontrol edildi mi (soru sırası) */
    val kontrol = mutableStateMapOf<Int, Boolean>()
    var seri by mutableIntStateOf(0)
    var enIyiSeri by mutableIntStateOf(0)
    var kazanilanXp by mutableIntStateOf(0)
    val baslangic = simdiMs()
    var bitti by mutableStateOf(false)
    val soru get() = sorular[sira]
}

data class TestSonucu(
    val oturum: TestOturumu,
    val dogru: Int,
    val yanlis: Int,
    val bos: Int,
    val xp: Int,
    val yildiz: Int,
    val yeniRozetler: List<Oyun.Rozet>,
    val seviyeAtladi: Int?,
    val hedefTamam: Boolean,
    val sureSn: Int,
) {
    val net: Double get() = dogru.toDouble()
    /** 100 üzerinden puan (SRC'de yanlış doğruyu götürmez) */
    val puan: Int get() = if (oturum.sorular.isEmpty()) 0 else dogru * 100 / oturum.sorular.size
}

/** Bilgi kartı çalışması */
class KartDestesi(val baslik: String, val kartlar: List<Pair<String, Kart>>, val dersId: String?) {
    var sira by mutableIntStateOf(0)
    var ters by mutableStateOf(false)
    var bildi by mutableIntStateOf(0)
    var tekrar by mutableIntStateOf(0)
}

class UygulamaDurum(private val kapsam: CoroutineScope) {
    var icerik by mutableStateOf<Icerik?>(null)
    var il by mutableStateOf(Ilerleme())
        private set
    var sekme by mutableStateOf(Sekme.Ana)
    val yigin = mutableStateListOf<Ekran>()
    val ekran: Ekran get() = yigin.lastOrNull() ?: Ekran.Ana
    /** kısa bildirim (ekranın altında) */
    var mesaj by mutableStateOf<String?>(null)
    /** XP kazanınca uçan yazı */
    var xpUcus by mutableStateOf<Pair<Int, Long>?>(null)

    init {
        Depo.oku("ilerleme")?.let { s -> runCatching { il = JSON.decodeFromString(Ilerleme.serializer(), s) } }
        seriKontrol()
        if (!il.karsilamaGoruldu) yigin += Ekran.Karsilama
        kapsam.launch { icerik = Icerik.yukle() }
    }

    /* ---------------- gezinme ---------------- */

    fun git(e: Ekran) { yigin += e }
    fun anaya() { yigin.removeAll { it !is Ekran.Karsilama } }

    /** Geri tuşu: true = uygulama içinde geri gidildi */
    fun geri(): Boolean {
        val e = ekran
        if (e is Ekran.Karsilama) return false
        if (e is Ekran.Test && !e.oturum.bitti && e.oturum.cevaplar.isNotEmpty()) { cikisSor = true; return true }
        if (yigin.isNotEmpty()) { yigin.removeAt(yigin.lastIndex); return true }
        if (sekme != Sekme.Ana) { sekme = Sekme.Ana; return true }
        return false
    }

    var cikisSor by mutableStateOf(false)

    /* ---------------- kayıt ---------------- */

    private var kayitIsi: Job? = null
    fun guncelle(f: (Ilerleme) -> Ilerleme) {
        il = f(il)
        kayitIsi?.cancel()
        kayitIsi = kapsam.launch { delay(400); Depo.yaz("ilerleme", JSON.encodeToString(Ilerleme.serializer(), il)); bildirimKur() }
    }

    /* ---------------- günlük hatırlatma ---------------- */

    private var sonPlan: String? = null

    /** Plan değiştiyse telefondaki hatırlatmaları yeniden kurar */
    fun bildirimKur() {
        val t = yerelTarih(simdiMs())
        val p = hatirlatmaPlani(il, bugunKayit.soru, t[3] * 60 + t[4])
        val imza = p.joinToString("|") { "${it.yil}-${it.ay}-${it.gun}-${it.dakika}-${it.metin}" }
        if (imza == sonPlan) return
        sonPlan = imza
        runCatching { Bildirim.kur(p) }
    }

    /** Hatırlatmayı aç/kapat; açarken bildirim izni istenir */
    fun hatirlatmaAyarla(ac: Boolean, dakika: Int = il.hatirlatmaDakika) {
        if (!ac) { guncelle { it.copy(hatirlatma = false, hatirlatmaSoruldu = true) }; mesaj = "Hatırlatma kapatıldı"; return }
        Bildirim.izinIste { ok ->
            if (ok) { guncelle { it.copy(hatirlatma = true, hatirlatmaDakika = dakika, hatirlatmaSoruldu = true) }; mesaj = "🔔 Her gün ${saatEki(dakika)} hatırlatacağım" }
            else { guncelle { it.copy(hatirlatma = false, hatirlatmaSoruldu = true) }; mesaj = "Bildirim izni kapalı: telefon ayarlarından açabilirsin" }
        }
    }

    fun hemenKaydet() { Depo.yaz("ilerleme", JSON.encodeToString(Ilerleme.serializer(), il)) }

    /* ---------------- seri (gün üst üste) ---------------- */

    /** Açılışta: dün çalışılmadıysa ve dondurucu varsa seri korunur, yoksa sıfırlanır */
    private fun seriKontrol() {
        val b = Oyun.bugun()
        val fark = b - il.sonGun
        if (il.sonGun == 0 || fark <= 1) return
        if (fark == 2 && il.dondurucu > 0) {
            guncelle { it.copy(dondurucu = it.dondurucu - 1, sonGun = b - 1) }
            mesaj = "🧊 Seri dondurucu kullanıldı — serin korundu!"
        } else if (il.seri > 0) {
            guncelle { it.copy(seri = 0) }
        }
    }

    /** Bugün bir şey çalışıldı: seriyi işle */
    private fun bugunCalisildi(i: Ilerleme): Ilerleme {
        val b = Oyun.bugun()
        if (i.sonGun == b) return i
        val yeni = if (i.sonGun == b - 1) i.seri + 1 else 1
        val dond = if (yeni % 7 == 0) minOf(3, i.dondurucu + 1) else i.dondurucu
        if (yeni % 7 == 0) mesaj = "🔥 $yeni günlük seri! +1 seri dondurucu kazandın"
        return i.copy(seri = yeni, enUzunSeri = maxOf(i.enUzunSeri, yeni), sonGun = b, dondurucu = dond)
    }

    val bugunKayit: GunKaydi get() = il.gunler[Oyun.bugun()] ?: GunKaydi()
    private fun gunEkle(i: Ilerleme, f: (GunKaydi) -> GunKaydi): Ilerleme {
        val b = Oyun.bugun()
        val g = f(i.gunler[b] ?: GunKaydi())
        // yalnız son 120 gün tutulur
        val gunler = (i.gunler + (b to g)).filterKeys { it > b - 120 }
        return i.copy(gunler = gunler)
    }

    /* ---------------- test ---------------- */

    fun testBaslat(baslik: String, sorular: List<Soru>, mod: TestModu, dersId: String?, konuId: String? = null, sure: Int = 0) {
        if (sorular.isEmpty()) { mesaj = "Bu bölümde henüz soru yok"; return }
        git(Ekran.Test(TestOturumu(baslik, sorular, mod, dersId, konuId, sure)))
    }

    fun konuTesti(konuId: String, n: Int = 10) {
        val ic = icerik ?: return
        val k = ic.konular[konuId] ?: return
        testBaslat(k.ad, ic.konudan(konuId, n, il), TestModu.Pratik, ic.konuDers[konuId]?.id, konuId)
    }

    fun dersTesti(dersId: String, n: Int = 15) {
        val ic = icerik ?: return
        testBaslat(ic.ders(dersId)?.ad ?: "", ic.dersten(dersId, n, il), TestModu.Pratik, dersId)
    }

    /** Hızlı 10: tüm derslerden karışık */
    fun hizli10() {
        val ic = icerik ?: return
        val dersler = ic.dersler.map { it.id }.shuffled()
        val sorular = List(10) { i -> ic.dersten(dersler[i % dersler.size], 1, il) }.flatten().shuffled()
        testBaslat("Hızlı 10", sorular, TestModu.Pratik, null)
    }

    /** Günün sorusu: her gün aynı soru (gün numarasına göre) */
    fun gununSorusu(): Soru? {
        val ic = icerik ?: return null
        val havuz = ic.sorular.filter { !it.id.startsWith("~") }
        if (havuz.isEmpty()) return null
        return havuz[Oyun.bugun().mod(havuz.size)]
    }

    /** Yanlışlarım: kutusu 0-1 olan ve en az bir kez yanlış yapılan sorular */
    fun yanlislar(): List<Soru> {
        val ic = icerik ?: return emptyList()
        return il.sorular.filter { (_, sd) -> sd.y > 0 && sd.kutu <= 1 }.keys.mapNotNull { ic.soruId[it] }
    }

    fun yanlislariTekrarla() {
        val y = yanlislar().shuffled().take(15)
        if (y.isEmpty()) { mesaj = "Tekrar edilecek yanlışın yok, harika! 🎉"; return }
        testBaslat("Yanlışlarım", y, TestModu.Pratik, null)
    }

    /** Uluslararası türler (SRC 1 ve 3) uluslararası taşımacılık dersini de içerir */
    val uluslararasi: Boolean get() = il.sinavTuru == "src1" || il.sinavTuru == "src3"

    /** Mini deneme 20 soru; sınav provası 40 soru / 60 dk (dağılım ve süre resmî kılavuzla doğrulanacak) */
    fun miniDeneme(tam: Boolean = false) {
        val ic = icerik ?: return
        val dagilim = when {
            tam && uluslararasi -> listOf("mev" to 10, "sur" to 8, "tek" to 7, "emn" to 6, "ilk" to 4, "ulu" to 5)
            tam -> listOf("mev" to 12, "sur" to 9, "tek" to 8, "emn" to 7, "ilk" to 4)
            uluslararasi -> listOf("mev" to 5, "sur" to 4, "tek" to 4, "emn" to 3, "ilk" to 2, "ulu" to 2)
            else -> listOf("mev" to 6, "sur" to 5, "tek" to 4, "emn" to 3, "ilk" to 2)
        }
        val sorular = dagilim.flatMap { (d, n) -> ic.dersten(d, n, il) }.shuffled()
        val sure = if (tam) 60 * 60 else sorular.size * 75
        testBaslat(if (tam) "Sınav Provası" else "Mini Deneme", sorular, TestModu.Deneme, null, sure = sure)
    }

    fun dersDenemesi(dersId: String) {
        val ic = icerik ?: return
        val sorular = ic.dersten(dersId, 20, il)
        testBaslat("${ic.ders(dersId)?.ad} Denemesi", sorular, TestModu.Deneme, dersId, sure = sorular.size * 75)
    }

    /** Pratik modda cevap ver: hemen kontrol, XP, titreşim */
    fun cevapla(o: TestOturumu, sik: Int) {
        if (o.mod == TestModu.Deneme) { o.cevaplar[o.sira] = sik; return }
        if (o.kontrol[o.sira] == true) return
        o.cevaplar[o.sira] = sik
        o.kontrol[o.sira] = true
        val s = o.soru
        val dogru = sik == s.dogru
        if (il.titresim) titret(dogru)
        var xp = 0
        if (dogru) {
            o.seri++; o.enIyiSeri = maxOf(o.enIyiSeri, o.seri)
            // 3 ve üstü üst üste doğruda seri bonusu
            xp = 10 + if (o.seri >= 3) minOf(o.seri, 10) else 0
            o.kazanilanXp += xp
            xpUcus = xp to simdiMs()
        } else o.seri = 0
        soruKaydet(s, dogru, xp)
    }

    private fun soruKaydet(s: Soru, dogru: Boolean, xp: Int) {
        val saat = yerelTarih(simdiMs())[3]
        guncelle { i0 ->
            var i = bugunCalisildi(i0)
            val anahtar = if (s.id.startsWith("~")) "~${s.konu}" else s.id
            val eski = i.sorular[anahtar] ?: SoruDurum()
            val yeni = if (dogru) eski.copy(d = eski.d + 1, kutu = minOf(5, eski.kutu + 1), son = simdiMs())
            else eski.copy(y = eski.y + 1, kutu = 0, son = simdiMs())
            i = i.copy(
                sorular = i.sorular + (anahtar to yeni),
                xp = i.xp + xp,
                toplamDogru = i.toplamDogru + if (dogru) 1 else 0,
                toplamYanlis = i.toplamYanlis + if (dogru) 0 else 1,
                uretilenCozulen = i.uretilenCozulen + if (s.id.startsWith("~")) 1 else 0,
            )
            i = gunEkle(i) { it.copy(soru = it.soru + 1, dogru = it.dogru + if (dogru) 1 else 0, xp = it.xp + xp) }
            val ek = buildSet { if (saat in 0..4) add("gece"); if (saat in 5..6) add("sabah") }
            if (ek.isNotEmpty() && !i.rozetler.containsAll(ek)) i = i.copy(rozetler = i.rozetler + ek)
            i
        }
    }

    fun sonraki(o: TestOturumu) { if (o.sira < o.sorular.lastIndex) o.sira++ else bitir(o) }

    fun kaydetDegistir(id: String) {
        if (id.startsWith("~")) { mesaj = "Üretilen matematik soruları kaydedilemez"; return }
        guncelle { it.copy(kayitli = if (id in it.kayitli) it.kayitli - id else it.kayitli + id) }
    }

    /** Test/deneme bitti: puan, yıldız, rozet, seviye */
    fun bitir(o: TestOturumu) {
        if (o.bitti) return
        o.bitti = true
        val oncekiSeviye = Oyun.seviye(il.xp)
        val oncekiHedef = bugunKayit.soru >= il.gunlukHedef
        val oncekiRozet = il.rozetler
        var dogru = 0; var yanlis = 0
        val dersSay = mutableMapOf<String, IntArray>()
        o.sorular.forEachIndexed { i, s ->
            val c = o.cevaplar[i] ?: return@forEachIndexed
            val t = dersSay.getOrPut(s.ders) { IntArray(2) }
            if (c == s.dogru) { dogru++; t[0]++ } else { yanlis++; t[1]++ }
        }
        val bos = o.sorular.size - dogru - yanlis
        val sureSn = ((simdiMs() - o.baslangic) / 1000).toInt()
        var xp = 0
        if (o.mod == TestModu.Deneme) {
            // Deneme: cevaplar şimdi işlenir (Leitner + istatistik)
            o.sorular.forEachIndexed { i, s -> o.cevaplar[i]?.let { soruKaydet(s, it == s.dogru, 0) } }
            xp = dogru * 8 + 50
        } else xp = o.kazanilanXp + 20
        val oran = if (o.sorular.isEmpty()) 0.0 else dogru.toDouble() / o.sorular.size
        val yildiz = when { oran >= 0.9 -> 3; oran >= 0.7 -> 2; oran >= 0.5 -> 1; else -> 0 }
        val kusursuz = yanlis == 0 && bos == 0 && o.sorular.size >= 10
        val ekXp = if (o.mod == TestModu.Deneme) xp else 20
        guncelle { i0 ->
            var i = bugunCalisildi(i0).copy(xp = i0.xp + ekXp)
            if (o.konuId != null) i = i.copy(yildiz = i.yildiz + (o.konuId to maxOf(yildiz, i.yildiz[o.konuId] ?: 0)))
            if (kusursuz) i = i.copy(kusursuzTest = i.kusursuzTest + 1)
            if (o.mod == TestModu.Deneme) {
                i = i.copy(denemeler = (i.denemeler + DenemeKaydi(simdiMs(), o.sorular.size, dogru, yanlis, sureSn,
                    dersSay.mapValues { listOf(it.value[0], it.value[1]) })).takeLast(50))
                i = gunEkle(i) { it.copy(dn = it.dn + 1, xp = it.xp + ekXp) }
            } else i = gunEkle(i) { it.copy(xp = it.xp + ekXp) }
            i
        }
        // hedef tamamlandıysa bonus
        val hedefTamam = !oncekiHedef && bugunKayit.soru >= il.gunlukHedef
        if (hedefTamam) guncelle { it.copy(xp = it.xp + 30) }
        val yeniRozet = rozetleriKontrol(oncekiRozet)
        val yeniSeviye = Oyun.seviye(il.xp)
        hemenKaydet()
        val sonuc = TestSonucu(o, dogru, yanlis, bos, if (o.mod == TestModu.Deneme) xp else o.kazanilanXp + 20 + if (hedefTamam) 30 else 0,
            yildiz, yeniRozet, if (yeniSeviye > oncekiSeviye) yeniSeviye else null, hedefTamam, sureSn)
        yigin.removeAll { it is Ekran.Test }
        git(Ekran.Sonuc(sonuc))
        if (o.mod == TestModu.Deneme) GecisReklami.goster()
    }

    /** Koşulu sağlanan yeni rozetleri ekler, yenileri döndürür */
    private fun rozetleriKontrol(onceki: Set<String>): List<Oyun.Rozet> {
        val kazanilan = Oyun.ROZETLER.filter { it.id !in il.rozetler && it.kosul(il) }.map { it.id }
        if (kazanilan.isNotEmpty()) guncelle { it.copy(rozetler = it.rozetler + kazanilan) }
        return Oyun.ROZETLER.filter { it.id in il.rozetler && it.id !in onceki }
    }

    /* ---------------- özet ve kartlar ---------------- */

    fun ozetOkundu(konuId: String, sayfa: Int) {
        val once = il.okunan[konuId] ?: 0
        if (sayfa + 1 <= once) return
        guncelle { i0 ->
            var i = bugunCalisildi(i0)
            i = i.copy(okunan = i.okunan + (konuId to sayfa + 1), xp = i.xp + 2)
            gunEkle(i) { it.copy(oz = it.oz + 1, xp = it.xp + 2) }
        }
        rozetleriKontrol(il.rozetler)
    }

    /** Desteyi kur: bekleyen (kutu düşük / tarihi gelmiş) kartlar önce */
    fun kartDestesi(dersId: String?, n: Int = 20): KartDestesi? {
        val ic = icerik ?: return null
        val havuz = ic.kartlar.filter { dersId == null || it.first.substringBefore('-') == dersId }
        if (havuz.isEmpty()) return null
        val simdi = simdiMs()
        val gun = 86_400_000L
        val bekleme = listOf(0L, 1, 2, 4, 8, 16).map { it * gun }
        val sirali = havuz.shuffled().sortedBy { (id, _) ->
            val kd = il.kartlar[id] ?: return@sortedBy -1L
            kd.son + bekleme[kd.kutu.coerceIn(0, 5)] - simdi
        }.take(n)
        val ad = dersId?.let { ic.ders(it)?.ad } ?: "Karışık"
        return KartDestesi(ad, sirali, dersId)
    }

    fun kartCevap(d: KartDestesi, bildi: Boolean) {
        val (id, _) = d.kartlar[d.sira]
        if (il.titresim) titret(bildi)
        if (bildi) d.bildi++ else d.tekrar++
        guncelle { i0 ->
            var i = bugunCalisildi(i0)
            val eski = i.kartlar[id] ?: KartDurum()
            val yeni = KartDurum(if (bildi) minOf(5, eski.kutu + 1) else 0, simdiMs())
            i = i.copy(kartlar = i.kartlar + (id to yeni), xp = i.xp + if (bildi) 3 else 1)
            gunEkle(i) { it.copy(kt = it.kt + 1, xp = it.xp + if (bildi) 3 else 1) }
        }
        d.ters = false
        d.sira++
        if (d.sira >= d.kartlar.size) rozetleriKontrol(il.rozetler)
    }

    /* ---------------- ayarlar ---------------- */

    fun karsilamaBitir(ad: String, tur: String, sinavGunu: Int, hedef: Int) {
        guncelle { it.copy(karsilamaGoruldu = true, ad = ad.trim().take(20), sinavTuru = tur, sinavGunu = sinavGunu, gunlukHedef = hedef) }
        hemenKaydet()
        yigin.clear()
    }

    fun ayarla(f: (Ilerleme) -> Ilerleme) = guncelle(f)

    fun ilerlemeyiSifirla() {
        il = Ilerleme(karsilamaGoruldu = true, ad = il.ad, sinavTuru = il.sinavTuru, sinavGunu = il.sinavGunu, gunlukHedef = il.gunlukHedef, tema = il.tema)
        hemenKaydet()
        anaya(); sekme = Sekme.Ana
        mesaj = "İlerleme sıfırlandı"
    }

    /* ---------------- istatistik yardımcıları ---------------- */

    /** Ders başına (doğru, yanlış) */
    fun dersIstatistik(dersId: String): Pair<Int, Int> {
        val v = il.sorular.filterKeys { it.substringAfter('~').startsWith("$dersId-") }.values
        return v.sumOf { it.d } to v.sumOf { it.y }
    }

    /** Konu ilerlemesi 0..1: görülen soru oranı (üreteçli konuda 30 doğru = tam) */
    fun konuIlerleme(konuId: String): Float {
        val ic = icerik ?: return 0f
        if (ic.konular[konuId]?.uretec != null) return ((il.sorular["~$konuId"]?.d ?: 0) / 30f).coerceAtMost(1f)
        val s = ic.konuSoru[konuId].orEmpty()
        if (s.isEmpty()) return 0f
        return s.count { (il.sorular[it.id]?.d ?: 0) > 0 }.toFloat() / s.size
    }

    fun dersIlerleme(dersId: String): Float {
        val d = icerik?.ders(dersId) ?: return 0f
        if (d.konular.isEmpty()) return 0f
        return d.konular.map { konuIlerleme(it.id) }.average().toFloat()
    }

    val sinavaKalan: Int? get() = il.sinavGunu.takeIf { it > 0 }?.let { it - Oyun.bugun() }?.takeIf { it >= 0 }
}
