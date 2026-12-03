package alsistemas.core

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.clickable
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import java.time.Year

internal class CoreSession(private val context: Context, val installed: String, val versionCode: Int, val buildType: String) {
    val repository = CoreRepository(context)
    var config by mutableStateOf(repository.current()); private set
    val appName = context.applicationInfo.loadLabel(context.packageManager).toString()
    val appId = context.packageName
    val iconRes = context.applicationInfo.icon
    // Must be evaluated before UpdateTransfer.restore can remove the legacy metadata.
    val initial = repository.initial(config,installed)
    var dialog by mutableStateOf<String?>(null)
    var announcement by mutableStateOf<CoreAnnouncement?>(null)
    var revision by mutableIntStateOf(0); private set
    var promotions by mutableStateOf(repository.promotions()); private set
    var refreshing by mutableStateOf(false); private set
    var status by mutableStateOf(""); private set
    private var opened = false
    fun openInitial() {
        if(opened || dialog != null) return
        opened = true
        when(initial.kind) {
            CorePolicy.Initial.WELCOME -> dialog = "welcome"
            CorePolicy.Initial.UPDATED -> dialog = "updated"
            CorePolicy.Initial.NONE -> repository.next(config,installed)?.let { openAnnouncement(it) }
        }
        repository.markInstalled(installed)
    }
    fun openAnnouncement(a: CoreAnnouncement) { announcement = a; repository.markSeen(a); revision++; dialog = "announcement" }
    fun dismissAnnouncement() { announcement?.let { repository.dismiss(it) }; revision++; dialog = null }
    fun setPromotionPreference(on: Boolean) { repository.setPromotions(on); promotions=on; revision++ }
    suspend fun refresh(manual: Boolean) {
        if(refreshing) return
        refreshing=true
        try { val result = repository.refresh(manual); config=result.config; if(manual) status=result.message; revision++ }
        finally { refreshing=false }
    }
    fun openUrl(raw: String) { val url = CorePolicy.https(raw) ?: return; launchIntent(Intent(Intent.ACTION_VIEW,Uri.parse(url))) }
    fun email(subject: String = "") { launchIntent(Intent(Intent.ACTION_SENDTO,Uri.fromParts("mailto",config.identity.email,null)).putExtra(Intent.EXTRA_SUBJECT,subject)) }
    fun copyPix() { runCatching { requireNotNull(context.getSystemService(ClipboardManager::class.java)).setPrimaryClip(ClipData.newPlainText("Chave Pix", config.identity.pixKey)) }.onSuccess { if(Build.VERSION.SDK_INT < 33) toast("Chave Pix copiada") }.onFailure { toast("Não foi possível copiar") } }
    fun sharePix() { val i=config.identity; launchIntent(Intent.createChooser(Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT,"Apoio voluntário — ${i.organization}\nChave Pix (${i.pixKeyType}): ${i.pixKey}\n${i.website}"),"Compartilhar apoio")) }
    private fun launchIntent(intent: Intent) { try { context.startActivity(intent) } catch(_: Exception) { toast("Nenhum aplicativo disponível para esta ação.") } }
    private fun toast(message: String) { Toast.makeText(context,message,Toast.LENGTH_SHORT).show() }
}

@Composable private fun AppHeader(core: CoreSession) {
    Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(12.dp)) {
        if(core.iconRes != 0) Icon(painterResource(core.iconRes),null,Modifier.size(44.dp),tint=androidx.compose.ui.graphics.Color.Unspecified)
        else Icon(Icons.Default.Info,null,Modifier.size(44.dp))
        Column(Modifier.weight(1f)) { Text(core.appName,fontWeight=FontWeight.SemiBold,style=MaterialTheme.typography.titleMedium); Text("${core.config.identity.organization} • ${core.installed}",style=MaterialTheme.typography.bodySmall,color=MaterialTheme.colorScheme.onSurfaceVariant) }
    }
}
@Composable private fun Action(label: String, icon: ImageVector, modifier: Modifier = Modifier, onClick: () -> Unit) {
    OutlinedButton(onClick = onClick, modifier = modifier.heightIn(min = 44.dp), contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)) {
        Icon(icon, null, Modifier.size(16.dp))
        Spacer(Modifier.width(6.dp))
        Text(label, style = MaterialTheme.typography.labelMedium, maxLines = 1)
    }
}
@Composable private fun ActionPair(first: String, firstIcon: ImageVector, firstAction: () -> Unit, second: String, secondIcon: ImageVector, secondAction: () -> Unit) {
    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp)) {
        Action(first,firstIcon,Modifier.weight(1f),firstAction); Action(second,secondIcon,Modifier.weight(1f),secondAction)
    }
}
@Composable private fun PixBlock(core: CoreSession) {
    val i=core.config.identity
    Surface(color=MaterialTheme.colorScheme.surfaceVariant,shape=MaterialTheme.shapes.medium,modifier=Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp),verticalArrangement=Arrangement.spacedBy(6.dp)) {
            Text("Chave Pix • ${i.pixKeyType}",style=MaterialTheme.typography.labelMedium)
            Text(i.pixKey,fontWeight=FontWeight.SemiBold)
            Action("Copiar chave Pix",Icons.Default.Create,Modifier.fillMaxWidth()) { core.copyPix() }
            Text("Chave de e-mail, não código Pix Copia e Cola. Confira o destinatário no banco antes de confirmar.",style=MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable private fun CorePanel(content: @Composable ColumnScope.() -> Unit) {
    Card(Modifier.fillMaxWidth(),shape=androidx.compose.foundation.shape.RoundedCornerShape(18.dp),colors=CardDefaults.cardColors(containerColor=MaterialTheme.colorScheme.surface)) {
        Column(Modifier.padding(12.dp),verticalArrangement=Arrangement.spacedBy(6.dp),content=content)
    }
}

private data class AboutAction(val label: String, val icon: ImageVector, val run: () -> Unit)

/** Compact, accessible icon grid; labels can wrap instead of being clipped. */
@Composable private fun AboutGrid(items: List<AboutAction>) {
    items.chunked(3).forEach { group ->
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            group.forEach { item ->
                Surface(modifier = Modifier.weight(1f), shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surfaceVariant) {
                    Column(Modifier.fillMaxWidth().heightIn(min = 60.dp)
                        .clickable(role = Role.Button, onClick = item.run).padding(horizontal = 3.dp, vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                        Icon(item.icon, null, Modifier.size(20.dp), tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.height(3.dp))
                        Text(item.label, style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.Center)
                    }
                }
            }
            repeat(3 - group.size) { Spacer(Modifier.weight(1f)) }
        }
    }
}

@Composable internal fun CoreAbout(core: CoreSession, onUpdates: () -> Unit) {
    val i = core.config.identity; val scope = rememberCoroutineScope()
    CorePanel {
        AppHeader(core)
        Text("Build ${core.versionCode} • ${core.buildType} • Kotlin / Android", style = MaterialTheme.typography.bodySmall)
        Text("Arquitetura: ${Build.SUPPORTED_ABIS.firstOrNull() ?: "não identificada"}", style = MaterialTheme.typography.bodySmall)
        Text(i.developer, fontWeight = FontWeight.Medium)
        Text("${i.description} • ${i.country}", style = MaterialTheme.typography.bodySmall)
        AboutGrid(listOf(
            AboutAction("Site", Icons.Default.Home) { core.openUrl(i.website) },
            AboutAction("GitHub", Icons.Default.Info) { core.openUrl(i.repository) },
            AboutAction("WhatsApp", Icons.Default.Phone) { core.openUrl(i.whatsappUrl) },
            AboutAction("E-mail", Icons.Default.Email) { core.email() },
            AboutAction("Desenvolvedor", Icons.Default.Person) { core.openUrl(i.developerWebsite) }
        ))
    }
    CorePanel {
        Text("Apoio e informações", fontWeight = FontWeight.SemiBold)
        AboutGrid(buildList {
            if (core.config.donationsEnabled) add(AboutAction("Apoiar", Icons.Default.Favorite) { core.dialog = "support" })
            add(AboutAction("Apoiadores", Icons.Default.Person) { core.dialog = "supporters" })
            add(AboutAction("Comunicados", Icons.Default.Notifications) { core.dialog = "announcements" })
            if (core.config.catalogEnabled) add(AboutAction("Aplicativos", Icons.Default.List) { core.dialog = "catalog" })
            add(AboutAction("Histórico", Icons.Default.List) { core.openUrl(i.repository + "/releases") })
            add(AboutAction("Atualizações", Icons.Default.Refresh, onUpdates))
            add(AboutAction("Sugestões", Icons.Default.Send) { core.email("Sugestão — ${core.appName}") })
            add(AboutAction("Problemas", Icons.Default.Warning) { core.openUrl(i.repository + "/issues") })
            add(AboutAction("Privacidade", Icons.Default.Lock) { core.dialog = "privacy" })
            add(AboutAction("Licenças", Icons.Default.Info) { core.dialog = "licenses" })
        })
    }
    CorePanel {
        Text("Preferências de informações", fontWeight = FontWeight.SemiBold)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) { Text("Comunicados promocionais"); Text("Apoio sempre voluntário.", style = MaterialTheme.typography.bodySmall) }
            Switch(core.promotions, { core.setPromotionPreference(it) })
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(if (core.repository.endpoint == null) "Informações locais • API não configurada" else "Configuração ${core.config.configVersion} • a cada 24 horas", Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
            IconButton(enabled = !core.refreshing, onClick = { scope.launch { core.refresh(true) } }) { Icon(Icons.Default.Refresh, "Atualizar informações") }
        }
        if (core.refreshing) LinearProgressIndicator(Modifier.fillMaxWidth())
        if (core.status.isNotBlank()) Text(core.status, style = MaterialTheme.typography.bodySmall)
        Text("© ${Year.now().value} ${i.organization} • ${i.developer}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/** One dialog at a time. Navigation replaces the dialog rather than stacking windows. */
@Composable internal fun CoreDialog(core: CoreSession, onPrivacy: () -> Unit) {
    val type=core.dialog ?: return
    val i=core.config.identity
    val title=when(type) { "welcome" -> "Bem-vindo!"; "updated" -> "Atualização instalada"; "support" -> "Apoie o projeto"; "supporters" -> "Mural de apoiadores"; "catalog" -> "Projetos AL Sistemas"; "announcements" -> "Comunicados"; "announcement" -> core.announcement?.title ?: "Comunicado"; "licenses" -> "Licenças de terceiros"; "privacy" -> "Privacidade"; else -> "Informações" }
    if (type == "welcome" || type == "updated") {
        WideDialog(if (type == "welcome") "Bem-vindo" else title, { core.dialog = null }, actions = {
            Button(onClick = { core.dialog = null }, modifier = Modifier.fillMaxWidth()) { Text(if (type == "welcome") "Começar" else "Continuar") }
            if (core.config.donationsEnabled) TextButton(onClick = { core.dialog = "support" }, modifier = Modifier.fillMaxWidth()) { Text("Apoiar projeto (opcional)") }
        }) {
            AppHeader(core)
            if (type == "welcome") {
                Text("Digite com praticidade e personalize seu teclado.", style = MaterialTheme.typography.bodyMedium)
                listOf("Correção inteligente e sugestões" to Icons.Default.CheckCircle,
                    "Área de transferência" to Icons.Default.List,
                    "Assistente de escrita com Gemini" to Icons.Default.Create,
                    "Emojis, símbolos e personalização" to Icons.Default.Settings).forEach { (label, icon) ->
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(icon, null, Modifier.size(20.dp), tint = MaterialTheme.colorScheme.primary)
                        Text(label, style = MaterialTheme.typography.bodyMedium)
                    }
                }
                core.config.welcomeMessage?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
                HorizontalDivider()
                Text("Desenvolvimento independente • ${i.developer}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (core.config.donationsEnabled) {
                    Text("Apoie o desenvolvimento", fontWeight = FontWeight.Medium)
                    Text("Contribuição voluntária. Você também pode apoiar depois em Sobre.", style = MaterialTheme.typography.bodySmall)
                    PixBlock(core)
                }
            } else {
                Text("${core.initial.previous ?: "Versão anterior não registrada"} → ${core.installed}", fontWeight = FontWeight.Medium)
                Text(core.initial.notes ?: "Notas desta versão indisponíveis no dispositivo.", style = MaterialTheme.typography.bodySmall)
                Action("Histórico completo", Icons.Default.List, Modifier.fillMaxWidth()) { core.openUrl(i.repository + "/releases") }
            }
        }
        return
    }
    AlertDialog(onDismissRequest={core.dialog=null},title={Text(title)},text={
        Column(Modifier.heightIn(max=400.dp).verticalScroll(key(type) { rememberScrollState() }),verticalArrangement=Arrangement.spacedBy(10.dp)) {
            when(type) {
                "support" -> {
                    AppHeader(core); Text("Ajude a manter nossos projetos vivos. Sua contribuição incentiva novos recursos, melhorias e ferramentas independentes. Obrigado por fazer parte dessa história!")
                    PixBlock(core)
                    Text("QR Code e código Pix Copia e Cola ainda não configurados.",style=MaterialTheme.typography.bodySmall)
                    Action("Compartilhar informações",Icons.Default.Share,Modifier.fillMaxWidth()) { core.sharePix() }
                    ActionPair("Apoiadores",Icons.Default.Person,{core.dialog="supporters"},"WhatsApp",Icons.Default.Phone,{core.openUrl(i.whatsappUrl)})
                    Action("Site institucional",Icons.Default.Home,Modifier.fillMaxWidth()) { core.openUrl(i.website) }
                }
                "supporters" -> {
                    val visible=core.config.supporters.filter { it.project==null || it.project==core.appId }
                    if(visible.isEmpty()) Text("Seja um dos primeiros a apoiar nossos projetos e fazer parte dessa história.")
                    visible.forEach { s -> Text(s.name,fontWeight=FontWeight.Medium); Text(if(s.project==null) "Apoio geral à AL Sistemas" else core.appName,style=MaterialTheme.typography.bodySmall); s.date?.let { Text(it,style=MaterialTheme.typography.labelSmall) }; if(s.message.isNotBlank()) Text(s.message,style=MaterialTheme.typography.bodySmall); HorizontalDivider() }
                    Text("Obrigado a todos que apoiam o desenvolvimento independente.",style=MaterialTheme.typography.bodySmall)
                }
                "catalog" -> {
                    val projects=core.config.applications.filter { it.id!=core.appId }
                    if(projects.isEmpty()) Text("Conheça os demais aplicativos no portal institucional. O catálogo integrado será disponibilizado quando a API estiver configurada.")
                    projects.forEach { p -> Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(8.dp)) { Icon(Icons.Default.Info,null,Modifier.size(28.dp)); Column(Modifier.weight(1f)) { Text(p.name,fontWeight=FontWeight.Medium); Text(listOfNotNull(p.platform,p.version).joinToString(" • "),style=MaterialTheme.typography.labelSmall) } }; Text(p.description,style=MaterialTheme.typography.bodySmall); Action("Conhecer",Icons.Default.Info,Modifier.fillMaxWidth()){core.openUrl(p.url)}; p.download?.let { url -> Action("Download oficial",Icons.Default.ArrowForward,Modifier.fillMaxWidth()){core.openUrl(url)} }; HorizontalDivider() }
                    Action("Portal AL Sistemas",Icons.Default.Home,Modifier.fillMaxWidth()) { core.openUrl(i.website) }
                }
                "announcements" -> {
                    val revision=core.revision
                    val items=remember(core.config,revision,core.promotions) { core.repository.eligible(core.config,core.installed) }
                    if(items.isEmpty()) Text("Nenhum comunicado disponível.")
                    items.forEach { a -> Text(a.title,fontWeight=FontWeight.Medium); Text(if(core.repository.seen(a)) "Lido" else "Novo",style=MaterialTheme.typography.labelSmall); Text(a.message.take(180),style=MaterialTheme.typography.bodySmall); Action("Ler comunicado",Icons.Default.Info,Modifier.fillMaxWidth()){core.openAnnouncement(a)}; HorizontalDivider() }
                }
                "announcement" -> core.announcement?.let { a -> Text(a.message); a.link?.let { link -> Action("Abrir link",Icons.Default.ArrowForward,Modifier.fillMaxWidth()){core.openUrl(link)} }; if(a.dismissible) TextButton(onClick={core.dismissAnnouncement()}) { Text("Dispensar comunicado") } }
                "licenses" -> {
                    Text("SymSpellKt — MIT\nJetpack Compose / AndroidX — Apache 2.0\nFrequencyWords — CC BY-SA 4.0 (dados adaptados de OpenSubtitles 2018).")
                    Action("Licenças do código-fonte",Icons.Default.Info,Modifier.fillMaxWidth()){core.openUrl(i.repository)}
                }
                "privacy" -> { Text("As informações institucionais são públicas. Não são enviados textos digitados, clipboard ou dicionário pessoal. A API futura apenas consultará configurações públicas por HTTPS; nenhuma doação é monitorada ou confirmada pelo aplicativo."); Action("Privacidade do teclado",Icons.Default.Lock,Modifier.fillMaxWidth()){core.dialog=null;onPrivacy()} }
            }
        }
    },confirmButton={TextButton(onClick={core.dialog=null}){Text(if(type=="welcome" || type=="updated") "Continuar" else "Fechar")}},dismissButton={
        if((type=="welcome" || type=="updated" || type=="supporters") && core.config.donationsEnabled) TextButton(onClick={core.dialog="support"}){Text("Apoiar")}
        else if(type=="announcement") TextButton(onClick={core.dialog="announcements"}){Text("Comunicados")}
    })
}
