package yu.desk.mococomic.presentation.crash

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import yu.desk.mococomic.MainActivity
import yu.desk.mococomic.R
import yu.desk.mococomic.databinding.ActivityCrashViewBinding
import yu.desk.mococomic.utils.CrashLogUtil

class CrashViewActivity : AppCompatActivity() {
	lateinit var binding: ActivityCrashViewBinding

	override fun onCreate(savedInstanceState: Bundle?) {
		enableEdgeToEdge()
		super.onCreate(savedInstanceState)
		WindowCompat.setDecorFitsSystemWindows(window, false)
		binding = ActivityCrashViewBinding.inflate(layoutInflater)
		initView()
		initListener()
		setContentView(binding.root)
	}

	private fun initListener() {
		binding.apply {
			val exception = GlobalExceptionHandler.getThrowableFromIntent(intent)
			btnRestartApp.setOnClickListener {
				finishAffinity()
				startActivity(Intent(this@CrashViewActivity, MainActivity::class.java))
			}
			btnShareCrash.setOnClickListener {
				lifecycleScope.launch {
					CrashLogUtil(this@CrashViewActivity).shareLogs(exception)
				}
			}
		}
	}

	private fun initView() {
		val exception = GlobalExceptionHandler.getThrowableFromIntent(intent)
		binding.tvException.text = exception.toString()
		binding.tvDescription.text = String.format(getString(R.string.text_crash_screen_description), getString(R.string.app_name))
	}
}