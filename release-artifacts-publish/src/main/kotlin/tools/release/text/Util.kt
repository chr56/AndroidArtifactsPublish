/*
 * Copyright (c) 2022~2026 chr_56
 */

package tools.release.text

import com.android.build.api.variant.ApplicationVariant
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

val currentTimeString: String
    get() = SimpleDateFormat("yyMMddHHmmss", Locale.ENGLISH).format(Calendar.getInstance().time)

fun String.shiftFirstLetter(): String {
    if (isBlank()) return this
    return this[0].uppercaseChar() + this.substring(1)
}

val ApplicationVariant.canonicalName: String get() = name.shiftFirstLetter()

internal fun Collection<String>.commonPrefix(): String? {
    if (isEmpty()) return null
    return reduce { prefix, value -> prefix.commonPrefixWith(value) }.ifEmpty { null }
}