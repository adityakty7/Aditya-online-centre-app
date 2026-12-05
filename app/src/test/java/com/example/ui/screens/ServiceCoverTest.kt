package com.example.ui.screens

import com.example.R
import com.example.data.model.DefaultCatalogueSeed
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ServiceCoverTest {
    @Test
    fun eachBundledServiceHasItsOwnOfflineCover() {
        val services = DefaultCatalogueSeed.services
        for (service in services) {
            assertEquals(service.id, defaultServiceCover(service), legacyServiceCover(service.imageUrl))
        }
        assertEquals(services.size, services.map(::defaultServiceCover).distinct().size)
    }

    @Test
    fun customPhotosAndUnknownCategoriesUseSeparatePaths() {
        assertNull(legacyServiceCover("https://example.org/custom-cover.jpg"))
        assertNull(legacyServiceCover("https://images.unsplash.com/photo-custom"))
        val custom = DefaultCatalogueSeed.services.first().copy(id = "new", category = "new")
        assertEquals(R.drawable.cover_folder, defaultServiceCover(custom))
        assertNotEquals(defaultServiceCover(custom), defaultServiceCover(custom.copy(category = "flight_ticket")))
    }
}
