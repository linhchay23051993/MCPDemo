package com.example.mcpdemo.home

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class HomeDashboardLogicTest {

    private val sampleActivities = listOf(
        HomeActivityItem(
            id = "1",
            title = "Cập nhật hồ sơ cá nhân",
            subtitle = "Tài khoản",
            timeLabel = "Vừa xong",
            status = ActivityStatus.COMPLETED
        ),
        HomeActivityItem(
            id = "2",
            title = "Xác thực bảo mật 2 lớp",
            subtitle = "Bảo mật",
            timeLabel = "Hôm nay, 14:20",
            status = ActivityStatus.IN_PROGRESS
        ),
        HomeActivityItem(
            id = "3",
            title = "Đồng bộ lịch làm việc",
            subtitle = "Lịch trình",
            timeLabel = "Hôm nay, 10:15",
            status = ActivityStatus.COMPLETED
        ),
        HomeActivityItem(
            id = "4",
            title = "Xem báo cáo tuần này",
            subtitle = "Báo cáo",
            timeLabel = "Hôm qua, 17:45",
            status = ActivityStatus.IN_PROGRESS
        )
    )

    @Test
    fun `greetingPeriodForHour returns correct period across all boundary hours`() {
        // Arrange & Act & Assert
        assertEquals(GreetingPeriod.EVENING, HomeDashboardLogic.greetingPeriodForHour(0))
        assertEquals(GreetingPeriod.EVENING, HomeDashboardLogic.greetingPeriodForHour(4))
        assertEquals(GreetingPeriod.MORNING, HomeDashboardLogic.greetingPeriodForHour(5))
        assertEquals(GreetingPeriod.MORNING, HomeDashboardLogic.greetingPeriodForHour(11))
        assertEquals(GreetingPeriod.AFTERNOON, HomeDashboardLogic.greetingPeriodForHour(12))
        assertEquals(GreetingPeriod.AFTERNOON, HomeDashboardLogic.greetingPeriodForHour(17))
        assertEquals(GreetingPeriod.EVENING, HomeDashboardLogic.greetingPeriodForHour(18))
        assertEquals(GreetingPeriod.EVENING, HomeDashboardLogic.greetingPeriodForHour(23))
        assertEquals(GreetingPeriod.MORNING, HomeDashboardLogic.greetingPeriodForHour(29))
        assertEquals(GreetingPeriod.EVENING, HomeDashboardLogic.greetingPeriodForHour(-1))
    }

    @Test
    fun `resolveDisplayName prefers trimmed explicit name and collapses inner whitespace`() {
        // Arrange
        val explicitName = "  Nguyễn   Văn   A  "
        val email = "fallback@example.com"

        // Act
        val result = HomeDashboardLogic.resolveDisplayName(explicitName, email)

        // Assert
        assertEquals("Nguyễn Văn A", result)
    }

    @Test
    fun `resolveDisplayName derives formatted name from email local part when explicit name is blank`() {
        // Arrange
        val email = "  nguyen.van_linh-dev@example.com  "

        // Act
        val result = HomeDashboardLogic.resolveDisplayName("   ", email)

        // Assert
        assertEquals("Nguyen Van Linh Dev", result)
    }

    @Test
    fun `resolveDisplayName returns fallback when both explicit name and email local part are blank or symbols`() {
        // Arrange & Act
        val blankResult = HomeDashboardLogic.resolveDisplayName(null, "   ")
        val symbolsResult = HomeDashboardLogic.resolveDisplayName("", "...@example.com")

        // Assert
        assertEquals("Người dùng", blankResult)
        assertEquals("Người dùng", symbolsResult)
    }

    @Test
    fun `resolveInitials extracts first and last initials for multi-word name and two chars for single word`() {
        // Arrange & Act & Assert
        assertEquals("NA", HomeDashboardLogic.resolveInitials("Nguyễn Văn A"))
        assertEquals("LI", HomeDashboardLogic.resolveInitials("linh"))
        assertEquals("A", HomeDashboardLogic.resolveInitials("a"))
        assertEquals("U", HomeDashboardLogic.resolveInitials("   "))
    }

    @Test
    fun `buildUserProfile composes sanitized profile from email and rememberMe flag`() {
        // Arrange
        val email = "  linh.nguyen@example.com  "

        // Act
        val profile = HomeDashboardLogic.buildUserProfile(
            explicitName = null,
            email = email,
            rememberMe = true
        )

        // Assert
        assertEquals("Linh Nguyen", profile.displayName)
        assertEquals("linh.nguyen@example.com", profile.email)
        assertEquals("LN", profile.initials)
        assertTrue(profile.rememberMe)
    }

    @Test
    fun `calculateSummary counts total completed and in-progress items accurately`() {
        // Arrange & Act
        val summary = HomeDashboardLogic.calculateSummary(sampleActivities)
        val emptySummary = HomeDashboardLogic.calculateSummary(emptyList())

        // Assert
        assertEquals(HomeSummary(totalCount = 4, completedCount = 2, inProgressCount = 2), summary)
        assertEquals(HomeSummary(totalCount = 0, completedCount = 0, inProgressCount = 0), emptySummary)
    }

    @Test
    fun `filterActivities filters by status and case-insensitive keyword on title and subtitle`() {
        // Arrange & Act
        val allItems = HomeDashboardLogic.filterActivities(sampleActivities, "", ActivityFilter.ALL)
        val completedItems = HomeDashboardLogic.filterActivities(sampleActivities, "", ActivityFilter.COMPLETED)
        val inProgressItems = HomeDashboardLogic.filterActivities(sampleActivities, "", ActivityFilter.IN_PROGRESS)
        val byTitle = HomeDashboardLogic.filterActivities(sampleActivities, "  BẢO MẬT ", ActivityFilter.ALL)
        val bySubtitle = HomeDashboardLogic.filterActivities(sampleActivities, "lịch trình", ActivityFilter.COMPLETED)
        val mismatchedCombined = HomeDashboardLogic.filterActivities(sampleActivities, "bảo mật", ActivityFilter.COMPLETED)

        // Assert
        assertEquals(4, allItems.size)
        assertEquals(listOf("1", "3"), completedItems.map { it.id })
        assertEquals(listOf("2", "4"), inProgressItems.map { it.id })
        assertEquals(listOf("2"), byTitle.map { it.id })
        assertEquals(listOf("3"), bySubtitle.map { it.id })
        assertTrue(mismatchedCombined.isEmpty())
    }
}
