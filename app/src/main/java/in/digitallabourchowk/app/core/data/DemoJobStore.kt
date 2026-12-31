package `in`.digitallabourchowk.app.core.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class DemoJob(val id: String, val title: String, val locality: String, val wage: String, val description: String, val createdAt: Long)

object DemoJobStore {
    private const val PREFS = "digital_labour_chowk_demo"
    private const val KEY_JOBS = "created_jobs_v1"
    fun load(context: Context): List<DemoJob> = runCatching {
        val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY_JOBS, "[]") ?: "[]"
        val array = JSONArray(raw)
        (0 until array.length()).mapNotNull { index ->
            val item = array.optJSONObject(index) ?: return@mapNotNull null
            DemoJob(item.optString("id"), item.optString("title"), item.optString("locality"), item.optString("wage"), item.optString("description"), item.optLong("createdAt"))
                .takeIf { it.id.isNotBlank() && it.title.isNotBlank() }
        }
    }.getOrDefault(emptyList())
    fun save(context: Context, jobs: List<DemoJob>) {
        val array = JSONArray()
        jobs.forEach { job -> array.put(JSONObject().apply {
            put("id", job.id); put("title", job.title); put("locality", job.locality)
            put("wage", job.wage); put("description", job.description); put("createdAt", job.createdAt)
        }) }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY_JOBS, array.toString()).apply()
    }
}