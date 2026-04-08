package com.example.taskapp

class TaskRepository(private val taskDao: TaskDao) {

    fun getAllTasks(): List<TaskEntity> {
        return taskDao.getAllTasks()
    }

    fun insertTask(task: TaskEntity) {
        taskDao.insertTask(task)
    }

    fun deleteTask(task: TaskEntity) {
        taskDao.deleteTask(task)
    }

    fun updateTask(task: TaskEntity) {
        taskDao.updateTask(task)
    }

}