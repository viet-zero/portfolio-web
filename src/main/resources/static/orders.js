const orderMoney = new Intl.NumberFormat("vi-VN", { style: "currency", currency: "VND", maximumFractionDigits: 0 });
let pendingPurchase = null;
let reviewedOrders = new Set();
const orderLabels = { PENDING: "Chờ người bán nhận", ACCEPTED: "Đã nhận đơn", IN_PROGRESS: "Đang thực hiện", DELIVERED: "Đã giao", REVISION_REQUESTED: "Đang yêu cầu sửa", COMPLETED: "Hoàn tất", CANCELLED: "Đã hủy" };
function orderText(value) { const el = document.createElement("span"); el.textContent = value ?? ""; return el.innerHTML; }

async function initOrders() {
    await accountReady;
    const params = new URLSearchParams(location.search);
    const serviceId = Number(params.get("serviceId"));
    const packageId = Number(params.get("packageId"));
    const hasSelection = Number.isSafeInteger(serviceId) && serviceId > 0 && Number.isSafeInteger(packageId) && packageId > 0;

    if (!currentAccount) {
        document.getElementById("loginPrompt").hidden = false;
        return;
    }
    if (hasSelection) await loadPurchaseSelection(serviceId, packageId);
    await loadOrders();
}

async function loadPurchaseSelection(serviceId, packageId) {
    const response = await fetch(`/api/services/${serviceId}`);
    if (!response.ok) return;
    const service = await response.json();
    const item = service.packages.find(entry => entry.id === packageId);
    if (!item) return;
    pendingPurchase = { serviceId, packageId };
    document.getElementById("placeOrderSection").hidden = false;
    document.getElementById("selectedPackageTitle").textContent = `${service.title} — ${item.name}`;
    document.getElementById("selectedPackageInfo").textContent = `${service.categoryName} · ${orderMoney.format(item.price)} · giao ${item.deliveryDays} ngày`;
}

async function placeOrder() {
    if (!pendingPurchase) return;
    const requirements = document.getElementById("orderRequirements").value.trim();
    if (!requirements) { alert("Hãy mô tả yêu cầu cho người bán."); return; }
    const response = await fetch("/api/orders", {
        method: "POST", headers: { "Content-Type": "application/json", "X-CSRF-TOKEN": csrfToken },
        body: JSON.stringify({ ...pendingPurchase, requirements })
    });
    if (!response.ok) {
        document.getElementById("orderMessage").textContent = response.status === 400 ? "Không thể đặt dịch vụ này. Hãy kiểm tra lựa chọn và tài khoản." : "Tạo đơn thất bại. Hãy thử lại.";
        return;
    }
    const order = await response.json();
    document.getElementById("orderMessage").textContent = `Đã tạo đơn ${order.orderNumber}. Thanh toán chưa được tích hợp; đơn đang chờ người bán nhận.`;
    document.getElementById("orderRequirements").value = "";
    document.getElementById("placeOrderSection").hidden = true;
    pendingPurchase = null;
    history.replaceState({}, "", "/orders.html");
    await loadOrders();
}

async function loadOrders() {
    const response = await fetch("/api/orders/mine");
    if (!response.ok) return;
    const orders = await response.json();
    reviewedOrders = new Set();
    await Promise.all(orders.filter(order => order.status === "COMPLETED" && order.buyerId === currentAccount.id).map(async order => {
        const reviewResponse = await fetch(`/api/orders/${order.id}/reviews/mine`);
        if (reviewResponse.status === 200 && await reviewResponse.json()) reviewedOrders.add(order.id);
    }));
    const list = document.getElementById("orderList");
    document.getElementById("noOrders").hidden = orders.length !== 0;
    list.innerHTML = orders.map(order => renderOrder(order)).join("");
}

function renderOrder(order) {
    const isBuyer = order.buyerId === currentAccount.id;
    const otherParty = isBuyer ? order.sellerName : order.buyerName;
    const role = isBuyer ? "Bạn là khách" : "Bạn là người bán";
    const line = order.item ? `${order.item.serviceTitle} — ${order.item.packageName}` : "Dịch vụ";
    let actions = "";
    if (order.status === "PENDING") {
        if (!isBuyer) actions += `<button onclick="orderAction(${order.id}, 'accept')">Nhận đơn</button>`;
        actions += `<button class="secondary" onclick="orderAction(${order.id}, 'cancel')">Hủy đơn</button>`;
    }
    if (order.status === "ACCEPTED" && !isBuyer) actions += `<button onclick="orderAction(${order.id}, 'start')">Bắt đầu</button>`;
    if (["IN_PROGRESS", "REVISION_REQUESTED"].includes(order.status) && !isBuyer) actions += `<button onclick="orderAction(${order.id}, 'deliver')">Gửi bản giao</button>`;
    if (order.status === "DELIVERED" && isBuyer) {
        actions += `<button onclick="orderAction(${order.id}, 'complete')">Xác nhận hoàn tất</button>`;
        actions += `<button class="secondary" onclick="orderAction(${order.id}, 'revision')">Yêu cầu sửa</button>`;
    }
    actions += `<a class="button-link" href="/messages.html?orderId=${order.id}">Mở hội thoại</a>`;
    if (isBuyer && order.status === "COMPLETED") {
        if (reviewedOrders.has(order.id)) actions += `<span>Đã gửi đánh giá</span>`;
        else actions += `<div class="review-form"><label for="review-rating-${order.id}">Đánh giá người bán</label><select id="review-rating-${order.id}"><option value="5">5 sao</option><option value="4">4 sao</option><option value="3">3 sao</option><option value="2">2 sao</option><option value="1">1 sao</option></select><textarea id="review-comment-${order.id}" rows="2" maxlength="2000" placeholder="Chia sẻ trải nghiệm của bạn"></textarea><button onclick="submitReview(${order.id})">Gửi đánh giá</button></div>`;
    }
    const history = order.events.map(event => `<li>${orderText(orderLabels[event.toStatus] || event.toStatus)} · ${new Date(event.createdAt).toLocaleString("vi-VN")}${event.note ? ` — ${orderText(event.note)}` : ""}</li>`).join("");
    const deliveries = order.deliveries.map(delivery => `<p><strong>Bản giao ${delivery.deliveryNumber}:</strong> ${orderText(delivery.message)}</p>`).join("");
    return `<article class="order-card">
        <div class="order-heading"><h3>${orderText(line)}</h3><span class="order-status">${orderText(orderLabels[order.status] || order.status)}</span></div>
        <p><strong>${orderText(order.orderNumber)}</strong> · ${role} · ${isBuyer ? "Người bán" : "Khách"}: ${orderText(otherParty)}</p>
        <p>${orderMoney.format(order.totalAmount)} · hạn giao ${new Date(order.dueAt).toLocaleString("vi-VN")}</p>
        <p><strong>Yêu cầu:</strong> ${orderText(order.buyerRequirements)}</p>
        ${deliveries}
        <details><summary>Lịch sử trạng thái</summary><ul>${history}</ul></details>
        <div class="order-actions">${actions}</div>
    </article>`;
}

async function orderAction(id, action) {
    let body;
    if (action === "deliver" || action === "revision") {
        const message = prompt(action === "deliver" ? "Ghi chú giao hàng:" : "Bạn muốn chỉnh sửa điều gì?");
        if (!message || !message.trim()) return;
        body = JSON.stringify({ message: message.trim() });
    } else if (!confirm("Xác nhận thao tác này?")) return;
    const response = await fetch(`/api/orders/${id}/${action}`, {
        method: "POST", headers: { "X-CSRF-TOKEN": csrfToken, ...(body ? { "Content-Type": "application/json" } : {}) }, body
    });
    if (!response.ok) {
        document.getElementById("orderMessage").textContent = "Không thể cập nhật đơn. Có thể trạng thái đã thay đổi.";
        return;
    }
    await loadOrders();
}

initOrders();

async function submitReview(orderId) {
    const rating = Number(document.getElementById(`review-rating-${orderId}`).value);
    const comment = document.getElementById(`review-comment-${orderId}`).value.trim();
    if (!comment) { document.getElementById("orderMessage").textContent = "Hãy viết nhận xét trước khi gửi."; return; }
    const response = await fetch(`/api/orders/${orderId}/reviews`, {
        method: "POST", headers: { "Content-Type": "application/json", "X-CSRF-TOKEN": csrfToken },
        body: JSON.stringify({ rating, comment })
    });
    if (!response.ok) {
        document.getElementById("orderMessage").textContent = response.status === 409 ? "Đơn chưa đủ điều kiện hoặc đã được đánh giá." : "Gửi đánh giá thất bại.";
        return;
    }
    document.getElementById("orderMessage").textContent = "Cảm ơn bạn đã đánh giá người bán.";
    await loadOrders();
}