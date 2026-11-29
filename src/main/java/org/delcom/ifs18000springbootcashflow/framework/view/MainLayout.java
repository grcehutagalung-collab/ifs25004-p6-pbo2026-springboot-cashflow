package org.delcom.ifs18000springbootcashflow.framework.view;

import org.delcom.ifs18000springbootcashflow.domain.entity.User;
import org.delcom.ifs18000springbootcashflow.domain.repository.IUserRepository;
import org.delcom.ifs18000springbootcashflow.framework.auth.AuthSession;
import com.vaadin.flow.component.HasElement;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.applayout.DrawerToggle;
import com.vaadin.flow.component.avatar.Avatar;
import com.vaadin.flow.component.contextmenu.ContextMenu;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.sidenav.SideNav;
import com.vaadin.flow.component.sidenav.SideNavItem;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;

import java.util.Optional;

/** Layout utama: sidebar, menu avatar (Profil / Keluar), dan guard login global. */
public class MainLayout extends AppLayout implements BeforeEnterObserver {
    private final IUserRepository users;
    private Integer builtForUserId;

    public MainLayout(IUserRepository users) {
        this.users = users;
        setPrimarySection(Section.DRAWER);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        Optional<User> user = AuthSession.currentUser(users);
        if (user.isEmpty()) {
            builtForUserId = null;
            event.forwardTo(LoginView.class);
            return;
        }
        if (builtForUserId == null || builtForUserId != user.get().getId()) {
            build(user.get());
            builtForUserId = user.get().getId();
        }
    }

    private void build(User user) {
        H1 title = new H1("Cashflow");
        title.addClassName("cf-app-title");

        Avatar avatar = new Avatar(user.getFullName());
        if (user.getPhotoPath() != null) {
            avatar.setImage("/uploads/" + user.getPhotoPath());
        }
        avatar.addClassName("cf-avatar");
        ContextMenu menu = new ContextMenu(avatar);
        menu.setOpenOnClick(true);
        menu.addItem("Profil", e -> UI.getCurrent().navigate(ProfileView.class));
        menu.addItem("Keluar", e -> AuthSession.logout());

        Div spacer = new Div();
        spacer.getStyle().set("flex", "1");
        Div name = new Div(user.getFullName() + (user.isAdmin() ? " (Admin)" : ""));
        name.addClassName("cf-username");

        com.vaadin.flow.component.orderedlayout.HorizontalLayout bar =
                new com.vaadin.flow.component.orderedlayout.HorizontalLayout(new DrawerToggle(), title, spacer, name, avatar);
        bar.setWidthFull();
        bar.setAlignItems(com.vaadin.flow.component.orderedlayout.FlexComponent.Alignment.CENTER);
        bar.addClassName("cf-navbar");
        bar.getElement().setAttribute("role", "region");
        bar.getElement().setAttribute("aria-label", "Bilah atas");
        bar.getStyle().set("padding", "0 var(--lumo-space-m)");
        removeNavbar();
        addToNavbar(bar);

        SideNav nav = new SideNav();
        nav.addItem(new SideNavItem("Cashflow", FinanceView.class, VaadinIcon.WALLET.create()));
        nav.addItem(new SideNavItem("Profil", ProfileView.class, VaadinIcon.USER.create()));
        if (user.isAdmin()) {
            nav.addItem(new SideNavItem("Pengguna", UsersView.class, VaadinIcon.USERS.create()));
        }
        Div brand = new Div("Catatan Keuangan");
        brand.addClassName("cf-brand");
        Div sideMenu = new Div(brand, nav);
        sideMenu.getElement().setAttribute("role", "region");
        sideMenu.getElement().setAttribute("aria-label", "Menu samping");
        removeDrawer();
        addToDrawer(sideMenu);
    }

    /** Semua halaman yang memakai layout ini otomatis memiliki satu landmark main. */
    @Override
    public void showRouterLayoutContent(HasElement content) {
        super.showRouterLayoutContent(content);
        if (content != null) {
            content.getElement().setAttribute("role", "main");
        }
    }

    private void removeNavbar() {
        getChildren().filter(c -> "navbar".equals(c.getElement().getAttribute("slot")))
                .toList().forEach(c -> c.getElement().removeFromParent());
    }

    private void removeDrawer() {
        getChildren().filter(c -> "drawer".equals(c.getElement().getAttribute("slot")))
                .toList().forEach(c -> c.getElement().removeFromParent());
    }
}
