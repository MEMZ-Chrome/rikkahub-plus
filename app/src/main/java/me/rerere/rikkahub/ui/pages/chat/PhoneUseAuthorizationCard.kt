package me.rerere.rikkahub.ui.pages.chat

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.compose.currentStateAsState
import kotlinx.coroutines.launch
import me.rerere.hugeicons.HugeIcons
import me.rerere.hugeicons.stroke.Cancel01
import me.rerere.hugeicons.stroke.Tap01
import me.rerere.rikkahub.R
import me.rerere.rikkahub.data.datastore.Settings
import me.rerere.rikkahub.phoneuse.PhoneUseBackend
import me.rerere.rikkahub.phoneuse.PhoneUseManager
import me.rerere.rikkahub.phoneuse.SHIZUKU_REQUEST_CODE
import me.rerere.rikkahub.phoneuse.ShizukuShell
import me.rerere.rikkahub.phoneuse.isPhoneUseCheckedInSystem
import me.rerere.rikkahub.phoneuse.isShizukuInstalled
import me.rerere.rikkahub.phoneuse.openShizukuApp
import me.rerere.rikkahub.phoneuse.openShizukuDownloadPage
import me.rerere.rikkahub.ui.context.LocalToaster
import me.rerere.rikkahub.ui.pages.assistant.detail.PhoneUseBackendSheet
import me.rerere.rikkahub.utils.openAccessibilitySettings
import me.rerere.ui.toast.ToastType
import org.koin.compose.koinInject
import rikka.shizuku.Shizuku

/**
 * Phone Use 未授权时显示在最后一条消息下方的引导卡片（样式参考快速入门卡片）。
 * 提供「更改授权方式」和「前往授权」两个按钮，授权完成返回应用后自动检测并通知模型继续。
 */
@Composable
internal fun PhoneUseAuthorizationCard(
    toolCallId: String,
    settings: Settings,
    onSelectBackend: (PhoneUseBackend) -> Unit,
    onAuthorized: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    phoneUseManager: PhoneUseManager = koinInject(),
) {
    val context = LocalContext.current
    val toaster = LocalToaster.current
    val scope = rememberCoroutineScope()
    val phoneUseControllers by phoneUseManager.controllers.collectAsStateWithLifecycle()
    val phoneUseBackend = settings.phoneUseBackend

    var showBackendSheet by remember { mutableStateOf(false) }
    var phoneUseCheckedInSystem by remember { mutableStateOf(isPhoneUseCheckedInSystem(context)) }
    var shizukuInstalled by remember { mutableStateOf(context.isShizukuInstalled()) }
    var shizukuRunning by remember { mutableStateOf(ShizukuShell.isRunning()) }

    // 只有真正见过「未授权」状态并在当前会话等待授权时，回到前台检测到已授权才自动续跑，
    // 避免重新打开旧会话（且此时恰好已授权）时在用户未操作的情况下意外启动手机操作。
    var hasAwaitedAuthorization by rememberSaveable(toolCallId) { mutableStateOf(false) }
    var resumedSent by rememberSaveable(toolCallId) { mutableStateOf(false) }

    val lifecycleState by LocalLifecycleOwner.current.lifecycle.currentStateAsState()
    val isResumed = lifecycleState.isAtLeast(Lifecycle.State.RESUMED)

    // 从系统设置或 Shizuku 返回应用时刷新各方式状态
    LifecycleResumeEffect(toolCallId) {
        phoneUseCheckedInSystem = isPhoneUseCheckedInSystem(context)
        shizukuInstalled = context.isShizukuInstalled()
        shizukuRunning = ShizukuShell.isRunning()
        scope.launch { phoneUseManager.refreshShells() }
        onPauseOrDispose {}
    }

    // 监听 Shizuku 授权弹窗结果与服务启动/断开事件
    DisposableEffect(toolCallId) {
        val permissionListener = Shizuku.OnRequestPermissionResultListener { requestCode, _ ->
            if (requestCode == SHIZUKU_REQUEST_CODE) {
                shizukuRunning = ShizukuShell.isRunning()
                scope.launch { phoneUseManager.refreshShells() }
            }
        }
        val binderReceivedListener = Shizuku.OnBinderReceivedListener {
            shizukuRunning = ShizukuShell.isRunning()
            scope.launch { phoneUseManager.refreshShells() }
        }
        val binderDeadListener = Shizuku.OnBinderDeadListener {
            shizukuRunning = false
            scope.launch { phoneUseManager.refreshShells() }
        }
        Shizuku.addRequestPermissionResultListener(permissionListener)
        Shizuku.addBinderReceivedListener(binderReceivedListener)
        Shizuku.addBinderDeadListener(binderDeadListener)
        onDispose {
            Shizuku.removeRequestPermissionResultListener(permissionListener)
            Shizuku.removeBinderReceivedListener(binderReceivedListener)
            Shizuku.removeBinderDeadListener(binderDeadListener)
        }
    }

    val isBackendReady = remember(phoneUseControllers, phoneUseBackend, shizukuRunning) {
        phoneUseManager.isBackendReady(phoneUseBackend)
    }
    val accessibilityStopped = !phoneUseControllers.containsKey(PhoneUseBackend.ACCESSIBILITY) && phoneUseCheckedInSystem

    LaunchedEffect(toolCallId, isBackendReady) {
        if (!isBackendReady) {
            hasAwaitedAuthorization = true
        }
    }

    // 授权后回到应用前台自动检测并通知模型继续
    LaunchedEffect(toolCallId, isResumed, isBackendReady, hasAwaitedAuthorization, resumedSent) {
        if (isResumed && isBackendReady && hasAwaitedAuthorization && !resumedSent) {
            resumedSent = true
            onAuthorized()
        }
    }

    val enableServiceText = stringResource(R.string.assistant_page_local_tools_phone_use_enable_service)
    val restartServiceText = stringResource(R.string.assistant_page_local_tools_phone_use_restart_service)
    val backendNotReadyText = stringResource(R.string.assistant_page_local_tools_phone_use_backend_not_ready_toast)
    val openShizukuToastText = stringResource(R.string.phone_use_auth_card_open_shizuku_toast)

    fun openAccessibilityAuth() {
        toaster.show(
            message = if (accessibilityStopped) restartServiceText else enableServiceText,
            type = ToastType.Warning,
        )
        context.openAccessibilitySettings()
    }

    fun openShizukuAuth() {
        val installed = context.isShizukuInstalled()
        shizukuInstalled = installed
        if (!installed) {
            context.openShizukuDownloadPage()
            return
        }
        val running = ShizukuShell.isRunning()
        shizukuRunning = running
        if (running) {
            val requested = runCatching { Shizuku.requestPermission(SHIZUKU_REQUEST_CODE) }.isSuccess
            if (requested) return
        }
        if (context.openShizukuApp()) {
            toaster.show(message = openShizukuToastText, type = ToastType.Warning)
        } else {
            toaster.show(message = backendNotReadyText, type = ToastType.Warning)
        }
    }

    fun requestRootAuth() {
        scope.launch {
            val updated = phoneUseManager.refreshShells(force = true)
            if (!updated.containsKey(PhoneUseBackend.ROOT)) {
                toaster.show(message = backendNotReadyText, type = ToastType.Warning)
            }
        }
    }

    fun triggerAuthorize(backend: PhoneUseBackend) {
        when (backend) {
            PhoneUseBackend.ACCESSIBILITY -> openAccessibilityAuth()
            PhoneUseBackend.SHIZUKU -> openShizukuAuth()
            PhoneUseBackend.ROOT -> requestRootAuth()
        }
    }

    val backendLabel = stringResource(
        when (phoneUseBackend) {
            PhoneUseBackend.ACCESSIBILITY -> R.string.assistant_page_local_tools_phone_use_backend_accessibility
            PhoneUseBackend.SHIZUKU -> R.string.assistant_page_local_tools_phone_use_backend_shizuku
            PhoneUseBackend.ROOT -> R.string.assistant_page_local_tools_phone_use_backend_root
        }
    )

    val title = stringResource(
        if (isBackendReady) R.string.phone_use_auth_card_ready_title else R.string.phone_use_auth_card_title
    )
    val description = when {
        isBackendReady -> stringResource(R.string.phone_use_auth_card_desc_ready, backendLabel)
        phoneUseBackend == PhoneUseBackend.ACCESSIBILITY && accessibilityStopped ->
            stringResource(R.string.phone_use_auth_card_desc_accessibility_stopped)

        phoneUseBackend == PhoneUseBackend.ACCESSIBILITY ->
            stringResource(R.string.phone_use_auth_card_desc_accessibility)

        phoneUseBackend == PhoneUseBackend.SHIZUKU && !shizukuInstalled ->
            stringResource(R.string.phone_use_auth_card_desc_shizuku_not_installed)

        phoneUseBackend == PhoneUseBackend.SHIZUKU && !shizukuRunning ->
            stringResource(R.string.phone_use_auth_card_desc_shizuku_not_running)

        phoneUseBackend == PhoneUseBackend.SHIZUKU ->
            stringResource(R.string.phone_use_auth_card_desc_shizuku)

        else ->
            stringResource(R.string.phone_use_auth_card_desc_root)
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .background(MaterialTheme.colorScheme.primary, MaterialShapes.Cookie9Sided.toShape()),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = HugeIcons.Tap01,
                        contentDescription = null,
                        modifier = Modifier.size(28.dp),
                        tint = MaterialTheme.colorScheme.onPrimary,
                    )
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(text = title, style = MaterialTheme.typography.titleLargeEmphasized)
                    Text(text = description, style = MaterialTheme.typography.bodyMedium)
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .align(Alignment.Top)
                        .size(32.dp),
                ) {
                    Icon(
                        imageVector = HugeIcons.Cancel01,
                        contentDescription = stringResource(R.string.cancel),
                        modifier = Modifier.size(18.dp),
                        tint = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f),
                    )
                }
            }

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = {
                        shizukuInstalled = context.isShizukuInstalled()
                        shizukuRunning = ShizukuShell.isRunning()
                        phoneUseCheckedInSystem = isPhoneUseCheckedInSystem(context)
                        scope.launch { phoneUseManager.refreshShells() }
                        showBackendSheet = true
                    },
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    ),
                    border = BorderStroke(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.35f),
                    ),
                ) {
                    Text(stringResource(R.string.phone_use_auth_card_change_method))
                }
                Button(
                    onClick = {
                        if (isBackendReady) {
                            if (!resumedSent) {
                                resumedSent = true
                                onAuthorized()
                            }
                        } else {
                            triggerAuthorize(phoneUseBackend)
                        }
                    },
                ) {
                    Text(
                        stringResource(
                            if (isBackendReady) {
                                R.string.phone_use_auth_card_continue
                            } else {
                                R.string.phone_use_auth_card_go_authorize
                            }
                        )
                    )
                }
            }
        }
    }

    if (showBackendSheet) {
        PhoneUseBackendSheet(
            selected = phoneUseBackend,
            controllers = phoneUseControllers,
            shizukuInstalled = shizukuInstalled,
            accessibilityStopped = accessibilityStopped,
            onSelect = { backend ->
                showBackendSheet = false
                onSelectBackend(backend)
                scope.launch { phoneUseManager.refreshShells() }
            },
            onOpenAccessibility = {
                showBackendSheet = false
                openAccessibilityAuth()
            },
            onAuthorizeShizuku = {
                showBackendSheet = false
                openShizukuAuth()
            },
            onInstallShizuku = {
                showBackendSheet = false
                context.openShizukuDownloadPage()
            },
            onRecheck = {
                showBackendSheet = false
                requestRootAuth()
            },
            onDismiss = { showBackendSheet = false },
        )
    }
}
