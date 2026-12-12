package com.portfolio.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name="messages")
public class Message {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="conversation_id",nullable=false)
    private Conversation conversation;
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="sender_user_id",nullable=false)
    private User sender;
    @Column(columnDefinition="TEXT") private String body;
    @Column(name="message_type",nullable=false,length=20) private String messageType;
    @Column(name="created_at",nullable=false) private LocalDateTime createdAt;
    protected Message() { }
    public Message(Conversation conversation,User sender,String body,boolean hasFile){this.conversation=conversation;this.sender=sender;this.body=body;this.messageType=hasFile?"FILE":"TEXT";}
    @PrePersist void onCreate(){createdAt=LocalDateTime.now();}
    public Long getId(){return id;}
    public Long getSenderId(){return sender.getId();}
    public String getSenderName(){return sender.getFullName();}
    public String getBody(){return body;}
    public String getMessageType(){return messageType;}
    public LocalDateTime getCreatedAt(){return createdAt;}
    public Conversation getConversation(){return conversation;}
}
