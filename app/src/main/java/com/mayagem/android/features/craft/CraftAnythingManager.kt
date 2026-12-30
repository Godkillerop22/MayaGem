package com.mayagem.android.features.craft

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import java.util.UUID

@Serializable
data class CraftedApp(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val prompt: String,
    val htmlContent: String,
    val createdAt: Long = System.currentTimeMillis()
)

class CraftAnythingManager(private val context: Context) {
    private val json = Json { ignoreUnknownKeys = true; prettyPrint = true }
    private val file: File get() = File(context.filesDir, "crafted_apps.json")

    private val _apps = MutableStateFlow<List<CraftedApp>>(emptyList())
    val apps: StateFlow<List<CraftedApp>> = _apps.asStateFlow()

    init {
        load()
    }

    private fun load() {
        val loaded = if (file.exists()) {
            runCatching { json.decodeFromString<List<CraftedApp>>(file.readText()) }.getOrNull()
        } else null

        _apps.value = loaded ?: listOf(
            CraftedApp(
                id = "starter_story_studio",
                title = "9:16 Daily Story Studio",
                prompt = "9:16 quote poster generator for MayaGem Social Media",
                htmlContent = """
                    <!DOCTYPE html><html><head><meta name="viewport" content="width=device-width, initial-scale=1">
                    <style>
                      body{margin:0;padding:16px;font-family:system-ui;background:#E8EEF5;color:#1E293B;display:flex;flex-direction:column;align-items:center}
                      .poster{width:270px;height:480px;border-radius:24px;background:linear-gradient(160deg,#0F172A,#1E3A8A,#3B82F6);color:#fff;padding:24px;box-sizing:border-box;display:flex;flex-direction:column;justify-content:space-between;box-shadow:0 16px 32px rgba(30,58,138,.35)}
                      .quote{font-size:22px;font-weight:700;line-height:1.4}
                      .handle{font-size:13px;opacity:.85;letter-spacing:.5px}
                      input{width:270px;margin-top:12px;padding:10px;border-radius:12px;border:none;box-shadow:inset 3px 3px 6px #c8d2e0,inset -3px -3px 6px #fff;background:#E8EEF5}
                    </style></head><body>
                    <div class="poster"><div class="handle">MAYA DAILY STORY</div><div class="quote" id="q">"Chhote steps roz lo, badi jeet khud chal ke aayegi."</div><div class="handle" id="h">@tumhara_naam</div></div>
                    <input placeholder="Quote badlo..." oninput="document.getElementById('q').innerText=this.value||'&quot;Keep building.&quot;'">
                    </body></html>
                """.trimIndent()
            ),
            CraftedApp(
                id = "starter_pomodoro",
                title = "Maya Focus Timer",
                prompt = "25 minute Pomodoro focus timer in neumorphic style",
                htmlContent = """
                    <!DOCTYPE html><html><head><meta name="viewport" content="width=device-width, initial-scale=1">
                    <style>
                      body{margin:0;padding:24px;font-family:system-ui;background:#E8EEF5;color:#1E293B;text-align:center}
                      .card{background:#E8EEF5;border-radius:26px;padding:28px;box-shadow:9px 9px 18px #c8d2e0,-9px -9px 18px #fff}
                      .time{font-size:52px;font-weight:800;color:#2563EB;margin:16px 0}
                      button{background:linear-gradient(135deg,#3B82F6,#2563EB);color:#fff;border:none;border-radius:16px;padding:12px 22px;font-size:16px;font-weight:600;margin:6px}
                    </style></head><body>
                    <div class="card"><h2>Focus Timer</h2><div class="time" id="t">25:00</div>
                    <button onclick="start()">Start</button><button onclick="reset()">Reset</button></div>
                    <script>
                      let s=1500,iv=null;
                      function render(){let m=Math.floor(s/60),sec=s%60;document.getElementById('t').innerText=String(m).padStart(2,'0')+':'+String(sec).padStart(2,'0')}
                      function start(){if(iv)return;iv=setInterval(()=>{if(s>0){s--;render()}else{clearInterval(iv);iv=null}},1000)}
                      function reset(){clearInterval(iv);iv=null;s=1500;render()}
                    </script></body></html>
                """.trimIndent()
            )
        )
        save()
    }

    fun saveApp(title: String, prompt: String, html: String): CraftedApp {
        val app = CraftedApp(title = title.trim(), prompt = prompt.trim(), htmlContent = html)
        _apps.value = listOf(app) + _apps.value
        save()
        return app
    }

    fun deleteApp(id: String) {
        _apps.value = _apps.value.filterNot { it.id == id }
        save()
    }

    private fun save() {
        runCatching { file.writeText(json.encodeToString(_apps.value)) }
    }
}
