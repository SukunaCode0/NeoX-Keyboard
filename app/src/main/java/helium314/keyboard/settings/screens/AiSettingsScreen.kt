package helium314.keyboard.settings.screens
// SPDX-License-Identifier: GPL-3.0-only
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.edit
import helium314.keyboard.latin.ai.AiLearningManager
import helium314.keyboard.latin.utils.prefs

@Composable
fun AiSettingsScreen(onClickBack: () -> Unit) {
  val ctx=LocalContext.current; val prefs=remember{ctx.prefs()}
  var provider by remember{mutableStateOf(prefs.getString("pref_ai_provider","deepseek")?:"deepseek")}
  var endpoint by remember{mutableStateOf(prefs.getString("pref_ai_endpoint","https://deepseek-aow7.onrender.com/v1/chat/completions")?:"")}
  var model by remember{mutableStateOf(prefs.getString("pref_ai_model","deepseek-chat")?:"")}
  var apiKey by remember{mutableStateOf(prefs.getString("pref_ai_api_key","")?:"")}
  var learn by remember{mutableStateOf(prefs.getBoolean(AiLearningManager.PREF_AI_LEARN_ENABLED,false))}
  var includeStyle by remember{mutableStateOf(prefs.getBoolean(AiLearningManager.PREF_AI_INCLUDE_STYLE,false))}
  var stylePrompt by remember{mutableStateOf(prefs.getString(AiLearningManager.PREF_AI_STYLE_PROMPT,"")?:"")}
  fun save()=prefs.edit{
    putString("pref_ai_provider",provider); putString("pref_ai_endpoint",endpoint)
    putString("pref_ai_model",model); putString("pref_ai_api_key",apiKey)
    putBoolean(AiLearningManager.PREF_AI_LEARN_ENABLED,learn)
    putBoolean(AiLearningManager.PREF_AI_INCLUDE_STYLE,includeStyle)
    putString(AiLearningManager.PREF_AI_STYLE_PROMPT,stylePrompt)
  }
  Column(Modifier.fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState())){
    Text("AI (personal fork)",style=MaterialTheme.typography.titleLarge)
    Text("Keys stay on device in private prefs. Never committed. Only text you press Send on is sent.")
    Spacer(Modifier.height(12.dp))
    Text("Provider: deepseek / nvidia / pollinations")
    OutlinedTextField(provider,{provider=it;save()},Modifier.fillMaxWidth(),label={Text("provider")})
    OutlinedTextField(endpoint,{endpoint=it;save()},Modifier.fillMaxWidth(),label={Text("endpoint URL")})
    OutlinedTextField(model,{model=it;save()},Modifier.fillMaxWidth(),label={Text("model")})
    OutlinedTextField(apiKey,{apiKey=it;save()},Modifier.fillMaxWidth(),label={Text("API key (device only)")},singleLine=true)
    Text("Presets: deepseek=https://deepseek-aow7.onrender.com/v1/chat/completions + deepseek-chat | nvidia=https://integrate.api.nvidia.com/v1/chat/completions | pollinations=no key",style=MaterialTheme.typography.bodySmall)
    HorizontalDivider(Modifier.padding(vertical=12.dp))
    Row{Text("Visible learning");Spacer(Modifier.weight(1f));Switch(learn,{learn=it;save()})}
    Row{Text("Include my style in requests");Spacer(Modifier.weight(1f));Switch(includeStyle,{includeStyle=it;save()})}
    OutlinedTextField(stylePrompt,{stylePrompt=it;save()},Modifier.fillMaxWidth(),label={Text("My style (e.g. prefer short replies)")})
    Text("What AI knows: "+AiLearningManager.profileSnapshot(prefs),style=MaterialTheme.typography.bodySmall)
    Button(onClick={AiLearningManager.clear(prefs)},Modifier.padding(top=8.dp)){Text("Clear learned data")}
    Spacer(Modifier.height(16.dp))
    Button(onClick=onClickBack){Text("Back")}
  }
}
