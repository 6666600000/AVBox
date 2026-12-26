package com.github.avbox.osc.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.github.avbox.osc.ui.md3.Md3Icons
import com.github.avbox.osc.ui.md3.rememberSymbolPainter

/**
 * 设置/弹窗/三态纯规范官方组件隔离文件（批 5，屏
 * 02/03/04/20/21/26）：MaterialShapes 异形徽标
 * （空态 Arch、错误/对话框 Cookie9Sided、状态卡
 * Cookie9Sided）的实验 API 只在本文件 OptIn。
 * 签名按 material3 1.5.0 缓存 AAR 核对
 * （MaterialShapes.Arch/Cookie9Sided + toShape()）。
 * 颜色只读 MaterialTheme 角色，形态走官方形状库。
 */

/**
 * 设置主页状态卡（屏 20）：primaryContainer 大容器
 * extraLarge 28、内距 20，dns Cookie 徽标 56 primary
 * 实底 + onPrimary 字形，标题/摘要 + chevron。
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SettingsStatusCard(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    // 摘要后缀（第32条同步时间）：与 subtitle 同行，
    // subtitle 限宽省略、后缀完整可见不被长名截掉。
    subtitleSuffix: String? = null,
    onClick: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.extraLarge)
            .background(scheme.primaryContainer)
            .clickable(onClick = onClick)
            .padding(20.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(MaterialShapes.Cookie9Sided.toShape())
                .background(scheme.primary),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = rememberSymbolPainter(Md3Icons.Symbol.Wlan),
                contentDescription = null,
                tint = scheme.onPrimary,
                modifier = Modifier.size(30.dp),
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLargeEmphasized,
                color = scheme.onPrimaryContainer,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = scheme.onPrimaryContainer,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                )
                if (subtitleSuffix != null) {
                    Text(
                        text = subtitleSuffix,
                        style = MaterialTheme.typography.bodyMedium,
                        color = scheme.onPrimaryContainer,
                        maxLines = 1,
                    )
                }
            }
        }
        Icon(
            painter = rememberSymbolPainter(Md3Icons.Symbol.ChevronForward),
            contentDescription = null,
            tint = scheme.onPrimaryContainer,
            modifier = Modifier.size(24.dp),
        )
    }
}

/**
 * 设置连接按钮组行（屏 21 bgroup）：组内标签 +
 * 官方 ButtonGroup 连接组全宽（ConnectedSegmentGroup
 * 复用批 4 真源），短选项（≤3）用连接组、长列表
 * 仍菜单行。
 */
@Composable
fun SettingsConnectedGroupRow(
    title: String,
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    enabled: Boolean = true,
) {
    val scheme = MaterialTheme.colorScheme
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLargeEmphasized,
            color = if (enabled) {
                scheme.onSurface
            } else {
                scheme.onSurface.copy(alpha = 0.38f)
            },
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        if (subtitle != null) {
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = scheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.height(10.dp))
        ConnectedSegmentGroup(
            options = options.map { ConnectedSegmentOption(it) },
            selectedIndex = selectedIndex,
            onSelect = { if (enabled) onSelect(it) },
        )
    }
}
