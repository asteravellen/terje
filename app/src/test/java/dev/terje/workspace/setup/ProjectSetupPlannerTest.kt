package dev.terje.workspace.setup

import dev.terje.core.model.ProjectStack
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ProjectSetupPlannerTest {
    @Test fun nodePlanBindsDevServerToLoopback() {
        val plan = ProjectSetupPlanner().plan(ProjectStack.NODE)
        assertEquals(listOf("nodejs", "npm"), plan.packageNames)
        assertTrue(plan.runCommands.single().arguments.contains("127.0.0.1"))
    }

    @Test fun unknownStackDoesNotInventCommands() {
        val plan = ProjectSetupPlanner().plan(ProjectStack.UNKNOWN)
        assertTrue(plan.setupCommands.isEmpty())
        assertTrue(plan.runCommands.isEmpty())
    }
}
