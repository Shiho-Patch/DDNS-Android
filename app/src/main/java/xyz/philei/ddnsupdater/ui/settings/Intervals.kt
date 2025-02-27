package xyz.philei.ddnsupdater.ui.settings

enum class Intervals(
    val minutes: Long,
    val displayName: String,
) {
    INTERVAL_QUARTER_HOUR(15, "15 Minutes"),
    INTERVAL_HALF_HOUR(30, "30 Minutes"),
    INTERVAL_HOUR(60, "1 Hour"),
    INTERVAL_TWO_HOURS(120, "2 Hours"),
    INTERVAL_FOUR_HOURS(240, "4 Hours"),
    INTERVAL_SIX_HOURS(360, "6 Hours"),
    INTERVAL_TWELVE_HOURS(720, "12 Hours"),
    INTERVAL_DAY(1440, "1 Day"),
    INTERVAL_WEEK(10080, "1 Week"),
}
