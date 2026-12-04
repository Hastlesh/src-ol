package com.celikgames.srcol

import com.celikgames.srcol.kaynak.Res
import org.jetbrains.compose.resources.ExperimentalResourceApi

/** Uygulamanın içindeki ders, konu, özet, kart ve sorular (internet gerekmez) */
class Icerik(val dersler: List<Ders>, val sorular: List<Soru>) {
    val konular: Map<String, Konu> = dersler.flatMap { it.konular }.associateBy { it.id }
    val konuDers: Map<String, Ders> = dersler.flatMap { d -> d.konular.map { it.id to d } }.toMap()
    val dersSoru: Map<String, List<Soru>> = sorular.groupBy { it.ders }
    val konuSoru: Map<String, List<Soru>> = sorular.groupBy { it.konu }
    val soruId: Map<String, Soru> = sorular.associateBy { it.id }
    val kartlar: List<Pair<String, Kart>> = dersler.flatMap { d -> d.konular.flatMap { k -> k.kart.mapIndexed { i, c -> "${k.id}:$i" to c } } }
    val kartId: Map<String, Kart> = kartlar.toMap()

    fun ders(id: String) = dersler.firstOrNull { it.id == id }

    /** Konudaki soru sayısı (matematikte üreteç: sınırsız → -1) */
    fun soruSayisi(konuId: String): Int = if (konular[konuId]?.uretec != null) -1 else konuSoru[konuId]?.size ?: 0

    /** Konudan n soru: önce hiç görülmemiş/yanlış yapılanlar, sonra diğerleri */
    fun konudan(konuId: String, n: Int, ilerleme: Ilerleme): List<Soru> {
        val k = konular[konuId] ?: return emptyList()
        if (k.uretec != null) return List(n) { Uretec.uret(k.uretec) }
        return oncelikli(konuSoru[konuId].orEmpty(), n, ilerleme)
    }

    /** Dersten n soru (matematik: konular arasında dağıtılmış üretilmiş sorular + varsa hazır sorular) */
    fun dersten(dersId: String, n: Int, ilerleme: Ilerleme): List<Soru> {
        val d = ders(dersId) ?: return emptyList()
        val uretecli = d.konular.mapNotNull { it.uretec }
        if (uretecli.isEmpty()) return oncelikli(dersSoru[dersId].orEmpty(), n, ilerleme)
        val hazir = oncelikli(dersSoru[dersId].orEmpty(), n / 3, ilerleme)
        return (hazir + List(n - hazir.size) { Uretec.uret(uretecli.random()) }).shuffled()
    }

    private fun oncelikli(liste: List<Soru>, n: Int, il: Ilerleme): List<Soru> {
        val simdi = simdiMs()
        // Leitner: kutu ne kadar düşükse ve ne kadar uzun süredir görülmediyse o kadar öne
        return liste.shuffled().sortedBy { s ->
            val sd = il.sorular[s.id] ?: return@sortedBy -1.0
            val bekleme = (simdi - sd.son) / 86_400_000.0
            sd.kutu * 2.0 - bekleme * 0.5
        }.take(n).shuffled()
    }

    companion object {
        val DOSYALAR = listOf("mev", "sur", "tek", "emn", "ilk", "ulu")

        @OptIn(ExperimentalResourceApi::class)
        suspend fun yukle(): Icerik {
            val dersler = JSON.decodeFromString<List<Ders>>(Res.readBytes("files/dersler.json").decodeToString())
            val sorular = DOSYALAR.flatMap { ad ->
                runCatching { JSON.decodeFromString<List<Soru>>(Res.readBytes("files/sorular_$ad.json").decodeToString()) }.getOrDefault(emptyList())
            }.filter { it.siklar.size >= 4 && it.dogru in it.siklar.indices }
            return Icerik(dersler, sorular)
        }
    }
}
