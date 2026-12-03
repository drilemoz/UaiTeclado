package alsistemas.uaiteclado
import alsistemas.uaiteclado.EditorLanguagePolicy as P
import alsistemas.uaiteclado.EditorLanguagePolicy.Mode
import alsistemas.uaiteclado.EditorLanguagePolicy.Variation
private class E(var text: String): EditorPort {
 override fun selectedText(): String? = null
 override fun before(limit: Int) = text.takeLast(limit)
 override fun after(limit: Int) = ""
 override fun beginBatch() {}
 override fun endBatch() {}
 override fun deleteBefore(units: Int): Boolean { text = text.dropLast(units); return true }
 override fun deleteCodePoint() = deleteBefore(1)
 override fun commit(text: String): Boolean { this.text += text; return true }
 override fun sendDelete() {}
}
fun main() {
 var n=0
 fun v(x:Boolean){check(x){"Falha ${n+1}"};n++}
 for(pkg in listOf("com.google.android.apps.bard","com.google.android.googlequicksearchbox","com.android.chrome","com.chrome.beta","com.chrome.dev","com.chrome.canary")) {
 v(P.supportsCompatibility(pkg))
 for(no in listOf(false,true)) for(auto in listOf(false,true)) {
 v(P.mode(false,true,no,auto,Variation.LANGUAGE,false,true)==Mode.LANGUAGE)
 v(P.mode(true,true,no,auto,Variation.LANGUAGE,false,true)==Mode.BLOCKED)
 v(P.mode(false,false,no,auto,Variation.LANGUAGE,false,true)==Mode.BLOCKED)
 v(P.mode(false,true,no,auto,Variation.OTHER,false,true)==Mode.BLOCKED)
 val local=P.mode(false,true,no,auto,Variation.LANGUAGE,false,true,noPersonalizedLearning=true)
 v(local==Mode.LOCAL_LANGUAGE && P.allowsSuggestions(local,false) && !P.allowsPersonalSuggestions(local))
 }}
 v(!P.supportsCompatibility("com.android.chrome.fake"))
 v(P.mode(false,true,true,false,Variation.LANGUAGE,false)==Mode.BLOCKED)
 v(P.mode(false,true,false,true,Variation.LANGUAGE,false)==Mode.BLOCKED)
 val browser=P.mode(false,true,true,true,Variation.ADDRESS,false,true,true)
 v(browser==Mode.BROWSER_ADDRESS && P.addressField(browser) && P.searchField(browser) && P.allowsSuggestions(browser,false))
 val local=P.mode(false,true,true,true,Variation.ADDRESS,false,true,true,true)
 v(local==Mode.LOCAL_BROWSER_ADDRESS && P.addressField(local) && P.searchField(local) && !P.allowsPersonalSuggestions(local))
 val e=E("caf"); val c=TypingController().apply{reset(3,3)}
 val ctx=c.snapshot(e,addressField=true,search=true)!!.context
 v(ctx.prefix=="caf" && !ctx.personalOnly)
 v(c.acceptSuggestion(e,ctx,"café",addressField=true,search=true) && e.text=="café")
 val u=E("exemplo.co"); val d=TypingController().apply{reset(u.text.length,u.text.length)}
 v(d.snapshot(u,addressField=true,search=true)==null)
 val url=d.snapshot(u,personal=true,addressField=true,search=true)!!.context
 v(url.personalOnly && d.acceptSuggestion(u,url,"exemplo.com",personal=true,addressField=true,search=true) && u.text=="exemplo.com")
 println("$n verificações Kotlin aprovadas (código real, sem Android)")
}
