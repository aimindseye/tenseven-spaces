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
        assertEquals(SetupStep.entries.toList(), seen)
        assertEquals(SetupStep.Ready, SetupFlow.next(SetupStep.Ready, hasWorkSpace = true))
    }

    @Test
    fun makingTheWorkSpaceCannotBeSkipped() {
        assertEquals(SetupStep.Make, SetupFlow.next(SetupStep.Make, hasWorkSpace = false))
        assertEquals(SetupStep.Make, SetupFlow.next(SetupStep.Look, hasWorkSpace = false))
    }

    @Test
    fun aPhoneThatAlreadyHasTheWorkSpaceStartsAtReadyAndNeverSeesMake() {
        assertEquals(SetupStep.Ready, SetupFlow.first(hasWorkSpace = true))
        assertEquals(SetupStep.Ready, SetupFlow.next(SetupStep.Look, hasWorkSpace = true))
        assertEquals(SetupStep.Look, SetupFlow.previous(SetupStep.Ready, hasWorkSpace = true))
    }

    @Test
    fun backWalksTheStepsAndLeavesFromTheFirst() {
        assertNull(SetupFlow.previous(SetupStep.Welcome, hasWorkSpace = false))
        assertEquals(SetupStep.Welcome, SetupFlow.previous(SetupStep.Look, hasWorkSpace = false))
        assertEquals(SetupStep.Look, SetupFlow.previous(SetupStep.Make, hasWorkSpace = false))
        assertEquals(SetupStep.Make, SetupFlow.previous(SetupStep.Ready, hasWorkSpace = false))
    }

    @Test
    fun fourStepsNumberedFromOneWithTitles() {
        assertEquals(4, SetupFlow.count)
        assertEquals(1, SetupFlow.number(SetupStep.Welcome))
        assertEquals(SetupFlow.count, SetupFlow.number(SetupStep.Ready))
        SetupStep.entries.forEach { assertTrue(it.titleKey, it.titleKey in SpacesText.EN) }
    }
}
