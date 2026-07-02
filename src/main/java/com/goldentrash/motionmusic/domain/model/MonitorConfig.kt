package com.goldentrash.motionmusic.domain.model

/**
 * Configuration for sensor monitoring frequency.
 * 
 * @property monitorTime Time interval between sensor readings in seconds (0.0 to 0.5)
 */
data class MonitorConfig(
    val monitorTime: Float
) {
    init {
        require(monitorTime >= MIN_MONITOR_TIME && monitorTime <= MAX_MONITOR_TIME) {
            "Monitor time must be between $MIN_MONITOR_TIME and $MAX_MONITOR_TIME seconds"
        }
    }

    /**
     * Convert monitor time to milliseconds for delay operations.
     */
    fun toMilliseconds(): Long = (monitorTime * 1000).toLong()

    companion object {
        const val MIN_MONITOR_TIME = 0.0f
        const val MAX_MONITOR_TIME = 0.5f
        const val DEFAULT_MONITOR_TIME = 0.25f
    }
}

