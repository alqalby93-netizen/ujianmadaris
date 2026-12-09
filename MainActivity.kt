package id.my.rdmmapasasulhuda.exambrowser

import android.annotation.SuppressLint
import android.app.ActivityManager
import android.content.Context
import android.graphics.Bitmap
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.os.Build
import android.os.Bundle
import android.text.InputType
import android.view.KeyEvent
import android.view.View
import android.view.WindowInsets
import android.view.WindowInsetsController
import android.view.WindowManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var webView: WebView
    private lateinit var progressBar: ProgressBar
    private var alarmPlayer: MediaPlayer? = null
    private var isAuthorizedExit = false

    private val EXAM_URL = "https://rdmmapasasulhuda.my.id/"
    private val PROCTOR_PIN = "12345"

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.setFlags(
            WindowManager.LayoutParams.FLAG_SECURE or WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON,
            WindowManager.LayoutParams.FLAG_SECURE or WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
        )

        setContentView(R.layout.activity_main)

        webView = findViewById(R.id.webView)
        progressBar = findViewById(R.id.progressBar)
        val btnExit: Button = findViewById(R.id.btnExit)
        val btnRefresh: Button = findViewById(R.id.btnRefresh)

        setupFullScreen()
        setupWebView()
        activateScreenPinning()

        btnRefresh.setOnClickListener {
            webView.reload()
        }

        btnExit.setOnClickListener {
            showFirstExitConfirmation()
        }
    }

    private fun setupWebView() {
        val settings: WebSettings = webView.settings
        settings.javaScriptEnabled = true
        settings.domStorageEnabled = true
        settings.databaseEnabled = true
        settings.useWideViewPort = true
        settings.loadWithOverviewMode = true
        settings.setSupportZoom(false)
        settings.builtInZoomControls = false
        settings.displayZoomControls = false
        settings.cacheMode = WebSettings.LOAD_NO_CACHE

        webView.setOnLongClickListener { true }
        webView.isLongClickable = false

        webView.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                val url = request?.url.toString()
                return if (url.contains("rdmmapasasulhuda.my.id")) {
                    false
                } else {
                    Toast.makeText(this@MainActivity, "Akses ke luar domain ujian diblokir!", Toast.LENGTH_SHORT).show()
                    true
                }
            }

            override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                progressBar.visibility = View.VISIBLE
            }

            override fun onPageFinished(view: WebView?, url: String?) {
                progressBar.visibility = View.GONE
            }
        }

        webView.webChromeClient = WebChromeClient()
        webView.loadUrl(EXAM_URL)
    }

    private fun setupFullScreen() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            window.insetsController?.let {
                it.hide(WindowInsets.Type.statusBars() or WindowInsets.Type.navigationBars())
                it.systemBarsBehavior = WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            }
        } else {
            @Suppress("DEPRECATION")
            window.decorView.systemUiVisibility = (
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                or View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                or View.SYSTEM_UI_FLAG_FULLSCREEN
            )
        }
    }

    private fun activateScreenPinning() {
        val activityManager = getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        if (activityManager.lockTaskModeState == ActivityManager.LOCK_TASK_MODE_NONE) {
            try {
                startLockTask()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    override fun onPause() {
        super.onPause()
        if (!isAuthorizedExit) {
            triggerMaxVolumeAlarm()
        }
    }

    override fun onStop() {
        super.onStop()
        if (!isAuthorizedExit) {
            triggerMaxVolumeAlarm()
        }
    }

    override fun onResume() {
        super.onResume()
        setupFullScreen()
        activateScreenPinning()

        if (alarmPlayer?.isPlaying == true) {
            AlertDialog.Builder(this)
                .setTitle("PERINGATAN PELANGGARAN!")
                .setMessage("Anda terdeteksi mencoba keluar dari aplikasi ujian. Aktivitas ini tercatat. Matikan alarm dengan menekan tombol di bawah.")
                .setCancelable(false)
                .setPositiveButton("SAYA MENGERTI") { dialog, _ ->
                    stopAlarm()
                    dialog.dismiss()
                }
                .show()
        }
    }

    private fun triggerMaxVolumeAlarm() {
        try {
            val audioManager = getSystemService(Context.AUDIO_SERVICE) as AudioManager
            val maxAlarmVol = audioManager.getStreamMaxVolume(AudioManager.STREAM_ALARM)
            val maxMusicVol = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
            audioManager.setStreamVolume(AudioManager.STREAM_ALARM, maxAlarmVol, 0)
            audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, maxMusicVol, 0)

            if (alarmPlayer == null) {
                val alarmUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                    ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)

                alarmPlayer = MediaPlayer().apply {
                    setDataSource(applicationContext, alarmUri)
                    setAudioStreamType(AudioManager.STREAM_ALARM)
                    isLooping = true
                    prepare()
                    start()
                }
            } else if (alarmPlayer?.isPlaying == false) {
                alarmPlayer?.start()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun stopAlarm() {
        alarmPlayer?.let {
            if (it.isPlaying) {
                it.stop()
            }
            it.release()
        }
        alarmPlayer = null
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        if (webView.canGoBack()) {
            webView.goBack()
        } else {
            Toast.makeText(this, "Gunakan tombol KELUAR di pojok kanan atas untuk mengakhiri ujian.", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        if (keyCode == KeyEvent.KEYCODE_VOLUME_DOWN || keyCode == KeyEvent.KEYCODE_VOLUME_UP) {
            return true
        }
        return super.onKeyDown(keyCode, event)
    }

    private fun showFirstExitConfirmation() {
        AlertDialog.Builder(this)
            .setTitle("Konfirmasi Keluar (1/2)")
            .setMessage("Apakah Anda yakin sudah menyelesaikan seluruh soal dan ingin keluar dari aplikasi ujian?")
            .setCancelable(false)
            .setNegativeButton("Batal") { dialog, _ -> dialog.dismiss() }
            .setPositiveButton("Ya, Lanjutkan") { dialog, _ ->
                dialog.dismiss()
                showSecondExitConfirmation()
            }
            .show()
    }

    private fun showSecondExitConfirmation() {
        val inputPin = EditText(this).apply {
            inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_VARIATION_PASSWORD
            hint = "Masukkan PIN Pengawas"
        }

        AlertDialog.Builder(this)
            .setTitle("Verifikasi Pengawas (2/2)")
            .setMessage("Masukkan PIN Pengawas untuk menutup aplikasi secara sah:")
            .setView(inputPin)
            .setCancelable(false)
            .setNegativeButton("Batal") { dialog, _ -> dialog.dismiss() }
            .setPositiveButton("Verifikasi & Keluar") { dialog, _ ->
                val enteredPin = inputPin.text.toString()
                if (enteredPin == PROCTOR_PIN) {
                    isAuthorizedExit = true
                    stopAlarm()
                    try {
                        stopLockTask()
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                    dialog.dismiss()
                    finishAndRemoveTask()
                } else {
                    Toast.makeText(this, "PIN Salah! Akses keluar ditolak.", Toast.LENGTH_LONG).show()
                }
            }
            .show()
    }

    override fun onDestroy() {
        super.onDestroy()
        stopAlarm()
    }
}
