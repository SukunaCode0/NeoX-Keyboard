package helium314.keyboard.latin.ai
// WHERE YOUR API KEYS LIVE - NOT in git.
// Enter on phone: Settings -> AI screen. Stored in private SharedPreferences only.
// SPDX-License-Identifier: GPL-3.0-only
object AiEndpoints {
  const val DEEPSEEK_URL = "https://deepseek-aow7.onrender.com/v1/chat/completions"
  const val DEEPSEEK_MODEL = "deepseek-chat"
  const val NVIDIA_URL = "https://integrate.api.nvidia.com/v1/chat/completions"
  // NVIDIA model set in settings, e.g. meta/llama-3.1-70b-instruct
  const val POLLINATIONS_URL = "https://text.pollinations.ai/"
}
