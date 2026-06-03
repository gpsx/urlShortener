package com.gpsx.urlshortener.presentation.shortener.util

object ShortenerTags {
    const val SCREEN = "shortener_screen"
    const val URL_INPUT = "url_input"
    const val SHORTEN_BUTTON = "shorten_button"
    const val CLEAR_ALL_BUTTON = "clear_all_button"
    const val LOADING = "shortener_loading"
    const val ERROR = "shortener_error"
    const val HISTORY_LIST = "history_list"

    /** Tag do botão de cópia de cada item: "copy_<alias>" */
    fun copyButtonTag(alias: String) = "copy_$alias"

    /** Tag do botão de remoção de cada item: "delete_button_<alias>" */
    fun deleteButtonTag(alias: String) = "delete_button_$alias"
}



