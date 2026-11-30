package org.delcom.ifs25004springbootcashflow.adapter.ai;

import org.delcom.ifs25004springbootcashflow.domain.entity.AiGeneratedTransaction;
import org.delcom.ifs25004springbootcashflow.domain.entity.TransactionType;
import org.delcom.ifs25004springbootcashflow.domain.repository.IFinanceAiService;

import java.util.List;

/** Stub AI deterministik untuk unit test (tanpa jaringan). */
public class InMemoryFinanceAiService implements IFinanceAiService {
    @Override
    public List<AiGeneratedTransaction> generateTransactions(String prompt) {
        String topic = prompt.length() > 40 ? prompt.substring(0, 40) : prompt;
        return List.of(
                new AiGeneratedTransaction("Pemasukan: " + topic, 1_000_000, TransactionType.INCOME),
                new AiGeneratedTransaction("Pengeluaran: " + topic, 250_000, TransactionType.EXPENSE));
    }
}
