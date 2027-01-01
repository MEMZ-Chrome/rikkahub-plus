package me.rerere.rikkahub.ui.pages.setting

import android.webkit.CookieManager
import me.rerere.hugeicons.HugeIcons
import me.rerere.hugeicons.stroke.ArrowLeft01
import me.rerere.hugeicons.stroke.BubbleChat
import me.rerere.hugeicons.stroke.Cancel01
import me.rerere.hugeicons.stroke.Login03
import me.rerere.hugeicons.stroke.Play
import me.rerere.hugeicons.stroke.Delete01
import me.rerere.hugeicons.stroke.Refresh01
import me.rerere.hugeicons.stroke.Tick02
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeFlexibleTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import me.rerere.rikkahub.R
import me.rerere.rikkahub.ui.components.nav.BackButton
import me.rerere.rikkahub.ui.components.richtext.CodeTextField
import me.rerere.rikkahub.ui.context.LocalNavController
import me.rerere.rikkahub.ui.theme.CustomColors
import me.rerere.rikkahub.ui.theme.JetbrainsMono
import me.rerere.rikkahub.utils.plus
import me.rerere.search.DeepSeekWebSearchService
import me.rerere.search.DoubaoSearchMode
import me.rerere.search.KimiSearchService
import me.rerere.search.SearchCommonOptions
import me.rerere.search.SearchResult
import me.rerere.search.SearchService
import me.rerere.search.SearchServiceOptions
import me.rerere.ui.components.FormItem
import me.rerere.ui.components.OutlinedNumberInput
import me.rerere.ui.webview.WebContent
import me.rerere.ui.webview.WebView
import me.rerere.ui.webview.WebViewState
import me.rerere.ui.webview.rememberWebViewState
import org.koin.androidx.compose.koinViewModel
import kotlin.uuid.Uuid

@Composable
fun SettingSearchDetailPage(
    serviceId: Uuid,
    vm: SettingVM = koinViewModel()
) {
    val settings by vm.settings.collectAsStateWithLifecycle()
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    val nav = LocalNavController.current

    val service = settings.searchServices.find { it.id == serviceId } ?: return
    val serviceIndex = settings.searchServices.indexOf(service)
    var options by remember(service) { mutableStateOf(service) }

    fun save(updated: SearchServiceOptions) {
        options = updated
        val newServices = settings.searchServices.toMutableList()
        newServices[serviceIndex] = updated
        vm.updateSettings { it.copy(searchServices = newServices) }
    }

    Scaffold(
        topBar = {
            LargeFlexibleTopAppBar(
                title = {
                    Text(options.displayName)
                },
                navigationIcon = {
                    BackButton()
                },
                actions = {
                    if (settings.searchServices.size > 1) {
                        IconButton(
                            onClick = {
                                val newServices = settings.searchServices.toMutableList()
                                newServices.removeAt(serviceIndex)
                                vm.updateSettings { it.copy(searchServices = newServices) }
                                nav.popBackStack()
                            }
                        ) {
                            Icon(
                                imageVector = HugeIcons.Delete01,
                                contentDescription = stringResource(R.string.delete)
                            )
                        }
                    }
                },
                scrollBehavior = scrollBehavior,
                colors = CustomColors.topBarColors
            )
        },
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = CustomColors.topBarColors.containerColor
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .imePadding(),
            contentPadding = padding + PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item("config") {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = CustomColors.listItemColors.containerColor
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .animateContentSize()
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.setting_page_search_config),
                            style = MaterialTheme.typography.titleMedium
                        )

                        SearchServiceOptionsEditor(
                            options = options,
                            onUpdateOptions = { save(it) }
                        )

                        ProvideTextStyle(MaterialTheme.typography.labelMedium) {
                            SearchService.getService(options).Description()
                        }
                    }
                }
            }

            item("test") {
                SearchTestSection(
                    options = options,
                    commonOptions = settings.searchCommonOptions
                )
            }
        }
    }
}

@Suppress("UNCHECKED_CAST")
@Composable
private fun SearchServiceOptionsEditor(
    options: SearchServiceOptions,
    onUpdateOptions: (SearchServiceOptions) -> Unit
) {
    when (options) {
        is SearchServiceOptions.TavilyOptions -> {
            TavilyOptions(options) { onUpdateOptions(it) }
        }
        is SearchServiceOptions.ExaOptions -> {
            ExaOptions(options) { onUpdateOptions(it) }
        }
        is SearchServiceOptions.ZhipuOptions -> {
            ZhipuOptions(options) { onUpdateOptions(it) }
        }
        is SearchServiceOptions.DoubaoOptions -> {
            DoubaoOptions(options) { onUpdateOptions(it) }
        }
        is SearchServiceOptions.SearXNGOptions -> {
            SearXNGOptions(options) { onUpdateOptions(it) }
        }
        is SearchServiceOptions.LinkUpOptions -> {
            SearchLinkUpOptions(options) { onUpdateOptions(it) }
        }
        is SearchServiceOptions.BraveOptions -> {
            BraveOptions(options) { onUpdateOptions(it) }
        }
        is SearchServiceOptions.MetasoOptions -> {
            MetasoOptions(options) { onUpdateOptions(it) }
        }
        is SearchServiceOptions.OllamaOptions -> {
            OllamaOptions(options) { onUpdateOptions(it) }
        }
        is SearchServiceOptions.PerplexityOptions -> {
            PerplexityOptions(options) { onUpdateOptions(it) }
        }
        is SearchServiceOptions.BingLocalOptions -> {}
        is SearchServiceOptions.FirecrawlOptions -> {
            FirecrawlOptions(options) { onUpdateOptions(it) }
        }
        is SearchServiceOptions.JinaOptions -> {
            JinaOptions(options) { onUpdateOptions(it) }
        }
        is SearchServiceOptions.BochaOptions -> {
            BochaOptions(options) { onUpdateOptions(it) }
        }
        is SearchServiceOptions.RikkaHubOptions -> {
            RikkaHubOptions(options) { onUpdateOptions(it) }
        }
        is SearchServiceOptions.GrokOptions -> {
            GrokOptions(options) { onUpdateOptions(it) }
        }
        is SearchServiceOptions.TinyfishOptions -> {
            TinyfishOptions(options) { onUpdateOptions(it) }
        }
        is SearchServiceOptions.SerperOptions -> {
            SerperOptions(options) { onUpdateOptions(it) }
        }
        is SearchServiceOptions.DeepSeekOptions -> {
            DeepSeekOptions(options) { onUpdateOptions(it) }
        }
        is SearchServiceOptions.DeepSeekWebOptions -> {
            DeepSeekWebOptions(options) { onUpdateOptions(it) }
        }
        is SearchServiceOptions.KimiOptions -> {
            KimiOptions(options) { onUpdateOptions(it) }
        }
        is SearchServiceOptions.AnySearchOptions -> {
            AnySearchOptions(options) { onUpdateOptions(it) }
        }
        is SearchServiceOptions.CustomJsOptions -> {
            CustomJsOptions(options) { onUpdateOptions(it) }
        }
    }
}

@Composable
private fun SearchTestSection(
    options: SearchServiceOptions,
    commonOptions: SearchCommonOptions
) {
    var query by remember { mutableStateOf("") }
    var testing by remember { mutableStateOf(false) }
    var result by remember { mutableStateOf<Result<SearchResult>?>(null) }
    val scope = rememberCoroutineScope()

    Card(
        colors = CardDefaults.cardColors(
            containerColor = CustomColors.listItemColors.containerColor
        )
    ) {
        Column(
            modifier = Modifier
                .animateContentSize()
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = stringResource(R.string.setting_page_search_test),
                style = MaterialTheme.typography.titleMedium
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier.weight(1f),
                    placeholder = { Text(stringResource(R.string.setting_page_search_test_query_hint)) },
                    singleLine = true
                )

                IconButton(
                    onClick = {
                        if (query.isNotBlank() && !testing) {
                            testing = true
                            result = null
                            scope.launch {
                                val service = SearchService.getService(options)
                                val params = JsonObject(
                                    mapOf("query" to JsonPrimitive(query))
                                )
                                result = service.search(params, commonOptions, options)
                                testing = false
                            }
                        }
                    },
                    enabled = query.isNotBlank() && !testing
                ) {
                    if (testing) {
                        CircularProgressIndicator(
                            modifier = Modifier.padding(4.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(
                            imageVector = HugeIcons.Play,
                            contentDescription = stringResource(R.string.setting_page_search_test_run)
                        )
                    }
                }
            }

            result?.let { res ->
                res.onSuccess { searchResult ->
                    searchResult.answer?.let { answer ->
                        Text(
                            text = answer,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    searchResult.items.forEachIndexed { index, item ->
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                            )
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "${index + 1}. ${item.title}",
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Text(
                                    text = item.url,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = item.text.take(200),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
                res.onFailure { error ->
                    Text(
                        text = error.message ?: stringResource(R.string.search_detail_unknown_error),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

@Composable
internal fun TavilyOptions(
    options: SearchServiceOptions.TavilyOptions,
    onUpdateOptions: (SearchServiceOptions.TavilyOptions) -> Unit
) {
    FormItem(
        label = {
            Text(stringResource(R.string.search_detail_api_key))
        }
    ) {
        OutlinedTextField(
            value = options.apiKey,
            onValueChange = {
                onUpdateOptions(options.copy(apiKey = it))
            },
            modifier = Modifier.fillMaxWidth()
        )
    }

    FormItem(
        label = {
            Text(stringResource(R.string.search_detail_depth))
        }
    ) {
        val depthOptions = listOf("basic", "advanced")
        SingleChoiceSegmentedButtonRow(
            modifier = Modifier.fillMaxWidth()
        ) {
            depthOptions.forEachIndexed { index, depth ->
                SegmentedButton(
                    shape = SegmentedButtonDefaults.itemShape(index = index, count = depthOptions.size),
                    onClick = {
                        onUpdateOptions(options.copy(depth = depth))
                    },
                    selected = options.depth == depth
                ) {
                    Text(depth.replaceFirstChar { it.uppercase() })
                }
            }
        }
    }

    FormItem(
        label = {
            Text("Include Answer")
        },
        description = {
            Text("Let Tavily generate an answer summary alongside the search results")
        },
        tail = {
            Switch(
                checked = options.includeAnswer,
                onCheckedChange = { checked ->
                    onUpdateOptions(options.copy(includeAnswer = checked))
                }
            )
        }
    )
}

@Composable
internal fun ExaOptions(
    options: SearchServiceOptions.ExaOptions,
    onUpdateOptions: (SearchServiceOptions.ExaOptions) -> Unit
) {
    FormItem(
        label = {
            Text(stringResource(R.string.search_detail_api_key))
        }
    ) {
        OutlinedTextField(
            value = options.apiKey,
            onValueChange = {
                onUpdateOptions(options.copy(apiKey = it))
            },
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
internal fun ZhipuOptions(
    options: SearchServiceOptions.ZhipuOptions,
    onUpdateOptions: (SearchServiceOptions.ZhipuOptions) -> Unit
) {
    FormItem(
        label = {
            Text(stringResource(R.string.search_detail_api_key))
        }
    ) {
        OutlinedTextField(
            value = options.apiKey,
            onValueChange = {
                onUpdateOptions(options.copy(apiKey = it))
            },
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
internal fun DoubaoOptions(
    options: SearchServiceOptions.DoubaoOptions,
    onUpdateOptions: (SearchServiceOptions.DoubaoOptions) -> Unit
) {
    FormItem(label = { Text(stringResource(R.string.search_detail_api_key)) }) {
        OutlinedTextField(
            value = options.apiKey,
            onValueChange = { onUpdateOptions(options.copy(apiKey = it)) },
            modifier = Modifier.fillMaxWidth()
        )
    }

    FormItem(label = { Text("Mode") }) {
        val modes = DoubaoSearchMode.entries
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            modes.forEachIndexed { index, mode ->
                SegmentedButton(
                    shape = SegmentedButtonDefaults.itemShape(index, modes.size),
                    onClick = { onUpdateOptions(options.copy(mode = mode)) },
                    selected = options.mode == mode
                ) {
                    Text(mode.name.lowercase().replaceFirstChar(Char::uppercase))
                }
            }
        }
    }
}

@Composable
internal fun SearXNGOptions(
    options: SearchServiceOptions.SearXNGOptions,
    onUpdateOptions: (SearchServiceOptions.SearXNGOptions) -> Unit
) {
    FormItem(
        label = {
            Text(stringResource(R.string.search_detail_api_url))
        }
    ) {
        OutlinedTextField(
            value = options.url,
            onValueChange = {
                onUpdateOptions(options.copy(url = it))
            },
            modifier = Modifier.fillMaxWidth()
        )
    }

    FormItem(
        label = {
            Text(stringResource(R.string.search_detail_engines))
        }
    ) {
        OutlinedTextField(
            value = options.engines,
            onValueChange = {
                onUpdateOptions(options.copy(engines = it))
            },
            modifier = Modifier.fillMaxWidth()
        )
    }

    FormItem(
        label = {
            Text(stringResource(R.string.search_detail_language))
        }
    ) {
        OutlinedTextField(
            value = options.language,
            onValueChange = {
                onUpdateOptions(options.copy(language = it))
            },
            modifier = Modifier.fillMaxWidth()
        )
    }

    FormItem(
        label = {
            Text(stringResource(R.string.search_detail_username))
        }
    ) {
        OutlinedTextField(
            value = options.username,
            onValueChange = {
                onUpdateOptions(options.copy(username = it))
            },
            modifier = Modifier.fillMaxWidth()
        )
    }

    FormItem(
        label = {
            Text(stringResource(R.string.search_detail_password))
        }
    ) {
        OutlinedTextField(
            value = options.password,
            onValueChange = {
                onUpdateOptions(options.copy(password = it))
            },
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
internal fun SearchLinkUpOptions(
    options: SearchServiceOptions.LinkUpOptions,
    onUpdateOptions: (SearchServiceOptions.LinkUpOptions) -> Unit
) {
    FormItem(
        label = {
            Text(stringResource(R.string.search_detail_api_key))
        }
    ) {
        OutlinedTextField(
            value = options.apiKey,
            onValueChange = {
                onUpdateOptions(options.copy(apiKey = it))
            },
            modifier = Modifier.fillMaxWidth()
        )
    }

    FormItem(
        label = {
            Text(stringResource(R.string.search_detail_depth))
        }
    ) {
        val depthOptions = listOf("standard", "deep")
        SingleChoiceSegmentedButtonRow(
            modifier = Modifier.fillMaxWidth()
        ) {
            depthOptions.forEachIndexed { index, depth ->
                SegmentedButton(
                    shape = SegmentedButtonDefaults.itemShape(index = index, count = depthOptions.size),
                    onClick = {
                        onUpdateOptions(options.copy(depth = depth))
                    },
                    selected = options.depth == depth
                ) {
                    Text(depth.replaceFirstChar { it.uppercase() })
                }
            }
        }
    }
}

@Composable
internal fun BraveOptions(
    options: SearchServiceOptions.BraveOptions,
    onUpdateOptions: (SearchServiceOptions.BraveOptions) -> Unit
) {
    FormItem(
        label = {
            Text(stringResource(R.string.search_detail_api_key))
        }
    ) {
        OutlinedTextField(
            value = options.apiKey,
            onValueChange = {
                onUpdateOptions(options.copy(apiKey = it))
            },
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
internal fun SerperOptions(
    options: SearchServiceOptions.SerperOptions,
    onUpdateOptions: (SearchServiceOptions.SerperOptions) -> Unit
) {
    FormItem(
        label = {
            Text(stringResource(R.string.search_detail_api_key))
        }
    ) {
        OutlinedTextField(
            value = options.apiKey,
            onValueChange = {
                onUpdateOptions(options.copy(apiKey = it))
            },
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
internal fun DeepSeekOptions(
    options: SearchServiceOptions.DeepSeekOptions,
    onUpdateOptions: (SearchServiceOptions.DeepSeekOptions) -> Unit
) {
    FormItem(
        label = {
            Text(stringResource(R.string.search_detail_api_key))
        }
    ) {
        OutlinedTextField(
            value = options.apiKey,
            onValueChange = {
                onUpdateOptions(options.copy(apiKey = it))
            },
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
internal fun DeepSeekWebOptions(
    options: SearchServiceOptions.DeepSeekWebOptions,
    onUpdateOptions: (SearchServiceOptions.DeepSeekWebOptions) -> Unit
) {
    var showLoginDialog by remember { mutableStateOf(false) }
    var showSessionManagerDialog by remember { mutableStateOf(false) }
    val normalizedToken = remember(options.token) {
        DeepSeekWebSearchService.normalizeToken(options.token)
    }

    FilledTonalButton(
        onClick = { showLoginDialog = true },
        modifier = Modifier.fillMaxWidth()
    ) {
        Icon(
            imageVector = HugeIcons.Login03,
            contentDescription = null,
            modifier = Modifier.size(18.dp)
        )
        Spacer(Modifier.width(8.dp))
        Text("网页登录 DeepSeek 获取 Token")
    }

    FilledTonalButton(
        onClick = { showSessionManagerDialog = true },
        enabled = normalizedToken.isNotBlank(),
        modifier = Modifier.fillMaxWidth()
    ) {
        Icon(
            imageVector = HugeIcons.BubbleChat,
            contentDescription = null,
            modifier = Modifier.size(18.dp)
        )
        Spacer(Modifier.width(8.dp))
        Text(
            if (normalizedToken.isNotBlank()) {
                "打开 DeepSeek 管理会话"
            } else {
                "打开 DeepSeek 管理会话（需先配置 Token）"
            }
        )
    }

    FormItem(
        label = {
            Text("User Token")
        },
        description = {
            Text("必填，支持直接粘贴纯 Token、Bearer 前缀，或 localStorage.userToken 的 JSON")
        }
    ) {
        OutlinedTextField(
            value = options.token,
            onValueChange = {
                onUpdateOptions(options.copy(token = it))
            },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            placeholder = {
                Text("粘贴 Token 或 {\"value\":\"...\"}")
            }
        )
    }

    FormItem(
        label = {
            Text("Cookies（可选）")
        },
        description = {
            Text("可选，浏览器抓包的 Cookie 头字符串；如遇 WAF 验证建议通过上方网页登录刷新")
        }
    ) {
        OutlinedTextField(
            value = options.cookies,
            onValueChange = {
                onUpdateOptions(options.copy(cookies = it))
            },
            modifier = Modifier.fillMaxWidth(),
            minLines = 2,
            maxLines = 4,
            placeholder = {
                Text("cf_clearance=...; ...")
            }
        )
    }

    FormItem(
        label = {
            Text("深度搜索（DeepSearch）")
        },
        description = {
            Text("关闭时为快速联网搜索总结；开启后启用深度思考与多轮网页精读，耗时更长")
        },
        tail = {
            Switch(
                checked = options.deepSearch,
                onCheckedChange = { checked ->
                    onUpdateOptions(options.copy(deepSearch = checked))
                }
            )
        }
    )

    FormItem(
        label = {
            Text("搜索后自动删除会话")
        },
        description = {
            Text("默认关闭（强烈推荐）。与真实浏览器一致保留历史记录；频繁新建后立刻删会话容易触发官方风控")
        },
        tail = {
            Switch(
                checked = options.deleteSessionAfterSearch,
                onCheckedChange = { checked ->
                    onUpdateOptions(options.copy(deleteSessionAfterSearch = checked))
                }
            )
        }
    )

    FormItem(
        label = {
            Text("最小请求间隔（秒）")
        },
        description = {
            Text("两次搜索之间的最小冷却间隔（建议 ≥ 10 秒），自动排队限速，防止高频触发风控或禁言")
        }
    ) {
        OutlinedNumberInput(
            value = options.minIntervalSeconds,
            onValueChange = { value ->
                onUpdateOptions(options.copy(minIntervalSeconds = value.coerceIn(0, 600)))
            },
            modifier = Modifier.fillMaxWidth()
        )
    }

    FormItem(
        label = {
            Text("每小时最大请求数")
        },
        description = {
            Text("滑动 1 小时窗口内的最大搜索次数（0 表示不限制，建议 15~30 次）")
        }
    ) {
        OutlinedNumberInput(
            value = options.maxRequestsPerHour,
            onValueChange = { value ->
                onUpdateOptions(options.copy(maxRequestsPerHour = value.coerceIn(0, 1000)))
            },
            modifier = Modifier.fillMaxWidth()
        )
    }

    FormItem(
        label = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "搜索工具提示词（发给主模型）",
                    modifier = Modifier.weight(1f),
                )
                TextButton(
                    onClick = {
                        onUpdateOptions(
                            options.copy(
                                toolDescription = SearchServiceOptions.DeepSeekWebOptions.DEFAULT_TOOL_DESCRIPTION
                            )
                        )
                    },
                    enabled = options.toolDescription != SearchServiceOptions.DeepSeekWebOptions.DEFAULT_TOOL_DESCRIPTION,
                ) {
                    Text("恢复默认")
                }
            }
        },
        description = {
            Text(
                "仅对 DeepSeek Web 生效，用于指导主对话模型如何调用 search_web 与引用结果（不会发给 DeepSeek）。支持 ${SearchServiceOptions.DeepSeekWebOptions.DATE_PLACEHOLDER} 自动替换为今天日期，留空则回退系统默认。"
            )
        }
    ) {
        OutlinedTextField(
            value = options.toolDescription,
            onValueChange = { value ->
                onUpdateOptions(options.copy(toolDescription = value))
            },
            modifier = Modifier.fillMaxWidth(),
            minLines = 5,
            maxLines = 12,
            placeholder = {
                Text("留空使用系统默认 search_web 工具描述")
            }
        )
    }

    FormItem(
        label = {
            Text("补充搜索说明（可选，发给 DeepSeek）")
        },
        description = {
            Text(
                "默认留空，仅发送自然搜索词。严禁填写大段提示词或工具调用标签，否则易被官方判定为违规反代（最多 ${SearchServiceOptions.DeepSeekWebOptions.MAX_CUSTOM_PROMPT_LENGTH} 字）。"
            )
        }
    ) {
        OutlinedTextField(
            value = options.customPrompt,
            onValueChange = { value ->
                val limited = value.take(SearchServiceOptions.DeepSeekWebOptions.MAX_CUSTOM_PROMPT_LENGTH)
                onUpdateOptions(options.copy(customPrompt = limited))
            },
            modifier = Modifier.fillMaxWidth(),
            minLines = 1,
            maxLines = 3,
            placeholder = {
                Text("留空即可（例如：简明列出关键事实与时间）")
            }
        )
    }

    if (showLoginDialog) {
        DeepSeekWebLoginDialog(
            onDismiss = { showLoginDialog = false },
            onCredentialsExtracted = { token, cookies ->
                showLoginDialog = false
                onUpdateOptions(
                    options.copy(
                        token = token,
                        cookies = cookies.ifBlank { options.cookies }
                    )
                )
            }
        )
    }

    if (showSessionManagerDialog) {
        DeepSeekWebSessionManagerDialog(
            token = normalizedToken,
            cookies = options.cookies,
            onDismiss = { showSessionManagerDialog = false },
            onCookiesSynced = { latestCookies ->
                onUpdateOptions(options.copy(cookies = latestCookies))
            }
        )
    }
}

@Composable
private fun DeepSeekWebLoginDialog(
    onDismiss: () -> Unit,
    onCredentialsExtracted: (token: String, cookies: String) -> Unit,
) {
    val webViewState = rememberWebViewState(
        url = "https://chat.deepseek.com",
        settings = {
            // Keep login WebView UA identical to API requests so cf_clearance / WAF cookies remain bound to the same UA
            userAgentString = DeepSeekWebSearchService.BROWSER_USER_AGENT
            javaScriptEnabled = true
            domStorageEnabled = true
            useWideViewPort = true
            loadWithOverviewMode = true
            setSupportMultipleWindows(false)
        },
    )
    var statusText by remember { mutableStateOf("请先在下方网页完成 DeepSeek 登录，进入对话主界面后手动点击右上角「确认提取」") }
    var extracted by remember { mutableStateOf(false) }

    fun extractManually() {
        val webView = webViewState.webView ?: return
        if (extracted) return
        webView.evaluateJavascript("localStorage.getItem('userToken')") { rawResult ->
            val token = if (rawResult == null || rawResult == "null") {
                ""
            } else {
                DeepSeekWebSearchService.normalizeToken(rawResult)
            }
            if (token.isNotBlank() && !extracted) {
                extracted = true
                val cookieManager = CookieManager.getInstance()
                cookieManager.flush()
                val cookies = mergeCookieHeaders(
                    cookieManager.getCookie("https://chat.deepseek.com"),
                    cookieManager.getCookie("https://deepseek.com"),
                )
                onCredentialsExtracted(token, cookies)
            } else {
                statusText = "未检测到有效登录 Token，请确认已完成 DeepSeek 登录并进入聊天主页后再点击「确认提取」"
            }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(modifier = Modifier.fillMaxSize()) {
            Scaffold(
                topBar = {
                    TopAppBar(
                        title = { Text("登录 DeepSeek") },
                        navigationIcon = {
                            IconButton(onClick = onDismiss) {
                                Icon(
                                    imageVector = HugeIcons.Cancel01,
                                    contentDescription = stringResource(R.string.cancel)
                                )
                            }
                        },
                        actions = {
                            IconButton(onClick = { webViewState.reload() }) {
                                Icon(
                                    imageVector = HugeIcons.Refresh01,
                                    contentDescription = "刷新"
                                )
                            }
                            TextButton(onClick = { extractManually() }) {
                                Icon(
                                    imageVector = HugeIcons.Tick02,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text("确认提取")
                            }
                        }
                    )
                },
                bottomBar = {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = statusText,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                        )
                    }
                }
            ) { innerPadding ->
                WebView(
                    state = webViewState,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    onCreated = { webView ->
                        CookieManager.getInstance().apply {
                            setAcceptCookie(true)
                            setAcceptThirdPartyCookies(webView, true)
                        }
                    }
                )
            }
        }
    }
}

private const val DEEPSEEK_CHAT_ORIGIN = "https://chat.deepseek.com"
private const val DEEPSEEK_CHAT_ORIGIN_URL = "https://chat.deepseek.com/"
private const val DEEPSEEK_TOKEN_FALLBACK_WINDOW_NAME = "__rikkahub_ds_token_fallback__"

@Composable
private fun DeepSeekWebSessionManagerDialog(
    token: String,
    cookies: String,
    onDismiss: () -> Unit,
    onCookiesSynced: (cookies: String) -> Unit,
) {
    val normalizedToken = remember(token) { DeepSeekWebSearchService.normalizeToken(token) }
    val webViewState = remember {
        WebViewState(
            initialContent = WebContent.NavigatorOnly,
            settings = {
                // Keep WebView UA identical to API requests so cf_clearance / WAF cookies remain bound to the same UA
                userAgentString = DeepSeekWebSearchService.BROWSER_USER_AGENT
                javaScriptEnabled = true
                domStorageEnabled = true
                useWideViewPort = true
                loadWithOverviewMode = true
                setSupportMultipleWindows(false)
            },
        )
    }
    var hasBootstrapped by remember { mutableStateOf(false) }
    var hasRunFallbackInjection by remember { mutableStateOf(false) }
    var statusText by remember {
        mutableStateOf("已带入当前 Token 打开 DeepSeek，可直接查看或删除历史会话；如遇验证通过后可点右上角「同步 Cookies」")
    }

    // Fallback: if a WebView build restricted localStorage during loadDataWithBaseURL,
    // inject localStorage.userToken directly once the real chat.deepseek.com document finishes loading.
    LaunchedEffect(webViewState.isLoading, webViewState.currentUrl) {
        val currentUrl = webViewState.currentUrl.orEmpty()
        val webView = webViewState.webView ?: return@LaunchedEffect
        if (
            !hasRunFallbackInjection &&
            !webViewState.isLoading &&
            normalizedToken.isNotBlank() &&
            currentUrl.startsWith(DEEPSEEK_CHAT_ORIGIN)
        ) {
            webView.evaluateJavascript(
                "(function(){ if (document.getElementById('__rikkahub_ds_bootstrap__')) return 'bootstrap'; return window.name || ''; })()"
            ) { rawName ->
                if (!hasRunFallbackInjection && rawName == "\"$DEEPSEEK_TOKEN_FALLBACK_WINDOW_NAME\"") {
                    hasRunFallbackInjection = true
                    val jsLiteral = buildDeepSeekUserTokenJsLiteral(normalizedToken)
                    webView.evaluateJavascript(
                        """
                        (function() {
                          window.name = '';
                          try { window.localStorage.setItem('userToken', $jsLiteral); } catch (e) {}
                          window.location.replace('$DEEPSEEK_CHAT_ORIGIN_URL');
                        })();
                        """.trimIndent(),
                        null,
                    )
                }
            }
        }
    }

    fun syncCookiesManually() {
        val cookieManager = CookieManager.getInstance()
        cookieManager.flush()
        val latestCookies = mergeCookieHeaders(
            cookieManager.getCookie(DEEPSEEK_CHAT_ORIGIN),
            cookieManager.getCookie("https://deepseek.com"),
        )
        if (latestCookies.isNotBlank()) {
            onCookiesSynced(latestCookies)
            statusText = "已将最新 Cookies 同步到当前 DeepSeek Web 配置"
        } else {
            statusText = "未读取到可用 Cookies，请确认页面加载完成后重试"
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(modifier = Modifier.fillMaxSize()) {
            Scaffold(
                topBar = {
                    TopAppBar(
                        title = {
                            Text(
                                text = "DeepSeek 会话",
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        },
                        navigationIcon = {
                            IconButton(onClick = onDismiss) {
                                Icon(
                                    imageVector = HugeIcons.Cancel01,
                                    contentDescription = stringResource(R.string.cancel)
                                )
                            }
                        },
                        actions = {
                            IconButton(
                                onClick = { webViewState.goBack() },
                                enabled = webViewState.canGoBack,
                            ) {
                                Icon(
                                    imageVector = HugeIcons.ArrowLeft01,
                                    contentDescription = "后退"
                                )
                            }
                            IconButton(onClick = { webViewState.reload() }) {
                                Icon(
                                    imageVector = HugeIcons.Refresh01,
                                    contentDescription = "刷新"
                                )
                            }
                            TextButton(onClick = { syncCookiesManually() }) {
                                Icon(
                                    imageVector = HugeIcons.Tick02,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text("同步 Cookies")
                            }
                        }
                    )
                },
                bottomBar = {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = statusText,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                        )
                    }
                }
            ) { innerPadding ->
                WebView(
                    state = webViewState,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    onCreated = { webView ->
                        CookieManager.getInstance().apply {
                            setAcceptCookie(true)
                            setAcceptThirdPartyCookies(webView, true)
                        }
                    },
                    onUpdated = { webView ->
                        if (!hasBootstrapped) {
                            hasBootstrapped = true
                            seedDeepSeekCookies(webView, cookies)
                            if (normalizedToken.isNotBlank()) {
                                webView.loadDataWithBaseURL(
                                    DEEPSEEK_CHAT_ORIGIN_URL,
                                    buildDeepSeekSessionBootstrapHtml(normalizedToken),
                                    "text/html",
                                    "utf-8",
                                    DEEPSEEK_CHAT_ORIGIN_URL,
                                )
                            } else {
                                webView.loadUrl(DEEPSEEK_CHAT_ORIGIN_URL)
                            }
                        }
                    }
                )
            }
        }
    }
}

private fun seedDeepSeekCookies(webView: android.webkit.WebView, cookieHeader: String) {
    val cookieManager = CookieManager.getInstance()
    cookieManager.setAcceptCookie(true)
    cookieManager.setAcceptThirdPartyCookies(webView, true)
    val pairs = parseCookieHeaderPairs(cookieHeader)
    if (pairs.isEmpty()) return
    for ((name, value) in pairs) {
        cookieManager.setCookie(DEEPSEEK_CHAT_ORIGIN, "$name=$value; Path=/; Secure")
    }
    cookieManager.flush()
}

internal fun buildDeepSeekUserTokenStorageValue(token: String): String {
    return buildJsonObject {
        put("value", token)
        put("__version", "0")
    }.toString()
}

internal fun buildDeepSeekUserTokenJsLiteral(token: String): String {
    val storageValue = buildDeepSeekUserTokenStorageValue(token)
    return JsonPrimitive(storageValue).toString()
        .replace("<", "\\u003c")
        .replace(">", "\\u003e")
        .replace("\u2028", "\\u2028")
        .replace("\u2029", "\\u2029")
}

internal fun buildDeepSeekSessionBootstrapHtml(token: String): String {
    val jsLiteral = buildDeepSeekUserTokenJsLiteral(token)
    return """
        <!DOCTYPE html>
        <html>
        <head><meta charset="utf-8"></head>
        <body id="__rikkahub_ds_bootstrap__">
        <script>
        (function() {
          var target = $jsLiteral;
          var ok = false;
          try {
            window.localStorage.setItem('userToken', target);
            ok = (window.localStorage.getItem('userToken') === target);
          } catch (e) {}
          if (!ok) {
            window.name = '$DEEPSEEK_TOKEN_FALLBACK_WINDOW_NAME';
          }
          window.location.replace('$DEEPSEEK_CHAT_ORIGIN_URL');
        })();
        </script>
        </body>
        </html>
    """.trimIndent()
}

internal fun parseCookieHeaderPairs(header: String?): List<Pair<String, String>> {
    if (header.isNullOrBlank()) return emptyList()
    val map = LinkedHashMap<String, String>()
    for (part in header.split(';')) {
        val trimmed = part.trim()
        val eqIdx = trimmed.indexOf('=')
        if (eqIdx <= 0) continue
        val name = trimmed.substring(0, eqIdx).trim()
            .replace("\r", "")
            .replace("\n", "")
        val value = trimmed.substring(eqIdx + 1).trim()
            .replace("\r", "")
            .replace("\n", "")
        if (name.isNotEmpty() && name.none { it.isWhitespace() }) {
            map[name] = value
        }
    }
    return map.entries.map { it.key to it.value }
}

internal fun mergeCookieHeaders(vararg headers: String?): String {
    val map = LinkedHashMap<String, String>()
    for (header in headers) {
        for ((name, value) in parseCookieHeaderPairs(header)) {
            map[name] = value
        }
    }
    return map.entries.joinToString("; ") { "${it.key}=${it.value}" }
}

@Composable
internal fun KimiOptions(
    options: SearchServiceOptions.KimiOptions,
    onUpdateOptions: (SearchServiceOptions.KimiOptions) -> Unit
) {
    FormItem(
        label = {
            Text(stringResource(R.string.search_detail_api_key))
        }
    ) {
        OutlinedTextField(
            value = options.apiKey,
            onValueChange = {
                onUpdateOptions(options.copy(apiKey = it))
            },
            modifier = Modifier.fillMaxWidth()
        )
    }

    FormItem(
        label = {
            Text(stringResource(R.string.search_detail_api_url))
        }
    ) {
        OutlinedTextField(
            value = options.baseUrl,
            onValueChange = {
                onUpdateOptions(options.copy(baseUrl = it.trim()))
            },
            modifier = Modifier.fillMaxWidth(),
            placeholder = {
                Text(KimiSearchService.DEFAULT_BASE_URL)
            },
            supportingText = {
                Text("${KimiSearchService.DEFAULT_BASE_URL} / ${KimiSearchService.GLOBAL_BASE_URL}")
            }
        )
    }
}

@Composable
internal fun AnySearchOptions(
    options: SearchServiceOptions.AnySearchOptions,
    onUpdateOptions: (SearchServiceOptions.AnySearchOptions) -> Unit
) {
    FormItem(
        label = {
            Text(stringResource(R.string.search_detail_api_key))
        }
    ) {
        OutlinedTextField(
            value = options.apiKey,
            onValueChange = {
                onUpdateOptions(options.copy(apiKey = it))
            },
            modifier = Modifier.fillMaxWidth(),
            supportingText = {
                Text("Optional. Leave empty to use the limited anonymous quota.")
            }
        )
    }
}

@Composable
internal fun MetasoOptions(
    options: SearchServiceOptions.MetasoOptions,
    onUpdateOptions: (SearchServiceOptions.MetasoOptions) -> Unit
) {
    FormItem(
        label = {
            Text(stringResource(R.string.search_detail_api_key))
        }
    ) {
        OutlinedTextField(
            value = options.apiKey,
            onValueChange = {
                onUpdateOptions(options.copy(apiKey = it))
            },
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
internal fun OllamaOptions(
    options: SearchServiceOptions.OllamaOptions,
    onUpdateOptions: (SearchServiceOptions.OllamaOptions) -> Unit
) {
    FormItem(
        label = {
            Text(stringResource(R.string.search_detail_api_key))
        }
    ) {
        OutlinedTextField(
            value = options.apiKey,
            onValueChange = {
                onUpdateOptions(options.copy(apiKey = it))
            },
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
internal fun PerplexityOptions(
    options: SearchServiceOptions.PerplexityOptions,
    onUpdateOptions: (SearchServiceOptions.PerplexityOptions) -> Unit
) {
    FormItem(
        label = {
            Text(stringResource(R.string.search_detail_api_key))
        }
    ) {
        OutlinedTextField(
            value = options.apiKey,
            onValueChange = {
                onUpdateOptions(options.copy(apiKey = it))
            },
            modifier = Modifier.fillMaxWidth()
        )
    }

    FormItem(
        label = {
            Text(stringResource(R.string.search_detail_max_tokens))
        }
    ) {
        OutlinedTextField(
            value = options.maxTokens?.takeIf { it > 0 }?.toString() ?: "",
            onValueChange = { value ->
                onUpdateOptions(options.copy(maxTokens = value.toIntOrNull()))
            },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )
    }

    FormItem(
        label = {
            Text(stringResource(R.string.search_detail_max_tokens_per_page))
        }
    ) {
        OutlinedTextField(
            value = options.maxTokensPerPage?.takeIf { it > 0 }?.toString() ?: "",
            onValueChange = { value ->
                onUpdateOptions(options.copy(maxTokensPerPage = value.toIntOrNull()))
            },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )
    }
}

@Composable
internal fun FirecrawlOptions(
    options: SearchServiceOptions.FirecrawlOptions,
    onUpdateOptions: (SearchServiceOptions.FirecrawlOptions) -> Unit
) {
    FormItem(
        label = {
            Text(stringResource(R.string.search_detail_api_key))
        }
    ) {
        OutlinedTextField(
            value = options.apiKey,
            onValueChange = {
                onUpdateOptions(options.copy(apiKey = it))
            },
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
internal fun JinaOptions(
    options: SearchServiceOptions.JinaOptions,
    onUpdateOptions: (SearchServiceOptions.JinaOptions) -> Unit
) {
    FormItem(
        label = {
            Text(stringResource(R.string.search_detail_api_key))
        }
    ) {
        OutlinedTextField(
            value = options.apiKey,
            onValueChange = {
                onUpdateOptions(options.copy(apiKey = it))
            },
            modifier = Modifier.fillMaxWidth()
        )
    }

    FormItem(
        label = {
            Text(stringResource(R.string.search_detail_search_url))
        }
    ) {
        OutlinedTextField(
            value = options.searchUrl,
            onValueChange = {
                onUpdateOptions(options.copy(searchUrl = it.trim()))
            },
            modifier = Modifier.fillMaxWidth(),
            placeholder = {
                Text("https://s.jina.ai/")
            }
        )
    }

    FormItem(
        label = {
            Text(stringResource(R.string.search_detail_scrape_url))
        }
    ) {
        OutlinedTextField(
            value = options.scrapeUrl,
            onValueChange = {
                onUpdateOptions(options.copy(scrapeUrl = it.trim()))
            },
            modifier = Modifier.fillMaxWidth(),
            placeholder = {
                Text("https://r.jina.ai/")
            }
        )
    }
}

@Composable
internal fun BochaOptions(
    options: SearchServiceOptions.BochaOptions,
    onUpdateOptions: (SearchServiceOptions.BochaOptions) -> Unit
) {
    FormItem(
        label = {
            Text(stringResource(R.string.search_detail_api_key))
        }
    ) {
        OutlinedTextField(
            value = options.apiKey,
            onValueChange = {
                onUpdateOptions(options.copy(apiKey = it))
            },
            modifier = Modifier.fillMaxWidth()
        )
    }

    FormItem(
        label = {
            Text(stringResource(R.string.search_detail_summary))
        },
        description = {
            Text(stringResource(R.string.search_detail_summary_desc))
        },
        tail = {
            Switch(
                checked = options.summary,
                onCheckedChange = { checked ->
                    onUpdateOptions(options.copy(summary = checked))
                }
            )
        }
    )
}

@Composable
internal fun RikkaHubOptions(
    options: SearchServiceOptions.RikkaHubOptions,
    onUpdateOptions: (SearchServiceOptions.RikkaHubOptions) -> Unit
) {
    FormItem(
        label = {
            Text(stringResource(R.string.search_detail_api_key))
        }
    ) {
        OutlinedTextField(
            value = options.apiKey,
            onValueChange = {
                onUpdateOptions(options.copy(apiKey = it))
            },
            modifier = Modifier.fillMaxWidth()
        )
    }

    FormItem(
        label = {
            Text(stringResource(R.string.search_detail_depth))
        }
    ) {
        val depthOptions = listOf("standard", "deep")
        SingleChoiceSegmentedButtonRow(
            modifier = Modifier.fillMaxWidth()
        ) {
            depthOptions.forEachIndexed { index, depth ->
                SegmentedButton(
                    shape = SegmentedButtonDefaults.itemShape(index = index, count = depthOptions.size),
                    onClick = {
                        onUpdateOptions(options.copy(depth = depth))
                    },
                    selected = options.depth == depth
                ) {
                    Text(depth.replaceFirstChar { it.uppercase() })
                }
            }
        }
    }
}

@Composable
internal fun TinyfishOptions(
    options: SearchServiceOptions.TinyfishOptions,
    onUpdateOptions: (SearchServiceOptions.TinyfishOptions) -> Unit
) {
    FormItem(
        label = {
            Text(stringResource(R.string.search_detail_api_key))
        }
    ) {
        OutlinedTextField(
            value = options.apiKey,
            onValueChange = {
                onUpdateOptions(options.copy(apiKey = it))
            },
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
internal fun GrokOptions(
    options: SearchServiceOptions.GrokOptions,
    onUpdateOptions: (SearchServiceOptions.GrokOptions) -> Unit
) {
    FormItem(
        label = {
            Text(stringResource(R.string.search_detail_api_key))
        }
    ) {
        OutlinedTextField(
            value = options.apiKey,
            onValueChange = {
                onUpdateOptions(options.copy(apiKey = it))
            },
            modifier = Modifier.fillMaxWidth()
        )
    }

    FormItem(
        label = {
            Text(stringResource(R.string.search_detail_model))
        }
    ) {
        OutlinedTextField(
            value = options.model,
            onValueChange = {
                onUpdateOptions(options.copy(model = it))
            },
            modifier = Modifier.fillMaxWidth()
        )
    }

    FormItem(
        label = {
            Text(stringResource(R.string.search_detail_custom_url))
        }
    ) {
        OutlinedTextField(
            value = options.customUrl,
            onValueChange = {
                onUpdateOptions(options.copy(customUrl = it))
            },
            modifier = Modifier.fillMaxWidth()
        )
    }

    FormItem(
        label = {
            Text(stringResource(R.string.search_detail_system_prompt))
        }
    ) {
        OutlinedTextField(
            value = options.systemPrompt,
            onValueChange = {
                onUpdateOptions(options.copy(systemPrompt = it))
            },
            minLines = 3,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
internal fun CustomJsOptions(
    options: SearchServiceOptions.CustomJsOptions,
    onUpdateOptions: (SearchServiceOptions.CustomJsOptions) -> Unit
) {
    FormItem(
        label = {
            Text(stringResource(R.string.search_detail_name))
        }
    ) {
        OutlinedTextField(
            value = options.name,
            onValueChange = {
                onUpdateOptions(options.copy(name = it))
            },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text(stringResource(R.string.search_detail_custom_search_placeholder)) }
        )
    }

    FormItem(
        label = {
            Text(stringResource(R.string.search_detail_search_script))
        }
    ) {
        CodeTextField(
            value = options.searchScript,
            onValueChange = {
                onUpdateOptions(options.copy(searchScript = it))
            },
            language = "javascript",
            modifier = Modifier.fillMaxWidth(),
            lineLimits = TextFieldLineLimits.MultiLine(minHeightInLines = 8, maxHeightInLines = 20),
            textStyle = MaterialTheme.typography.bodySmall,
        )
    }

    FormItem(
        label = {
            Text(stringResource(R.string.search_detail_scrape_script))
        },
        description = {
            Text(stringResource(R.string.search_detail_scrape_script_desc))
        }
    ) {
        CodeTextField(
            value = options.scrapeScript,
            onValueChange = {
                onUpdateOptions(options.copy(scrapeScript = it))
            },
            language = "javascript",
            modifier = Modifier.fillMaxWidth(),
            lineLimits = TextFieldLineLimits.MultiLine(minHeightInLines = 4, maxHeightInLines = 20),
            placeholder = {
                Text(
                    text = SearchServiceOptions.CustomJsOptions.DEFAULT_SCRAPE_SCRIPT.trimIndent(),
                    style = MaterialTheme.typography.bodySmall.merge(fontFamily = JetbrainsMono),
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                )
            },
            textStyle = MaterialTheme.typography.bodySmall,
        )
    }
}
