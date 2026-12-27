package com.arpc.shop.features.planificador.template

internal fun mapTemplateDaysToDates(
    templateDayCount: Int,
    selectedDates: List<Long>
): List<Pair<Long, Int>> {
    if (templateDayCount <= 0 || selectedDates.isEmpty()) {
        return emptyList()
    }

    val sortedUniqueDates = selectedDates.distinct().sorted()

    return sortedUniqueDates.mapIndexed { index, date ->
        val templateDayIndex = index % templateDayCount
        Pair(date, templateDayIndex)
    }
}
