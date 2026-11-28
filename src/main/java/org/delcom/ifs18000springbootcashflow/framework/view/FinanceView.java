package org.delcom.ifs18000springbootcashflow.framework.view;

import org.delcom.ifs18000springbootcashflow.adapter.presenter.FinancePresenter;
import org.delcom.ifs18000springbootcashflow.adapter.storage.FileStorage;
import org.delcom.ifs18000springbootcashflow.domain.entity.AiGeneratedTransaction;
import org.delcom.ifs18000springbootcashflow.domain.entity.SortOption;
import org.delcom.ifs18000springbootcashflow.domain.entity.Transaction;
import org.delcom.ifs18000springbootcashflow.domain.entity.TransactionType;
import org.delcom.ifs18000springbootcashflow.domain.entity.TransactionTypeFilter;
import org.delcom.ifs18000springbootcashflow.domain.entity.User;
import org.delcom.ifs18000springbootcashflow.domain.exception.DomainException;
import org.delcom.ifs18000springbootcashflow.domain.repository.IUserRepository;
import org.delcom.ifs18000springbootcashflow.framework.auth.AuthSession;
import org.delcom.ifs18000springbootcashflow.usecase.FinanceAiUseCase;
import org.delcom.ifs18000springbootcashflow.usecase.FinanceUseCase;
import com.vaadin.flow.component.AttachEvent;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.upload.Upload;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.streams.UploadHandler;

import java.io.ByteArrayInputStream;
import java.util.List;
import java.util.concurrent.CompletableFuture;

@Route(value = "", layout = MainLayout.class)
@PageTitle("Cashflow")
public class FinanceView extends VerticalLayout {
    private final FinanceUseCase finance;
    private final FinanceAiUseCase aiUseCase;
    private final FinancePresenter presenter;
    private final FileStorage storage;
    private final IUserRepository users;

    private final Div summaryBox = new Div();
    private final TextField search = new TextField();
    private final Select<TransactionTypeFilter> typeFilter = new Select<>();
    private final Select<SortOption> sortSelect = new Select<>();
    private final TransactionGrid grid;

    private User current;

    public FinanceView(FinanceUseCase finance, FinanceAiUseCase aiUseCase, FinancePresenter presenter,
                       FileStorage storage, IUserRepository users) {
        this.finance = finance;
        this.aiUseCase = aiUseCase;
        this.presenter = presenter;
        this.storage = storage;
        this.users = users;

        setSizeFull();
        summaryBox.addClassName("cf-summary");

        search.setPlaceholder("Cari keterangan...");
        search.setPrefixComponent(VaadinIcon.SEARCH.create());
        search.setClearButtonVisible(true);
        search.setValueChangeMode(ValueChangeMode.LAZY);
        search.addValueChangeListener(e -> refresh());

        typeFilter.setLabel("Tipe");
        typeFilter.setItems(TransactionTypeFilter.values());
        typeFilter.setItemLabelGenerator(TransactionTypeFilter::label);
        typeFilter.setValue(TransactionTypeFilter.ALL);
        typeFilter.addValueChangeListener(e -> refresh());

        sortSelect.setLabel("Urutan");
        sortSelect.setItems(SortOption.values());
        sortSelect.setItemLabelGenerator(SortOption::label);
        sortSelect.setValue(SortOption.NEWEST_FIRST);
        sortSelect.addValueChangeListener(e -> refresh());

        Button reload = Dialogs.button("Muat ulang");
        reload.setIcon(VaadinIcon.REFRESH.create());
        reload.addClickListener(e -> refresh());
        Button ai = Dialogs.button("Generate AI");
        ai.setIcon(VaadinIcon.MAGIC.create());
        ai.addClickListener(e -> openAiDialog());
        Button income = Dialogs.button("Tambah Pemasukan", "primary", "success");
        income.addClickListener(e -> openForm(TransactionType.INCOME));
        Button expense = Dialogs.button("Tambah Pengeluaran", "primary", "error");
        expense.addClickListener(e -> openForm(TransactionType.EXPENSE));

        HorizontalLayout toolbar = new HorizontalLayout(search, typeFilter, sortSelect, reload, ai, income, expense);
        toolbar.setWidthFull();
        toolbar.setDefaultVerticalComponentAlignment(FlexComponent.Alignment.END);
       toolbar.getStyle().set("flex-wrap", "wrap");

        grid = new TransactionGrid(presenter, this::confirmDelete);

        PageCard card = new PageCard();
        card.setSizeFull();
        card.add(summaryBox, toolbar, grid);
        card.expand(grid);
        add(card);
    }

    @Override
    protected void onAttach(AttachEvent attachEvent) {
        current = AuthSession.currentUser(users).orElse(null);
        refresh();
    }

    private void refresh() {
        if (current == null) {
            return;
        }
        grid.setItems(finance.listTransactions(current.getId(), search.getValue(), typeFilter.getValue(),
                sortSelect.getValue()));
        FinanceUseCase.Summary s = finance.summary(current.getId());
        summaryBox.removeAll();
        summaryBox.add(card("Total transaksi", String.valueOf(s.count()), ""),
                card("Pemasukan", presenter.formatMoney(s.income()), "cf-income"),
                card("Pengeluaran", presenter.formatMoney(s.expense()), "cf-expense"),
                card("Saldo", presenter.formatMoney(s.balance()), s.balance() < 0 ? "cf-expense" : "cf-income"));
    }

    private Div card(String label, String value, String valueClass) {
        Div box = new Div();
        box.addClassName("cf-stat");
        Span l = new Span(label);
        l.addClassName("cf-stat-label");
        Span v = new Span(value);
        v.addClassName("cf-stat-value");
        if (!valueClass.isEmpty()) {
            v.addClassName(valueClass);
        }
        box.add(l, v);
        return box;
    }

    // ---------------- Form tambah transaksi ----------------
    private void openForm(TransactionType type) {
        Dialog dialog = Dialogs.create("Tambah " + type.label(), type.label());
        TextField description = new TextField("Keterangan");
        description.setWidthFull();
        TextField amount = new TextField("Jumlah (Rp)");
        amount.setWidthFull();
        amount.setPlaceholder("contoh: 1000000");

        String[] proofName = {null};
        byte[][] proofData = {null};
        Span uploadInfo = new Span("Bukti transaksi (opsional): png, jpg, gif, webp");
        Upload upload = new Upload(UploadHandler.inMemory((metadata, data) -> {
            proofName[0] = metadata.fileName();
            proofData[0] = data;
        }));
        upload.setMaxFiles(1);
        upload.setAcceptedFileTypes("image/png", "image/jpeg", "image/gif", "image/webp");
        upload.setMaxFileSize(5 * 1024 * 1024);
        upload.addFileRemovedListener(e -> {
            proofName[0] = null;
            proofData[0] = null;
        });

        ProgressBar progress = new ProgressBar();
        progress.setIndeterminate(true);
        progress.setVisible(false);

        VerticalLayout body = new VerticalLayout(description, amount, uploadInfo, upload, progress);
        body.setPadding(false);
        body.setWidth("min(460px, 85vw)");
        dialog.add(body);

        Button cancel = Dialogs.button("Batal", "tertiary");
        cancel.addClickListener(e -> dialog.close());
        Button save = Dialogs.button("Simpan", "primary");
        save.addClickListener(e -> {
            progress.setVisible(true);
            save.setEnabled(false);
            String stored = null;
            try {
                if (proofData[0] != null) {
                    stored = storage.save(proofName[0], new ByteArrayInputStream(proofData[0]));
                }
                Transaction t = finance.add(current.getId(), description.getValue(), amount.getValue(), type, stored);
                Dialogs.success(presenter.addedMessage(t));
                dialog.close();
                refresh();
            } catch (DomainException ex) {
                storage.delete(stored);
                Dialogs.error(ex.getMessage());
            } finally {
                progress.setVisible(false);
                save.setEnabled(true);
            }
        });
        dialog.getFooter().add(cancel, save);
        dialog.open();
    }

    // ---------------- Hapus ----------------
    private void confirmDelete(Transaction t) {
        Dialogs.confirm("Hapus transaksi", "Hapus " + presenter.formatTransaction(t) + " ?", () -> {
            try {
                finance.delete(current.getId(), t.getId());
                storage.delete(t.getProofPath());
                Dialogs.success(presenter.deletedMessage(t.getId()));
                refresh();
            } catch (DomainException ex) {
                Dialogs.error(ex.getMessage());
            }
        });
    }

    // ---------------- Generate AI ----------------
    private record AiResult(List<AiGeneratedTransaction> items, String error) {
    }

    private void openAiDialog() {
        Dialog dialog = Dialogs.create("Generate AI", "Catatan keuangan");
        TextArea prompt = new TextArea("Ceritakan transaksi Anda");
        prompt.setWidthFull();
        prompt.setMinHeight("110px");
        prompt.setPlaceholder("contoh: Hari ini gaji masuk 5 juta, bayar listrik 450 ribu, makan siang 35 ribu");

        Grid<AiGeneratedTransaction> preview = new Grid<>(AiGeneratedTransaction.class, false);
        GridStyles.apply(preview);
        preview.addColumn(AiGeneratedTransaction::description).setHeader("Keterangan").setFlexGrow(2);
        preview.addColumn(i -> presenter.formatMoney(i.amount())).setHeader("Jumlah");
        preview.addColumn(i -> presenter.typeLabel(i.type())).setHeader("Tipe");
        preview.setHeight("220px");
        preview.setVisible(false);

        ProgressBar progress = new ProgressBar();
        progress.setIndeterminate(true);
        progress.setVisible(false);

        VerticalLayout body = new VerticalLayout(prompt, progress, preview);
        body.setPadding(false);
        body.setWidth("min(640px, 90vw)");
        dialog.add(body);

        Button cancel = Dialogs.button("Batal", "tertiary");
        cancel.addClickListener(e -> dialog.close());
        Button process = Dialogs.button("Proses AI");
        Button add = Dialogs.button("Tambahkan ke Catatan", "primary");
        add.setEnabled(false);

        List<AiGeneratedTransaction>[] generated = new List[]{List.of()};

        process.addClickListener(e -> {
            UI ui = UI.getCurrent();
            String text = prompt.getValue();
            progress.setVisible(true);
            process.setEnabled(false);
            add.setEnabled(false);
            ui.setPollInterval(500); // tanpa @Push: polling selama menunggu AI
            CompletableFuture.supplyAsync(() -> {
                try {
                    return new AiResult(aiUseCase.generateTransactions(text), null);
                } catch (DomainException ex) {
                    return new AiResult(null, ex.getMessage());
                } catch (RuntimeException ex) {
                    return new AiResult(null, "Terjadi kesalahan: " + ex.getMessage());
                }
            }).thenAccept(result -> ui.access(() -> {
                ui.setPollInterval(-1);
                progress.setVisible(false);
                process.setEnabled(true);
                if (result.error() != null) {
                    Dialogs.error(result.error());
                    return;
                }
                generated[0] = result.items();
                preview.setItems(result.items());
                preview.setVisible(true);
                add.setEnabled(true);
            }));
        });

        add.addClickListener(e -> {
            try {
                List<Transaction> saved = aiUseCase.saveGeneratedTransactions(current.getId(), generated[0]);
                Dialogs.success(presenter.savedAiMessage(saved.size()));
                dialog.close();
                refresh();
            } catch (DomainException ex) {
                Dialogs.error(ex.getMessage());
            }
        });

        dialog.getFooter().add(cancel, process, add);
        dialog.open();
    }
}
