package com.celikgames.srcol

import androidx.compose.runtime.Composable

/** SRC Ol ücretli bir uygulamadır: reklam YOK (ortak koddaki çağrılar boş döner). */
actual object GecisReklami { actual fun goster(): Boolean = false }

@Composable
actual fun ReklamSeridi() {}
