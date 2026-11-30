package helium314.keyboard.latin.ai
// Phase-1 skeleton: visible AI chat. No auto-send, no background work.
// SPDX-License-Identifier: GPL-3.0-only
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import helium314.keyboard.latin.utils.prefs
import kotlinx.coroutines.launch

class AiChatActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    setContent {
      MaterialTheme {
        Surface(Modifier.fillMaxSize()) {
          AiChatScreen(onClose = { finish() })
        }
      }
    }
  }
}

@Composable
fun AiChatScreen(onClose: () -> Unit) {
  val ctx = LocalContext.current
  val prefs = remember { ctx.prefs() }
  val scope = rememberCoroutineScope()
  var input by remember { mutableStateOf("") }
  var log by remember { mutableStateOf(listOf<Pair<String,String>>(Pair("ai","Hi! AI is opt-in. Keys: Settings > AI. Learning: OFF by default."))) }
  var busy by remember { mutableStateOf(false) }
  Column(Modifier.fillMaxSize().padding(12.dp)) {
    Row { Text("AI Chat (personal fork)", style = MaterialTheme.typography.titleMedium); Spacer(Modifier.weight(1f)); TextButton(onClick = onClose){ Text("Close") } }
    Text("Provider: "+(prefs.getString("pref_ai_provider","deepseek")?:"deepseek")+" | learning: "+(if(prefs.getBoolean("pref_ai_learn_enabled",false)) "ON (visible)" else "OFF"), style = MaterialTheme.typography.bodySmall)
    LazyColumn(Modifier.weight(1f)) { items(log){ (who,msg)-> Text((if(who=="me") "You: " else "AI: ")+msg, modifier=Modifier.padding(4.dp)) } }
    if(busy) LinearProgressIndicator(Modifier.fillMaxWidth())
    Row {
      OutlinedTextField(input,{input=it},Modifier.weight(1f),placeholder={Text("Ask...")},singleLine=false,maxLines=4)
      Spacer(Modifier.width(8.dp))
      Button(onClick={
        if(input.isBlank()||busy) return@Button
        val q=input; input=""; busy=true
        log=log+Pair("me",q)
        scope.launch{
          try{
            val provider=AiProviderFactory.fromPrefs(ctx)
            val style=AiLearningManager.stylePrompt(prefs)
            val ans=provider.chat(listOf(AiMsg("user",q)),style)
            log=log+Pair("ai",ans)
          }catch(e:Exception){ log=log+Pair("ai","Error: "+(e.message?:"unknown")) }
          finally{ busy=false }
        }
      }){ Text("Send") }
    }
    Text("Only what you press Send on is sent. Incognito = no style attached.", style=MaterialTheme.typography.bodySmall)
  }
}
