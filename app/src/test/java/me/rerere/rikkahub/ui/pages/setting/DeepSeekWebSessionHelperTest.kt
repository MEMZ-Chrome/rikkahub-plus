package me.rerere.rikkahub.ui.pages.setting

import me.rerere.search.DeepSeekWebSearchService
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DeepSeekWebSessionHelperTest {

    @Test
    fun `userToken storage payload round-trips cleanly with normalizeToken`() {
        val rawToken = "abc123.def456_token+value=="
        val storageValue = buildDeepSeekUserTokenStorageValue(rawToken)

        assertEquals("""{"value":"$rawToken","__version":"0"}""", storageValue)
        assertEquals(rawToken, DeepSeekWebSearchService.normalizeToken(storageValue))
    }

    @Test
    fun `bootstrap html safely escapes script closing tags and quotes`() {
        val trickyToken = """tok"en</script><script>alert(1)</script>"""
        val html = buildDeepSeekSessionBootstrapHtml(trickyToken)

        assertFalse(html.contains("</script><script>"))
        assertTrue(html.contains("\\u003c/script\\u003e"))
        assertTrue(html.contains("window.localStorage.setItem('userToken', target);"))
        assertTrue(html.contains("window.location.replace('https://chat.deepseek.com/');"))
    }

    @Test
    fun `parseCookieHeaderPairs preserves equals inside values and strips newlines`() {
        val pairs = parseCookieHeaderPairs("cf_clearance=abc=def==; ; invalid_part; ds_sess=xyz\r\n; bad name=123")

        assertEquals(
            listOf(
                "cf_clearance" to "abc=def==",
                "ds_sess" to "xyz",
            ),
            pairs,
        )
    }

    @Test
    fun `mergeCookieHeaders overrides older values with newer header`() {
        val merged = mergeCookieHeaders(
            "cf_clearance=old; a=1",
            "cf_clearance=new; b=2",
        )

        assertEquals("cf_clearance=new; a=1; b=2", merged)
    }
}
