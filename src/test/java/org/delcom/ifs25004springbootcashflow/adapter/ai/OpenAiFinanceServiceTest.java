package org.delcom.ifs25004springbootcashflow.adapter.ai;

import org.delcom.ifs25004springbootcashflow.domain.entity.AiGeneratedTransaction;
import org.delcom.ifs25004springbootcashflow.domain.entity.TransactionType;
import org.delcom.ifs25004springbootcashflow.domain.exception.DomainException;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

class OpenAiFinanceServiceTest {
    static String wrap(String content) {
        return "{\"choices\":[{\"message\":{\"content\":" + new com.fasterxml.jackson.databind.ObjectMapper()
                .valueToTree(content).toString() + "}}]}";
    }

    static OpenAiFinanceService svc(OpenAiFinanceService.Transport t) {
        return new OpenAiFinanceService("http://x/v1/", "key", "model", t);
    }

    static String msg(org.junit.jupiter.api.function.Executable e) {
        return assertThrows(DomainException.class, e).getMessage();
    }

    @Test
    void success() throws Exception {
        AtomicReference<String> url = new AtomicReference<>();
        AtomicReference<String> body = new AtomicReference<>();
        String json = "```json\n[{\"description\":\"Gaji\",\"amount\":5000000,\"type\":\"INCOME\"},"
                + "{\"description\":\"Makan\",\"amount\":-35000,\"type\":\"Pengeluaran\"}]\n```";
        List<AiGeneratedTransaction> r = svc((u, k, b) -> {
            url.set(u);
            body.set(b);
            assertEquals("key", k);
            return wrap(json);
        }).generateTransactions("gaji 5 juta, makan 35 ribu");
        assertEquals("http://x/v1/chat/completions", url.get());
        assertTrue(body.get().contains("\"model\":\"model\""));
        assertTrue(body.get().contains("gaji 5 juta"));
        assertEquals(2, r.size());
        assertEquals(new AiGeneratedTransaction("Gaji", 5_000_000, TransactionType.INCOME), r.get(0));
        assertEquals(35_000, r.get(1).amount());
        assertEquals(TransactionType.EXPENSE, r.get(1).type());
    }

    @Test
    void incompleteConfig() {
        OpenAiFinanceService.Transport never = (u, k, b) -> "";
        assertTrue(msg(() -> new OpenAiFinanceService(null, "k", "m", never).generateTransactions("x")).contains("Konfigurasi"));
        assertTrue(msg(() -> new OpenAiFinanceService("e", " ", "m", never).generateTransactions("x")).contains("Konfigurasi"));
        assertTrue(msg(() -> new OpenAiFinanceService("e", "k", "", never).generateTransactions("x")).contains("Konfigurasi"));
        assertNotNull(new OpenAiFinanceService("e", "k", "m")); // transport HTTP bawaan
    }

    @Test
    void transportFailures() {
        assertTrue(msg(() -> svc((u, k, b) -> { throw new IOException("down"); }).generateTransactions("x")).contains("down"));
        assertEquals("Permintaan AI dibatalkan",
                msg(() -> svc((u, k, b) -> { throw new InterruptedException(); }).generateTransactions("x")));
        assertTrue(Thread.interrupted()); // flag di-set ulang oleh service; bersihkan
    }

    @Test
    void badResponses() {
        assertEquals("Respons AI bukan JSON yang valid", msg(() -> svc((u, k, b) -> "not json").generateTransactions("x")));
        assertEquals("Respons AI tidak berisi daftar transaksi", msg(() -> svc((u, k, b) -> wrap("tidak ada array")).generateTransactions("x")));
        assertEquals("Respons AI tidak berisi daftar transaksi", msg(() -> svc((u, k, b) -> wrap("] x [")).generateTransactions("x")));
        assertEquals("Format JSON dari AI tidak valid", msg(() -> svc((u, k, b) -> wrap("[{bad]")).generateTransactions("x")));
        assertEquals("Respons AI tidak berisi daftar transaksi", msg(() -> svc((u, k, b) -> "{}").generateTransactions("x")));
    }

    @Test
    void invalidItemsAreSkipped() throws Exception {
        String mixed = "[{\"description\":\" \",\"amount\":1,\"type\":\"INCOME\"},"
                + "{\"description\":\"nol\",\"amount\":0,\"type\":\"INCOME\"},"
                + "{\"description\":\"aneh\",\"amount\":5,\"type\":\"OTHER\"},"
                + "{\"description\":\"ok\",\"amount\":7,\"type\":\"income\"}]";
        List<AiGeneratedTransaction> r = svc((u, k, b) -> wrap(mixed)).generateTransactions("x");
        assertEquals(1, r.size());
        assertEquals("ok", r.get(0).description());

        String allBad = "[{\"description\":\"x\",\"amount\":0,\"type\":\"INCOME\"}]";
        assertEquals("AI tidak menghasilkan transaksi yang valid", msg(() -> svc((u, k, b) -> wrap(allBad)).generateTransactions("x")));
    }
}
