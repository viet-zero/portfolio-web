function messageEscape(value) { const span=document.createElement("span"); span.textContent=value??""; return span.innerHTML; }
const orderIdForMessages=Number(new URLSearchParams(location.search).get("orderId"));
async function initMessages() {
    await accountReady;
    if(!currentAccount) {
        document.getElementById("messageStatus").innerHTML='Bạn cần <a href="/login">đăng nhập</a> để xem hội thoại.';
        document.getElementById("messageForm").hidden=true;
        return;
    }
    if(!Number.isSafeInteger(orderIdForMessages)||orderIdForMessages<1) {
        document.getElementById("messageStatus").textContent="Mã đơn hàng không hợp lệ.";
        document.getElementById("messageForm").hidden=true;
        return;
    }
    await loadMessages();
    document.getElementById("messageForm").addEventListener("submit",sendMessage);
}
async function loadMessages() {
    const response=await fetch(`/api/orders/${orderIdForMessages}/messages`);
    if(!response.ok) {
        document.getElementById("messageStatus").textContent=response.status===404?"Không tìm thấy đơn hoặc bạn không thuộc đơn này.":"Không tải được hội thoại.";
        document.getElementById("messageForm").hidden=true;
        return;
    }
    const messages=await response.json();
    const area=document.getElementById("conversationMessages");
    area.innerHTML=messages.map(message=>`
        <article class="message-bubble ${message.senderId===currentAccount.id?"mine":"theirs"}">
            <div class="message-author">${messageEscape(message.senderName)} · ${new Date(message.createdAt).toLocaleString("vi-VN")}</div>
            ${message.body?`<p>${messageEscape(message.body)}</p>`:""}
            ${message.attachments.map(file=>`<a class="message-file" href="${messageEscape(file.downloadUrl)}">${messageEscape(file.name)} (${Math.ceil(file.sizeBytes/1024)} KB)</a>`).join("")}
        </article>`).join("");
    document.getElementById("noMessages").hidden=messages.length!==0;
    area.scrollTop=area.scrollHeight;
}
async function sendMessage(event) {
    event.preventDefault();
    const body=document.getElementById("messageBody").value.trim();
    const file=document.getElementById("messageFile").files[0];
    if(!body&&!file) { document.getElementById("messageStatus").textContent="Nhập nội dung hoặc chọn tệp."; return; }
    const formData=new FormData();
    if(body) formData.append("body",body);
    if(file) formData.append("file",file);
    const response=await fetch(`/api/orders/${orderIdForMessages}/messages`,{
        method:"POST",headers:{"X-CSRF-TOKEN":csrfToken},body:formData
    });
    if(!response.ok) {
        const info=response.status===413?"Tệp vượt giới hạn 10 MB.":response.status===415?"Định dạng hoặc nội dung tệp không được hỗ trợ.":"Gửi tin nhắn thất bại.";
        document.getElementById("messageStatus").textContent=info;
        return;
    }
    document.getElementById("messageBody").value="";
    document.getElementById("messageFile").value="";
    document.getElementById("messageStatus").textContent="Đã gửi.";
    await loadMessages();
}
initMessages();
