package com.rdagent.assistant.ui.customer

sealed interface CustomerRowMark {
    data class Initial(val letter: String) : CustomerRowMark

    data class Photo(val path: String) : CustomerRowMark
}

fun customerRowMark(name: String, photoPath: String?): CustomerRowMark {
    val path = photoPath?.takeIf { it.isNotBlank() }
    if (path != null) {
        return CustomerRowMark.Photo(path)
    }
    val letter = name.trim().firstOrNull()?.uppercaseChar()?.toString().orEmpty()
    return CustomerRowMark.Initial(letter)
}
