package io.github.aimindseye.tenseven.spaces.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SetupFlowTest {
    @Test
    fun aNewPhoneGoesThroughEveryStepInOrder() {
        var step = SetupFlow.first(hasWorkSpace = false)
        val seen = mutableListOf(step)
        step = SetupFlow.next(step, hasWorkSpace = false)
        seen += step
        step = SetupFlow.next(step, hasWorkSpace = false)
        seen += step
        // Android's setup made the Work space.
        step = SetupFlow.next(step, hasWorkSpace = true)
        seen += step
        step = SetupFlow.next(step, hasWorkSpace = true)
        seen += step
        assertEquals(SetupStep.entries.toList(), seen)
        assertEquals(SetupStep.Done, SetupFlow.next(SetupStep.Done, hasWorkSpace = true))
    }

    @Test
    fun makingTheWorkSpaceCannotBeSkipped() {
        assertEquals(SetupStep.Make, SetupFlow.next(SetupStep.Make, hasWorkSpace = false))
        assertEquals(SetupStep.Make, SetupFlow.next(SetupStep.Look, hasWorkSpace = false))
    }

    @Test
    fun aPhoneThatAlreadyHasTheWorkSpaceStartsAtItsAppsAndNeverSeesMake() {
        assertEquals(SetupStep.Apps, SetupFlow.first(hasWorkSpace = true))
        assertEquals(SetupStep.Apps, SetupFlow.next(SetupStep.Look, hasWorkSpace = true))
        assertEquals(SetupStep.Look, SetupFlow.previous(SetupStep.Apps, hasWorkSpace = true))
    }

    @Test
    fun backWalksTheStepsAndLeavesFromTheFirst() {
        assertNull(SetupFlow.previous(SetupStep.Welcome, hasWorkSpace = false))
        assertEquals(SetupStep.Welcome, SetupFlow.previous(SetupStep.Look, hasWorkSpace = false))
        assertEquals(SetupStep.Look, SetupFlow.previous(SetupStep.Make, hasWorkSpace = false))
        assertEquals(SetupStep.Make, SetupFlow.previous(SetupStep.Apps, hasWorkSpace = false))
        assertEquals(SetupStep.Apps, SetupFlow.previous(SetupStep.Done, hasWorkSpace = true))
    }

    @Test
    fun stepsAreNumberedFromOneAndHaveTitles() {
        assertEquals(1, SetupFlow.number(SetupStep.Welcome))
        assertEquals(SetupFlow.count, SetupFlow.number(SetupStep.Done))
        SetupStep.entries.forEach { assertTrue(it.titleKey, it.titleKey in SpacesText.EN) }
    }
}
