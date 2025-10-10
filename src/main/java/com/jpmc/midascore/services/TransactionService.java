package com.jpmc.midascore.services;

import com.jpmc.midascore.entity.TransactionRecord;
import com.jpmc.midascore.entity.UserRecord;
import com.jpmc.midascore.foundation.Incentive;
import com.jpmc.midascore.foundation.Transaction;
import com.jpmc.midascore.repository.TransactionRecordRepository;
import com.jpmc.midascore.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@Service
public class TransactionService {

    private final RestTemplate restTemplate;
    private final UserRepository userRepository;
    private final TransactionRecordRepository transactionRecordRepository;
    private static final String INCENTIVE_API_URL = "http://localhost:8080/incentive";

    public TransactionService(RestTemplate restTemplate,  UserRepository userRepository, TransactionRecordRepository transactionRecordRepository) {
        this.restTemplate = restTemplate;
        this.userRepository = userRepository;
        this.transactionRecordRepository = transactionRecordRepository;
    }

    @Transactional
    public void processTransaction(Transaction tx){
        // fetch sender and recipient
        UserRecord sender = userRepository.findById(tx.getSenderId());
        UserRecord recipient = userRepository.findById(tx.getRecipientId());

        if(sender == null || recipient == null){
            throw new IllegalArgumentException("Sender or recipient is null");
        }
        // 1. validate transaction
        if(sender.getBalance() < tx.getAmount()){
            throw new IllegalArgumentException("Insufficient funds for transaction");
        }

        // calculate incentive from external API
        double incentive = getIncentive(tx);

        // update balance
        sender.setBalance(sender.getBalance() - tx.getAmount()); // only deduct transaction amount to sender
        recipient.setBalance(recipient.getBalance() + tx.getAmount() + (float) incentive); // add incentive

        //save results
        userRepository.save(sender);
        userRepository.save(recipient);

        // record transaction including incentive
        TransactionRecord record = new TransactionRecord(sender, recipient, tx.getAmount(), incentive);
        transactionRecordRepository.save(record);

        System.out.printf("Processed transaction: sender=%s -> recipient=%s -> amount=%.2f (incentive=%.2f)%n",
                sender.getName(), recipient.getName(), tx.getAmount(), incentive);
    }

    private double getIncentive(Transaction tx){
        try {
            Map<String, Object> payload = new HashMap<>();
            payload.put("senderId", tx.getSenderId());
            payload.put("recipientId", tx.getRecipientId());
            payload.put("amount", tx.getAmount());

            Double response = restTemplate.postForObject(INCENTIVE_API_URL, payload, Double.class);
            return response != null ? response : 0.0;
        } catch(Exception e){
            System.err.println("Error processing transaction");
            return 0.0;
        }
    }
}
