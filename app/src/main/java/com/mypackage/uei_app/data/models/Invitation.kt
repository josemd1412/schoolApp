package com.mypackage.uei_app.data.models


data class Invitation(
    val invId: String,
    val toTeamId: String,
    val toTeamName : String,
    val sentTo: UserIndex,
    val sentFrom: UserIndex,
    val sentAt: Long,
    val status: InvitationStatus
)

enum class InvitationStatus(val stat: String){
    PENDING("Pendiente"),
    ACCEPTED("Aceptado"),
    DENIED("Denegado")
}