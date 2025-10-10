package com.jpmc.midascore.kafka;

import com.jpmc.midascore.entity.TransactionRecord;
import com.jpmc.midascore.entity.UserRecord;
import com.jpmc.midascore.foundation.Transaction;
import com.jpmc.midascore.repository.TransactionRecordRepository;
import com.jpmc.midascore.repository.UserRepository;
import com.jpmc.midascore.services.TransactionService;
import jakarta.transaction.Transactional;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.util.concurrent.CopyOnWriteArrayList;
import java.util.List;

@Service
public class TransactionListener {

//    private final UserRepository userRepository;
//    private final TransactionRecordRepository transactionRecordRepository;
    private final TransactionService transactionService;

    public TransactionListener(TransactionService transactionService) {
        this.transactionService = transactionService;

    }

    @KafkaListener(topics="${general.kafka-topic}", groupId = "midas-group")
    @Transactional
    public void listen(Transaction transaction){
        try {
            transactionService.processTransaction(transaction);
            System.out.printf("Processed transaction: senderId=%d, recipientId=%d, amount=%.2f%n",
                    transaction.getSenderId(), transaction.getRecipientId(), transaction.getAmount());
        } catch (Exception e) {
            System.out.println("Failed to process transaction: " + transaction + " | Reason: " + e.getMessage());
        }
    }
}