package com.alsistemas.core

import org.json.JSONArray
import org.json.JSONObject
import java.time.Instant

internal data class CoreIdentity(val organization: String, val country: String, val developer: String, val description: String,
    val email: String, val whatsapp: String, val whatsappUrl: String, val website: String, val developerWebsite: String,
    val pixKey: String, val pixKeyType: String, val repository: String)
internal data class CoreSupporter(val id: String, val name: String, val message: String, val date: String?, val project: String?)
internal data class CoreApplication(val id: String, val name: String, val description: String, val platform: String, val version: String?, val url: String, val download: String?, val icon: String?)
internal data class CoreConfig(val configVersion: Long, val updatedAt: Instant, val identity: CoreIdentity,
    val welcome: Boolean, val welcomeMessage: String?, val updateNotice: Boolean, val announcementsEnabled: Boolean, val catalogEnabled: Boolean, val donationsEnabled: Boolean,
    val supporters: List<CoreSupporter>, val applications: List<CoreApplication>, val announcements: List<CoreAnnouncement>)

/** Schema v1. The bundled identity, official contacts and payment destination are authoritative until signed configuration exists. */
internal object CoreConfigParser {
    private val idPattern = Regex("[A-Za-z0-9_.-]{1,100}")
    private fun JSONObject.string(key: String, max: Int, required: Boolean = true): String? {
        if (!has(key) || isNull(key)) { require(!required) { "Campo ausente: $key" }; return null }
        val s = get(key) as? String ?: error("Campo inválido: $key")
        require(s.length <= max && (!required || s.isNotBlank())) { "Campo inválido: $key" }; return s
    }
    private fun JSONObject.bool(key: String, fallback: Boolean): Boolean = if (!has(key)) fallback else get(key) as? Boolean ?: error("Booleano inválido: $key")
    private fun JSONObject.number(key: String, fallback: Long? = null): Long {
        if (!has(key)) return fallback ?: error("Campo ausente: $key")
        val value = get(key); require(value is Int || value is Long) { "Número inteiro inválido: $key" }; return (value as Number).toLong()
    }
    private fun JSONObject.obj(key: String): JSONObject = if (!has(key)) JSONObject() else getJSONObject(key)
    private fun JSONObject.link(key: String, required: Boolean = false): String? = string(key,2048,required)?.let { CorePolicy.https(it) ?: error("Link inválido: $key") }
    private fun JSONObject.id(key: String = "id"): String = string(key,100)!!.also { require(idPattern.matches(it)) }
    private fun JSONObject.date(key: String, required: Boolean = true): Instant? = string(key,40,required)?.let(Instant::parse)
    private fun JSONObject.items(key: String, max: Int): List<JSONObject> {
        val a = if (!has(key)) JSONArray() else getJSONArray(key); require(a.length() <= max)
        return (0 until a.length()).map { a.getJSONObject(it) }.also { list -> require(list.map { it.id() }.distinct().size == list.size) }
    }
    private fun JSONObject.targets(): Set<String> {
        val a = if (!has("targets")) JSONArray() else getJSONArray("targets"); require(a.length() <= 100)
        return (0 until a.length()).map { (a.get(it) as? String ?: error("Destino inválido")).also { s -> require(idPattern.matches(s)) } }.toSet()
    }
    fun parse(raw: String, appId: String, trusted: CoreConfig? = null): CoreConfig {
        require(raw.toByteArray(Charsets.UTF_8).size <= CorePolicy.MAX_CONFIG_BYTES)
        val root = JSONObject(raw); require(root.number("schemaVersion") == 1L)
        val version = root.number("configVersion"); require(version in 1..1_000_000_000)
        val updated = root.date("updatedAt")!!
        val app = root.obj("appConfig").obj(appId)
        val donation = root.obj("donations")
        val identity = trusted?.identity ?: run {
            val org = root.getJSONObject("organization"); val dev = root.getJSONObject("developer"); val c = root.getJSONObject("contacts")
            CoreIdentity(org.string("name",100)!!,org.string("country",100)!!,dev.string("name",100)!!,dev.string("description",200)!!,
                c.string("email",200)!!,c.string("whatsapp",40)!!,c.link("whatsappUrl",true)!!,c.link("website",true)!!,c.link("developerWebsite",true)!!,
                donation.string("pixKey",200)!!,donation.string("pixKeyType",40)!!,app.link("repository",true)!!)
        }
        val supporters = root.items("supporters",200).filter { it.bool("published",false) }.map {
            CoreSupporter(it.id(), if (it.bool("nameAuthorized",false)) it.string("name",100,false)?.takeIf(String::isNotBlank) ?: "Anônimo" else "Anônimo",
                if(it.bool("messageAuthorized",false)) it.string("message",400,false).orEmpty() else "",
                if(it.bool("dateAuthorized",false)) it.date("date",false)?.toString()?.take(10) else null,
                it.string("projectId",100,false)?.also { s -> require(idPattern.matches(s)) })
        }
        val applications = root.items("applications",100).map {
            CoreApplication(it.id(),it.string("name",100)!!,it.string("description",500)!!,it.string("platform",80)!!,it.string("version",60,false),it.link("url",true)!!,it.link("downloadUrl"),it.link("iconUrl"))
        }
        val announcements = root.items("announcements",100).map {
            val type = it.string("type",40)!!
            require(type in setOf("information","news","launch","maintenance","important","known_issue","fix","support","new_projects","promotion"))
            val priority = it.number("priority",0).also { n -> require(n in 0..3) }.toInt()
            val published = it.date("publishedAt")!!; val expires = it.date("expiresAt",false); require(expires == null || expires > published)
            val min = it.string("minVersion",60,false)?.let { v -> CorePolicy.versionCode(v) ?: error("Versão mínima inválida") }
            val max = it.string("maxVersion",60,false)?.let { v -> CorePolicy.versionCode(v) ?: error("Versão máxima inválida") }
            require(min == null || max == null || min <= max)
            CoreAnnouncement(it.id(),it.string("title",120)!!,it.string("message",2000)!!,type,priority,published,expires,it.targets(),min,max,it.link("link"),it.bool("dismissible",true),
                it.number("repeatHours",0).also { n -> require(n in 0..720) }.toInt(),type in setOf("support","promotion","new_projects","launch"))
        }
        return CoreConfig(version,updated,identity,app.bool("welcomeEnabled",trusted?.welcome ?: true),app.string("welcomeMessage",500,false),app.bool("updateNoticeEnabled",trusted?.updateNotice ?: true),
            app.bool("announcementsEnabled",trusted?.announcementsEnabled ?: true),app.bool("catalogEnabled",trusted?.catalogEnabled ?: true),
            donation.bool("enabled",trusted?.donationsEnabled ?: true),supporters,applications,announcements)
    }
    /** The public server must omit private data. Additionally do not persist unauthorized supporter fields or unsigned payment data. */
    fun cachePayload(raw: String): String {
        val root=JSONObject(raw)
        root.remove("organization"); root.remove("developer"); root.remove("contacts")
        val donation=root.obj("donations")
        root.put("donations",JSONObject().put("enabled",donation.bool("enabled",true)))
        val publicSupporters=JSONArray()
        root.items("supporters",200).filter { it.bool("published",false) }.forEach { source ->
            val item=JSONObject().put("id",source.id()).put("published",true)
            listOf("name" to "nameAuthorized","message" to "messageAuthorized","date" to "dateAuthorized").forEach { (field,flag) ->
                if(source.bool(flag,false) && source.has(field) && !source.isNull(field)) item.put(flag,true).put(field,source.get(field))
            }
            if(source.has("projectId") && !source.isNull("projectId")) item.put("projectId",source.get("projectId"))
            publicSupporters.put(item)
        }
        root.put("supporters",publicSupporters)
        return root.toString()
    }

}
