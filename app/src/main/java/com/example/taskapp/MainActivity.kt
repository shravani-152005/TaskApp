package com.example.taskapp

import android.app.AlertDialog
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton

class MainActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: TaskAdapter
    private lateinit var emptyView: View

    private lateinit var taskDao: TaskDao

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val db = TaskDatabase.getDatabase(this)
        taskDao = db.taskDao()

        recyclerView = findViewById(R.id.recyclerView)
        val addBtn = findViewById<FloatingActionButton>(R.id.addTaskBtn)
        emptyView = findViewById(R.id.emptyView)



        adapter = TaskAdapter(
            mutableListOf(),
            taskDao,
            { task -> showEditTaskDialog(task) },
            { updateUI() }
        )
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter
        loadTasks()
        updateUI()

        addBtn.setOnClickListener {
            showAddTaskDialog()
        }
    }

    private fun loadTasks() {
        Thread {
            val tasks = taskDao.getAllTasks()

            runOnUiThread {
                adapter = TaskAdapter(
                    tasks.map {
                        Task(
                            id = it.id,
                            title = it.title,
                            isCompleted = it.isCompleted
                        )
                    }.toMutableList(),
                    taskDao,
                    { task -> showEditTaskDialog(task) },
                    { updateUI() }
                )

                recyclerView.adapter = adapter
                updateUI()
            }
        }.start()
    }

    private fun showAddTaskDialog() {
        val editText = EditText(this)
        editText.hint = "Enter task 💖"

        AlertDialog.Builder(this)
            .setTitle("Add Task")
            .setView(editText)
            .setPositiveButton("Add") { _, _ ->
                val taskText = editText.text.toString()

                if (taskText.isNotEmpty()) {
                    Thread {
                        taskDao.insertTask(TaskEntity(title = taskText))

                        runOnUiThread {
                            Toast.makeText(this, "Task Added 💖", Toast.LENGTH_SHORT).show()
                            loadTasks()
                        }
                    }.start()
                } else {
                    Toast.makeText(this, "Task cannot be empty", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun updateUI() {
        if (adapter.itemCount == 0) {
            emptyView.visibility = View.VISIBLE
            recyclerView.visibility = View.GONE
        } else {
            emptyView.visibility = View.GONE
            recyclerView.visibility = View.VISIBLE
        }
    }
    private fun showEditTaskDialog(task: Task) {
        val editText = EditText(this)
        editText.setText(task.title)

        AlertDialog.Builder(this)
            .setTitle("Edit Task ✏️")
            .setView(editText)
            .setPositiveButton("Save") { _, _ ->
                val updatedText = editText.text.toString()

                if (updatedText.isNotEmpty()) {
                    Thread {
                        taskDao.updateTask(
                            TaskEntity(
                                id = task.id,
                                title = updatedText,
                                isCompleted = task.isCompleted
                            )
                        )

                        runOnUiThread {
                            loadTasks()
                        }
                    }.start()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}