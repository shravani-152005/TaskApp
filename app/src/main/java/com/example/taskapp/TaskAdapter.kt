package com.example.taskapp

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class TaskAdapter(
    private val taskList: MutableList<Task>,private val taskDao: TaskDao,private val onEditClick: (Task) -> Unit,private val onListChanged: () -> Unit)
    : RecyclerView.Adapter<TaskAdapter.ViewHolder>() {

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val title: TextView = view.findViewById(R.id.taskTitle)
        val checkBox: CheckBox = view.findViewById(R.id.checkBox)
        val deleteBtn: ImageView = view.findViewById(R.id.deleteBtn)

    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_task, parent, false)
        return ViewHolder(view)
    }

    override fun getItemCount(): Int = taskList.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val task = taskList[position]

        holder.title.text = task.title
        holder.checkBox.isChecked = task.isCompleted
        if (task.isCompleted) {
            holder.title.paintFlags =
                holder.title.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
        } else {
            holder.title.paintFlags =
                holder.title.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
        }

        // Checkbox complete
        holder.checkBox.setOnCheckedChangeListener { _, isChecked ->
            task.isCompleted = isChecked

            Thread {
                taskDao.updateTask(
                    TaskEntity(
                        id = task.id,
                        title = task.title,
                        isCompleted = isChecked
                    )
                )
            }.start()

            if (isChecked) {
                holder.title.paintFlags =
                    holder.title.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
            } else {
                holder.title.paintFlags =
                    holder.title.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
            }
        }
        // Delete
        holder.deleteBtn.setOnClickListener {
            Thread {
                taskDao.deleteTask(
                    TaskEntity(
                        id = task.id,
                        title = task.title,
                        isCompleted = task.isCompleted
                    )
                )
            }.start()

            taskList.removeAt(position)
            notifyDataSetChanged()
            onListChanged()

        }
        holder.title.setOnClickListener {
            onEditClick(task)
        }
    }
}