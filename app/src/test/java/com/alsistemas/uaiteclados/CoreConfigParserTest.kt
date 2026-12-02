package com.alsistemas.uaiteclados

import com.alsistemas.core.CoreConfigParser
import org.junit.Assert.*
import org.junit.Test
import java.io.File

class CoreConfigParserTest {
    private val appId="com.alsistemas.uaiteclados"
    private val local by lazy { CoreConfigParser.parse(listOf(File("src/main/assets/alsistemas/config.json"),File("app/src/main/assets/alsistemas/config.json")).first { it.isFile }.readText(),appId) }
    private fun remote(extra:String) = """{"schemaVersion":1,"configVersion":2,"updatedAt":"2026-12-02T00:00:00Z",$extra}"""
    @Test fun localDefaults() {
        assertEquals("AL Sistemas",local.identity.organization)
        assertEquals("https://alsistemas.iguatama.online",local.identity.website)
        assertEquals("drilemoz@gmail.com",local.identity.pixKey)
        assertTrue(local.supporters.isEmpty()); assertTrue(local.applications.isEmpty()); assertTrue(local.announcements.isEmpty())
    }
    @Test fun untrustedPaymentAndContactsCannotOverrideLocal() {
        val parsed=CoreConfigParser.parse(remote(""""donations":{"pixKey":"attacker@example.com","pixCopyPaste":"fake"},"contacts":{"email":"attacker@example.com"},"organization":{"name":"Outra"}"""),appId,local)
        assertEquals(local.identity,parsed.identity)
    }
    @Test fun supportersMustBePublishedAndNamedOnlyWithConsent() {
        val parsed=CoreConfigParser.parse(remote(""""supporters":[{"id":"a","published":true,"name":"Não autorizado"},{"id":"b","published":true,"nameAuthorized":true,"name":"Autorizado"},{"id":"c","published":false,"nameAuthorized":true,"name":"Privado"}]"""),appId,local)
        assertEquals(listOf("Anônimo","Autorizado"),parsed.supporters.map{it.name})
    }
    @Test fun invalidSchemaLinksAndDuplicateIdsRejected() {
        assertTrue(runCatching { CoreConfigParser.parse("""{"schemaVersion":2,"configVersion":1,"updatedAt":"2026-12-01T00:00:00Z"}""",appId,local) }.isFailure)
        assertTrue(runCatching { CoreConfigParser.parse(remote(""""applications":[{"id":"a","name":"A","description":"D","platform":"Android","url":"javascript:bad"}]"""),appId,local) }.isFailure)
        assertTrue(runCatching { CoreConfigParser.parse(remote(""""supporters":[{"id":"a"},{"id":"a"}]"""),appId,local) }.isFailure)
    }
    @Test fun futureUnknownFieldsAndAppSpecificFlags() {
        val parsed=CoreConfigParser.parse(remote(""""future":{},"appConfig":{"$appId":{"welcomeEnabled":false,"welcomeMessage":"Aviso opcional"},"other":{"updateNoticeEnabled":false}}"""),appId,local)
        assertFalse(parsed.welcome); assertTrue(parsed.updateNotice); assertEquals("Aviso opcional",parsed.welcomeMessage)
    }
    @Test fun cacheDropsUnauthorizedFields() {
        val raw=remote(""""donations":{"pixKey":"fake@example.com"},"supporters":[{"id":"a","published":true,"name":"Privado","amount":99},{"id":"b","published":false,"name":"Secreto"}]""")
        val safe=CoreConfigParser.cachePayload(raw)
        assertFalse(safe.contains("Privado")); assertFalse(safe.contains("Secreto")); assertFalse(safe.contains("amount")); assertFalse(safe.contains("fake@example.com"))
        assertEquals(listOf("Anônimo"),CoreConfigParser.parse(safe,appId,local).supporters.map{it.name})
    }

}
