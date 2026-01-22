package com.example.hlb

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.activity.OnBackPressedCallback
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.text.SimpleDateFormat
import java.util.Locale

class MedicalListActivity : AppCompatActivity() {

    private lateinit var patientNameText: TextView
    private lateinit var backButton: Button
    private lateinit var emptyStateText: TextView
    private lateinit var diseasesRecyclerView: RecyclerView
    private lateinit var diseaseAdapter: DiseaseAdapter

    private var patientName = ""
    private val diseases = mutableListOf<Disease>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_medical_list)

        initViews()
        patientName = intent.getStringExtra("PATIENT_NAME") ?: "患者"
        patientNameText.text = "$patientName 的疾病列表"
        loadDiseases()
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
        patientNameText = findViewById(R.id.tv_patient_name_medical)
        backButton = findViewById(R.id.btn_back_medical)
        emptyStateText = findViewById(R.id.tv_empty_state)
        diseasesRecyclerView = findViewById(R.id.rv_diseases)

        // 设置RecyclerView
        diseasesRecyclerView.layoutManager = LinearLayoutManager(this)
        diseaseAdapter = DiseaseAdapter { disease ->
            navigateToDiseaseDetail(disease)
        }
        diseasesRecyclerView.adapter = diseaseAdapter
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

    private fun loadDiseases() {
        val sharedPref = getSharedPreferences("medical_data", MODE_PRIVATE)
        val diseasesJson = sharedPref.getString("${patientName}_diseases", "[]")
        val type = object : TypeToken<List<Disease>>() {}.type
        val loadedDiseases = Gson().fromJson<List<Disease>>(diseasesJson, type) ?: emptyList()
        diseases.clear()
        diseases.addAll(loadedDiseases.sortedByDescending { it.timestamp })

        updateUI()
    }

    private fun updateUI() {
        if (diseases.isEmpty()) {
            emptyStateText.visibility = View.VISIBLE
            diseasesRecyclerView.visibility = View.GONE
        } else {
            emptyStateText.visibility = View.GONE
            diseasesRecyclerView.visibility = View.VISIBLE
            diseaseAdapter.submitList(ArrayList(diseases))
        }
    }

    private fun navigateToDiseaseDetail(disease: Disease) {
        val intent = Intent(this, DiseaseDetailActivity::class.java)
        intent.putExtra("DISEASE", Gson().toJson(disease))
        intent.putExtra("PATIENT_NAME", patientName)
        startActivity(intent)
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
    }

    override fun onResume() {
        super.onResume()
        loadDiseases()
    }
}