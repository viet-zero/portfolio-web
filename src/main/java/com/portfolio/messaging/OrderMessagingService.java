package com.portfolio.messaging;

import com.portfolio.entity.Conversation;
import com.portfolio.entity.ConversationParticipant;
import com.portfolio.entity.Message;
import com.portfolio.entity.MessageAttachment;
import com.portfolio.entity.MarketplaceOrder;
import com.portfolio.entity.StoredFile;
import com.portfolio.entity.User;
import com.portfolio.repository.ConversationParticipantRepository;
import com.portfolio.repository.ConversationRepository;
import com.portfolio.repository.MarketplaceOrderRepository;
import com.portfolio.repository.MessageAttachmentRepository;
import com.portfolio.repository.MessageRepository;
import com.portfolio.repository.StoredFileRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

@Service
public class OrderMessagingService {
    private final MarketplaceOrderRepository orders;
    private final ConversationRepository conversations;
    private final ConversationParticipantRepository participants;
    private final MessageRepository messages;
    private final MessageAttachmentRepository attachments;
    private final StoredFileRepository files;
    private final PrivateFileStorage storage;

    public OrderMessagingService(MarketplaceOrderRepository orders,ConversationRepository conversations,
                                 ConversationParticipantRepository participants,MessageRepository messages,
                                 MessageAttachmentRepository attachments,StoredFileRepository files,
                                 PrivateFileStorage storage) {
        this.orders=orders; this.conversations=conversations; this.participants=participants;
        this.messages=messages; this.attachments=attachments; this.files=files; this.storage=storage;
    }

    @Transactional(readOnly=true)
    public List<MessageView> list(Long orderId,User user) {
        MarketplaceOrder order=visibleOrder(orderId,user);
        Conversation conversation=conversations.findByOrder_Id(order.getId()).orElse(null);
        if(conversation==null) return List.of();
        requireParticipant(conversation,user);
        return messages.findByConversation_IdOrderByCreatedAtAsc(conversation.getId()).stream().map(this::view).toList();
    }

    @Transactional
    public MessageView send(Long orderId,User user,String body,MultipartFile upload) {
        MarketplaceOrder order=visibleOrder(orderId,user);
        String messageBody=body==null?null:body.trim();
        boolean hasFile=upload!=null && !upload.isEmpty();
        if((messageBody==null || messageBody.isBlank()) && !hasFile)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Tin nhắn cần có nội dung hoặc tệp đính kèm");
        if(messageBody!=null && messageBody.length()>5000)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Tin nhắn tối đa 5000 ký tự");
        Conversation conversation=conversations.findByOrder_Id(order.getId()).orElseGet(()->createConversation(order));
        requireParticipant(conversation,user);
        StoredFile stored=null;
        try {
            if(hasFile) stored=storage.store(upload,user);
            Message message=messages.save(new Message(conversation,user,
                messageBody==null || messageBody.isBlank()?null:messageBody,hasFile));
            if(stored!=null) attachments.save(new MessageAttachment(message,stored));
            return view(message);
        } catch(RuntimeException ex) {
            if(stored!=null) storage.deleteQuietly(stored.getStorageKey());
            throw ex;
        }
    }

    @Transactional(readOnly=true)
    public FileDownload download(Long orderId,Long fileId,User user) {
        visibleOrder(orderId,user);
        if(attachments.countAuthorizedDownloads(fileId,orderId,user.getId())<1)
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Không tìm thấy tệp trong đơn hàng này");
        StoredFile file=files.findById(fileId).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Không tìm thấy tệp"));
        return new FileDownload(file,storage.resolve(file.getStorageKey()));
    }

    private Conversation createConversation(MarketplaceOrder order) {
        Conversation conversation=conversations.save(new Conversation(order));
        participants.save(new ConversationParticipant(conversation,order.getBuyer()));
        participants.save(new ConversationParticipant(conversation,order.getSeller()));
        return conversation;
    }
    private MarketplaceOrder visibleOrder(Long orderId,User user) {
        return orders.findVisibleToUser(orderId,user.getId())
            .orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Không tìm thấy đơn hàng"));
    }
    private void requireParticipant(Conversation conversation,User user) {
        if(!participants.existsByConversation_IdAndUser_Id(conversation.getId(),user.getId()))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Bạn không thuộc hội thoại này");
    }
    private MessageView view(Message message) {
        List<AttachmentView> attached=attachments.findByMessage_Id(message.getId()).stream().map(link->{
            StoredFile file=link.getFile();
            return new AttachmentView(file.getId(),file.getOriginalName(),file.getMimeType(),file.getSizeBytes(),
                "/api/orders/"+message.getConversation().getOrder().getId()+"/files/"+file.getId());
        }).toList();
        return new MessageView(message.getId(),message.getSenderId(),message.getSenderName(),message.getBody(),
            message.getMessageType(),message.getCreatedAt(),attached);
    }
}
