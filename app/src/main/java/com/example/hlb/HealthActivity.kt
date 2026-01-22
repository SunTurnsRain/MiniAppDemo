package com.example.hlb

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.card.MaterialCardView

class HealthActivity : AppCompatActivity() {

    private lateinit var patientNameText: TextView
    private lateinit var bloodPressureEdit: EditText
    private lateinit var heartRateEdit: EditText
    private lateinit var temperatureEdit: EditText
    private lateinit var bloodSugarEdit: EditText
    private lateinit var saveButton: Button
    private lateinit var backButton: Button
    private lateinit var recordText: TextView

    private var patientName = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_health)

        initViews()
        patientName = intent.getStringExtra("PATIENT_NAME") ?: "患者"
        patientNameText.text = "$patientName 的健康记录"
        setupCardClickListeners()
        loadHealthData()
        saveButton.setOnClickListener {
            saveHealthData()
        }

        backButton.setOnClickListener {
            finish()
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    private fun initViews() {
        patientNameText = findViewById(R.id.tv_patient_name)
        bloodPressureEdit = findViewById(R.id.et_blood_pressure)
        heartRateEdit = findViewById(R.id.et_heart_rate)
        temperatureEdit = findViewById(R.id.et_temperature)
        bloodSugarEdit = findViewById(R.id.et_blood_sugar)
        saveButton = findViewById(R.id.btn_save)
        backButton = findViewById(R.id.btn_back_health)
        recordText = findViewById(R.id.tv_record)
    }

    private fun setupCardClickListeners() {
        val cards = arrayOf(
            findViewById<MaterialCardView>(R.id.card_blood_pressure),
            findViewById<MaterialCardView>(R.id.card_heart_rate),
            findViewById<MaterialCardView>(R.id.card_temperature),
            findViewById<MaterialCardView>(R.id.card_blood_sugar)
        )

        cards.forEach { card ->
            card.setOnClickListener {
                card.animate().scaleX(0.95f).scaleY(0.95f).setDuration(100).withEndAction {
                    card.animate().scaleX(1f).scaleY(1f).setDuration(100).start()
                }.start()
            }
        }
    }

    private fun saveHealthData() {
        val bloodPressure = bloodPressureEdit.text.toString().trim()
        val heartRate = heartRateEdit.text.toString().trim()
        val temperature = temperatureEdit.text.toString().trim()
        val bloodSugar = bloodSugarEdit.text.toString().trim()
        if (bloodPressure.isEmpty() && heartRate.isEmpty() &&
            temperature.isEmpty() && bloodSugar.isEmpty()) {
            Toast.makeText(this, "请至少填写一项数据", Toast.LENGTH_SHORT).show()
            return
        }
        val sharedPref = getSharedPreferences("health_data", MODE_PRIVATE)
        with(sharedPref.edit()) {
            putString("${patientName}_blood_pressure", bloodPressure)
            putString("${patientName}_heart_rate", heartRate)
            putString("${patientName}_temperature", temperature)
            putString("${patientName}_blood_sugar", bloodSugar)
            apply()
        }

        val currentTime = java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault()).format(java.util.Date())
        recordText.text = "记录已保存 ($currentTime):\n血压: $bloodPressure mmHg\n心率: $heartRate 次/分钟\n体温: $temperature °C\n血糖: $bloodSugar mmol/L"
        saveButton.animate().scaleX(0.9f).scaleY(0.9f).setDuration(150).withEndAction {
            saveButton.animate().scaleX(1f).scaleY(1f).setDuration(150).start()
        }.start()

        Toast.makeText(this, "健康数据已保存", Toast.LENGTH_SHORT).show()
    }

    private fun loadHealthData() {
        val sharedPref = getSharedPreferences("health_data", MODE_PRIVATE)
        val bloodPressure = sharedPref.getString("${patientName}_blood_pressure", "")
        val heartRate = sharedPref.getString("${patientName}_heart_rate", "")
        val temperature = sharedPref.getString("${patientName}_temperature", "")
        val bloodSugar = sharedPref.getString("${patientName}_blood_sugar", "")

        bloodPressureEdit.setText(bloodPressure)
        heartRateEdit.setText(heartRate)
        temperatureEdit.setText(temperature)
        bloodSugarEdit.setText(bloodSugar)

        if (bloodPressure?.isNotEmpty() == true || heartRate?.isNotEmpty() == true) {
            recordText.text = "上次记录:\n血压: $bloodPressure mmHg\n心率: $heartRate 次/分钟\n体温: $temperature °C\n血糖: $bloodSugar mmol/L"
        }
    }

    override fun onBackPressed() {
        super.onBackPressed()
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
    }
}