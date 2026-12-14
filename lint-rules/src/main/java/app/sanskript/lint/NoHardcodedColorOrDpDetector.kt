package app.sanskript.lint

import com.android.tools.lint.client.api.UElementHandler
import com.android.tools.lint.detector.api.Category
import com.android.tools.lint.detector.api.Detector
import com.android.tools.lint.detector.api.Implementation
import com.android.tools.lint.detector.api.Issue
import com.android.tools.lint.detector.api.JavaContext
import com.android.tools.lint.detector.api.Scope
import com.android.tools.lint.detector.api.Severity
import com.android.tools.lint.detector.api.SourceCodeScanner
import org.jetbrains.uast.UCallExpression
import org.jetbrains.uast.ULiteralExpression
import org.jetbrains.uast.UQualifiedReferenceExpression

class NoHardcodedColorOrDpDetector : Detector(), SourceCodeScanner {

    companion object {
        val ISSUE = Issue.create(
            id = "NoHardcodedColorOrDp",
            briefDescription = "Forbidden hard-coded color or dp in UI code",
            explanation = "All UI elements must read colors and dimensions from ThemeTokens. Hard-coded color literals (#HEX, Color(...)) or hard-coded dp values are strictly forbidden in UI code.",
            category = Category.CORRECTNESS,
            priority = 8,
            severity = Severity.ERROR,
            implementation = Implementation(
                NoHardcodedColorOrDpDetector::class.java,
                Scope.JAVA_FILE_SCOPE
            )
        )

        private val COLOR_HEX_REGEX = Regex("#([0-9A-Fa-f]{6}|[0-9A-Fa-f]{8})")
    }

    override fun getApplicableUastTypes() = listOf(
        ULiteralExpression::class.java,
        UCallExpression::class.java,
        UQualifiedReferenceExpression::class.java
    )

    override fun createUastHandler(context: JavaContext): UElementHandler {
        val filePath = context.file.path.replace('\\', '/')
        if (filePath.contains("/theme/") || filePath.contains("/Theme")) {
            return UElementHandler.NONE
        }

        return object : UElementHandler() {
            override fun visitLiteralExpression(node: ULiteralExpression) {
                val value = node.value as? String ?: return
                if (COLOR_HEX_REGEX.containsMatchIn(value)) {
                    context.report(
                        ISSUE,
                        node,
                        context.getLocation(node),
                        "Hard-coded color hex '$value' is forbidden in UI code. Use ThemeTokens instead."
                    )
                }
            }

            override fun visitCallExpression(node: UCallExpression) {
                val methodName = node.methodName ?: return
                if (methodName == "Color" || methodName == "parseColor") {
                    context.report(
                        ISSUE,
                        node,
                        context.getLocation(node),
                        "Hard-coded color call '$methodName' is forbidden in UI code. Use ThemeTokens instead."
                    )
                }
            }

            override fun visitQualifiedReferenceExpression(node: UQualifiedReferenceExpression) {
                val selectorName = node.selector.asRenderString()
                if (selectorName.endsWith(".dp") || selectorName == "dp") {
                    context.report(
                        ISSUE,
                        node,
                        context.getLocation(node),
                        "Hard-coded dp value '$selectorName' is forbidden in UI code. Use ThemeTokens instead."
                    )
                }
            }
        }
    }
}
