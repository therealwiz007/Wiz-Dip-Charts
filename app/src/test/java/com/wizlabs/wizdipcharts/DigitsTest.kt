package com.wizlabs.wizdipcharts

import com.wizlabs.wizdipcharts.engine.latinDigits
import com.wizlabs.wizdipcharts.engine.numberFormat
import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Locale

class DigitsTest {
    @Test
    fun nativeDigitsBecomeReadableNumbers() {
        assertEquals("142.5", "১৪২.৫".latinDigits()) // Bengali
        assertEquals("142.5", "१४२.५".latinDigits()) // Marathi
        assertEquals("142.5", "۱۴۲٫۵".latinDigits()) // Urdu
        assertEquals("9:42 AM ডিপ", "৯:৪২ AM ডিপ".latinDigits())
    }

    @Test
    fun numbersStayLatinWhateverThePhoneLanguage() {
        val old = Locale.getDefault()
        try {
            for (tag in listOf("bn-BD", "mr-IN", "ur-IN")) {
                Locale.setDefault(Locale.forLanguageTag(tag))
                assertEquals("15,000.7", numberFormat("#,##0.0").format(15000.7))
            }
        } finally {
            Locale.setDefault(old)
        }
    }
}
