package expo.modules.localdownloader

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.app.RemoteInput
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity

/**
 * The notification's way in: a tap takes the clipboard's URL, the "Add URL" field hands one
 * over, and failing both the user types one. A private download asks for the vault's unlock
 * here, before it starts, since its bytes go into the vault when it ends.
 */
class QuickDownloadCaptureActivity : FragmentActivity() {
  private val handler = Handler(Looper.getMainLooper())
  private var autoStartEnabled: Boolean = true
  private var autoAttemptScheduled: Boolean = false
  private var autoAttemptCount: Int = 0
  /** The unlock prompt is up: the screen is covered by it, not left. */
  private var unlocking: Boolean = false
  private lateinit var rootView: View
  private lateinit var statusView: TextView
  private lateinit var inputView: EditText

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    overridePendingTransition(0, 0)
    setContentView(R.layout.local_downloader_quick_capture)
    rootView = findViewById(R.id.quick_capture_root)
    setFinishOnTouchOutside(true)

    statusView = findViewById(R.id.quick_capture_status)
    inputView = findViewById(R.id.quick_capture_input)
    val cancelButton = findViewById<Button>(R.id.quick_capture_cancel)
    val downloadButton = findViewById<Button>(R.id.quick_capture_download)

    val clipboardUrl = LocalDownloaderModule.peekClipboardUrl(this)
    if (!clipboardUrl.isNullOrBlank()) {
      inputView.setText(clipboardUrl)
    }

    cancelButton.setOnClickListener {
      LocalDownloaderModule.reportQuickActionReason("QUICK_CAPTURE_CANCELLED")
      finish()
    }

    downloadButton.setOnClickListener {
      val url = inputView.text?.toString()?.trim().orEmpty()
      capture(url, "manual")
    }

    begin(intent)
  }

  override fun onResume() {
    super.onResume()
    scheduleClipboardAutoAttempt()
  }

  override fun onNewIntent(intent: Intent) {
    super.onNewIntent(intent)
    setIntent(intent)
    if (unlocking) return
    autoAttemptCount = 0
    autoAttemptScheduled = false
    setFinishOnTouchOutside(true)
    begin(intent)
    scheduleClipboardAutoAttempt()
  }

  // What android:noHistory did, less the prompt: the device's PIN screen covers this one,
  // and leaving with it would drop the unlock and the download with it.
  override fun onStop() {
    super.onStop()
    if (!unlocking && !isChangingConfigurations) finish()
  }

  override fun onDestroy() {
    handler.removeCallbacksAndMessages(null)
    super.onDestroy()
  }

  private fun begin(intent: Intent?) {
    val typed = intent?.let { RemoteInput.getResultsFromIntent(it) }
      ?.getCharSequence(DownloadNotificationController.REMOTE_INPUT_URL_KEY)
      ?.toString()
    if (typed != null) {
      autoStartEnabled = false
      rootView.visibility = View.INVISIBLE
      if (typed.isBlank()) {
        LocalDownloaderModule.reportQuickActionReason("INVALID_QUICK_URL")
        finish()
      } else {
        inputView.setText(typed)
        capture(typed, "manual")
      }
      return
    }
    autoStartEnabled = intent?.getBooleanExtra(EXTRA_AUTOSTART, true) ?: true
    if (!autoStartEnabled) {
      showManualEntry("Paste a URL and tap Download.")
      return
    }
    statusView.text = "Trying clipboard URL..."
    rootView.visibility = View.INVISIBLE
  }

  private fun scheduleClipboardAutoAttempt() {
    if (!autoStartEnabled || autoAttemptScheduled || unlocking || isFinishing || isDestroyed) {
      return
    }
    autoAttemptScheduled = true
    handler.postDelayed({ attemptClipboardAutoStart() }, if (autoAttemptCount == 0) FIRST_ATTEMPT_DELAY_MS else RETRY_DELAY_MS)
  }

  private fun attemptClipboardAutoStart() {
    autoAttemptScheduled = false
    if (!autoStartEnabled || unlocking || isFinishing || isDestroyed) {
      return
    }

    val clipboardUrl = LocalDownloaderModule.peekClipboardUrl(this)
    if (clipboardUrl.isNullOrBlank()) {
      autoAttemptCount += 1
      Log.d(TAG, "Clipboard quick attempt failed (empty), try=$autoAttemptCount/$MAX_CLIPBOARD_ATTEMPTS")
      if (autoAttemptCount < MAX_CLIPBOARD_ATTEMPTS) {
        scheduleClipboardAutoAttempt()
      } else {
        showManualEntry(LocalDownloaderModule.quickReasonToMessage("NO_CLIPBOARD_URL"))
      }
      return
    }

    if (LocalDownloaderModule.quickDownloadNeedsUnlock(this)) {
      // The URL is chosen. The prompt pauses this screen, and the resume must not try again.
      autoStartEnabled = false
      capture(clipboardUrl, "clipboard")
      return
    }

    val result = LocalDownloaderModule.onQuickUrlCaptured(this, clipboardUrl, "clipboard")
    if (result["accepted"] == true) {
      showResultToast(result)
      finish()
      return
    }

    val reason = result["reason"]?.toString()
    Log.d(TAG, "Clipboard quick attempt rejected reason=$reason")
    if (reason == "NO_CLIPBOARD_URL" && autoAttemptCount < MAX_CLIPBOARD_ATTEMPTS - 1) {
      autoAttemptCount += 1
      scheduleClipboardAutoAttempt()
      return
    }

    showManualEntry(LocalDownloaderModule.quickReasonToMessage(reason))
  }

  /** Starts the download, asking for the vault's unlock first if it would go into a locked one. */
  private fun capture(url: String, captureMode: String) {
    if (!LocalDownloaderModule.quickDownloadNeedsUnlock(this)) {
      submit(url, captureMode)
      return
    }
    unlock { code ->
      if (code == null) submit(url, captureMode) else showManualEntry(LocalDownloaderModule.quickReasonToMessage(code))
    }
  }

  private fun submit(url: String, captureMode: String) {
    val result = LocalDownloaderModule.onQuickUrlCaptured(this, url, captureMode)
    if (result["accepted"] == true) {
      showResultToast(result)
      finish()
    } else {
      showManualEntry(LocalDownloaderModule.quickReasonToMessage(result["reason"]?.toString()))
    }
  }

  /** The vault's own prompt, then the vault opened. [done] gets null, or why it stayed locked. */
  private fun unlock(done: (String?) -> Unit) {
    unlocking = true
    val prompt = BiometricPrompt(
      this,
      ContextCompat.getMainExecutor(this),
      object : BiometricPrompt.AuthenticationCallback() {
        override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
          // The key's unwrap is Keystore work: off the main thread.
          Thread {
            val code = LocalDownloaderModule.openVaultAfterCapturePrompt()
            runOnUiThread {
              unlocking = false
              if (!isFinishing && !isDestroyed) done(code)
            }
          }.start()
        }

        override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
          unlocking = false
          LocalDownloaderModule.reportQuickActionReason("PRIVATE_VAULT_LOCKED")
          if (!isFinishing && !isDestroyed) done("PRIVATE_VAULT_LOCKED")
        }
      },
    )
    val info = BiometricPrompt.PromptInfo.Builder()
      .setTitle("Unlock private vault")
      .setSubtitle("Verify identity to continue")
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
      info.setAllowedAuthenticators(
        BiometricManager.Authenticators.BIOMETRIC_STRONG or BiometricManager.Authenticators.DEVICE_CREDENTIAL
      )
    } else {
      @Suppress("DEPRECATION")
      info.setDeviceCredentialAllowed(true)
    }
    prompt.authenticate(info.build())
  }

  private fun showManualEntry(message: String?) {
    rootView.visibility = View.VISIBLE
    setFinishOnTouchOutside(false)
    statusView.text = message ?: "Paste a URL and tap Download."
    if (inputView.text?.isBlank() != false) {
      val clipboardUrl = LocalDownloaderModule.peekClipboardUrl(this)
      if (!clipboardUrl.isNullOrBlank()) {
        inputView.setText(clipboardUrl)
      }
    }
  }

  private fun showResultToast(result: Map<String, Any?>) {
    val queueSize = (result["queueSize"] as? Number)?.toInt()
    val queueMax = (result["queueMax"] as? Number)?.toInt()
    val message = if (queueSize != null && queueSize > 0 && queueMax != null) {
      "Queued ($queueSize/$queueMax)"
    } else {
      "Download started"
    }
    Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
  }

  companion object {
    const val EXTRA_AUTOSTART = "extra_autostart"
    private const val TAG = "QuickCapture"
    private const val MAX_CLIPBOARD_ATTEMPTS = 8
    private const val FIRST_ATTEMPT_DELAY_MS = 180L
    private const val RETRY_DELAY_MS = 160L
  }
}
