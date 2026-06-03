package com.gpsx.urlshortener.presentation.shortener.components.dialogs

import androidx.annotation.StringRes

data class ConfirmationDialogText(
    @param:StringRes val titleRes: Int,
    @param:StringRes val messageRes: Int,
    @param:StringRes val confirmLabelRes: Int,
    @param:StringRes val dismissLabelRes: Int,
)


