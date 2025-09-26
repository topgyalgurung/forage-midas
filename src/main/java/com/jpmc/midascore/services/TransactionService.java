package com.jpmc.midascore.services;

import com.jpmc.midascore.entity.UserRecord;
import com.jpmc.midascore.foundation.Incentive;
import com.jpmc.midascore.foundation.Transaction;
import com.jpmc.midascore.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class TransactionService {

    private final RestTemplate restTemplate;
    private final UserRepository userRepository;
    private static final String INCENTIVE_API_URL = "http://localhost:8080/incentive";

    public TransactionService(RestTemplate restTemplate,  UserRepository userRepository) {
        this.restTemplate = restTemplate;
        this.userRepository = userRepository;
    }

    @Transactional
    public void processTransaction(Transaction tx){
        // fetch sender and recipient
        UserRecord sender = userRepository.findByName(tx.getSender());
        UserRecord recipient = userRepository.findByName(tx.getRecipient());

        if(sender == null || recipient == null){
            throw new IllegalArgumentException("Sender or recipient is null");
        }
        // 1. validate transaction
        if(sender.getBalance() < tx.getAmount()){
            throw new IllegalArgumentException("Insufficient funds for transaction");
        }

        // Post transaction to incentive api
        Incentive incentive = restTemplate.postForObject(
                INCENTIVE_API_URL,
                tx,                 // transaction object serialized to JSON. spring converts to json auto
                Incentive.class     // api response method to incentive
        );
        double incentiveAmount  = (incentive !=null ) ? incentive.getAmount() : 0.0;
        tx.setIncentive(incentiveAmount);

        // update balance
        sender.setBalance(sender.getBalance() - tx.getAmount()); // only deduct transaction amount to sender
        recipient.setBalance(recipient.getBalance() + tx.getAmount() + (float) incentiveAmount); // add incentive

        //save results
        userRepository.save(sender);
        userRepository.save(recipient);

    }
}
