package app.sanskript.lint

import com.android.tools.lint.client.api.LintClient
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class SanskriptIssueRegistryTest {

    @Before
    fun setUp() {
        LintClient.clientName = LintClient.CLIENT_UNIT_TESTS
    }

    @Test
    fun issueRegistry_containsAllRules() {
        val registry = SanskriptIssueRegistry()
        val issues = registry.issues
        assertEquals(2, issues.size)
        assertTrue(issues.contains(NoHardcodedColorOrDpDetector.ISSUE))
        assertTrue(issues.contains(NoContentInLogsDetector.ISSUE))
        assertEquals("NoHardcodedColorOrDp", NoHardcodedColorOrDpDetector.ISSUE.id)
        assertEquals("NoContentInLogs", NoContentInLogsDetector.ISSUE.id)
    }
}
