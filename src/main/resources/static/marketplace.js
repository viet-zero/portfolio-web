const serviceCurrency = new Intl.NumberFormat("vi-VN", { style: "currency", currency: "VND", maximumFractionDigits: 0 });
let availableCategories = [];

async function initMarketplace() {
    await accountReady;
    const response = await fetch("/api/categories");
    if (response.ok) {
        availableCategories = await response.json();
        const filter = document.getElementById("categoryFilter");
        const select = document.getElementById("serviceCategory");
        for (const category of availableCategories) {
            filter.add(new Option(category.name, category.id));
            select.add(new Option(category.name, category.id));
        }
    }
    if (currentAccount) {
        document.getElementById("serviceForm").hidden = false;
        document.getElementById("myServicesSection").hidden = false;
        await loadMyServices();
    }
    await loadMarketplace();
}

function htmlEscape(value) {
    const node = document.createElement("span");
    node.textContent = value ?? "";
    return node.innerHTML;
}

async function loadMarketplace() {
    const categoryId = document.getElementById("categoryFilter").value;
    const url = categoryId ? `/api/services?categoryId=${encodeURIComponent(categoryId)}` : "/api/services";
    const response = await fetch(url);
    if (!response.ok) return;
    const services = await response.json();
    const list = document.getElementById("serviceList");
    list.innerHTML = services.map(service => `
        <article class="service-card">
            <p class="service-category">${htmlEscape(service.categoryName)}</p>
            <h3>${htmlEscape(service.title)}</h3>
            <p class="service-seller">Bởi ${htmlEscape(service.sellerName)}</p>
            <p>${htmlEscape(service.description)}</p>
            <div class="service-card-footer"><span>Từ ${serviceCurrency.format(service.startingPrice)}</span><span>${service.deliveryDays} ngày</span></div>
            <a href="/service.html?id=${service.id}">Xem chi tiết</a>
        </article>`).join("");
    document.getElementById("emptyServices").hidden = services.length !== 0;
}

async function loadMyServices() {
    const response = await fetch("/api/services/mine");
    if (!response.ok) return;
    const services = await response.json();
    document.getElementById("myServices").innerHTML = services.map(service => `
        <article class="service-card mine-card">
            <p class="service-category">${htmlEscape(service.categoryName)} · ${htmlEscape(service.status)}</p>
            <h3>${htmlEscape(service.title)}</h3>
            <p>Từ ${serviceCurrency.format(service.startingPrice)}</p>
            <button type="button" onclick="editService(${service.id})">Sửa</button>
            ${service.status === "ACTIVE" ? `<button type="button" onclick="pauseService(${service.id})">Ẩn dịch vụ</button>` : ""}
        </article>`).join("");
}

async function saveService() {
    const id = document.getElementById("serviceId").value;
    const input = {
        title: document.getElementById("serviceTitle").value,
        categoryId: Number(document.getElementById("serviceCategory").value),
        description: document.getElementById("serviceDescription").value,
        deliveryDays: Number(document.getElementById("serviceDelivery").value),
        packages: [{
            name: document.getElementById("packageName").value,
            description: document.getElementById("packageDescription").value,
            price: Number(document.getElementById("packagePrice").value),
            deliveryDays: Number(document.getElementById("packageDelivery").value),
            revisionLimit: Number(document.getElementById("packageRevisions").value)
        }]
    };
    const response = await fetch(id ? `/api/services/${id}` : "/api/services", {
        method: id ? "PUT" : "POST",
        headers: { "Content-Type": "application/json", "X-CSRF-TOKEN": csrfToken },
        body: JSON.stringify(input)
    });
    if (!response.ok) {
        alert(response.status === 401 ? "Hãy đăng nhập để đăng dịch vụ." : "Không thể lưu dịch vụ. Kiểm tra dữ liệu và thử lại.");
        return;
    }
    resetServiceForm();
    await loadMyServices();
    await loadMarketplace();
}

async function editService(id) {
    const response = await fetch(`/api/services/mine`);
    if (!response.ok) return;
    const services = await response.json();
    const service = services.find(item => item.id === id);
    if (!service) return;
    document.getElementById("serviceId").value = service.id;
    document.getElementById("serviceTitle").value = service.title;
    document.getElementById("serviceCategory").value = service.categoryId;
    document.getElementById("serviceDescription").value = service.description;
    document.getElementById("serviceDelivery").value = service.deliveryDays;
    const item = service.packages[0];
    document.getElementById("packageName").value = item.name;
    document.getElementById("packageDescription").value = item.description || "";
    document.getElementById("packagePrice").value = item.price;
    document.getElementById("packageDelivery").value = item.deliveryDays;
    document.getElementById("packageRevisions").value = item.revisionLimit;
    document.getElementById("serviceFormTitle").textContent = "Sửa dịch vụ";
    window.scrollTo({ top: 0, behavior: "smooth" });
}

async function pauseService(id) {
    if (!confirm("Ẩn dịch vụ này khỏi danh sách công khai?")) return;
    const response = await fetch(`/api/services/${id}`, { method: "DELETE", headers: { "X-CSRF-TOKEN": csrfToken } });
    if (!response.ok) {
        alert("Không thể ẩn dịch vụ.");
        return;
    }
    await loadMyServices();
    await loadMarketplace();
}

function resetServiceForm() {
    document.getElementById("serviceId").value = "";
    document.getElementById("serviceTitle").value = "";
    document.getElementById("serviceCategory").selectedIndex = 0;
    document.getElementById("serviceDescription").value = "";
    document.getElementById("serviceDelivery").value = 3;
    document.getElementById("packageName").value = "Cơ bản";
    document.getElementById("packageDescription").value = "";
    document.getElementById("packagePrice").value = "";
    document.getElementById("packageDelivery").value = 3;
    document.getElementById("packageRevisions").value = 1;
    document.getElementById("serviceFormTitle").textContent = "Đăng dịch vụ";
}

initMarketplace();
