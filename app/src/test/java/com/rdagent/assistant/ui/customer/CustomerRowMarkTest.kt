package com.rdagent.assistant.ui.customer

import org.junit.Assert.assertEquals
import org.junit.Test

class CustomerRowMarkTest {
    @Test
    fun markIsTheInitialWhenNoPhotoExists() {
        assertEquals(CustomerRowMark.Initial("M"), customerRowMark("Meena", null))
        assertEquals(CustomerRowMark.Initial("M"), customerRowMark(" meena ", "  "))
    }

    @Test
    fun markIsThePhotoWhenAPathExists() {
        assertEquals(
            CustomerRowMark.Photo("/photos/4.jpg"),
            customerRowMark("Meena", "/photos/4.jpg"),
        )
    }
}
