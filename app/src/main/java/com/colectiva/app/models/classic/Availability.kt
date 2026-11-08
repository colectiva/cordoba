package com.colectiva.app.models.classic

data class Availability(var raw: String = "") {
    private fun has(day: Char) = day in raw
    private fun update(day: Char, enabled: Boolean) {
        raw = when {
            enabled && !has(day) -> raw + day
            !enabled -> raw.replace(day.toString(), "")
            else -> raw
        }
    }

    var sunday: Boolean
        get() = has('D')
        set(value) = update('D', value)
    var monday: Boolean
        get() = has('L')
        set(value) = update('L', value)
    var tuesday: Boolean
        get() = has('M')
        set(value) = update('M', value)
    var wednesday: Boolean
        get() = has('X')
        set(value) = update('X', value)
    var thursday: Boolean
        get() = has('J')
        set(value) = update('J', value)
    var friday: Boolean
        get() = has('V')
        set(value) = update('V', value)
    var saturday: Boolean
        get() = has('S')
        set(value) = update('S', value)
    var holiday: Boolean
        get() = has('F')
        set(value) = update('F', value)

    var workingDays: Boolean
        get() = monday && tuesday && wednesday && thursday && friday
        set(value) {
            monday = value
            tuesday = value
            wednesday = value
            thursday = value
            friday = value
        }
    var weekend: Boolean
        get() = saturday && sunday
        set(value) {
            saturday = value
            sunday = value
        }
    var weekendsAndHolidays: Boolean
        get() = weekend && holiday
        set(value) {
            weekend = value
            holiday = value
        }

    override fun toString() = raw
}
