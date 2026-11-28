package com.rdagent.assistant.data.customer

import com.rdagent.assistant.domain.customer.PhotoChange
import java.io.File

class CustomerPhotoStore(
    private val photosDirectory: File,
) {
    fun commit(
        customerId: Long,
        previousFileName: String?,
        change: PhotoChange,
        saveAccepted: Boolean,
    ): String? {
        if (!saveAccepted || customerId <= 0L) {
            return previousFileName
        }
        return when (change) {
            PhotoChange.Keep -> previousFileName
            PhotoChange.Clear -> {
                delete(previousFileName)
                null
            }
            is PhotoChange.Replace -> {
                photosDirectory.mkdirs()
                val fileName = "$customerId.jpg"
                photosDirectory.resolve(fileName).writeBytes(change.bytes)
                if (previousFileName != null && previousFileName != fileName) {
                    delete(previousFileName)
                }
                fileName
            }
        }
    }

    fun pathFor(fileName: String): String? {
        val file = photosDirectory.resolve(fileName)
        return file.takeIf { it.isFile }?.absolutePath
    }

    private fun delete(fileName: String?) {
        if (fileName == null) {
            return
        }
        photosDirectory.resolve(fileName).delete()
    }
}
