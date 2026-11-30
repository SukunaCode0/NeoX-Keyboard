package helium314.keyboard.latin.ai
// Visible opt-in learning only. Default OFF. View + clear in settings.
// SPDX-License-Identifier: GPL-3.0-only
import android.content.SharedPreferences

object AiLearningManager {
  const val PREF_AI_LEARN_ENABLED = "pref_ai_learn_enabled"
  const val PREF_AI_INCLUDE_STYLE = "pref_ai_include_style"
  const val PREF_AI_STYLE_PROMPT = "pref_ai_style_prompt"
  const val PREF_AI_PROFILE_JSON = "pref_ai_profile_json"

  fun isEnabled(prefs: SharedPreferences) =
    prefs.getBoolean(PREF_AI_LEARN_ENABLED, false)

  fun stylePrompt(prefs: SharedPreferences): String? {
    if (!prefs.getBoolean(PREF_AI_INCLUDE_STYLE, false)) return null
    // never attach when incognito is handled by caller; empty = no attach
    return prefs.getString(PREF_AI_STYLE_PROMPT, null)?.takeIf { it.isNotBlank() }
  }

  fun profileSnapshot(prefs: SharedPreferences): String =
    prefs.getString(PREF_AI_PROFILE_JSON, "{}") ?: "{}"

  fun clear(prefs: SharedPreferences) {
    prefs.edit().remove(PREF_AI_PROFILE_JSON).remove(PREF_AI_STYLE_PROMPT).apply()
  }
  // Phase-3 hooks into UserHistoryDictionary here. Never runs in incognito. Never uploads by itself.
}
