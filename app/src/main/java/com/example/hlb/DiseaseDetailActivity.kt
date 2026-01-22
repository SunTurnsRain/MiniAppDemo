package com.example.hlb

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.activity.OnBackPressedCallback
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.gson.Gson
import java.text.SimpleDateFormat
import java.util.Locale

class DiseaseDetailActivity : AppCompatActivity() {

    private lateinit var diseaseNameText: TextView
    private lateinit var diagnosisText: TextView
    private lateinit var medicationText: TextView
    private lateinit var reminderText: TextView
    private lateinit var timeText: TextView
    private lateinit var backButton: Button

    private lateinit var disease: Disease

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_disease_detail)

        initViews()
        val diseaseJson = intent.getStringExtra("DISEASE") ?: ""
        disease = Gson().fromJson(diseaseJson, Disease::class.java)
        displayDiseaseDetails()
        backButton.setOnClickListener {
            finish()
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
        }
        setupBackPressedHandler()

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    private fun initViews() {
        diseaseNameText = findViewById(R.id.tv_disease_name_detail)
        diagnosisText = findViewById(R.id.tv_diagnosis_detail)
        medicationText = findViewById(R.id.tv_medication_detail)
        reminderText = findViewById(R.id.tv_reminder_detail)
        backButton = findViewById(R.id.btn_back_detail)
    }

    private fun setupBackPressedHandler() {
        val callback = object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                finish()
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
            }
        }
        onBackPressedDispatcher.addCallback(this, callback)
    }

    private fun displayDiseaseDetails() {
        diseaseNameText.text = disease.diseaseName
        diagnosisText.text = disease.diagnosis
        medicationText.text = disease.medication
        reminderText.text = disease.reminder

    }
}