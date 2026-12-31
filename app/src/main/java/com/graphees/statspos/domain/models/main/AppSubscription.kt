package com.graphees.statspos.domain.models.main

data class AppSubscription(
    var id: Int? = null,
    var isActive: Boolean? = null,
    var expiryDate: String? = null,
    var paymentDate: String? = null,
    var paymentRequest: Boolean? = null,
    var months: Int? = null,

    var clientId: Int? = null,

    // Extras
    var expiryDays: Int? = null,
    var clientName: String? = null,
) {
    /** Days the app can still be used, it keeps working for 7 days after expiry */
    fun daysUntilLocked() = (expiryDays ?: 0) + 7

    fun isLocked() = isActive == true && daysUntilLocked() < 0
}
