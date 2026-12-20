package com.celikgames.srcol

import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.unit.Density
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import org.jetbrains.skia.EncodedImageFormat
import java.io.File

/**
 * Başsız ekran görüntüsü üretici: her senaryo için uygulamayı kurar, bir ekrana götürür, PNG kaydeder.
 * Telefon boyutu 412x915 dp, yoğunluk 2.5 → 1030x2288 px. Çıktı: ekran/<ad>.png
 */
fun main(args: Array<String>) {
    val klasor = File("ekran").apply { mkdirs() }
    val icerik = runBlocking { Icerik.yukle() }
    val senaryolar = linkedMapOf<String, (UygulamaDurum) -> Unit>(
        "01_karsilama" to { d -> Depo.harita.clear(); d.yigin.clear(); d.git(Ekran.Karsilama) },
        "02_ana" to { d -> ornekIlerleme(d) },
        "03_dersler" to { d -> ornekIlerleme(d); d.sekme = Sekme.Dersler },
        "04_ders_sure" to { d -> ornekIlerleme(d); d.git(Ekran.DersE("sur")) },
        "05_ozet" to { d -> ornekIlerleme(d); d.git(Ekran.Ozet("sur-takograf")) },
        "06_test" to { d -> ornekIlerleme(d); d.konuTesti("sur-takograf") },
        "07_test_cevap" to { d -> ornekIlerleme(d); d.konuTesti("tek-fren"); (d.ekran as Ekran.Test).oturum.let { o -> d.cevapla(o, o.soru.dogru) } },
        "08_test_yanlis" to { d -> ornekIlerleme(d); d.konuTesti("emn-yuk"); (d.ekran as Ekran.Test).oturum.let { o -> d.cevapla(o, (o.soru.dogru + 1) % o.soru.siklar.size) } },
        "09_matematik" to { d -> ornekIlerleme(d); d.konuTesti("mat-yuzde") },
        "10_deneme" to { d -> ornekIlerleme(d); d.miniDeneme(); (d.ekran as Ekran.Test).oturum.let { o -> o.cevaplar[0] = 1; o.cevaplar[1] = 2; o.sira = 2 } },
        "11_sonuc" to { d -> ornekIlerleme(d); d.konuTesti("mev-src"); (d.ekran as Ekran.Test).oturum.let { o -> o.sorular.forEachIndexed { i, s -> o.sira = i; d.cevapla(o, if (i == 3) (s.dogru + 1) % s.siklar.size else s.dogru) }; d.bitir(o) } },
        "12_kartlar" to { d -> ornekIlerleme(d); d.sekme = Sekme.Kartlar },
        "13_kart" to { d -> ornekIlerleme(d); d.kartDestesi("sur")?.let { d.git(Ekran.KartCalis(it)) } },
        "14_profil" to { d -> ornekIlerleme(d); d.sekme = Sekme.Profil },
        "15_rozetler" to { d -> ornekIlerleme(d); d.git(Ekran.Rozetler) },
        "16_ana_koyu" to { d -> ornekIlerleme(d, "koyu") },
        "17_ayarlar" to { d -> ornekIlerleme(d); d.git(Ekran.Ayarlar) },
        "18_hatirlatma_teklif" to { d -> ornekIlerleme(d); d.ayarla { it.copy(hatirlatma = false, hatirlatmaSoruldu = false) } },
        "19_ayarlar_hatirlatma" to { d -> ornekIlerleme(d); d.hatirlatmaAyarla(true, 20 * 60); d.git(Ekran.Ayarlar) },
    )
    val sec = args.firstOrNull() ?: "hepsi"
    if (sec == "bildirim") {
        Depo.harita.clear()
        Depo.yaz("ilerleme", JSON.encodeToString(Ilerleme.serializer(), Ilerleme(karsilamaGoruldu = true, seri = 4, sinavGunu = Oyun.bugun() + 9, gunlukHedef = 30)))
        val d = UygulamaDurum(CoroutineScope(Dispatchers.Unconfined)); d.icerik = icerik
        d.hatirlatmaAyarla(true, 21 * 60 + 30); d.bildirimKur()
        Bildirim.son.forEach { println("BILDIRIM ${it.no} ${it.yil}-${it.ay}-${it.gun} ${saatYazi(it.dakika)} | ${it.baslik} | ${it.metin}") }
        kotlin.system.exitProcess(0)
    }
    senaryolar.filterKeys { sec == "hepsi" || it.contains(sec) }.forEach { (ad, kur) ->
        Depo.harita.clear()
        Depo.yaz("ilerleme", JSON.encodeToString(Ilerleme.serializer(), Ilerleme(karsilamaGoruldu = true)))
        val d = UygulamaDurum(CoroutineScope(Dispatchers.Unconfined))
        d.icerik = icerik
        kur(d)
        val sahne = ImageComposeScene(1030, 2288, Density(2.5f)) { App(d) }
        var t = 0L
        repeat(40) { sahne.render(t); t += 100_000_000L }   // 4 sn animasyon
        val resim = sahne.render(t)
        File(klasor, "$ad.png").writeBytes(resim.encodeToData(EncodedImageFormat.PNG)!!.bytes)
        sahne.close()
        println("ekran/$ad.png")
    }
    kotlin.system.exitProcess(0)
}

private fun ornekIlerleme(d: UygulamaDurum, tema: String = "") {
    val b = Oyun.bugun()
    val gunler = (0..6).associate { (b - it) to GunKaydi(soru = listOf(22, 41, 28, 30, 52, 18, 37)[it], dogru = listOf(17, 33, 20, 25, 44, 13, 30)[it], oz = if (it == 0) 2 else 3, kt = if (it == 0) 12 else 4) }
    val ic = d.icerik!!
    val sorular = ic.sorular.filter { it.ders == "sur" || it.ders == "mev" }.take(60).mapIndexed { i, s -> s.id to SoruDurum(d = if (i % 4 == 0) 0 else 2, y = if (i % 4 == 0) 1 else 0, kutu = if (i % 4 == 0) 0 else 2, son = simdiMs()) }.toMap()
    d.ayarla {
        Ilerleme(
            karsilamaGoruldu = true, ad = "Mehmet", sinavTuru = "src4", sinavGunu = b + 214, gunlukHedef = 30,
            xp = 2840, seri = 23, enUzunSeri = 23, sonGun = b, dondurucu = 2, gunler = gunler, sorular = sorular,
            toplamDogru = 812, toplamYanlis = 214, kusursuzTest = 4,
            rozetler = setOf("ilk", "s100", "s500", "seri3", "seri7", "kusursuz", "deneme1", "ozet", "mev"),
            yildiz = mapOf("sur-surus" to 3, "mev-src" to 2, "sur-takograf" to 1, "tek-fren" to 3, "emn-yuk" to 1),
            denemeler = listOf(DenemeKaydi(simdiMs() - 86_400_000L, 30, 22, 5, 1980)),
            okunan = mapOf("sur-takograf" to 4, "sur-surus" to 2),
            tema = tema,
        )
    }
}
