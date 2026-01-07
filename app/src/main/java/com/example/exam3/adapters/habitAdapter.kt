package com.example.exam3.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.exam3.R
import com.example.exam3.models.Habit

class HabitAdapter(
    private val habits: MutableList<Habit>,
    private val onDelete: (Int) -> Unit,
    private val onCheckChanged: () -> Unit,
    private val onEdit: (Int) -> Unit
) : RecyclerView.Adapter<HabitAdapter.HabitViewHolder>() {

    inner class HabitViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val checkBox: CheckBox = itemView.findViewById(R.id.cbHabit)
        val habitName: TextView = itemView.findViewById(R.id.tvHabitName)
        val editBtn: ImageButton = itemView.findViewById(R.id.btnEditHabit)

        val deleteBtn: ImageButton = itemView.findViewById(R.id.btnDeleteHabit)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HabitViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_habit, parent, false)
        return HabitViewHolder(view)
    }

    override fun onBindViewHolder(holder: HabitViewHolder, position: Int) {
        val habit = habits[position]
        holder.habitName.text = habit.name

        // Remove old listener to prevent unwanted triggers
        holder.checkBox.setOnCheckedChangeListener(null)
        holder.checkBox.isChecked = habit.isCompleted

        // Safe checkbox listener using adapterPosition
        holder.checkBox.setOnCheckedChangeListener { _, isChecked ->
            val pos = holder.adapterPosition
            if (pos != RecyclerView.NO_POSITION) {
                habits[pos].isCompleted = isChecked
                onCheckChanged()
            }
        }

        //Safe delete button listener
        holder.deleteBtn.setOnClickListener {
            val pos = holder.adapterPosition
            if (pos != RecyclerView.NO_POSITION) {
                onDelete(pos)
            }
        }

        holder.editBtn.setOnClickListener {
            val pos = holder.adapterPosition
            if (pos != RecyclerView.NO_POSITION) {
                onEdit(pos)
            }
        }
    }

    override fun getItemCount(): Int = habits.size
}
