package com.example.hlb

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.text.InputType
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class PatientActivity : AppCompatActivity() {

    private lateinit var welcomeText: TextView
    private lateinit var userRoleText: TextView
    private lateinit var bloodPressureText: TextView
    private lateinit var heartRateText: TextView
    private lateinit var temperatureText: TextView
    private lateinit var bloodSugarText: TextView
    private lateinit var medicationStatusText: TextView

    private var patientName = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_patient)
        initViews()
        setupListeners()
        patientName = intent.getStringExtra("USERNAME") ?: "患者"
        welcomeText.text = "欢迎，$patientName"
        loadHealthDataOverview()
        loadMedicationStatus()
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    private fun initViews() {
        welcomeText = findViewById(R.id.tv_welcome)
        bloodPressureText = findViewById(R.id.tv_blood_pressure_overview)
        heartRateText = findViewById(R.id.tv_heart_rate_overview)
        temperatureText = findViewById(R.id.tv_temperature_overview)
        bloodSugarText = findViewById(R.id.tv_blood_sugar_overview)
        medicationStatusText = findViewById(R.id.tv_medication_status)
    }

    private fun setupListeners() {
        findViewById<android.view.View>(R.id.layout_health).setOnClickListener {
            navigateToHealthModule()
        }

        findViewById<android.view.View>(R.id.layout_medical).setOnClickListener {
            navigateToMedicalModule()
        }

        findViewById<android.view.View>(R.id.btn_update_health_data).setOnClickListener {
            showUpdateHealthDataDialog()
        }
    }

    private fun showUpdateHealthDataDialog() {
        val context = this
        val layout = LinearLayout(context)
        layout.orientation = LinearLayout.VERTICAL
        layout.setPadding(50, 40, 50, 10)

        val currentBp = bloodPressureText.text.toString().replace("--", "")
        val currentHr = heartRateText.text.toString().replace("--", "")
        val currentTemp = temperatureText.text.toString().replace("--", "")
        val currentSugar = bloodSugarText.text.toString().replace("--", "")

        val bpInput = EditText(context).apply {
            hint = "血压 (mmHg，例如 120/80)"
            setText(currentBp)
            inputType = InputType.TYPE_CLASS_PHONE
        }
        val hrInput = EditText(context).apply {
            hint = "心率 (bpm，例如 75)"
            setText(currentHr)
            inputType = InputType.TYPE_CLASS_NUMBER
        }
        val tempInput = EditText(context).apply {
            hint = "体温 (°C，例如 36.5)"
            setText(currentTemp)
            inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL
        }
        val sugarInput = EditText(context).apply {
            hint = "血糖 (mmol/L，例如 5.6)"
            setText(currentSugar)
            inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL
        }
        layout.addView(bpInput)
        layout.addView(hrInput)
        layout.addView(tempInput)
        layout.addView(sugarInput)

        AlertDialog.Builder(context)
            .setTitle("更新今日体征数据")
            .setView(layout)
            .setPositiveButton("保存") { _, _ ->
                val bp = bpInput.text.toString().trim()
                val hr = hrInput.text.toString().trim()
                val temp = tempInput.text.toString().trim()
                val sugar = sugarInput.text.toString().trim()
                val sharedPref = getSharedPreferences("health_data", Context.MODE_PRIVATE)
                with(sharedPref.edit()) {
                    if (bp.isNotEmpty()) putString("${patientName}_blood_pressure", bp)
                    if (hr.isNotEmpty()) putString("${patientName}_heart_rate", hr)
                    if (temp.isNotEmpty()) putString("${patientName}_temperature", temp)
                    if (sugar.isNotEmpty()) putString("${patientName}_blood_sugar", sugar)
                    apply()
                }
                loadHealthDataOverview()
                Toast.makeText(context, "数据已更新", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("取消", null)
            .show()
    }

    private fun navigateToHealthModule() {
        val intent = Intent(this, HealthActivity::class.java)
        intent.putExtra("PATIENT_NAME", patientName)
        startActivity(intent)
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
    }

    private fun navigateToMedicalModule() {
        val intent = Intent(this, MedicalListActivity::class.java)
        intent.putExtra("PATIENT_NAME", patientName)
        startActivity(intent)
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
    }

    private fun loadHealthDataOverview() {
        val sharedPref = getSharedPreferences("health_data", MODE_PRIVATE)
        val bloodPressure = sharedPref.getString("${patientName}_blood_pressure", "--")
        val heartRate = sharedPref.getString("${patientName}_heart_rate", "--")
        val temperature = sharedPref.getString("${patientName}_temperature", "--")
        val bloodSugar = sharedPref.getString("${patientName}_blood_sugar", "--")
        bloodPressureText.text = bloodPressure ?: "--"
        heartRateText.text = heartRate ?: "--"
        temperatureText.text = temperature ?: "--"
        bloodSugarText.text = bloodSugar ?: "--"
    }

    private fun loadMedicationStatus() {
        val sharedPref = getSharedPreferences("medical_data", MODE_PRIVATE)
        val medication = sharedPref.getString("${patientName}_medication", "")

        medicationStatusText.text = if (medication.isNullOrEmpty()) {
            "暂无用药信息"
        } else {
            "今日需要服药"
        }
    }

    override fun onResume() {
        super.onResume()
        loadHealthDataOverview()
        loadMedicationStatus()
    }
}