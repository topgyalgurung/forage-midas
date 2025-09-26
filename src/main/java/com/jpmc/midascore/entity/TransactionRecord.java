package com.jpmc.midascore.entity;

import jakarta.persistence.*;

@Entity
public class TransactionRecord {

    @Id
    @GeneratedValue
    private Long id;

    @ManyToOne
    @JoinColumn(name="senderId", nullable = false )
    private UserRecord sender;

    @ManyToOne
    @JoinColumn(name="recepientId", nullable = false)
    private UserRecord recepient;

    @Column(nullable = false)
    private float amount;

    protected TransactionRecord() {}

    public TransactionRecord(UserRecord sender, UserRecord recepient, float amount) {
        this.sender = sender;
        this.recepient = recepient;
        this.amount = amount;
    }

    public Long getId() {
        return id;
    }

    public UserRecord getSender() {return sender;}
    public UserRecord getRecepient() {return recepient;}

    public float getAmount() {return amount;}

}
