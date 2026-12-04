import { apiRequest, clearMessage, formatDate, logout, requireSession, showMessage } from "./api.js";

const message = document.getElementById("pageMessage");

function emptyState(text) {
  const element = document.createElement("p");
  element.className = "empty-state";
  element.textContent = text;
  return element;
}

function fullName(person) {
  return `${person.firstName} ${person.lastName}`;
}

async function loadConnections() {
  const [partners, requests] = await Promise.all([
    apiRequest("/api/partners"),
    apiRequest("/api/partnership-requests/incoming"),
  ]);
  renderPartners(partners);
  renderRequests(requests);
}

function renderSearchResults(students) {
  const container = document.getElementById("searchResults");
  container.replaceChildren();
  if (!students.length) {
    container.append(emptyState("No available students matched that search."));
    return;
  }

  for (const student of students) {
    const item = document.createElement("article");
    item.className = "item-card";
    const name = document.createElement("h3");
    name.textContent = fullName(student);
    const programme = document.createElement("p");
    programme.className = "muted";
    programme.textContent = student.programme;
    const actions = document.createElement("div");
    actions.className = "item-actions";
    const requestButton = document.createElement("button");
    requestButton.type = "button";
    requestButton.textContent = "Send request";
    requestButton.addEventListener("click", async () => {
      requestButton.disabled = true;
      clearMessage(message);
      try {
        await apiRequest("/api/partnership-requests", {
          method: "POST",
          body: JSON.stringify({ recipientId: student.id }),
        });
        showMessage(message, `Request sent to ${fullName(student)}.`, "success");
        await runSearch(document.getElementById("searchQuery").value.trim());
        await loadConnections();
      } catch (error) {
        showMessage(message, error instanceof Error ? error.message : "Could not send request.", "error");
        requestButton.disabled = false;
      }
    });
    actions.append(requestButton);
    item.append(name, programme, actions);
    container.append(item);
  }
}

async function runSearch(query) {
  const params = new URLSearchParams();
  if (query) {
    params.set("q", query);
  }
  const suffix = params.toString();
  const students = await apiRequest(`/api/partners/search${suffix ? `?${suffix}` : ""}`);
  renderSearchResults(students);
}

function renderRequests(requests) {
  const container = document.getElementById("incomingRequests");
  container.replaceChildren();
  document.getElementById("incomingCount").textContent = requests.length;
  if (!requests.length) {
    container.append(emptyState("You don't have any incoming requests."));
    return;
  }

  for (const request of requests) {
    const item = document.createElement("article");
    item.className = "item-card";
    const name = document.createElement("h3");
    name.textContent = fullName(request);
    const programme = document.createElement("p");
    programme.className = "muted";
    programme.textContent = request.programme;
    const actions = document.createElement("div");
    actions.className = "item-actions";
    for (const action of ["accept", "reject"]) {
      const button = document.createElement("button");
      button.type = "button";
      button.className = action === "reject" ? "danger" : "";
      button.textContent = action === "accept" ? "Accept" : "Decline";
      button.addEventListener("click", async () => {
        button.disabled = true;
        try {
          await apiRequest(`/api/partnership-requests/${request.id}/${action}`, { method: "PATCH" });
          showMessage(message, action === "accept" ? "Partnership accepted." : "Request declined.", "success");
          await loadConnections();
        } catch (error) {
          showMessage(message, error instanceof Error ? error.message : "Could not update the request.", "error");
          button.disabled = false;
        }
      });
      actions.append(button);
    }
    item.append(name, programme, actions);
    container.append(item);
  }
}

function renderPartners(partners) {
  const container = document.getElementById("partnersList");
  container.replaceChildren();
  document.getElementById("partnerCount").textContent = partners.length;
  if (!partners.length) {
    container.append(emptyState("When you accept or receive a request, your partners will appear here."));
    return;
  }

  for (const partner of partners) {
    const item = document.createElement("article");
    item.className = "item-card";
    const name = document.createElement("h3");
    name.textContent = fullName(partner);
    const programme = document.createElement("p");
    programme.className = "muted";
    programme.textContent = partner.programme;
    const button = document.createElement("button");
    button.type = "button";
    button.className = "secondary";
    button.textContent = "View progress";
    button.addEventListener("click", () => loadPartnerProgress(partner));
    item.append(name, programme, button);
    container.append(item);
  }
}

async function loadPartnerProgress(partner) {
  clearMessage(message);
  try {
    const progress = await apiRequest(`/api/partners/${partner.id}/progress`);
    const panel = document.getElementById("progressPanel");
    const container = document.getElementById("partnerProgress");
    container.replaceChildren();
    document.getElementById("progressHeading").textContent = `${progress.firstName}'s goals`;
    if (!progress.goals.length) {
      container.append(emptyState("This partner hasn't added any goals yet."));
    }

    for (const goal of progress.goals) {
      const card = document.createElement("article");
      card.className = "item-card";
      const title = document.createElement("h3");
      title.textContent = goal.title;
      const meta = document.createElement("p");
      meta.className = "item-meta";
      meta.textContent = `${goal.customCategory || goal.category} · ${goal.status} · ${goal.completedTasks} of ${goal.totalTasks} tasks complete`;
      const taskList = document.createElement("div");
      taskList.className = "stack";
      taskList.style.marginTop = "12px";
      if (!goal.tasks.length) {
        taskList.append(emptyState("No tasks have been added to this goal."));
      }
      for (const task of goal.tasks) {
        const row = document.createElement("div");
        row.className = "task-row";
        const info = document.createElement("div");
        const taskTitle = document.createElement("h3");
        taskTitle.textContent = task.title;
        const dueDate = document.createElement("p");
        dueDate.className = "item-meta";
        dueDate.textContent = `Due ${formatDate(task.dueDate)}`;
        info.append(taskTitle, dueDate);
        const status = document.createElement("span");
        status.className = `badge${task.completed ? " success" : " pending"}`;
        status.textContent = task.completed ? "Completed" : "Outstanding";
        row.append(info, status);
        taskList.append(row);
      }
      card.append(title, meta, taskList);
      container.append(card);
    }
    panel.hidden = false;
    panel.scrollIntoView({ behavior: "smooth", block: "start" });
  } catch (error) {
    showMessage(message, error instanceof Error ? error.message : "Could not load partner progress.", "error");
  }
}

document.getElementById("searchForm").addEventListener("submit", async (event) => {
  event.preventDefault();
  clearMessage(message);
  try {
    await runSearch(document.getElementById("searchQuery").value.trim());
  } catch (error) {
    showMessage(message, error instanceof Error ? error.message : "Could not search students.", "error");
  }
});

document.getElementById("closeProgress").addEventListener("click", () => {
  document.getElementById("progressPanel").hidden = true;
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
    await Promise.all([loadConnections(), runSearch("")]);
  } catch (error) {
    showMessage(message, error instanceof Error ? error.message : "Could not load partner information.", "error");
  }
}

start();
