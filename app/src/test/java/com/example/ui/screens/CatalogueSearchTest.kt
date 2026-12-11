package com.example.ui.screens

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CatalogueSearchTest {
    @Test
    fun aliasesMatchIncomeCertificateInEitherLanguage() {
        for (alias in listOf("आय", "aay", "income certificate")) {
            assertTrue(matchesIncomeCertificateAlias(alias, "Bihar Income Certificate", ""))
            assertTrue(matchesIncomeCertificateAlias(alias, "", "बिहार आय प्रमाण पत्र"))
            assertTrue(matchesIncomeCertificateAlias(alias, "Bihar RTPS Caste, Income & Residence Certificate", ""))
            assertTrue(matchesIncomeCertificateAlias(alias, "", "जाति, आय एवं निवास प्रमाण पत्र (RTPS बिहार)"))
            assertFalse(matchesIncomeCertificateAlias(alias, "Caste Certificate", "जाति प्रमाण पत्र"))
        }
    }
    @Test
    fun romanHindiAliasesSelectRelatedServices() {
        assertTrue(matchesCatalogueAlias("jaati", "Bihar Caste Certificate", ""))
        assertTrue(matchesCatalogueAlias("niwas", "", "निवास प्रमाण पत्र"))
        assertTrue(matchesCatalogueAlias("pan correction", "PAN Update", ""))
        assertFalse(matchesCatalogueAlias("pan correction", "New PAN Card", ""))
    }
}
