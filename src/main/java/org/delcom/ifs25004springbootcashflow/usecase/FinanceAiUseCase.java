package org.delcom.ifs25004springbootcashflow.usecase;

import org.delcom.ifs25004springbootcashflow.domain.entity.AiGeneratedTransaction;
import org.delcom.ifs25004springbootcashflow.domain.entity.Transaction;
import org.delcom.ifs25004springbootcashflow.domain.exception.DomainException;
import org.delcom.ifs25004springbootcashflow.domain.exception.ValidationException;
import org.delcom.ifs25004springbootcashflow.domain.repository.IFinanceAiService;

import java.util.ArrayList;
import java.util.List;

public class FinanceAiUseCase {
    private final IFinanceAiService ai;
    private final FinanceUseCase finance;

    public FinanceAiUseCase(IFinanceAiService ai, FinanceUseCase finance) {
        this.ai = ai;
        this.finance = finance;
    }

    public List<AiGeneratedTransaction> generateTransactions(String prompt) throws DomainException {
        String text = Check.text(prompt, "Prompt");
        List<AiGeneratedTransaction> result = ai.generateTransactions(text);
        if (result == null || result.isEmpty()) {
            throw new ValidationException("AI tidak menghasilkan transaksi");
        }
        return result;
    }

    public List<Transaction> saveGeneratedTransactions(int userId, List<AiGeneratedTransaction> items)
            throws DomainException {
        if (items == null || items.isEmpty()) {
            throw new ValidationException("Tidak ada transaksi untuk disimpan");
        }
        List<Transaction> saved = new ArrayList<>();
        for (AiGeneratedTransaction item : items) {
            saved.add(finance.add(userId, item.description(), item.amount(), item.type(), null));
        }
        return saved;
    }
}
