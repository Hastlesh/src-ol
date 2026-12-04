package com.celikgames.srcol

import androidx.compose.runtime.Composable
import platform.Foundation.NSCalendar
import platform.Foundation.NSCalendarUnitDay
import platform.Foundation.NSCalendarUnitHour
import platform.Foundation.NSCalendarUnitMinute
import platform.Foundation.NSCalendarUnitMonth
import platform.Foundation.NSCalendarUnitWeekday
import platform.Foundation.NSCalendarUnitYear
import platform.Foundation.NSDate
import platform.Foundation.NSProcessInfo
import platform.Foundation.NSUserDefaults
import platform.Foundation.dateWithTimeIntervalSince1970
import platform.Foundation.timeIntervalSince1970
import platform.UIKit.UIActivityViewController
import platform.UIKit.UIApplication
import platform.UIKit.UIImpactFeedbackGenerator
import platform.UIKit.UIImpactFeedbackStyle
import platform.UIKit.UINotificationFeedbackGenerator
import platform.UIKit.UINotificationFeedbackType
import platform.UIKit.UIView

/**
 * iPhone'a özgü kütüphaneler (StoreKit) Swift tarafında.
 * Swift (iosApp/Sources/Kopru.swift) bu arayüzü uygular ve açılışta IosAyar.kopru'ya verir.
 */
interface IosKopru {
    fun seritGorunum(): UIView
    fun gecisGoster(): Boolean
    fun puanIste()
}

object IosAyar { var kopru: IosKopru? = null }

actual object Depo {
    private val d get() = NSUserDefaults.standardUserDefaults
    actual fun oku(anahtar: String): String? = d.stringForKey("srcol.$anahtar")
    actual fun yaz(anahtar: String, deger: String?) { if (deger == null) d.removeObjectForKey("srcol.$anahtar") else d.setObject(deger, "srcol.$anahtar") }
}

actual fun simdiMs(): Long = (NSDate().timeIntervalSince1970 * 1000).toLong()

actual fun yerelTarih(ms: Long): IntArray {
    val t = NSCalendar.currentCalendar.components(
        NSCalendarUnitYear or NSCalendarUnitMonth or NSCalendarUnitDay or NSCalendarUnitHour or NSCalendarUnitMinute or NSCalendarUnitWeekday,
        NSDate.dateWithTimeIntervalSince1970(ms / 1000.0),
    )
    val hg = ((t.weekday.toInt() + 5) % 7) + 1   // Pazar=1 → 7, Pazartesi=2 → 1
    return intArrayOf(t.year.toInt(), t.month.toInt(), t.day.toInt(), t.hour.toInt(), t.minute.toInt(), hg)
}

actual fun titret(dogru: Boolean) {
    if (dogru) UIImpactFeedbackGenerator(UIImpactFeedbackStyle.UIImpactFeedbackStyleLight).impactOccurred()
    else UINotificationFeedbackGenerator().notificationOccurred(UINotificationFeedbackType.UINotificationFeedbackTypeError)
}

/** Gösterim modu (yalnız simülatör testi, CI): reklam alanı hiç yer kaplamaz */
internal fun gosterimModu(): Boolean = NSProcessInfo.processInfo.environment["SRC_GOSTERIM"] == "1"

/** SRC Ol ücretli bir uygulamadır: reklam YOK */
@Composable
actual fun ReklamSeridi() {}

actual object GecisReklami { actual fun goster(): Boolean = false }

actual fun magazaSayfasiAc() { IosAyar.kopru?.puanIste() }


actual fun paylas(metin: String) {
    val kok = UIApplication.sharedApplication.keyWindow?.rootViewController ?: return
    var ust = kok
    while (ust.presentedViewController != null) ust = ust.presentedViewController!!
    ust.presentViewController(UIActivityViewController(listOf(metin), null), true, null)
}
