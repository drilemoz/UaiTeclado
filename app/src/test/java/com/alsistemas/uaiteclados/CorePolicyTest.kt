package com.alsistemas.uaiteclados

import com.alsistemas.core.CoreAnnouncement
import com.alsistemas.core.CorePolicy
import java.time.Instant
import org.junit.Assert.*
import org.junit.Test

class CorePolicyTest {
    private val date = Instant.parse("2026-12-01T00:00:00Z")
    private val notice = CoreAnnouncement("notice-1","Título","Mensagem","maintenance",2,date,date.plusSeconds(3600),setOf("com.alsistemas.uaiteclados"),CorePolicy.versionCode("0.1.0-alpha.35"),CorePolicy.versionCode("0.1.0-alpha.36"),null,true,0,false)
    @Test fun firstOpenAndReopen() {
        assertEquals(CorePolicy.Initial.WELCOME,CorePolicy.initial(null,"36",false,true,true))
        assertEquals(CorePolicy.Initial.NONE,CorePolicy.initial("36","36",false,true,true))
    }
    @Test fun updateInsteadOfWelcome() {
        assertEquals(CorePolicy.Initial.UPDATED,CorePolicy.initial("35","36",true,true,true))
        assertEquals(CorePolicy.Initial.UPDATED,CorePolicy.initial(null,"36",true,true,true))
        assertEquals(CorePolicy.Initial.NONE,CorePolicy.initial("35","36",true,true,false))
        assertEquals(CorePolicy.Initial.NONE,CorePolicy.initial(null,"36",false,false,true))
    }
    @Test fun dangerousLinksRejected() {
        listOf("http://example.com","javascript:alert(1)","intent://example.com","file:///etc/passwd","https://example.com@evil.com","https://example.com:444","https://a.com/ a","https://a.com\\evil", "https://a.com/\n").forEach { assertNull(it,CorePolicy.https(it)) }
        assertEquals("https://wa.me/5537998747642",CorePolicy.https("https://wa.me/5537998747642"))
    }
    @Test fun refreshAndRetryThrottled() {
        val last=1_000_000L
        assertFalse(CorePolicy.due(last+CorePolicy.REFRESH_MS-1,last,false))
        assertTrue(CorePolicy.due(last+CorePolicy.REFRESH_MS,last,false))
        assertFalse(CorePolicy.due(last+59_999,last,true))
        assertTrue(CorePolicy.due(last+60_000,last,true))
        assertTrue(CorePolicy.due(last-1,last,false))
    }
    @Test fun expiredFutureAndWrongTargetIgnored() {
        assertTrue(CorePolicy.eligible(notice,"com.alsistemas.uaiteclados","0.1.0-alpha.36",date))
        assertFalse(CorePolicy.eligible(notice,"other","0.1.0-alpha.36",date))
        assertFalse(CorePolicy.eligible(notice,"com.alsistemas.uaiteclados","0.1.0-alpha.34",date))
        assertFalse(CorePolicy.eligible(notice,"com.alsistemas.uaiteclados","0.1.0-alpha.37",date))
        assertFalse(CorePolicy.eligible(notice,"com.alsistemas.uaiteclados","0.1.0-alpha.36",date.minusSeconds(1)))
        assertFalse(CorePolicy.eligible(notice,"com.alsistemas.uaiteclados","0.1.0-alpha.36",date.plusSeconds(3600)))
    }
    @Test fun onceAndDismissal() {
        assertTrue(CorePolicy.canShow(notice,null,false,false,1000))
        assertFalse(CorePolicy.canShow(notice,1,false,false,1000))
        assertFalse(CorePolicy.canShow(notice,null,true,true,1000))
    }
    @Test fun repeatedAndPromotionalNotice() {
        val recurring=notice.copy(repeatHours=24,promotional=true)
        assertFalse(CorePolicy.canShow(recurring,null,false,false,1000))
        assertTrue(CorePolicy.canShow(recurring,null,false,true,1000))
        assertFalse(CorePolicy.canShow(recurring,1,false,true,CorePolicy.REFRESH_MS))
        assertTrue(CorePolicy.canShow(recurring,1,false,true,CorePolicy.REFRESH_MS+1))
    }
    @Test fun notesMatchInstalledVersion() {
        assertEquals("Notas reais",CorePolicy.matchingNotes("0.1.0-alpha.36\nNotas reais","0.1.0-alpha.36"))
        assertNull(CorePolicy.matchingNotes("0.1.0-alpha.35\nNotas antigas","0.1.0-alpha.36"))
        val raw="## 0.1.0-alpha.36 — atual\nNotas reais\n## 0.1.0-alpha.35 — anterior\nAntigas"
        assertEquals("Notas reais",CorePolicy.releaseNotes(raw,"0.1.0-alpha.36"))
        assertEquals("",CorePolicy.releaseNotes(raw,"0.1.0-alpha.37"))
        assertEquals("Notas do release",CorePolicy.releaseNotes("Notas do release","0.1.0-alpha.36"))
    }
    @Test fun semanticVersionOrder() {
        assertTrue(CorePolicy.versionCode("0.1.0-alpha.36")!! > CorePolicy.versionCode("0.1.0-alpha.9")!!)
        assertTrue(CorePolicy.versionCode("0.1.0")!! > CorePolicy.versionCode("0.1.0-alpha.999999")!!)
        assertTrue(CorePolicy.versionCode("0.2.0-alpha.1")!! > CorePolicy.versionCode("0.1.0")!!)
        assertNull(CorePolicy.versionCode("bad"))
    }

    @Test fun betaNoticesAndNotesRespectVersionBoundaries() {
        val beta = notice.copy(minVersion=CorePolicy.versionCode("0.1.0-beta.1"),maxVersion=CorePolicy.versionCode("0.1.0-beta.10"))
        val app = "com.alsistemas.uaiteclados"
        assertFalse(CorePolicy.eligible(beta,app,"0.1.0-alpha.51",date))
        assertTrue(CorePolicy.eligible(beta,app,"0.1.0-beta.1",date))
        assertTrue(CorePolicy.eligible(beta,app,"0.1.0-beta.10",date))
        assertFalse(CorePolicy.eligible(beta,app,"0.1.0",date))
        val raw = "## 0.1.0-beta.2 — atual\nBeta dois\n## 0.1.0-beta.1\nBeta um\n## 0.1.0-alpha.51\nAlpha"
        assertEquals("Beta um",CorePolicy.releaseNotes(raw,"0.1.0-beta.1"))
        assertEquals("Beta dois",CorePolicy.releaseNotes(raw,"0.1.0-beta.2"))
        assertEquals("Alpha",CorePolicy.releaseNotes(raw,"0.1.0-alpha.51"))
        assertEquals("",CorePolicy.releaseNotes(raw,"0.1.0"))
    }
}
