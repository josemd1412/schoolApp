package com.mypackage.uei_app.data.models.dtos

import com.mypackage.uei_app.data.models.Invitation
import com.mypackage.uei_app.data.models.InvitationStatus

data class InvitationDto(
    val invId : String,
    val extra: InvitationMetadata
){
    data class InvitationMetadata (
        val toTeamId: String = "",
        val toTeamName: String = "",
        val sentTo: UserIndexDto = UserIndexDto(),
        val sentFrom: UserIndexDto = UserIndexDto(),
        val sentAt: Long = System.currentTimeMillis(),
        val status: String = InvitationStatus.PENDING.name
    )
}

fun InvitationDto.toDomain() : Invitation = Invitation(
    invId = this.invId,
    toTeamId = this.extra.toTeamId,
    toTeamName = this.extra.toTeamName,
    sentTo = this.extra.sentTo.toDomain(),
    sentFrom = this.extra.sentFrom.toDomain(),
    sentAt = this.extra.sentAt,
    status = InvitationStatus.valueOf(this.extra.status)
)