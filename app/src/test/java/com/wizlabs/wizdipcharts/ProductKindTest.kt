package com.wizlabs.wizdipcharts

import com.wizlabs.wizdipcharts.engine.ProductKind
import org.junit.Assert.assertEquals
import org.junit.Test

class ProductKindTest {
    @Test fun petrolNames() { for (n in listOf("Petrol", "MS", "Premium", "XP95", "ms 2", "Power")) assertEquals(n, ProductKind.PETROL, ProductKind.of(n)) }
    @Test fun dieselNames() { for (n in listOf("Diesel", "HSD", "diesel 2", "XG")) assertEquals(n, ProductKind.DIESEL, ProductKind.of(n)) }
    @Test fun otherNamesAreCustom() { for (n in listOf("", "Kerosene", "Almsford", "Oil")) assertEquals(n, ProductKind.CUSTOM, ProductKind.of(n)) }
}
