package shop.terramoor.github.io.settings

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import io.github.suqi8.coui.kmp.basic.CardListGroup
import io.github.suqi8.coui.kmp.basic.CardListGroupScope
import io.github.suqi8.coui.kmp.basic.ExpandableGroupContent

internal class PreferenceRowsScope : CardListGroupScope {
    private data class IndexKey(val index: Int)

    internal class Row(
        val key: Any,
        val showDivider: Boolean,
        val content: @Composable () -> Unit,
        val expanded: Boolean? = null,
    )

    internal val rows = mutableListOf<Row>()

    override fun item(key: Any?, showDivider: Boolean, content: @Composable () -> Unit) {
        rows += Row(key ?: IndexKey(rows.size), showDivider, content)
    }

    fun expandableRow(
        key: String,
        expanded: Boolean,
        showDivider: Boolean = false,
        content: @Composable () -> Unit,
    ) {
        rows += Row(key, showDivider, content, expanded)
    }

    fun animatedPreferenceRows(key: String, expanded: Boolean, content: PreferenceRowsScope.() -> Unit) {
        expandableRow(key, expanded) { PreferenceRows(content) }
    }
}

@Composable
internal fun PreferenceRows(content: PreferenceRowsScope.() -> Unit) {
    val rows = PreferenceRowsScope().apply(content).rows
    val visibleRows = mutableListOf<PreferenceRowsScope.Row>()
    for (row in rows) {
        val expanded = row.expanded
        if (expanded == null) {
            visibleRows += row
            continue
        }
        key(row.key) {
            var animateExpanded by remember { mutableStateOf(expanded) }
            var childrenComposed by remember { mutableStateOf(false) }
            // Mount a newly opened row before sending the expand request, so COUI animates from zero.
            SideEffect { animateExpanded = expanded }
            if (expanded || childrenComposed) {
                visibleRows += PreferenceRowsScope.Row(row.key, row.showDivider, content = {
                    ExpandableGroupContent(expanded = animateExpanded) {
                        // COUI disposes the children when the collapse animation reaches zero.
                        DisposableEffect(Unit) {
                            childrenComposed = true
                            onDispose { childrenComposed = false }
                        }
                        row.content()
                    }
                })
            }
        }
    }
    CardListGroup {
        visibleRows.forEach { row -> item(row.key, row.showDivider, row.content) }
    }
}
