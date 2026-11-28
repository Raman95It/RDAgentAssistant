package com.rdagent.assistant.data.customer

import com.rdagent.assistant.domain.customer.PhotoChange
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.net.URI

class CustomerPhotoStoreTest {
    @Test
    fun rejectedSaveWritesNoFile() {
        val directory = tempPhotos()
        val store = CustomerPhotoStore(directory)

        val kept = store.commit(
            customerId = 4,
            previousFileName = null,
            change = PhotoChange.Replace(byteArrayOf(1, 2, 3)),
            saveAccepted = false,
        )

        assertNull(kept)
        assertFalse(directory.listFiles().orEmpty().any { it.isFile })
    }

    @Test
    fun acceptedSaveWritesOnlyAfterARealCustomerIdAndReplacesThePreviousFile() {
        val directory = tempPhotos()
        val store = CustomerPhotoStore(directory)
        directory.resolve("old.jpg").writeBytes(byteArrayOf(9))

        val ignored = store.commit(0, "old.jpg", PhotoChange.Replace(byteArrayOf(1)), true)
        val saved = store.commit(4, "old.jpg", PhotoChange.Replace(byteArrayOf(1, 2)), true)

        assertEquals("old.jpg", ignored)
        assertEquals("4.jpg", saved)
        assertTrue(directory.resolve("4.jpg").isFile)
        assertFalse(directory.resolve("old.jpg").exists())
        assertTrue(directory.resolve("4.jpg").toURI().scheme == URI("file:/").scheme)
    }

    @Test
    fun clearingDeletesThePreviousFile() {
        val directory = tempPhotos()
        val store = CustomerPhotoStore(directory)
        directory.resolve("4.jpg").writeBytes(byteArrayOf(1))

        val cleared = store.commit(4, "4.jpg", PhotoChange.Clear, saveAccepted = true)

        assertNull(cleared)
        assertFalse(directory.resolve("4.jpg").exists())
    }

    private fun tempPhotos(): File {
        return File(System.getProperty("java.io.tmpdir"), "customer-photos-${System.nanoTime()}")
            .apply { mkdirs() }
    }
}
