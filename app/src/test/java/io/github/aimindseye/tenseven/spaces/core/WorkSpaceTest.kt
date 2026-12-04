package io.github.aimindseye.tenseven.spaces.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WorkSpaceTest {
    @Test
    fun stateFollowsTheWorkSpaceThenWhetherAndroidAllowsOne() {
        assertEquals(SpaceState.Paused, WorkSpace.state(hasWorkSpace = true, paused = true, allowed = false))
        assertEquals(SpaceState.On, WorkSpace.state(hasWorkSpace = true, paused = false, allowed = false))
        assertEquals(SpaceState.None, WorkSpace.state(hasWorkSpace = false, paused = false, allowed = true))
        assertEquals(SpaceState.NotAllowed, WorkSpace.state(hasWorkSpace = false, paused = false, allowed = false))
        SpaceState.entries.forEach { assertTrue(it.name, WorkSpace.detailKey(it) in SpacesText.EN) }
    }

    @Test
    fun onlyPackageNamesAreAcceptedFromAnotherProfile() {
        assertTrue(WorkSpace.isPackageName("com.slack"))
        assertTrue(WorkSpace.isPackageName("io.github.aimindseye.tenseven.keyboard"))
        assertFalse(WorkSpace.isPackageName(null))
        assertFalse(WorkSpace.isPackageName("slack"))
        assertFalse(WorkSpace.isPackageName("com.slack/.Main"))
        assertFalse(WorkSpace.isPackageName("com..slack"))
        assertFalse(WorkSpace.isPackageName("a." + "b".repeat(300)))
    }

    @Test
    fun theCallersLabelIsShortAndNeverEmpty() {
        assertEquals("com.slack", WorkSpace.shownLabel("  ", "com.slack"))
        assertEquals("com.slack", WorkSpace.shownLabel(null, "com.slack"))
        assertEquals(80, WorkSpace.shownLabel("x".repeat(200), "com.slack").length)
        assertEquals("Slack", WorkSpace.shownLabel(" Slack ", "com.slack"))
    }

    @Test
    fun addableLeavesOutItselfAndAppsAlreadyInWorkSortedByName() {
        val own = "io.github.aimindseye.tenseven.spaces"
        val apps =
            listOf(
                AppChoice("com.zoom", "zoom"),
                AppChoice(own, "TenSeven Spaces"),
                AppChoice("com.slack", "Slack"),
                AppChoice("com.slack", "Slack"),
                AppChoice("com.mail", "Mail"),
                AppChoice("com.teams", "Teams"),
            )
        val shown = WorkSpace.addable(apps, own, setOf("com.teams"))
        assertEquals(listOf("Mail", "Slack", "zoom"), shown.map { it.label })
    }

    @Test
    fun suggestedWorkAppsComeFirstInTheirOwnOrder() {
        val apps =
            listOf(
                AppChoice("com.atlassian.android.jira.core", "Jira"),
                AppChoice("com.google.android.contacts", "Contacts"),
                AppChoice("com.google.android.calendar", "Calendar"),
                AppChoice("com.android.chrome", "Chrome"),
            )
        val shown = WorkSpace.addable(apps, "io.github.aimindseye.tenseven.spaces", emptySet())
        assertEquals(listOf("Calendar", "Contacts", "Chrome", "Jira"), shown.map { it.label })
    }

    @Test
    fun playStoreAndGmailAreTurnedOnInWorkAndAreNotOfferedAgainOnceThere() {
        assertEquals(listOf("com.android.vending", "com.google.android.gm"), WorkSpace.DEFAULT_WORK_APPS)
        WorkSpace.DEFAULT_WORK_APPS.forEach { assertTrue(it, WorkSpace.isPackageName(it)) }
        val apps = listOf(AppChoice("com.google.android.gm", "Gmail"), AppChoice("com.android.vending", "Play Store"))
        assertTrue(
            WorkSpace
                .addable(
                    apps,
                    "io.github.aimindseye.tenseven.spaces",
                    WorkSpace.DEFAULT_WORK_APPS.toSet(),
                ).isEmpty(),
        )
    }

    @Test
    fun moveStaysOnTheList() {
        assertEquals(0, WorkSpace.move(0, -1, 3))
        assertEquals(2, WorkSpace.move(2, 1, 3))
        assertEquals(1, WorkSpace.move(0, 1, 3))
        assertEquals(0, WorkSpace.move(5, 1, 0))
    }

    @Test
    fun everyOptionHasItsLineAndStartsAllowed() {
        WorkOption.entries.forEach { assertTrue(it.key, it.key in SpacesText.EN) }
        assertEquals("allowed", WorkSpace.optionValueKey(blocked = false))
        assertEquals("blocked", WorkSpace.optionValueKey(blocked = true))
        assertEquals(3, WorkOption.entries.size)
    }

    @Test
    fun actionsAndExtrasAreTheAppsOwn() {
        listOf(
            WorkSpace.ACTION_ADD_APP,
            WorkSpace.ACTION_REMOVE,
            WorkSpace.ACTION_OPTIONS,
            WorkSpace.EXTRA_PACKAGE,
            WorkSpace.EXTRA_LABEL,
            WorkSpace.EXTRA_APPEARANCE,
        ).forEach { assertTrue(it, it.startsWith("io.github.aimindseye.tenseven.spaces.")) }
    }
}
