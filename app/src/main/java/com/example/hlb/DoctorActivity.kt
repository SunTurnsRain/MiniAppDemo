package com.example.hlb

import android.app.AlertDialog
import android.os.Bundle
import android.widget.*
import androidx.activity.OnBackPressedCallback
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class DoctorActivity : AppCompatActivity() {

    // 患者选择相关
    private lateinit var patientSpinner: Spinner
    private lateinit var diseaseNameEdit: EditText
    private lateinit var diagnosisEdit: EditText
    private lateinit var medicationEdit: EditText
    private lateinit var reminderEdit: EditText
    private lateinit var saveButton: Button
    private lateinit var viewHealthButton: Button
    private lateinit var viewDiseasesButton: Button
    private lateinit var backButton: Button
    private lateinit var statusText: TextView
    private lateinit var clearButton: Button

    private var selectedPatient = ""
    private val gson = Gson()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_doctor)

        initViews()
        setupPatientSpinner()
        setupButtons()

        setupBackPressedHandler()

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    private fun initViews() {
        patientSpinner = findViewById(R.id.spinner_patient)
        diseaseNameEdit = findViewById(R.id.et_disease_name)
        diagnosisEdit = findViewById(R.id.et_diagnosis_input)
        medicationEdit = findViewById(R.id.et_medication_input)
        reminderEdit = findViewById(R.id.et_reminder_input)
        saveButton = findViewById(R.id.btn_save_medical)
        viewHealthButton = findViewById(R.id.btn_view_health)
        viewDiseasesButton = findViewById(R.id.btn_view_diseases)
        backButton = findViewById(R.id.btn_back_doctor)
        statusText = findViewById(R.id.tv_status)
        clearButton = findViewById(R.id.btn_clear)
    }

    private fun setupBackPressedHandler() {
        val callback = object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                finish()
            }
        }
        onBackPressedDispatcher.addCallback(this, callback)
    }

    private fun setupPatientSpinner() {
        val patients = arrayOf("请选择患者", "patient1", "patient2", "patient3", "patient4", "patient5")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, patients)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        patientSpinner.adapter = adapter

        patientSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: android.view.View?, position: Int, id: Long) {
                selectedPatient = if (position == 0) {
                    clearInputs()
                    ""
                } else {
                    patients[position]
                }
                if (selectedPatient.isNotEmpty()) {
                    statusText.text = "已选择: $selectedPatient"
                    loadPatientStats(selectedPatient)
                } else {
                    statusText.text = "请选择患者"
                }
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {
                selectedPatient = ""
                clearInputs()
                statusText.text = "请选择患者"
            }
        }
    }

    private fun setupButtons() {
        saveButton.setOnClickListener {
            if (selectedPatient.isEmpty()) {
                showError("请先选择患者")
                return@setOnClickListener
            }

            val diseaseName = diseaseNameEdit.text.toString().trim()
            val diagnosis = diagnosisEdit.text.toString().trim()
            val medication = medicationEdit.text.toString().trim()
            val reminder = reminderEdit.text.toString().trim()

            if (diseaseName.isEmpty()) {
                showError("请输入疾病名称")
                return@setOnClickListener
            }

            if (diagnosis.isEmpty() && medication.isEmpty() && reminder.isEmpty()) {
                showError("请至少填写诊断、用药方法或用药提醒中的一项")
                return@setOnClickListener
            }

            val disease = Disease(
                diseaseName = diseaseName,
                diagnosis = diagnosis,
                medication = medication,
                reminder = reminder
            )

            saveDisease(selectedPatient, disease)
            showSuccess("已为 $selectedPatient 添加疾病")

            loadPatientStats(selectedPatient)

            diseaseNameEdit.text.clear()
            diagnosisEdit.text.clear()
            medicationEdit.text.clear()
            reminderEdit.text.clear()

            diseaseNameEdit.requestFocus()
        }

        viewHealthButton.setOnClickListener {
            if (selectedPatient.isEmpty()) {
                showError("请先选择患者")
                return@setOnClickListener
            }

            showHealthData(selectedPatient)
        }

        viewDiseasesButton.setOnClickListener {
            if (selectedPatient.isEmpty()) {
                showError("请先选择患者")
                return@setOnClickListener
            }

            showDiseasesList(selectedPatient)
        }

        clearButton.setOnClickListener {
            clearInputs()
            if (selectedPatient.isNotEmpty()) {
                statusText.text = "已选择: $selectedPatient"
            }
        }

        backButton.setOnClickListener {
            finish()
        }
    }

    private fun saveDisease(patientName: String, disease: Disease) {
        val sharedPref = getSharedPreferences("medical_data", MODE_PRIVATE)

        val diseasesJson = sharedPref.getString("${patientName}_diseases", "[]")
        val type = object : TypeToken<MutableList<Disease>>() {}.type
        val diseases = gson.fromJson<MutableList<Disease>>(diseasesJson, type) ?: mutableListOf()

        val existingIndex = diseases.indexOfFirst { it.diseaseName == disease.diseaseName }

        if (existingIndex != -1) {
            diseases[existingIndex] = disease
        } else {
            diseases.add(disease)
        }

        with(sharedPref.edit()) {
            putString("${patientName}_diseases", gson.toJson(diseases))
            apply()
        }
    }

    private fun loadPatientStats(patientName: String) {
        val sharedPref = getSharedPreferences("medical_data", MODE_PRIVATE)
        val diseasesJson = sharedPref.getString("${patientName}_diseases", "[]")
        val type = object : TypeToken<List<Disease>>() {}.type
        val diseases = gson.fromJson<List<Disease>>(diseasesJson, type) ?: emptyList()

        val diseaseCount = diseases.size
        statusText.text = "已选择: $selectedPatient (${diseaseCount}个疾病)"
    }

    private fun showHealthData(patientName: String) {
        val sharedPref = getSharedPreferences("health_data", MODE_PRIVATE)

        val bloodPressure = sharedPref.getString("${patientName}_blood_pressure", "未记录")
        val heartRate = sharedPref.getString("${patientName}_heart_rate", "未记录")
        val temperature = sharedPref.getString("${patientName}_temperature", "未记录")
        val bloodSugar = sharedPref.getString("${patientName}_blood_sugar", "未记录")

        val message = """
            $patientName 的健康数据：
            
            血压: $bloodPressure mmHg
            心率: $heartRate 次/分钟
            体温: $temperature °C
            血糖: $bloodSugar mmol/L
        """.trimIndent()

        AlertDialog.Builder(this)
            .setTitle("患者健康数据")
            .setMessage(message)
            .setPositiveButton("确定", null)
            .setNegativeButton("清空数据") { _, _ ->
                confirmClearHealthData(patientName)
            }
            .show()
    }

    private fun showDiseasesList(patientName: String) {
        val sharedPref = getSharedPreferences("medical_data", MODE_PRIVATE)
        val diseasesJson = sharedPref.getString("${patientName}_diseases", "[]")
        val type = object : TypeToken<List<Disease>>() {}.type
        val diseases = gson.fromJson<List<Disease>>(diseasesJson, type) ?: emptyList()

        if (diseases.isEmpty()) {
            showInfo("$patientName 还没有任何疾病记录")
            return
        }

        val diseasesInfo = StringBuilder()
        diseases.forEachIndexed { index, disease ->
            diseasesInfo.append("${index + 1}. ${disease.diseaseName}\n")
            if (disease.diagnosis.isNotEmpty()) {
                diseasesInfo.append("   诊断: ${if (disease.diagnosis.length > 30)
                    disease.diagnosis.substring(0, 30) + "..."
                else disease.diagnosis}\n")
            }
            if (disease.medication.isNotEmpty()) {
                diseasesInfo.append("   用药: ${if (disease.medication.length > 30)
                    disease.medication.substring(0, 30) + "..."
                else disease.medication}\n")
            }
            diseasesInfo.append("\n")
        }

        AlertDialog.Builder(this)
            .setTitle("$patientName 的疾病列表 (共${diseases.size}个)")
            .setMessage(diseasesInfo.toString())
            .setPositiveButton("确定", null)
            .setNeutralButton("管理疾病") { _, _ ->
                showDiseaseManagementOptions(patientName)
            }
            .show()
    }

    private fun showDiseaseManagementOptions(patientName: String) {
        val sharedPref = getSharedPreferences("medical_data", MODE_PRIVATE)
        val diseasesJson = sharedPref.getString("${patientName}_diseases", "[]")
        val type = object : TypeToken<List<Disease>>() {}.type
        val diseases = gson.fromJson<List<Disease>>(diseasesJson, type) ?: emptyList()

        if (diseases.isEmpty()) {
            showInfo("没有可管理的疾病")
            return
        }

        val diseaseNames = diseases.map { it.diseaseName }.toTypedArray()

        AlertDialog.Builder(this)
            .setTitle("选择要管理的疾病")
            .setItems(diseaseNames) { _, which ->
                val selectedDisease = diseases[which]
                showDiseaseActions(patientName, selectedDisease, which)
            }
            .setNegativeButton("取消", null)
            .show()
    }

    private fun showDiseaseActions(patientName: String, disease: Disease, position: Int) {
        AlertDialog.Builder(this)
            .setTitle("管理: ${disease.diseaseName}")
            .setItems(arrayOf("查看详情", "编辑", "删除")) { _, which ->
                when (which) {
                    0 -> showDiseaseDetails(disease)
                    1 -> editDisease(patientName, disease, position)
                    2 -> confirmDeleteDisease(patientName, disease.diseaseName)
                }
            }
            .setNegativeButton("取消", null)
            .show()
    }

    private fun showDiseaseDetails(disease: Disease) {
        val message = """
            疾病名称: ${disease.diseaseName}
            
            诊断结果:
            ${disease.diagnosis}
            
            用药方法:
            ${disease.medication}
            
            用药提醒:
            ${disease.reminder}
        """.trimIndent()

        AlertDialog.Builder(this)
            .setTitle("疾病详情")
            .setMessage(message)
            .setPositiveButton("确定", null)
            .show()
    }

    private fun editDisease(patientName: String, disease: Disease, position: Int) {
        diseaseNameEdit.setText(disease.diseaseName)
        diagnosisEdit.setText(disease.diagnosis)
        medicationEdit.setText(disease.medication)
        reminderEdit.setText(disease.reminder)

        findViewById<android.view.View>(R.id.scroll_view).scrollTo(0, 0)

        showInfo("已加载疾病信息，修改后点击保存按钮更新")
    }

    private fun confirmDeleteDisease(patientName: String, diseaseName: String) {
        AlertDialog.Builder(this)
            .setTitle("确认删除")
            .setMessage("确定要删除疾病 '$diseaseName' 吗？此操作不可恢复。")
            .setPositiveButton("删除") { _, _ ->
                deleteDisease(patientName, diseaseName)
            }
            .setNegativeButton("取消", null)
            .show()
    }

    private fun deleteDisease(patientName: String, diseaseName: String) {
        val sharedPref = getSharedPreferences("medical_data", MODE_PRIVATE)
        val diseasesJson = sharedPref.getString("${patientName}_diseases", "[]")
        val type = object : TypeToken<MutableList<Disease>>() {}.type
        val diseases = gson.fromJson<MutableList<Disease>>(diseasesJson, type) ?: mutableListOf()

        val iterator = diseases.iterator()
        while (iterator.hasNext()) {
            if (iterator.next().diseaseName == diseaseName) {
                iterator.remove()
                break
            }
        }
        with(sharedPref.edit()) {
            putString("${patientName}_diseases", gson.toJson(diseases))
            apply()
        }

        showSuccess("已删除疾病 '$diseaseName'")
        loadPatientStats(patientName)
    }

    private fun confirmClearHealthData(patientName: String) {
        AlertDialog.Builder(this)
            .setTitle("确认清空")
            .setMessage("确定要清空 $patientName 的所有健康数据吗？")
            .setPositiveButton("清空") { _, _ ->
                clearHealthData(patientName)
            }
            .setNegativeButton("取消", null)
            .show()
    }

    private fun clearHealthData(patientName: String) {
        val sharedPref = getSharedPreferences("health_data", MODE_PRIVATE)
        with(sharedPref.edit()) {
            remove("${patientName}_blood_pressure")
            remove("${patientName}_heart_rate")
            remove("${patientName}_temperature")
            remove("${patientName}_blood_sugar")
            apply()
        }
        showSuccess("已清空 $patientName 的健康数据")
    }

    private fun clearInputs() {
        diseaseNameEdit.text.clear()
        diagnosisEdit.text.clear()
        medicationEdit.text.clear()
        reminderEdit.text.clear()
        diseaseNameEdit.requestFocus()
    }

    private fun showError(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    private fun showSuccess(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    private fun showInfo(message: String) {
        AlertDialog.Builder(this)
            .setTitle("提示")
            .setMessage(message)
            .setPositiveButton("确定", null)
            .show()
    }
}