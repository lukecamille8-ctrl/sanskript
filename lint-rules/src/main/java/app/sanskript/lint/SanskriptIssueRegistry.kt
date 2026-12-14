package app.sanskript.lint

import com.android.tools.lint.client.api.IssueRegistry
import com.android.tools.lint.detector.api.CURRENT_API
import com.android.tools.lint.detector.api.Issue

class SanskriptIssueRegistry : IssueRegistry() {

    override val issues: List<Issue>
        get() = listOf(
            NoHardcodedColorOrDpDetector.ISSUE,
            NoContentInLogsDetector.ISSUE
        )

    override val api: Int
        get() = CURRENT_API

    override val minApi: Int
        get() = 10
}
