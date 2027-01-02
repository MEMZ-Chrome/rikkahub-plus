package me.rerere.rikkahub.data.datastore

import me.rerere.ai.provider.ChatGPTRegistration
import me.rerere.ai.provider.ProviderSetting
import java.security.MessageDigest
import kotlin.uuid.Uuid

// 旧版本内置过的第三方赞助商提供商 ID；未填写自有 API Key 的条目会在启动规整时自动移除
private val LEGACY_SEAN_AI_PROVIDER_ID = Uuid.parse("d8a0f36a-4b57-4d6d-9952-cf63bd2fc4e7")
private const val LEGACY_SEAN_AI_TRIAL_KEY_SHA256 =
    "8704346e96c1c1e61b779d1027918fa1aabad2edbc01fd83328443415de54e6c"
private val REMOVED_SPONSOR_PROVIDER_IDS = setOf(
    Uuid.parse("e7277f61-a8e2-47ae-9591-4cd4872754e4"), // 新希望
    Uuid.parse("2a05506f-3a59-450a-a493-33a82bc85a81"), // APIMart
    Uuid.parse("afbc54ad-807e-4455-9594-7d7a546356ad"), // MaruCode
    Uuid.parse("3de58b04-7ac6-4f25-8880-2e2638aeb1d6"), // STA1N API
    Uuid.parse("66b91691-6ea3-43d5-9cbf-256adf719206"), // 小力孩文游AI
    Uuid.parse("228e2443-f3bb-4222-970c-2c800aff514d"), // 钠API
    LEGACY_SEAN_AI_PROVIDER_ID, // Sean AI
    Uuid.parse("12570f38-c170-4ef6-b92c-d02f5646902a"), // 砂糖酒馆
    Uuid.parse("1b1395ed-b702-4aeb-8bc1-b681c4456953"), // AiHubMix
    Uuid.parse("aecf04fd-cb5c-4582-aed2-e8bf393923fd"), // 随想AI网关
    Uuid.parse("da020a90-f7b3-4c29-b90e-c511a0630630"), // 小马算力
)

private fun String.sha256Hex(): String =
    MessageDigest.getInstance("SHA-256")
        .digest(toByteArray())
        .joinToString("") { "%02x".format(it) }

private fun ProviderSetting.isUnconfiguredLegacySponsor(): Boolean {
    if (id !in REMOVED_SPONSOR_PROVIDER_IDS) return false
    val apiKey = (this as? ProviderSetting.ApiKey)?.apiKey.orEmpty()
    if (id == LEGACY_SEAN_AI_PROVIDER_ID) {
        return apiKey.isBlank() || apiKey.sha256Hex() == LEGACY_SEAN_AI_TRIAL_KEY_SHA256
    }
    return apiKey.isBlank() && models.isEmpty()
}

/** 读盘后和每次修改后都要过一遍，保证内存里的设置始终是规整的。 */
internal fun Settings.normalized(): Settings =
    withBuiltInDefaults().withoutInvalidReferences().withValuesInRange().withoutLegacyChatGPTCredentials()
        .withProviderChatGPTRegistrations()

// 提供商正在用的注册都记一份，提供商删掉以后还能沿用
private fun Settings.withProviderChatGPTRegistrations(): Settings =
    providers.filterIsInstance<ProviderSetting.ChatGPT>()
        .mapNotNull { it.registration }
        .fold(this) { settings, registration -> settings.withChatGPTRegistration(registration) }

/** 记下 [registration]，已有同一个 `client_id` 的就替换 */
internal fun Settings.withChatGPTRegistration(registration: ChatGPTRegistration): Settings = copy(
    chatGPTRegistrations = chatGPTRegistrations.filterNot { it.clientId == registration.clientId } + registration
)

/** [provider] 可以直接登录回去的 ChatGPT 账号，它上次用的排在最前，其余按最近使用排序 */
fun Settings.chatGPTAccountsFor(provider: ProviderSetting.ChatGPT): List<ChatGPTRegistration> =
    (listOfNotNull(provider.registration) + chatGPTRegistrations.asReversed()).distinctBy { it.clientId }

// 旧版本借用 Codex CLI 的 client_id 登录，拿到的凭据在官方接口上不能用，需要重新登录。旧备份里也可能有
internal fun Settings.withoutLegacyChatGPTCredentials(): Settings =
    mapChatGPTProviders { if (it.registration == null) it.copy(credential = null) else it }

/**
 * 去掉 ChatGPT 的登录凭据，用于设置离开本机的场合（备份、同步、推送给 Web 端）：
 * OpenAI 要求 token 只能保存在用户自己的设备上。没有密钥的注册信息保留，恢复后可以直接重新登录。
 */
internal fun Settings.withoutChatGPTCredentials(): Settings = mapChatGPTProviders { it.copy(credential = null) }

private fun Settings.mapChatGPTProviders(transform: (ProviderSetting.ChatGPT) -> ProviderSetting): Settings =
    copy(providers = providers.map { if (it is ProviderSetting.ChatGPT) transform(it) else it })

// 补齐缺失的内置提供商/助手/TTS，移除未配置的旧赞助商条目，内置提供商的描述信息始终以代码里的为准
internal fun Settings.withBuiltInDefaults(): Settings {
    var providers = this.providers
        .filterNot { it.isUnconfiguredLegacySponsor() }
        .ifEmpty { DEFAULT_PROVIDERS }
        .toMutableList()
    DEFAULT_PROVIDERS.forEach { defaultProvider ->
        if (providers.none { it.id == defaultProvider.id }) {
            providers.add(defaultProvider.copyProvider())
        }
    }
    providers = providers.map { provider ->
        val defaultProvider = DEFAULT_PROVIDERS.find { it.id == provider.id }
        when {
            defaultProvider != null -> provider.copyProvider(
                builtIn = defaultProvider.builtIn,
                description = defaultProvider.description,
                shortDescription = defaultProvider.shortDescription,
            )

            provider.builtIn -> provider.copyProvider(builtIn = false)

            else -> provider
        }
    }.toMutableList()
    // 内置助手可以删除，只在一个都不剩时补回，不按 id 逐个补齐
    val assistants = this.assistants.ifEmpty { DEFAULT_ASSISTANTS }
    val ttsProviders = this.ttsProviders.ifEmpty { DEFAULT_TTS_PROVIDERS }.toMutableList()
    DEFAULT_TTS_PROVIDERS.forEach { defaultTTSProvider ->
        if (ttsProviders.none { provider -> provider.id == defaultTTSProvider.id }) {
            ttsProviders.add(defaultTTSProvider.copyProvider())
        }
    }
    return copy(
        providers = providers,
        assistants = assistants,
        ttsProviders = ttsProviders,
    )
}

// 去重并清理无效引用
internal fun Settings.withoutInvalidReferences(): Settings {
    val settings = this
    val validMcpServerIds = settings.mcpServers.map { it.id }.toSet()
    val validModeInjectionIds = settings.modeInjections.map { it.id }.toSet()
    val validLorebookIds = settings.lorebooks.map { it.id }.toSet()
    val validQuickMessageIds = settings.quickMessages.map { it.id }.toSet()
    val validModelIds by lazy { settings.providers.flatMap { it.models }.mapTo(HashSet()) { it.id } }
    val asrProviders = settings.asrProviders.distinctBy { it.id }
    return settings.copy(
        // 选中的助手被删除后改选第一个，避免直接读 assistantId 的地方拿到失效的 ID
        assistantId = settings.assistantId
            .takeIf { id -> settings.assistants.any { it.id == id } }
            ?: settings.assistants.firstOrNull()?.id
            ?: settings.assistantId,
        providers = settings.providers.distinctBy { it.id }.map { provider ->
            provider.copyProvider(models = provider.models.distinctBy { model -> model.id })
        },
        assistants = settings.assistants.distinctBy { it.id }.map { assistant ->
            assistant.copy(
                // 过滤掉不存在的 MCP 服务器 ID
                mcpServers = assistant.mcpServers.filter { serverId ->
                    serverId in validMcpServerIds
                }.toSet(),
                // 过滤掉不存在的模式注入 ID
                modeInjectionIds = assistant.modeInjectionIds.filter { id ->
                    id in validModeInjectionIds
                }.toSet(),
                // 过滤掉不存在的 Lorebook ID
                lorebookIds = assistant.lorebookIds.filter { id ->
                    id in validLorebookIds
                }.toSet(),
                // 过滤掉不存在的快捷消息 ID
                quickMessageIds = assistant.quickMessageIds.filter { id ->
                    id in validQuickMessageIds
                }.toSet()
            )
        },
        ttsProviders = settings.ttsProviders.distinctBy { it.id },
        asrProviders = asrProviders,
        selectedASRProviderId = settings.selectedASRProviderId
            ?.takeIf { id -> asrProviders.any { provider -> provider.id == id } }
            ?: asrProviders.firstOrNull()?.id,
        favoriteModels = settings.favoriteModels.filter { it in validModelIds }.distinct(),
        modeInjections = settings.modeInjections.distinctBy { it.id },
        lorebooks = settings.lorebooks.distinctBy { it.id },
        quickMessages = settings.quickMessages.distinctBy { it.id },
    )
}

// 把取值收回合法范围，比如删掉搜索服务后选中的下标可能越界
private fun Settings.withValuesInRange(): Settings = copy(
    searchServiceSelected = searchServiceSelected.coerceIn(0, (searchServices.size - 1).coerceAtLeast(0)),
    defaultTTSPlaybackSpeed = defaultTTSPlaybackSpeed.coerceIn(0.5f, 2.0f),
    autoCompressThreshold = autoCompressThreshold.coerceIn(AUTO_COMPRESS_THRESHOLD_RANGE),
)

/** 自动压缩触发比例的可选范围，设置页的滑块也用它 */
val AUTO_COMPRESS_THRESHOLD_RANGE = 0.5f..0.95f
