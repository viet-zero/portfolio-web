let currentAccount = null;
let csrfToken = null;

async function initializeAccount() {
    try {
        const csrfResponse = await fetch("/api/auth/csrf");
        if (csrfResponse.ok) csrfToken = (await csrfResponse.json()).token;
        const response = await fetch("/api/auth/me");
        if (response.ok) currentAccount = await response.json();
    } catch (error) {
        console.error("Could not initialize account state", error);
    }

    const bar = document.getElementById("accountBar");
    const form = document.getElementById("projectFormSection");
    const profileSection = document.getElementById("profileSection");
    if (currentAccount) {
        if (bar) bar.innerHTML = `<a href="/marketplace.html">Chợ dịch vụ</a> <a href="/orders.html">Đơn hàng</a> <span>Xin chào, ${escapeHtml(currentAccount.fullName)}</span> <a href="/profile.html?id=${currentAccount.id}" target="_blank">Hồ sơ công khai</a> <button type="button" onclick="logout()">Đăng xuất</button>`;
        if (form) form.hidden = false;
        if (profileSection) {
            profileSection.hidden = false;
            await loadOwnProfile();
        }
    }
    if (typeof loadProjects === "function") loadProjects();
}

function escapeHtml(value) {
    const element = document.createElement("span");
    element.textContent = value ?? "";
    return element.innerHTML;
}

async function logout() {
    await fetch("/logout", { method: "POST", headers: { "X-CSRF-TOKEN": csrfToken } });
    window.location.href = "/";
}

const accountReady = initializeAccount();

async function loadOwnProfile() {
    const response = await fetch("/api/profiles/me");
    if (!response.ok) return;
    const profile = await response.json();
    if (!document.getElementById("profileDisplayName")) return;
    document.getElementById("profileDisplayName").value = profile.displayName || "";
    document.getElementById("profileBio").value = profile.bio || "";
    document.getElementById("profileCountry").value = profile.country || "";
    document.getElementById("profileTimezone").value = profile.timezone || "";
    const greeting = document.querySelector("#accountBar span");
    if (greeting) greeting.textContent = `Xin chào, ${profile.displayName}`;
}

async function saveProfile() {
    const payload = {
        displayName: document.getElementById("profileDisplayName").value,
        bio: document.getElementById("profileBio").value,
        country: document.getElementById("profileCountry").value,
        timezone: document.getElementById("profileTimezone").value
    };
    const response = await fetch("/api/profiles/me", {
        method: "PUT",
        headers: { "Content-Type": "application/json", "X-CSRF-TOKEN": csrfToken },
        body: JSON.stringify(payload)
    });
    if (!response.ok) {
        alert("Không thể lưu hồ sơ. Hãy kiểm tra tên hiển thị và thử lại.");
        return;
    }
    const profile = await response.json();
    alert("Đã lưu hồ sơ.");
    const bar = document.getElementById("accountBar");
    bar.querySelector("span").textContent = `Xin chào, ${profile.displayName}`;
}