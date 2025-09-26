package com.jpmc.midascore.kafka;

import com.jpmc.midascore.entity.TransactionRecord;
import com.jpmc.midascore.entity.UserRecord;
import com.jpmc.midascore.foundation.Transaction;
import com.jpmc.midascore.repository.TransactionRecordRepository;
import com.jpmc.midascore.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.util.concurrent.CopyOnWriteArrayList;
import java.util.List;

@Service
public class TransactionListener {

    private final UserRepository userRepository;
    private final TransactionRecordRepository transactionRecordRepository;

    public TransactionListener(UserRepository userRepository, TransactionRecordRepository transactionRecordRepository){
        this.userRepository = userRepository;
        this.transactionRecordRepository = transactionRecordRepository;
    }

    // store messages for inspection in tests
//    private final List<Transaction> receivedTransactions = new CopyOnWriteArrayList<>();

    @KafkaListener(topics="${general.kafka-topic}", groupId = "midas-group")
    @Transactional
    public void listen(Transaction transaction){
        // lookup sender + recipient
        UserRecord sender = userRepository.findById(transaction.getSenderId());
        UserRecord recipient = userRepository.findById(transaction.getRecipientId());

        // validate
        if(sender!=null && recipient!=null && sender.getBalance() >=transaction.getAmount()){
            // adjust balances
            sender.setBalance(sender.getBalance() - transaction.getAmount());
            recipient.setBalance(recipient.getBalance() + transaction.getAmount());

            // persist updates
            userRepository.save(sender);
            userRepository.save(recipient);

            // record the transaction
            TransactionRecord record = new TransactionRecord(sender, recipient, transaction.getAmount());
            transactionRecordRepository.save(record);

            System.out.printf("Transaction recorded: sender=%s -> recipient=%s -> amount=%s\n", sender.getName(), recipient.getName(), transaction.getAmount());
        }else{
            // invalid transaction
            System.out.printf("Transaction invalid, ignored: %s%n", transaction);
        }
//        System.out.println("Received transaction: " + transaction.getAmount());
//        receivedTransactions.add(transaction);
    }

//    public List<Transaction> getReceivedTransactions(){
//        return receivedTransactions;
//    }


}
