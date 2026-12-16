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
        assertEquals(4, WorkOption.entries.size)
    }

    @Test
    fun connectedAppsMeansEveryWorkAppWithTenSevensOwnAlwaysIn() {
        val list = ConnectedApps.allowedList(setOf("com.slack"))
        assertTrue("com.slack" in list)
        assertTrue(list.containsAll(ConnectedApps.TENSEVEN))
        assertFalse(ConnectedApps.isBlocked(list))
        assertTrue(ConnectedApps.isBlocked(emptySet()))
        assertTrue(ConnectedApps.isBlocked(null))
        assertTrue(ConnectedApps.isBlocked(setOf("com.slack")))
    }

    @Test
    fun tickingTwiceUnticks() {
        val once = WorkSpace.toggle(emptySet(), "com.slack")
        assertEquals(setOf("com.slack"), once)
        assertEquals(setOf("com.slack", "com.zoom"), WorkSpace.toggle(once, "com.zoom"))
        assertTrue(WorkSpace.toggle(once, "com.slack").isEmpty())
    }

    @Test
    fun theWorkCopyOpensOnAddingAppsOnlyWhenThePersonalSideOpenedIt() {
        val own = "io.github.aimindseye.tenseven.spaces"
        assertTrue(WorkSpace.opensOnAdd(own, own))
        assertFalse(WorkSpace.opensOnAdd("com.android.launcher3", own))
        assertFalse(WorkSpace.opensOnAdd(null, own))
    }

    @Test
    fun suggestedAppsAreMarked() {
        assertTrue(WorkSpace.isSuggested("com.google.android.calendar"))
        assertFalse(WorkSpace.isSuggested("com.android.chrome"))
    }

    @Test
    fun onlyTheAppsAndroidAddedOnItsOwnAreHidden() {
        val own = "io.github.aimindseye.tenseven.spaces"
        val inWork =
            setOf(
                "com.android.vending",
                "com.google.android.gm",
                own,
                "com.android.contacts",
                "com.google.android.documentsui",
            )
        assertEquals(
            setOf("com.android.contacts", "com.google.android.documentsui"),
            WorkSpace.extrasToHide(inWork, own),
        )
        assertTrue(WorkSpace.extrasToHide(setOf(own, "com.android.vending"), own).isEmpty())
    }

    @Test
    fun thePersonalSidesAnswerIsCheckedBeforeItIsShown() {
        val apps =
            PersonalAnswer.read(
                arrayListOf("io.github.aimindseye.tenseven.terminal", "not a package", "com.slack"),
                arrayListOf(" TenSeven Terminal ", "x", " "),
                booleanArrayOf(false, false, true),
                arrayListOf("/data/app/t/base.apk\n/data/app/t/split_x.apk\n../etc/passwd", "", ""),
            )
        assertEquals(
            listOf(
                AppChoice(
                    "io.github.aimindseye.tenseven.terminal",
                    "TenSeven Terminal",
                    fromPlay = false,
                    apks = listOf("/data/app/t/base.apk", "/data/app/t/split_x.apk"),
                ),
                AppChoice("com.slack", "com.slack", fromPlay = true),
            ),
            apps,
        )
        assertTrue(
            PersonalAnswer
                .read(
                    arrayListOf("com.slack"),
                    arrayListOf(),
                    booleanArrayOf(true),
                    arrayListOf(""),
                ).isEmpty(),
        )
        assertTrue(PersonalAnswer.read(null, null, null, null).isEmpty())
    }

    @Test
    fun anAppGetsIntoWorkTheBestWayItCan() {
        val play = AppChoice("com.slack", "Slack", fromPlay = true, apks = listOf("/data/app/s/base.apk"))
        val file =
            AppChoice("io.github.aimindseye.tenseven.terminal", "Terminal", apks = listOf("/data/app/t/base.apk"))
        val none = AppChoice("com.example", "Example")
        assertEquals(AddResult.Added, WorkSpace.route(play, turnedOn = true))
        assertEquals(AddResult.OnPlay, WorkSpace.route(play, turnedOn = false))
        assertEquals(AddResult.Confirming, WorkSpace.route(file, turnedOn = false))
        assertEquals(AddResult.Failed, WorkSpace.route(none, turnedOn = false))
    }

    @Test
    fun apkPathsAreJoinedOnePerLine() {
        assertEquals("/a/base.apk\n/a/split.apk", PersonalAnswer.joinApks(listOf("/a/base.apk", "/a/split.apk")))
        assertEquals("", PersonalAnswer.joinApks(emptyList()))
    }
}
