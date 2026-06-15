package com.mypackage.uei_app.data.models

import kotlinx.serialization.Serializable

@Serializable
data class Tag(
    var tagName: String,
    var tagValue: String
)