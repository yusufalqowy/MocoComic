package yu.desk.mococomic.presentation.crash

import android.content.Context
import android.content.Intent
import android.util.Log

class GlobalExceptionHandler private constructor(
	private val applicationContext: Context,
	private val defaultHandler: Thread.UncaughtExceptionHandler,
	private val activityToBeLaunched: Class<*>,
) : Thread.UncaughtExceptionHandler {
	override fun uncaughtException(thread: Thread, exception: Throwable) {
		launchActivity(applicationContext, activityToBeLaunched, exception)
		defaultHandler.uncaughtException(thread, exception)
	}

	private fun launchActivity(
		applicationContext: Context,
		activity: Class<*>,
		exception: Throwable,
	) {
		val intent =
			Intent(applicationContext, activity).apply {
				putExtra(INTENT_EXTRA, exception.stackTraceToString())
				addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
				addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK)
			}
		applicationContext.startActivity(intent)
	}

	companion object {
		private const val INTENT_EXTRA = "Throwable"

		fun initialize(
			applicationContext: Context,
			activityToBeLaunched: Class<*>,
		) {
			val handler =
				GlobalExceptionHandler(
					applicationContext,
					Thread.getDefaultUncaughtExceptionHandler() as Thread.UncaughtExceptionHandler,
					activityToBeLaunched,
				)
			Thread.setDefaultUncaughtExceptionHandler(handler)
		}

		fun getThrowableFromIntent(intent: Intent): Throwable? {
			return try {
				Throwable(message = intent.getStringExtra(INTENT_EXTRA)!!)
			} catch (e: Exception) {
				Log.e("GlobalExceptionHandler", "Wasn't able to retrieve throwable from intent")
				null
			}
		}
	}
}