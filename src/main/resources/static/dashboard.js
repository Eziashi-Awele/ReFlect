import { apiRequest, clearMessage, formatDate, logout, requireSession, showMessage } from "./api.js";

const message = document.getElementById("dashboardMessage");

function makeEmptyState(text) {
  const element = document.createElement("p");
  element.className = "empty-state";
  element.textContent = text;
  return element;
}

function renderTasks(tasks) {
  const container = document.getElementById("todayTasks");
  container.replaceChildren();
  if (!tasks.length) {
    container.append(makeEmptyState("No tasks are due today. Add a task to one of your goals when you're ready."));
    return;
  }

  for (const task of tasks) {
    const item = document.createElement("article");
    item.className = "item-card";
    const title = document.createElement("h3");
    title.textContent = task.title;
    const status = document.createElement("span");
    status.className = `badge${task.completed ? " success" : " pending"}`;
    status.textContent = task.completed ? "Completed" : "Outstanding";
    item.append(title, status);
    if (task.description) {
      const description = document.createElement("p");
      description.className = "muted";
      description.textContent = task.description;
      item.append(description);
    }
    container.append(item);
  }
}

function renderGoals(goals) {
  const container = document.getElementById("recentGoals");
  container.replaceChildren();
  if (!goals.length) {
    container.append(makeEmptyState("Your goals will appear here after you create one."));
    return;
  }

  for (const goal of goals) {
    const item = document.createElement("article");
    item.className = "item-card";
    const title = document.createElement("h3");
    title.textContent = goal.title;
    const meta = document.createElement("p");
    meta.className = "item-meta";
    meta.textContent = `${goal.customCategory || goal.category} · Target ${formatDate(goal.targetDate)}`;
    item.append(title, meta);
    container.append(item);
  }
}

function renderPartners(partners) {
  const container = document.getElementById("partnersList");
  container.replaceChildren();
  if (!partners.length) {
    container.append(makeEmptyState("Accepted accountability partners will appear here."));
    return;
  }

  for (const partner of partners) {
    const item = document.createElement("article");
    item.className = "item-card";
    const name = document.createElement("h3");
    name.textContent = `${partner.firstName} ${partner.lastName}`;
    const programme = document.createElement("p");
    programme.className = "muted";
    programme.textContent = partner.programme;
    item.append(name, programme);
    container.append(item);
  }
}

document.getElementById("logoutButton").addEventListener("click", async () => {
  try {
    await logout();
  } catch (error) {
    showMessage(message, error instanceof Error ? error.message : "Could not log out.", "error");
  }
});

async function loadDashboard() {
  try {
    const session = await requireSession();
    if (!session) {
      return;
    }
    clearMessage(message);
    const dashboard = await apiRequest("/api/dashboard");
    document.getElementById("welcomeHeading").textContent =
      `Welcome back, ${dashboard.student.firstName}`;
    document.getElementById("activeGoalCount").textContent = dashboard.activeGoalCount;
    document.getElementById("todayTaskCount").textContent = dashboard.todaysTasks.length;
    document.getElementById("completionRate").textContent =
      `${Math.round(dashboard.dailyCompletionPercentage)}%`;
    document.getElementById("incomingCount").textContent = dashboard.incomingRequestCount;
    document.getElementById("taskSummary").textContent =
      `${dashboard.completedToday} completed · ${dashboard.outstandingToday} outstanding`;
    renderTasks(dashboard.todaysTasks);
    renderGoals(dashboard.recentGoals);
    renderPartners(dashboard.partners);
  } catch (error) {
    showMessage(message, error instanceof Error ? error.message : "Could not load your dashboard.", "error");
  }
}

loadDashboard();
