package org.delcom.ifs25004springbootcashflow.framework.view;

import org.delcom.ifs25004springbootcashflow.adapter.presenter.FinancePresenter;
import org.delcom.ifs25004springbootcashflow.domain.entity.Transaction;
import org.delcom.ifs25004springbootcashflow.domain.entity.TransactionType;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;

import java.util.function.Consumer;

/** Grid transaksi yang dipakai FinanceView (bisa hapus) dan UserTransactionsView (read-only). */
public class TransactionGrid extends Grid<Transaction> {

    public TransactionGrid(FinancePresenter presenter, Consumer<Transaction> onDelete) {
        super(Transaction.class, false);
        GridStyles.apply(this);
        setSizeFull();

        addColumn(Transaction::getId).setHeader("ID").setSortable(true).setAutoWidth(true).setFlexGrow(0);
        addColumn(Transaction::getDescription).setHeader("Keterangan").setSortable(true).setFlexGrow(2);
        addComponentColumn(t -> {
            Span span = new Span(presenter.formatMoney(t.getAmount()));
            span.addClassName(t.getType() == TransactionType.INCOME ? "cf-income" : "cf-expense");
            return span;
        }).setHeader("Jumlah").setComparator(Transaction::getAmount).setAutoWidth(true);
        addColumn(t -> presenter.typeLabel(t.getType())).setHeader("Tipe").setSortable(true).setAutoWidth(true);
        addComponentColumn(t -> {
            if (!t.hasProof()) {
                return new Span("-");
            }
            String url = "/uploads/" + t.getProofPath();
            Image thumb = new Image(url, "Bukti #" + t.getId());
            thumb.addClassName("cf-thumb");
            thumb.addClickListener(e -> new ImagePreviewDialog(url, "Bukti transaksi #" + t.getId()).open());
            return thumb;
        }).setHeader("Bukti").setAutoWidth(true).setFlexGrow(0);
        addColumn(t -> presenter.formatDate(t.getCreatedAt())).setHeader("Waktu")
                .setComparator(Transaction::getCreatedAt).setAutoWidth(true);

        if (onDelete != null) {
            addComponentColumn(t -> {
                Button delete = new Button(VaadinIcon.TRASH.create());
                delete.addThemeName("tertiary");
                delete.addThemeName("error");
                delete.getElement().setAttribute("aria-label", "Hapus transaksi " + t.getId());
                delete.addClickListener(e -> onDelete.accept(t));
                return delete;
            }).setHeader("Aksi").setAutoWidth(true).setFlexGrow(0);
        }
    }
}
