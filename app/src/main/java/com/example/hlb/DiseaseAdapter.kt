package com.example.hlb

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.*

class DiseaseAdapter(private val onClick: (Disease) -> Unit) :
    ListAdapter<Disease, DiseaseAdapter.DiseaseViewHolder>(DiseaseDiffCallback()) {

    class DiseaseViewHolder(view: View, val onClick: (Disease) -> Unit) :
        RecyclerView.ViewHolder(view) {
        private val diseaseName: TextView = view.findViewById(R.id.tv_disease_name)
        private val reminder: TextView = view.findViewById(R.id.tv_reminder)

        private var currentDisease: Disease? = null

        init {
            view.setOnClickListener {
                currentDisease?.let { onClick(it) }
            }
        }

        fun bind(disease: Disease) {
            currentDisease = disease
            diseaseName.text = disease.diseaseName

            val shortReminder = if (disease.reminder.length > 20) {
                disease.reminder.substring(0, 20) + "..."
            } else {
                disease.reminder
            }
            reminder.text = shortReminder

        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DiseaseViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_disease, parent, false)
        return DiseaseViewHolder(view, onClick)
    }

    override fun onBindViewHolder(holder: DiseaseViewHolder, position: Int) {
        val disease = getItem(position)
        holder.bind(disease)
    }
}

class DiseaseDiffCallback : DiffUtil.ItemCallback<Disease>() {
    override fun areItemsTheSame(oldItem: Disease, newItem: Disease): Boolean {
        return oldItem.id == newItem.id
    }

    override fun areContentsTheSame(oldItem: Disease, newItem: Disease): Boolean {
        return oldItem == newItem
    }
}