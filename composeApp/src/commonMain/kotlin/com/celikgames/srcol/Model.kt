package com.celikgames.srcol

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

val JSON = Json { ignoreUnknownKeys = true; encodeDefaults = false; explicitNulls = false }

/* ---------------- içerik (composeResources/files) ---------------- */

/** Konu özeti kartı: başlık + kısa anlatım */
@Serializable data class Hap(val b: String, val m: String)

/** Bilgi kartı: ön yüz (soru/kavram) + arka yüz (cevap) */
@Serializable data class Kart(val o: String, val a: String)

@Serializable
data class Konu(
    val id: String,
    val ad: String,
    val hap: List<Hap> = emptyList(),
    val kart: List<Kart> = emptyList(),
    /** Matematik: soruları üreten üretecin adı (Uretec.kt) */
    val uretec: String? = null,
)

@Serializable
data class Ders(
    val id: String,
    val ad: String,
    /** genel yetenek / genel kültür */
    val bolum: String,
    val konular: List<Konu>,
)

/** Soru: 5 şık (A-E), d = doğru şıkkın sırası, a = çözüm/açıklama */
@Serializable
data class Soru(
    @SerialName("i") val id: String,
    @SerialName("k") val konu: String,
    @SerialName("s") val metin: String,
    @SerialName("c") val siklar: List<String>,
    @SerialName("d") val dogru: Int,
    @SerialName("a") val aciklama: String = "",
    /** öncül/paragraf (isteğe bağlı, soru kökünden önce gösterilir) */
    @SerialName("p") val paragraf: String? = null,
) {
    val ders: String get() = konu.substringBefore('-')
}

/* ---------------- kullanıcının ilerlemesi (yalnız telefonda) ---------------- */

/** Soru başına geçmiş: Leitner kutusu (0 = yeni/yanlış, 5 = iyice öğrenildi) */
@Serializable
data class SoruDurum(val d: Int = 0, val y: Int = 0, val kutu: Int = 0, val son: Long = 0)

/** Kart başına: kutu (0-5) ve son görülme */
@Serializable
data class KartDurum(val kutu: Int = 0, val son: Long = 0)

/** Günlük çalışma kaydı (anahtar: gün numarası, 1970'ten beri) */
@Serializable
data class GunKaydi(
    val soru: Int = 0, val dogru: Int = 0, val xp: Int = 0,
    /** okunan özet kartı, çalışılan bilgi kartı, bitirilen deneme */
    val oz: Int = 0, val kt: Int = 0, val dn: Int = 0,
)

@Serializable
data class DenemeKaydi(
    val t: Long,
    val soru: Int,
    val dogru: Int,
    val yanlis: Int,
    val sure: Int,
    /** ders → (doğru, yanlış) */
    val ders: Map<String, List<Int>> = emptyMap(),
) {
    /** SRC'de yanlış doğruyu götürmez: puan = doğru oranı × 100 */
    val net: Double get() = dogru.toDouble()
}

@Serializable
data class Ilerleme(
    val karsilamaGoruldu: Boolean = false,
    val ad: String = "",
    /** src1 | src2 | src3 | src4 */
    val sinavTuru: String = "src4",
    /** sınav tarihi (gün numarası, 1970'ten beri), 0 = belirtilmedi */
    val sinavGunu: Int = 0,
    val gunlukHedef: Int = 30,
    val xp: Int = 0,
    val seri: Int = 0,
    val enUzunSeri: Int = 0,
    val sonGun: Int = 0,
    /** seri dondurucu (ara verilen bir günü kurtarır) */
    val dondurucu: Int = 1,
    val gunler: Map<Int, GunKaydi> = emptyMap(),
    val sorular: Map<String, SoruDurum> = emptyMap(),
    val kartlar: Map<String, KartDurum> = emptyMap(),
    val kayitli: Set<String> = emptySet(),
    val denemeler: List<DenemeKaydi> = emptyList(),
    /** konu → en iyi yıldız (0-3) */
    val yildiz: Map<String, Int> = emptyMap(),
    /** okunan hap kartı sayısı (konu → okunan) */
    val okunan: Map<String, Int> = emptyMap(),
    val rozetler: Set<String> = emptySet(),
    val tema: String = "",
    val titresim: Boolean = true,
    /** günlük çalışma hatırlatması (yerel bildirim) */
    val hatirlatma: Boolean = false,
    val hatirlatmaDakika: Int = 20 * 60,
    /** ana ekrandaki "hatırlatayım mı?" kartı cevaplandı */
    val hatirlatmaSoruldu: Boolean = false,
    /** matematik üretecinden çözülen soru sayısı (rozet ve istatistik için) */
    val uretilenCozulen: Int = 0,
    val toplamDogru: Int = 0,
    val toplamYanlis: Int = 0,
    val kusursuzTest: Int = 0,
)
