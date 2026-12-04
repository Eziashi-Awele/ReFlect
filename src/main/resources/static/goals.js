import { apiRequest, clearMessage, formatDate, logout, requireSession, showMessage } from "./api.js";

const message = document.getElementById("pageMessage");
const goalForm = document.getElementById("goalForm");
const taskForm = document.getElementById("taskForm");
let goals = [];
let selectedGoalId = null;
let editingGoalId = null;
let editingTaskId = null;

function emptyState(text) {
  const element = document.createElement("p");
  element.className = "empty-state";
  element.textContent = text;
  return element;
}

function addMeta(container, text) {
  const element = document.createElement("p");
  element.className = "item-meta";
  element.textContent = text;
  container.append(element);
}

function resetGoalForm() {
  editingGoalId = null;
  goalForm.reset();
  document.getElementById("goalFormHeading").textContent = "Create a goal";
  document.getElementById("saveGoalButton").textContent = "Create goal";
  document.getElementById("cancelGoalEdit").hidden = true;
  document.getElementById("customCategoryField").hidden =
    document.getElementById("goalCategory").value !== "CUSTOM";
}

function editGoal(goal) {
  editingGoalId = goal.id;
  document.getElementById("goalCategory").value = goal.category;
  document.getElementById("customCategory").value = goal.customCategory || "";
  document.getElementById("customCategoryField").hidden = goal.category !== "CUSTOM";
  document.getElementById("goalTitle").value = goal.title;
  document.getElementById("goalDescription").value = goal.description || "";
  document.getElementById("goalStartDate").value = goal.startDate;
  document.getElementById("goalTargetDate").value = goal.targetDate;
  document.getElementById("goalStatus").value = goal.status;
  document.getElementById("goalFormHeading").textContent = "Edit goal";
  document.getElementById("saveGoalButton").textContent = "Save changes";
  document.getElementById("cancelGoalEdit").hidden = false;
  document.getElementById("goalFormHeading").scrollIntoView({ behavior: "smooth", block: "start" });
}

function resetTaskForm() {
  editingTaskId = null;
  taskForm.reset();
  document.getElementById("saveTaskButton").textContent = "Add task";
  document.getElementById("cancelTaskEdit").hidden = true;
}

function renderGoals() {
  const list = document.getElementById("goalsList");
  list.replaceChildren();
  document.getElementById("goalCount").textContent = goals.length;
  if (!goals.length) {
    list.append(emptyState("You haven't added any goals yet."));
    return;
  }

  for (const goal of goals) {
    const item = document.createElement("article");
    item.className = "item-card";
    const title = document.createElement("h3");
    title.textContent = goal.title;
    const badge = document.createElement("span");
    badge.className = `badge${goal.status === "COMPLETED" ? " success" : ""}`;
    badge.textContent = goal.status;
    const meta = document.createElement("p");
    meta.className = "item-meta";
    meta.textContent = `${goal.customCategory || goal.category} · ${formatDate(goal.startDate)} to ${formatDate(goal.targetDate)}`;
    item.append(title, badge, meta);
    if (goal.description) {
      const description = document.createElement("p");
      description.className = "muted";
      description.textContent = goal.description;
      item.append(description);
    }

    const actions = document.createElement("div");
    actions.className = "item-actions";
    const tasksButton = document.createElement("button");
    tasksButton.type = "button";
    tasksButton.className = "secondary";
    tasksButton.textContent = selectedGoalId === goal.id ? "Selected" : "View tasks";
    tasksButton.addEventListener("click", () => selectGoal(goal));
    const editButton = document.createElement("button");
    editButton.type = "button";
    editButton.className = "secondary";
    editButton.textContent = "Edit";
    editButton.addEventListener("click", () => editGoal(goal));
    const deleteButton = document.createElement("button");
    deleteButton.type = "button";
    deleteButton.className = "danger";
    deleteButton.textContent = "Delete";
    deleteButton.addEventListener("click", () => deleteGoal(goal));
    actions.append(tasksButton, editButton, deleteButton);
    item.append(actions);
    list.append(item);
  }
}

async function loadGoals() {
  goals = await apiRequest("/api/goals");
  renderGoals();
  if (selectedGoalId) {
    const selectedGoal = goals.find((goal) => goal.id === selectedGoalId);
    if (selectedGoal) {
      document.getElementById("selectedGoalTitle").textContent = selectedGoal.title;
      await loadTasks();
    }
  }
}

async function deleteGoal(goal) {
  if (!window.confirm(`Delete "${goal.title}" and its tasks?`)) {
    return;
  }
  try {
    await apiRequest(`/api/goals/${goal.id}`, { method: "DELETE" });
    if (selectedGoalId === goal.id) {
      selectedGoalId = null;
      document.getElementById("tasksSection").hidden = true;
    }
    if (editingGoalId === goal.id) {
      resetGoalForm();
    }
    await loadGoals();
    showMessage(message, "Goal deleted.", "success");
  } catch (error) {
    showMessage(message, error instanceof Error ? error.message : "Could not delete the goal.", "error");
  }
}

async function selectGoal(goal) {
  selectedGoalId = goal.id;
  document.getElementById("selectedGoalTitle").textContent = goal.title;
  document.getElementById("tasksSection").hidden = false;
  renderGoals();
  resetTaskForm();
  await loadTasks();
  document.getElementById("tasksSection").scrollIntoView({ behavior: "smooth", block: "start" });
}

async function loadTasks() {
  if (!selectedGoalId) {
    return;
  }
  try {
    const tasks = await apiRequest(`/api/goals/${selectedGoalId}/tasks`);
    renderTasks(tasks);
  } catch (error) {
    showMessage(message, error instanceof Error ? error.message : "Could not load tasks.", "error");
  }
}

function editTask(task) {
  editingTaskId = task.id;
  document.getElementById("taskTitle").value = task.title;
  document.getElementById("taskDescription").value = task.description || "";
  document.getElementById("taskDueDate").value = task.dueDate;
  document.getElementById("saveTaskButton").textContent = "Save task";
  document.getElementById("cancelTaskEdit").hidden = false;
}

async function loadHistory(taskId, row, button) {
  button.disabled = true;
  try {
    const history = await apiRequest(`/api/tasks/${taskId}/history`);
    const list = document.createElement("ul");
    list.className = "history-list";
    if (!history.length) {
      const item = document.createElement("li");
      item.textContent = "No completion history yet.";
      list.append(item);
    } else {
      for (const entry of history) {
        const item = document.createElement("li");
        item.textContent = new Date(entry.completedAt).toLocaleString();
        list.append(item);
      }
    }
    row.append(list);
    button.textContent = "History shown";
    button.disabled = true;
  } catch (error) {
    showMessage(message, error instanceof Error ? error.message : "Could not load task history.", "error");
    button.disabled = false;
  }
}

function renderTasks(tasks) {
  const list = document.getElementById("tasksList");
  list.replaceChildren();
  document.getElementById("taskCount").textContent = `${tasks.length} ${tasks.length === 1 ? "task" : "tasks"}`;
  if (!tasks.length) {
    list.append(emptyState("No tasks are attached to this goal yet."));
    return;
  }

  for (const task of tasks) {
    const row = document.createElement("article");
    row.className = "item-card";
    const taskRow = document.createElement("div");
    taskRow.className = "task-row";
    const info = document.createElement("div");
    info.className = "task-info";
    const checkbox = document.createElement("input");
    checkbox.type = "checkbox";
    checkbox.checked = task.completed;
    checkbox.setAttribute("aria-label", `Mark ${task.title} ${task.completed ? "incomplete" : "complete"}`);
    const details = document.createElement("div");
    const title = document.createElement("h3");
    title.textContent = task.title;
    const description = document.createElement("p");
    description.className = "muted";
    description.textContent = task.description || "";
    const due = document.createElement("p");
    due.className = "item-meta";
    due.textContent = `Due ${formatDate(task.dueDate)} · ${task.completed ? "Completed" : "Outstanding"}`;
    details.append(title);
    if (task.description) {
      details.append(description);
    }
    details.append(due);
    info.append(checkbox, details);

    const actions = document.createElement("div");
    actions.className = "item-actions";
    const editButton = document.createElement("button");
    editButton.type = "button";
    editButton.className = "secondary";
    editButton.textContent = "Edit";
    editButton.addEventListener("click", () => editTask(task));
    const historyButton = document.createElement("button");
    historyButton.type = "button";
    historyButton.className = "secondary";
    historyButton.textContent = "History";
    historyButton.addEventListener("click", () => loadHistory(task.id, row, historyButton));
    const deleteButton = document.createElement("button");
    deleteButton.type = "button";
    deleteButton.className = "danger";
    deleteButton.textContent = "Delete";
    deleteButton.addEventListener("click", async () => {
      if (!window.confirm(`Delete "${task.title}"?`)) {
        return;
      }
      try {
        await apiRequest(`/api/tasks/${task.id}`, { method: "DELETE" });
        if (editingTaskId === task.id) {
          resetTaskForm();
        }
        await loadTasks();
        showMessage(message, "Task deleted.", "success");
      } catch (error) {
        showMessage(message, error instanceof Error ? error.message : "Could not delete the task.", "error");
      }
    });
    actions.append(editButton, historyButton, deleteButton);
    taskRow.append(info, actions);
    row.append(taskRow);
    checkbox.addEventListener("change", async () => {
      checkbox.disabled = true;
      try {
        await apiRequest(`/api/tasks/${task.id}/complete`, {
          method: "PATCH",
          body: JSON.stringify({ completed: checkbox.checked }),
        });
        await loadTasks();
      } catch (error) {
        checkbox.checked = task.completed;
        checkbox.disabled = false;
        showMessage(message, error instanceof Error ? error.message : "Could not update task completion.", "error");
      }
    });
    list.append(row);
  }
}

document.getElementById("goalCategory").addEventListener("change", (event) => {
  document.getElementById("customCategoryField").hidden = event.target.value !== "CUSTOM";
});

document.getElementById("cancelGoalEdit").addEventListener("click", resetGoalForm);
document.getElementById("cancelTaskEdit").addEventListener("click", resetTaskForm);

goalForm.addEventListener("submit", async (event) => {
  event.preventDefault();
  clearMessage(message);
  const payload = {
    category: document.getElementById("goalCategory").value,
    customCategory: document.getElementById("customCategory").value.trim() || null,
    title: document.getElementById("goalTitle").value.trim(),
    description: document.getElementById("goalDescription").value.trim() || null,
    startDate: document.getElementById("goalStartDate").value,
    targetDate: document.getElementById("goalTargetDate").value,
    status: document.getElementById("goalStatus").value,
  };
  const button = document.getElementById("saveGoalButton");
  button.disabled = true;
  try {
    await apiRequest(editingGoalId ? `/api/goals/${editingGoalId}` : "/api/goals", {
      method: editingGoalId ? "PUT" : "POST",
      body: JSON.stringify(payload),
    });
    resetGoalForm();
    await loadGoals();
    showMessage(message, "Goal saved.", "success");
  } catch (error) {
    showMessage(message, error instanceof Error ? error.message : "Could not save the goal.", "error");
  } finally {
    button.disabled = false;
  }
});

taskForm.addEventListener("submit", async (event) => {
  event.preventDefault();
  if (!selectedGoalId) {
    return;
  }
  clearMessage(message);
  const payload = {
    title: document.getElementById("taskTitle").value.trim(),
    description: document.getElementById("taskDescription").value.trim() || null,
    dueDate: document.getElementById("taskDueDate").value,
  };
  const button = document.getElementById("saveTaskButton");
  button.disabled = true;
  try {
    await apiRequest(editingTaskId ? `/api/tasks/${editingTaskId}` : `/api/goals/${selectedGoalId}/tasks`, {
      method: editingTaskId ? "PUT" : "POST",
      body: JSON.stringify(payload),
    });
    resetTaskForm();
    await loadTasks();
    showMessage(message, "Task saved.", "success");
  } catch (error) {
    showMessage(message, error instanceof Error ? error.message : "Could not save the task.", "error");
  } finally {
    button.disabled = false;
  }
});

document.getElementById("logoutButton").addEventListener("click", async () => {
  try {
    await logout();
  } catch (error) {
    showMessage(message, error instanceof Error ? error.message : "Could not log out.", "error");
  }
});

async function start() {
  try {
    if (!(await requireSession())) {
      return;
    }
    await loadGoals();
  } catch (error) {
    showMessage(message, error instanceof Error ? error.message : "Could not load your goals.", "error");
  }
}

start();
