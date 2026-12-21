package com.graphees.statspos.domain.models.reports

import kotlinx.serialization.Serializable

@Serializable
data class SummaryReport(
    var date: String? = null,
    var itemname: String? = null,
    var total: Double? = null,
    var totalCost: Double? = null,
    var profit: Double? = null,
)