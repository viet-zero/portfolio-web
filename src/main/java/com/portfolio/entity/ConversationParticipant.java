package com.portfolio.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "conversation_participants", uniqueConstraints = @UniqueConstraint(name="uk_conversation_participant",columnNames={"conversation_id","user_id"}))
public class ConversationParticipant {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="conversation_id",nullable=false)
    private Conversation conversation;
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="user_id",nullable=false)
    private User user;
    @Column(name="joined_at",nullable=false) private LocalDateTime joinedAt;
    @Column(name="last_read_at") private LocalDateTime lastReadAt;
    protected ConversationParticipant() { }
    public ConversationParticipant(Conversation conversation,User user){this.conversation=conversation;this.user=user;}
    @PrePersist void onCreate(){joinedAt=LocalDateTime.now();}
    public Long getId(){return id;}
    public LocalDateTime getLastReadAt(){return lastReadAt;}
    public void setLastReadAt(LocalDateTime value){lastReadAt=value;}
}
