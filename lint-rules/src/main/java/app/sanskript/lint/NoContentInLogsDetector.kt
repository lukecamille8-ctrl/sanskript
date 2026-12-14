package app.sanskript.lint

import com.android.tools.lint.detector.api.Category
import com.android.tools.lint.detector.api.Detector
import com.android.tools.lint.detector.api.Implementation
import com.android.tools.lint.detector.api.Issue
import com.android.tools.lint.detector.api.JavaContext
import com.android.tools.lint.detector.api.Scope
import com.android.tools.lint.detector.api.Severity
import com.android.tools.lint.detector.api.SourceCodeScanner
import com.intellij.psi.PsiMethod
import org.jetbrains.uast.UCallExpression

class NoContentInLogsDetector : Detector(), SourceCodeScanner {

    companion object {
        val ISSUE = Issue.create(
            id = "NoContentInLogs",
            briefDescription = "ER03: Forbidden logging of user text or sensitive content",
            explanation = "User text, clipboard data, InputConnection contents, DiscussionEvents, or encrypted fields must NEVER be logged. Logging sensitive parameters is an ER03 violation.",
            category = Category.SECURITY,
            priority = 10,
            severity = Severity.ERROR,
            implementation = Implementation(
                NoContentInLogsDetector::class.java,
                Scope.JAVA_FILE_SCOPE
            )
        )

        private val FORBIDDEN_CONTENT_TERMS = listOf(
            "inputconnection",
            "gettextbeforecursor",
            "gettextaftercursor",
            "selectedtext",
            "clip",
            "discussionevent",
            "payload",
            "password",
            "typedtext"
        )
    }

    override fun getApplicableMethodNames(): List<String> = listOf(
        "d", "i", "w", "e", "v", "println", "log"
    )

    override fun visitMethodCall(context: JavaContext, node: UCallExpression, method: PsiMethod) {
        val containingClass = method.containingClass?.qualifiedName ?: ""
        val isLoggingApi = containingClass.startsWith("android.util.Log") ||
                containingClass.startsWith("java.io.PrintStream") ||
                containingClass.startsWith("kotlin.io") ||
                node.methodName in listOf("d", "i", "w", "e", "v", "println")

        if (!isLoggingApi) return

        for (arg in node.valueArguments) {
            val argString = arg.asRenderString().lowercase()
            for (term in FORBIDDEN_CONTENT_TERMS) {
                if (argString.contains(term)) {
                    context.report(
                        ISSUE,
                        node,
                        context.getLocation(node),
                        "ER03 Violation: Logging user text or sensitive parameter containing '$term' is forbidden."
                    )
                    return
                }
            }
        }
    }
}
