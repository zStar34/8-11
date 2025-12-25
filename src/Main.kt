import java.io.File
import java.time.LocalDate
import java.time.format.DateTimeFormatter

// Основной объект для хранения задач
object TaskManager {
    private val tasks = mutableListOf<Task>()
    private const val filename = "tasks.txt"
    private val dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")

    // Загрузка задач из файла
    fun loadTasks() {
        tasks.clear()
        val file = File(filename)
        if (!file.exists()) return
        file.forEachLine { line ->
            val parts = line.split("|")
            if (parts.size == 8) {
                val task = Task(
                    id = parts[0].toInt(),
                    title = parts[1],
                    description = parts[2],
                    category = parts[3],
                    priority = Priority.valueOf(parts[4]),
                    dueDate = parts[5],
                    isCompleted = parts[6].toBoolean(),
                    createdAt = parts[7]
                )
                tasks.add(task)
            }
        }
    }

    // Сохранение задач в файл
    fun saveTasks() {
        val lines = tasks.map { task ->
            "${task.id}|${task.title}|${task.description}|${task.category}|${task.priority}|${task.dueDate}|${task.isCompleted}|${task.createdAt}"
        }
        File(filename).writeText(lines.joinToString("\n"))
    }

    // Добавление задачи
    fun addTask(task: Task) {
        tasks.add(task)
        saveTasks()
    }

    // Удаление задачи
    fun deleteTask(id: Int): Boolean {
        val task = tasks.find { it.id == id } ?: return false
        tasks.remove(task)
        saveTasks()
        return true
    }

    // Обновление задачи
    fun updateTask(updatedTask: Task): Boolean {
        val index = tasks.indexOfFirst { it.id == updatedTask.id }
        if (index == -1) return false
        tasks[index] = updatedTask
        saveTasks()
        return true
    }

    // Получение всех задач
    fun getAllTasks(): List<Task> = tasks

    // Поиск задач по различным критериям
    fun findTasksByTitle(title: String): List<Task> =
        tasks.filter { it.title.contains(title, ignoreCase = true) }

    fun findTasksByCategory(category: String): List<Task> =
        tasks.filter { it.category.equals(category, ignoreCase = true) }

    fun findTasksByPriority(priority: Priority): List<Task> =
        tasks.filter { it.priority == priority }

    // Фильтрация по статусу
    fun filterByCompletion(isCompleted: Boolean): List<Task> =
        tasks.filter { it.isCompleted == isCompleted }

    // Сортировка
    fun sortByCreatedAt(): List<Task> =
        tasks.sortedBy { LocalDate.parse(it.createdAt, dateFormatter) }

    fun sortByDueDate(): List<Task> =
        tasks.sortedBy { LocalDate.parse(it.dueDate, dateFormatter) }

    fun sortByPriority(): List<Task> =
        tasks.sortedWith(compareBy { it.priority })

    // Статистика
    fun getStatistics() {
        val total = tasks.size
        val completed = tasks.count { it.isCompleted }
        val pending = total - completed
        println("Общее количество задач: $total")
        println("Выполненные: $completed")
        println("Невыполненные: $pending")
    }
}

// Основная программа с меню
fun main() {
    TaskManager.loadTasks()
    val scanner = java.util.Scanner(System.`in`)
    var exit = false

    while (!exit) {
        println("\n=== TO-DO LIST ===")
        println("1. Показать все задачи")
        println("2. Добавить задачу")
        println("3. Найти задачу")
        println("4. Отметить как выполненную")
        println("5. Удалить задачу")
        println("6. Статистика")
        println("0. Выход")
        print("Выберите опцию: ")

        when (scanner.nextLine()) {
            "1" -> showAllTasks()
            "2" -> addNewTask(scanner)
            "3" -> findTask(scanner)
            "4" -> markTaskAsDone(scanner)
            "5" -> deleteTask(scanner)
            "6" -> TaskManager.getStatistics()
            "0" -> {
                exit = true
                println("Выход из программы.")
            }
            else -> println("Некорректный ввод.")
        }
    }
}

// Функции для меню
fun showAllTasks() {
    val tasks = TaskManager.getAllTasks()
    if (tasks.isEmpty()) {
        println("Задач нет.")
        return
    }
    for (task in tasks) {
        printTask(task)
    }
}

fun printTask(task: Task) {
    println(
        "ID: ${task.id}\n" +
                "Название: ${task.title}\n" +
                "Описание: ${task.description}\n" +
                "Категория: ${task.category}\n" +
                "Приоритет: ${task.priority}\n" +
                "Срок выполнения: ${task.dueDate}\n" +
                "Статус выполнено: ${task.isCompleted}\n" +
                "Дата создания: ${task.createdAt}\n" +
                "---------------------------"
    )
}

fun addNewTask(scanner: java.util.Scanner) {
    val id = (TaskManager.getAllTasks().maxOfOrNull { it.id } ?: 0) + 1
    println("Введите название задачи:")
    val title = scanner.nextLine()
    println("Введите описание:")
    val description = scanner.nextLine()
    println("Введите категорию:")
    val category = scanner.nextLine()
    println("Выберите приоритет (HIGH, MEDIUM, LOW):")
    val priorityInput = scanner.nextLine().uppercase()
    val priority = try {
        Priority.valueOf(priorityInput)
    } catch (e: IllegalArgumentException) {
        println("Некорректный приоритет, установлен MEDIUM.")
        Priority.MEDIUM
    }
    println("Введите срок выполнения (yyyy-MM-dd):")
    val dueDate = scanner.nextLine()
    val createdAt = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"))

    val task = Task(id, title, description, category, priority, dueDate, false, createdAt)
    TaskManager.addTask(task)
    println("Задача добавлена.")
}

fun findTask(scanner: java.util.Scanner) {
    println("Поиск по:\n1. Названию\n2. Категории\n3. Приоритету")
    when (scanner.nextLine()) {
        "1" -> {
            println("Введите название для поиска:")
            val title = scanner.nextLine()
            val results = TaskManager.findTasksByTitle(title)
            displayTasks(results)
        }
        "2" -> {
            println("Введите категорию для поиска:")
            val category = scanner.nextLine()
            val results = TaskManager.findTasksByCategory(category)
            displayTasks(results)
        }
        "3" -> {
            println("Введите приоритет (HIGH, MEDIUM, LOW):")
            val priorityInput = scanner.nextLine().uppercase()
            val priority = try {
                Priority.valueOf(priorityInput)
            } catch (e: IllegalArgumentException) {
                println("Некорректный приоритет.")
                return
            }
            val results = TaskManager.findTasksByPriority(priority)
            displayTasks(results)
        }
        else -> println("Некорректный выбор.")
    }
}

fun displayTasks(tasks: List<Task>) {
    if (tasks.isEmpty()) {
        println("Задачи не найдены.")
        return
    }
    for (task in tasks) {
        printTask(task)
    }
}

fun markTaskAsDone(scanner: java.util.Scanner) {
    println("Введите ID задачи для отметки как выполненной:")
    val idInput = scanner.nextLine()
    val id = idInput.toIntOrNull()
    if (id == null) {
        println("Некорректный ID.")
        return
    }
    val task = TaskManager.getAllTasks().find { it.id == id }
    if (task == null) {
        println("Задача с таким ID не найдена.")
        return
    }
    val updatedTask = task.copy(isCompleted = true)
    if (TaskManager.updateTask(updatedTask)) {
        println("Задача помечена как выполненная.")
    } else {
        println("Не удалось обновить задачу.")
    }
}

fun deleteTask(scanner: java.util.Scanner) {
    println("Введите ID задачи для удаления:")
    val idInput = scanner.nextLine()
    val id = idInput.toIntOrNull()
    if (id == null) {
        println("Некорректный ID.")
        return
    }
    if (TaskManager.deleteTask(id)) {
        println("Задача удалена.")
    } else {
        println("Задача с таким ID не найдена.")
    }
}