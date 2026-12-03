package com.krishna.kalam

import com.krishna.kalam.ui.ClockMove
import com.krishna.kalam.ui.Tab
import org.junit.Assert.*
import org.junit.Test

/** Design kalam-1.24.2.D1 (GC3): the Clocks tab moved to the Global Clock app. */
class ClocksMovedTest {
    @Test fun tabBarIsDayWeekMatch() = assertEquals(listOf(Tab.DAY, Tab.WEEK, Tab.MATCH), Tab.entries.toList())

    @Test fun noClocksTabRemains() = assertTrue(Tab.entries.none { it.name == "CLOCKS" })

    @Test fun backupFileNameIsTheOneGlobalClockExpects() = assertEquals("Kalam_clocks_backup.json", ClockMove.FILE_NAME)

    @Test fun captionPointsToGlobalClock() {
        assertTrue(ClockMove.CAPTION.contains("Global Clock"))
        assertTrue(ClockMove.CAPTION.contains("restore"))
    }
}
