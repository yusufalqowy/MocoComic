package yu.desk.mococomic.utils

import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.core.content.FileProvider
import com.google.type.DateTime
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext
import yu.desk.mococomic.BuildConfig
import java.io.File
import java.time.OffsetDateTime
import java.time.ZoneId
import java.util.Calendar
import java.util.Date

class CrashLogUtil(
	private val context: Context,
) {
	suspend fun shareLogs(exception: Throwable? = null) =
		withContext(NonCancellable) {
			try {
				val file = context.createFileInCacheDir("moco_komik_crash_logs.txt")

				file.appendText(getDebugInfo() + "\n\n")
				exception?.let { file.appendText("$it\n\n") }

				Runtime.getRuntime().exec("logcat *:E -d -v year -v zone -f ${file.absolutePath}").waitFor()

				val uri = file.getUriCompat(context)
				context.startActivity(uri.toShareIntent(context, "text/plain"))
			} catch (e: Throwable) {
				e.printStackTrace()
				withContext(Dispatchers.Main) { Toast.makeText(context, "Failed to get logs", Toast.LENGTH_SHORT).show() }
			}
		}

	fun Uri.toShareIntent(context: Context, type: String = "image/*", message: String? = null): Intent {
		val uri = this

		val shareIntent =
			Intent(Intent.ACTION_SEND).apply {
				when (uri.scheme) {
					"http", "https" -> {
						putExtra(Intent.EXTRA_TEXT, uri.toString())
					}

					"content" -> {
						message?.let { putExtra(Intent.EXTRA_TEXT, it) }
						putExtra(Intent.EXTRA_STREAM, uri)
					}
				}
				clipData = ClipData.newRawUri(null, uri)
				setType(type)
				flags = Intent.FLAG_GRANT_READ_URI_PERMISSION
			}

		return Intent.createChooser(shareIntent, "Share").apply {
			flags = Intent.FLAG_ACTIVITY_NEW_TASK
		}
	}

	fun Context.createFileInCacheDir(name: String): File {
		val file = File(externalCacheDir, name)
		if (file.exists()) {
			file.delete()
		}
		file.createNewFile()
		return file
	}

	fun File.getUriCompat(context: Context): Uri {
		return FileProvider.getUriForFile(context, BuildConfig.APPLICATION_ID + ".provider", this)
	}

	fun getDebugInfo(): String {
		return """
			App ID: ${BuildConfig.APPLICATION_ID}
			App version: ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})
			Android version: ${Build.VERSION.RELEASE} (SDK ${Build.VERSION.SDK_INT}; build ${Build.DISPLAY})
			Device brand: ${Build.BRAND}
			Device manufacturer: ${Build.MANUFACTURER}
			Device name: ${Build.DEVICE} (${Build.PRODUCT})
			Device model: ${Build.MODEL}
			Current time: ${Date()}
			""".trimIndent()
	}
}