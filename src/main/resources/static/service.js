const detailCurrency = new Intl.NumberFormat("vi-VN", { style: "currency", currency: "VND", maximumFractionDigits: 0 });
function safeText(value) {
    const el = document.createElement("span");
    el.textContent = value ?? "";
    return el.innerHTML;
}
async function loadServiceDetail() {
    const id = Number(new URLSearchParams(location.search).get("id"));
    if (!Number.isSafeInteger(id) || id < 1) {
        document.getElementById("serviceError").hidden = false;
        document.getElementById("serviceTitle").textContent = "Không tìm thấy dịch vụ";
        return;
    }
    const response = await fetch(`/api/services/${id}`);
    if (!response.ok) {
        document.getElementById("serviceError").hidden = false;
        document.getElementById("serviceTitle").textContent = "Không tìm thấy dịch vụ";
        return;
    }
    const service = await response.json();
    document.title = `${service.title} | Chợ dịch vụ`;
    document.getElementById("serviceTitle").textContent = service.title;
    document.getElementById("serviceCategory").textContent = service.categoryName;
    document.getElementById("serviceDescription").textContent = service.description;
    document.getElementById("serviceSeller").innerHTML = `Người bán: <a href="/profile.html?id=${service.sellerId}">${safeText(service.sellerName)}</a>`;
    document.getElementById("packageList").innerHTML = service.packages.map(item => `
        <article class="service-card">
            <h3>${safeText(item.name)}</h3>
            <p>${safeText(item.description)}</p>
            <p class="package-price">${detailCurrency.format(item.price)}</p>
            <p>Giao trong ${item.deliveryDays} ngày · ${item.revisionLimit} lần chỉnh sửa</p>
            <a class="button-link" href="/orders.html?serviceId=${service.id}&amp;packageId=${item.id}">Đặt gói này</a>
        </article>`).join("");
    document.getElementById("serviceDetail").hidden = false;
}
loadServiceDetail();
