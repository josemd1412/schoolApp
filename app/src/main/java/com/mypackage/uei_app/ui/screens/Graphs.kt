package com.mypackage.uei_app.ui.screens

import kotlinx.serialization.Serializable

@Serializable
object AuthGraph

@Serializable
data class AppGraph(
    val userId: String
)

@Serializable
object SplashGraph