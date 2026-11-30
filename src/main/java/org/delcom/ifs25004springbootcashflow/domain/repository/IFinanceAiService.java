package org.delcom.ifs25004springbootcashflow.domain.repository;

import org.delcom.ifs25004springbootcashflow.domain.entity.AiGeneratedTransaction;
import org.delcom.ifs25004springbootcashflow.domain.exception.DomainException;

import java.util.List;

/** Port AI: ubah teks bebas menjadi daftar transaksi. */
public interface IFinanceAiService {
    List<AiGeneratedTransaction> generateTransactions(String prompt) throws DomainException;
}
