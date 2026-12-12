package com.portfolio.entity;

import jakarta.persistence.*;

@Entity
@Table(name="message_attachments",uniqueConstraints=@UniqueConstraint(name="uk_message_attachment",columnNames={"message_id","file_id"}))
public class MessageAttachment {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="message_id",nullable=false)
    private Message message;
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="file_id",nullable=false)
    private StoredFile file;
    protected MessageAttachment() { }
    public MessageAttachment(Message message,StoredFile file){this.message=message;this.file=file;}
    public StoredFile getFile(){return file;}
}
