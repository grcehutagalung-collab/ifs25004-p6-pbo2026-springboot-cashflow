package org.delcom.ifs25004springbootcashflow.framework.view;

import org.delcom.ifs25004springbootcashflow.domain.entity.User;
import org.delcom.ifs25004springbootcashflow.domain.repository.IUserRepository;
import org.delcom.ifs25004springbootcashflow.framework.auth.AuthSession;
import org.delcom.ifs25004springbootcashflow.usecase.UserUseCase;
import com.vaadin.flow.component.AttachEvent;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.QueryParameters;
import com.vaadin.flow.router.Route;

import java.util.Map;

/** Khusus ADMIN: daftar pengguna. */
@Route(value = "users", layout = MainLayout.class)
@PageTitle("Pengguna | Cashflow")
public class UsersView extends VerticalLayout implements BeforeEnterObserver {
    private final UserUseCase userUseCase;
    private final IUserRepository users;
    private final Grid<User> grid = new Grid<>(User.class, false);

    public UsersView(UserUseCase userUseCase, IUserRepository users) {
        this.userUseCase = userUseCase;
        this.users = users;
        setSizeFull();

        GridStyles.apply(grid);
        grid.setSizeFull();
        grid.addColumn(User::getId).setHeader("ID").setSortable(true).setFlexGrow(0);
        grid.addColumn(User::getUsername).setHeader("Username").setSortable(true);
        grid.addColumn(User::getFullName).setHeader("Nama lengkap").setSortable(true);
        grid.addColumn(u -> u.getRole().name()).setHeader("Role").setSortable(true);
        grid.addComponentColumn(u -> {
            Button open = Dialogs.button("Lihat transaksi", "small");
            open.addClickListener(e -> UI.getCurrent().navigate("user-transactions",
                    QueryParameters.simple(Map.of("userId", String.valueOf(u.getId())))));
            return open;
        }).setHeader("Aksi").setFlexGrow(0);

        PageCard card = new PageCard();
        card.setSizeFull();
        card.add(new H2("Daftar Pengguna"), grid);
        card.expand(grid);
        add(card);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        boolean admin = AuthSession.currentUser(users).map(User::isAdmin).orElse(false);
        if (!admin) {
            event.forwardTo(FinanceView.class);
        }
    }

    @Override
    protected void onAttach(AttachEvent attachEvent) {
        grid.setItems(userUseCase.listUsers());
    }
}
