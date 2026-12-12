async function loadProjects() {
    const response = await fetch("/api/projects");
    if (!response.ok) {
        alert("Không thể tải danh sách project!");
        return;
    }

    const projects = await response.json();
    const container = document.getElementById("projects");
    container.innerHTML = "";

    projects.forEach(project => {
        const canEdit = currentAccount && project.ownerId === currentAccount.id;
        const image = safeHttpUrl(project.imageUrl);
        const github = safeHttpUrl(project.githubUrl);
        const demo = safeHttpUrl(project.demoUrl);

        container.innerHTML += `
            <div class="project-card">
                ${image ? `<img src="${escapeHtml(image)}" alt="${escapeHtml(project.title)}" class="project-image">` : ""}
                <div class="project-content">
                    <h3>${escapeHtml(project.title)}</h3>
                    <p>${escapeHtml(project.description)}</p>
                    <div class="project-links">
                        ${github ? `<a href="${escapeHtml(github)}" target="_blank" rel="noopener noreferrer">GitHub</a>` : ""}
                        ${demo ? `<a href="${escapeHtml(demo)}" target="_blank" rel="noopener noreferrer">Demo</a>` : ""}
                    </div>
                    ${canEdit ? `
                    <div class="project-actions">
                        <button onclick="editProject(${Number(project.id)})">Sửa</button>
                        <button onclick="deleteProject(${Number(project.id)})">Xóa</button>
                    </div>` : ""}
                </div>
            </div>`;
    });
}

function escapeHtml(value) {
    const element = document.createElement("span");
    element.textContent = value ?? "";
    return element.innerHTML;
}

function safeHttpUrl(value) {
    if (!value) return "";
    try {
        const url = new URL(value, window.location.origin);
        return url.protocol === "http:" || url.protocol === "https:" ? url.href : "";
    } catch {
        return "";
    }
}

async function saveProject() {
    const id = document.getElementById("projectId").value;
    const project = {
        title: document.getElementById("title").value,
        description: document.getElementById("description").value,
        githubUrl: document.getElementById("githubUrl").value,
        demoUrl: document.getElementById("demoUrl").value,
        imageUrl: document.getElementById("imageUrl").value
    };

    const response = await fetch(id === "" ? "/api/projects" : `/api/projects/${id}`, {
        method: id === "" ? "POST" : "PUT",
        headers: { "Content-Type": "application/json", "X-CSRF-TOKEN": csrfToken },
        body: JSON.stringify(project)
    });

    if (response.status === 401) {
        window.location.href = "/login";
        return;
    }
    if (!response.ok) {
        alert("Thao tác thất bại!");
        return;
    }

    alert(id === "" ? "Thêm project thành công!" : "Sửa project thành công!");
    clearForm();
    loadProjects();
}

async function editProject(id) {
    const response = await fetch(`/api/projects/${id}`);
    if (!response.ok) {
        alert("Không tìm thấy project!");
        return;
    }

    const project = await response.json();
    if (!currentAccount || project.ownerId !== currentAccount.id) {
        alert("Bạn chỉ có thể sửa project của mình.");
        return;
    }

    document.getElementById("projectId").value = project.id;
    document.getElementById("title").value = project.title;
    document.getElementById("description").value = project.description;
    document.getElementById("githubUrl").value = project.githubUrl || "";
    document.getElementById("demoUrl").value = project.demoUrl || "";
    document.getElementById("imageUrl").value = project.imageUrl || "";
    document.getElementById("formTitle").innerText = "Sửa Project";
    window.scrollTo({ top: 0, behavior: "smooth" });
}

async function deleteProject(id) {
    if (!confirm("Bạn có chắc muốn xóa project này không?")) return;

    const response = await fetch(`/api/projects/${id}`, {
        method: "DELETE",
        headers: { "X-CSRF-TOKEN": csrfToken }
    });
    if (response.status === 401) {
        window.location.href = "/login";
        return;
    }
    if (!response.ok) {
        alert("Xóa project thất bại!");
        return;
    }
    alert("Xóa project thành công!");
    loadProjects();
}

function cancelEdit() { clearForm(); }

function clearForm() {
    document.getElementById("projectId").value = "";
    document.getElementById("title").value = "";
    document.getElementById("description").value = "";
    document.getElementById("githubUrl").value = "";
    document.getElementById("demoUrl").value = "";
    document.getElementById("imageUrl").value = "";
    document.getElementById("formTitle").innerText = "Thêm Project";
}