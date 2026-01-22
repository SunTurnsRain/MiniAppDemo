package com.example.hlb

import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.view.animation.AnimationUtils
import android.view.inputmethod.EditorInfo
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout

class MainActivity : AppCompatActivity() {

    private lateinit var usernameEdit: TextInputEditText
    private lateinit var passwordEdit: TextInputEditText
    private lateinit var loginButton: Button

    private lateinit var progressBar: ProgressBar
    private lateinit var errorText: TextView
    private lateinit var usernameLayout: TextInputLayout
    private lateinit var passwordLayout: TextInputLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_login)

        initViews()
        setupAnimations()
        setupListeners()

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.login_card)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    private fun initViews() {
        usernameEdit = findViewById(R.id.et_1)
        passwordEdit = findViewById(R.id.et_2)
        loginButton = findViewById(R.id.btn_login)
        progressBar = findViewById(R.id.login_progress)
        errorText = findViewById(R.id.tv_error)
        usernameLayout = findViewById(R.id.username_layout)
        passwordLayout = findViewById(R.id.password_layout)

        setupInputAnimations()
    }
    private fun setupAnimations() {
        val loginCard = findViewById<View>(R.id.login_card)
        val slideUpAnim = AnimationUtils.loadAnimation(this, R.anim.slide_up)
        val fadeInAnim = AnimationUtils.loadAnimation(this, R.anim.fade_in)

        loginCard.startAnimation(slideUpAnim)

        val topLayout = findViewById<View>(android.R.id.content)
        topLayout.startAnimation(fadeInAnim)
    }
    private fun setupInputAnimations() {
        usernameEdit.setOnFocusChangeListener { _, hasFocus ->
            animateInputLayout(usernameLayout, hasFocus)
        }

        passwordEdit.setOnFocusChangeListener { _, hasFocus ->
            animateInputLayout(passwordLayout, hasFocus)
        }
    }
    private fun animateInputLayout(layout: TextInputLayout, hasFocus: Boolean) {
        if (hasFocus) {
            ObjectAnimator.ofFloat(layout, "scaleX", 1.0f, 1.02f).apply {
                duration = 200
                start()
            }
        } else {
            ObjectAnimator.ofFloat(layout, "scaleX", 1.02f, 1.0f).apply {
                duration = 200
                start()
            }
        }
    }
    private fun setupListeners() {
        loginButton.setOnClickListener {
            attemptLogin()
        }

        passwordEdit.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                attemptLogin()
                true
            } else {
                false
            }
        }

        usernameEdit.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                clearError()
                usernameLayout.error = null
            }
        })

        passwordEdit.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                clearError()
                passwordLayout.error = null
            }
        })

        loginButton.setOnTouchListener { v, event ->
            when (event.action) {
                android.view.MotionEvent.ACTION_DOWN -> {
                    v.animate().scaleX(0.95f).scaleY(0.95f).setDuration(100).start()
                }
                android.view.MotionEvent.ACTION_UP, android.view.MotionEvent.ACTION_CANCEL -> {
                    v.animate().scaleX(1.0f).scaleY(1.0f).setDuration(100).start()
                }
            }
            false
        }
    }

    private fun attemptLogin() {
        val username = usernameEdit.text.toString().trim()
        val password = passwordEdit.text.toString().trim()

        if (validateInput(username, password)) {
            hideKeyboard()
            showLoading(true)
            Handler(Looper.getMainLooper()).postDelayed({
                performLogin(username, password)
            }, 1500)
        }
    }

    private fun validateInput(username: String, password: String): Boolean {
        var isValid = true

        if (username.isEmpty()) {
            usernameLayout.error = "请输入用户名"
            shakeView(usernameLayout)
            isValid = false
        }

        if (password.isEmpty()) {
            passwordLayout.error = "请输入密码"
            shakeView(passwordLayout)
            isValid = false
        }

        return isValid
    }

    private fun performLogin(username: String, password: String) {
        when {
            username == "doctor" && password == "12345" -> {
                loginSuccess()
                navigateToDoctorActivity()
            }
            username in listOf("patient1", "patient2", "patient3", "patient4", "patient5")
                    && password == "12345" -> {
                loginSuccess()
                navigateToPatientActivity(username)
            }
            else -> {
                loginFailed("用户名或密码错误")
            }
        }
    }

    private fun loginSuccess() {
        showLoading(false)
        animateSuccess()
        val loginCard = findViewById<View>(R.id.login_card)
        ObjectAnimator.ofFloat(loginCard, "translationY", 0f, -20f, 0f).apply {
            duration = 300
            start()
        }
    }

    private fun loginFailed(errorMessage: String) {
        showLoading(false)
        showError(errorMessage)

        // 播放错误动画
        val loginCard = findViewById<View>(R.id.login_card)
        ObjectAnimator.ofFloat(loginCard, "translationX", 0f, -10f, 10f, -10f, 10f, 0f).apply {
            duration = 500
            start()
        }
    }
    private fun animateSuccess() {
        // 按钮成功动画
        val successAnimator = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 1000
            addUpdateListener { animation ->
                val progress = animation.animatedValue as Float
                loginButton.translationY = -20f * progress
                loginButton.alpha = 1f - (progress * 0.5f)
            }
        }
        successAnimator.start()
    }

    private fun navigateToDoctorActivity() {
        Handler(Looper.getMainLooper()).postDelayed({
            val intent = Intent(this, DoctorActivity::class.java)
            startActivity(intent)
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
            finish()
        }, 800)
    }

    private fun navigateToPatientActivity(username: String) {
        Handler(Looper.getMainLooper()).postDelayed({
            val intent = Intent(this, PatientActivity::class.java)
            intent.putExtra("USERNAME", username)
            startActivity(intent)
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
            finish()
        }, 800)
    }

    private fun showLoading(show: Boolean) {
        progressBar.visibility = if (show) View.VISIBLE else View.GONE
        loginButton.isEnabled = !show

        if (show) {
            loginButton.text = "登录中..."
            progressBar.animate().alpha(1f).setDuration(300).start()
        } else {
            loginButton.text = "登录"
        }
    }

    private fun showError(message: String) {
        errorText.text = message
        errorText.visibility = View.VISIBLE
        errorText.alpha = 0f
        errorText.animate().alpha(1f).setDuration(300).start()
        Handler(Looper.getMainLooper()).postDelayed({
            clearError()
        }, 3000)
    }

    private fun clearError() {
        errorText.animate().alpha(0f).setDuration(200).withEndAction {
            errorText.visibility = View.GONE
        }.start()
    }

    private fun shakeView(view: View) {
        val shake = ObjectAnimator.ofFloat(view, "translationX", 0f, -10f, 10f, -10f, 10f, 0f)
        shake.duration = 500
        shake.start()
    }

    private fun hideKeyboard() {
        val view = currentFocus
        if (view != null) {
            val imm = getSystemService(android.content.Context.INPUT_METHOD_SERVICE) as android.view.inputmethod.InputMethodManager
            imm.hideSoftInputFromWindow(view.windowToken, 0)
        }
    }

    private var backPressedTime = 0L
    private fun isDoubleBackPressed(): Boolean {
        val currentTime = System.currentTimeMillis()
        return if (currentTime - backPressedTime > 2000) {
            backPressedTime = currentTime
            false
        } else {
            true
        }
    }
}