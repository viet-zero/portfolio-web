function escapeProfileHtml(value) {
    const node = document.createElement("span");
    node.textContent = value ?? "";
    return node.innerHTML;
}

function safeProfileUrl(value) {
    if (!value) return "";
    try {
        const url = new URL(value, window.location.origin);
        return ["http:", "https:"].includes(url.protocol) ? url.href : "";
    } catch {
        return "";
    }
}

async function showPublicProfile() {
    const userId = Number(new URLSearchParams(window.location.search).get("id"));
    if (!Number.isSafeInteger(userId) || userId <= 0) {
        document.getElementById("error").hidden = false;
        document.getElementById("displayName").textContent = "Không tìm thấy hồ sơ";
        return;
    }

    const response = await fetch(`/api/profiles/${userId}`);
    if (!response.ok) {
        document.getElementById("error").hidden = false;
        document.getElementById("displayName").textContent = "Không tìm thấy hồ sơ";
        return;
    }
    const profile = await response.json();
    document.getElementById("displayName").textContent = profile.displayName;
    document.getElementById("profileMeta").textContent = [profile.country, profile.timezone].filter(Boolean).join(" · ");
    document.getElementById("bio").textContent = profile.bio || "Chưa có phần giới thiệu.";

    const reviewsResponse = await fetch(`/api/profiles/${userId}/reviews`);
    if (reviewsResponse.ok) {
        const reviewData = await reviewsResponse.json();
        document.getElementById("reviewSummary").textContent = `${reviewData.averageRating.toFixed(1)} / 5 · ${reviewData.reviewCount} đánh giá`;
        document.getElementById("profileReviews").innerHTML = reviewData.reviews.map(review => `<article class="review-card"><strong>${escapeProfileHtml(review.reviewerName)}</strong><span>${"★".repeat(review.rating)}${"☆".repeat(5-review.rating)}</span><p>${escapeProfileHtml(review.comment)}</p><small>${new Date(review.createdAt).toLocaleDateString("vi-VN")}</small></article>`).join("");
    }

    const projectsResponse = await fetch("/api/projects");
    if (!projectsResponse.ok) return;
    const projects = await projectsResponse.json();
    const ownedProjects = projects.filter(project => project.ownerId === userId);
    const container = document.getElementById("projects");
    if (ownedProjects.length === 0) {
        container.textContent = "Chưa có dự án công khai.";
        return;
    }

    container.innerHTML = ownedProjects.map(project => {
        const image = safeProfileUrl(project.imageUrl);
        const github = safeProfileUrl(project.githubUrl);
        const demo = safeProfileUrl(project.demoUrl);
        return `<article class="project-card">
            ${image ? `<img class="project-image" src="${escapeProfileHtml(image)}" alt="${escapeProfileHtml(project.title)}">` : ""}
            <div class="project-content">
                <h3>${escapeProfileHtml(project.title)}</h3>
                <p>${escapeProfileHtml(project.description)}</p>
                ${github ? `<a href="${escapeProfileHtml(github)}" target="_blank" rel="noopener noreferrer">GitHub</a>` : ""}
                ${demo ? `<a href="${escapeProfileHtml(demo)}" target="_blank" rel="noopener noreferrer">Demo</a>` : ""}
            </div>
        </article>`;
    }).join("");
}

showPublicProfile();
