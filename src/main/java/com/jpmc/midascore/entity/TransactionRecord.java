package com.jpmc.midascore.entity;

import jakarta.persistence.*;

// to record transaction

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
    private UserRecord recipient;

    @Column(nullable = false)
    private float amount;

    // task 4:
    @Column(nullable = false)
    private double incentive;

    protected TransactionRecord() {}

    public TransactionRecord(UserRecord sender, UserRecord recipient, float amount) {
        this.sender = sender;
        this.recipient = recipient;
        this.amount = amount;
        this.incentive = amount;
    }
    public TransactionRecord(UserRecord sender, UserRecord recipient, float amount, double incentive) {
        this.sender = sender;
        this.recipient = recipient;
        this.amount = amount;
        this.incentive = incentive;
    }

    public double getIncentive(){
        return incentive;
    }
    public void setIncentive(double incentive){
        this.incentive = incentive;
    }

    public Long getId() {
        return id;
    }

    public UserRecord getSender() {return sender;}
    public UserRecord getRecipient() {return recipient;}

    public float getAmount() {return amount;}


}
