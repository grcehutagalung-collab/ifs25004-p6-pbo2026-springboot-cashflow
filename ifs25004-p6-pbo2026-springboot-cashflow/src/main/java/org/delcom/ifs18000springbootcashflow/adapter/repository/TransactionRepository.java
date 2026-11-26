package org.delcom.ifs18000springbootcashflow.adapter.repository;

import org.delcom.ifs18000springbootcashflow.domain.entity.Transaction;
import org.delcom.ifs18000springbootcashflow.domain.entity.TransactionType;
import org.delcom.ifs18000springbootcashflow.domain.repository.ITransactionRepository;

import java.time.LocalDateTime;
import java.util.List;

public class TransactionRepository extends InMemoryRepository<Transaction, Integer> implements ITransactionRepository {
    @Override
    public Transaction save(int userId, String description, long amount, TransactionType type, String proofPath) {
        int id = nextId();
        Transaction t = new Transaction(id, userId, description, amount, type, proofPath, LocalDateTime.now());
        store.put(id, t);
        return t;
    }

    @Override
    public List<Transaction> findByUserId(int userId) {
        return findBy(t -> t.getUserId() == userId);
    }
}
