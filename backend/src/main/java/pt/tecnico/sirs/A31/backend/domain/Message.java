package pt.tecnico.sirs.A31.backend.domain;

import java.time.Instant;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "messages")
public class Message {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long messageId;

    private boolean messageGroup;

    @ManyToOne
    @JoinColumn(name = "sender_id")
    private User sender;

    // private ReceivingEntity receiver;

    @ManyToOne
    @JoinColumn(name = "user_receiver_id")
    private User receiver;

    @ManyToOne
    @JoinColumn(name = "group_receiver_id")
    private Group group_receiver;

    private Instant timestamp;

    private String content;

    private Integer sequenceNumber;

    private String iv;

    private String symKeyEncrypted;

    private String signature;

    public Message() {
    }

    public Message (User senderUser, User receiverUser, String content, String signature, Instant timestamp, Integer sequenceNumber, 
                        String iv, String symKeyEncrypted) {
        this.sender = senderUser;
        this.receiver = receiverUser;
        this.content = content;
        this.signature = signature;
        this.timestamp = timestamp;
        this.sequenceNumber = sequenceNumber;
        this.iv = iv;
        this.symKeyEncrypted = symKeyEncrypted;
        this.messageGroup = false;
    }

    public Message (User senderUser, Group receiverGroup, String content, String signature, Instant timestamp, Integer sequenceNumber, 
                        String iv) {
        this.sender = senderUser;
        this.group_receiver = receiverGroup;
        this.content = content;
        this.signature = signature;
        this.timestamp = timestamp;
        this.sequenceNumber = sequenceNumber;
        this.iv = iv;
        this.messageGroup = true;
    }

    public Long getMessageId() {
        return messageId;
    }

    public void setMessageId(Long messageId) {
        this.messageId = messageId;
    }

    public boolean isMessageGroup() {
        return messageGroup;
    }

    public void setMessageGroup(boolean messageGroup) {
        this.messageGroup = messageGroup;
    }

    public User getSender() {
        return sender;
    }

    public void setSender(User sender) {
        this.sender = sender;
    }

    public User getUserReceiver() {
        return receiver;
    }

    public void setReceiver(User receiver) {
        this.receiver = receiver;
    }

    public Group getGroupReceiver() {
        return group_receiver;
    }

    public void setGroupReceiver(Group group_receiver) {
        this.group_receiver = group_receiver;
    }

    public Instant getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Instant timestamp) {
        this.timestamp = timestamp;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public Integer getSequenceNumber() {
        return sequenceNumber;
    }

    public void setSequenceNumber(Integer sequenceNumber) {
        this.sequenceNumber = sequenceNumber;
    }

    public String getIv() {
        return iv;
    }

    public void setIv(String iv) {
        this.iv = iv;
    }

    public String getSymKeyEncrypted() {
        return symKeyEncrypted;
    }

    public void setSymKeyEncrypted(String symKeyEncrypted) {
        this.symKeyEncrypted = symKeyEncrypted;
    }

    public String getSignature() {
        return signature;
    }

    public void setSignature(String signature) {
        this.signature = signature;
    }
}
