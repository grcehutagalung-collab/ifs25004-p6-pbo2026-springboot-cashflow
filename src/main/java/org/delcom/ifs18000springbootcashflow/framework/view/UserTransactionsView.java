package org.delcom.ifs18000springbootcashflow.framework.view;

import org.delcom.ifs18000springbootcashflow.adapter.presenter.FinancePresenter;
import org.delcom.ifs18000springbootcashflow.domain.entity.SortOption;
import org.delcom.ifs18000springbootcashflow.domain.entity.TransactionTypeFilter;
import org.delcom.ifs18000springbootcashflow.domain.entity.User;
import org.delcom.ifs18000springbootcashflow.domain.exception.DomainException;
import org.delcom.ifs18000springbootcashflow.domain.repository.IUserRepository;
import org.delcom.ifs18000springbootcashflow.framework.auth.AuthSession;
import org.delcom.ifs18000springbootcashflow.usecase.FinanceUseCase;
import org.delcom.ifs18000springbootcashflow.usecase.UserUseCase;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import java.util.List;

/** Khusus ADMIN: transaksi pengguna lain, read-only. Query: /user-transactions?userId=ID */
@Route(value = "user-transactions", layout = MainLayout.class)
@PageTitle("Transaksi Pengguna | Cashflow")
public class UserTransactionsView extends VerticalLayout implements BeforeEnterObserver {
    private final FinanceUseCase finance;
    private final UserUseCase userUseCase;
    private final FinancePresenter presenter;
    private final IUserRepository users;

    private final H2 title = new H2("Transaksi Pengguna");
    private final Span balance = new Span();
    private final TransactionGrid grid;

    public UserTransactionsView(FinanceUseCase finance, UserUseCase userUseCase, FinancePresenter presenter,
                                IUserRepository users) {
        this.finance = finance;
        this.userUseCase = userUseCase;
        this.presenter = presenter;
        this.users = users;
        setSizeFull();

        grid = new TransactionGrid(presenter, null); // null = tanpa kolom hapus (read-only)
        Button back = Dialogs.button("Kembali");
        back.addClickListener(e -> UI.getCurrent().navigate(UsersView.class));
        balance.addClassName("cf-stat-value");

        PageCard card = new PageCard();
        card.setSizeFull();
        card.add(new HorizontalLayout(back), title, balance, grid);
        card.expand(grid);
        add(card);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        boolean admin = AuthSession.currentUser(users).map(User::isAdmin).orElse(false);
        if (!admin) {
            event.forwardTo(FinanceView.class);
            return;
        }
        try {
            int userId = Integer.parseInt(event.getLocation().getQueryParameters()
                    .getSingleParameter("userId").orElse("0"));
            User target = userUseCase.getUser(userId);
            title.setText("Transaksi: " + target.getFullName() + " (" + target.getUsername() + ")");
            grid.setItems(finance.listTransactions(userId, "", TransactionTypeFilter.ALL, SortOption.NEWEST_FIRST));
            balance.setText(presenter.formatBalance(finance.getBalance(userId)));
        } catch (NumberFormatException | DomainException ex) {
            Dialogs.error(ex instanceof DomainException ? ex.getMessage() : "ID tidak valid");
            grid.setItems(List.of());
            event.forwardTo(UsersView.class);
        }
    }
}
