package me.rerere.rikkahub.data.datastore

import me.rerere.ai.provider.Model
import me.rerere.ai.provider.ProviderSetting
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import kotlin.uuid.Uuid

class ProviderCategoryTest {
    @Test
    fun `every built-in provider has a category`() {
        val missing = DEFAULT_PROVIDERS
            .filter { it.category == ProviderCategory.CUSTOM }
            .map { it.name }

        assertEquals(emptyList<String>(), missing)
    }

    @Test
    fun `user added provider is custom even when named like a built-in one`() {
        assertEquals(ProviderCategory.CUSTOM, ProviderSetting.OpenAI(name = "OpenAI").category)
    }

    @Test
    fun `unconfigured legacy sponsor providers are removed during normalization`() {
        val sponsorId = Uuid.parse("e7277f61-a8e2-47ae-9591-4cd4872754e4") // 新希望
        val seanAiId = Uuid.parse("d8a0f36a-4b57-4d6d-9952-cf63bd2fc4e7")
        val legacyTrialKey = String(
            java.util.Base64.getDecoder().decode("c2stTmpNTnk1RUtLZFNTWWxNR05hSFhKN1NjczJmZDRLUEREYURmaHpjcmVDa0RhYW5J")
        )
        val settings = Settings(
            providers = DEFAULT_PROVIDERS + listOf(
                ProviderSetting.OpenAI(id = sponsorId, name = "新希望", apiKey = "", builtIn = true),
                ProviderSetting.OpenAI(
                    id = seanAiId,
                    name = "Sean AI",
                    apiKey = legacyTrialKey,
                    models = listOf(Model(modelId = "gemini-3.1-pro", displayName = "Gemini 3.1 Pro")),
                    builtIn = true,
                ),
            ),
        )

        val normalized = settings.normalized()

        assertNull(normalized.providers.find { it.id == sponsorId })
        assertNull(normalized.providers.find { it.id == seanAiId })
    }

    @Test
    fun `user configured legacy sponsor provider is kept and deletable`() {
        val sponsorId = Uuid.parse("2a05506f-3a59-450a-a493-33a82bc85a81") // APIMart
        val settings = Settings(
            providers = DEFAULT_PROVIDERS + ProviderSetting.OpenAI(
                id = sponsorId,
                name = "APIMart",
                apiKey = "sk-user-owned-key",
                builtIn = true,
            ),
        )

        val normalized = settings.normalized()
        val kept = normalized.providers.find { it.id == sponsorId }

        assertNotNull(kept)
        assertFalse(kept!!.builtIn)
        assertEquals(ProviderCategory.CUSTOM, kept.category)
    }
}
