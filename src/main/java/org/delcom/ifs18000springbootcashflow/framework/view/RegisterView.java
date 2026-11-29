package org.delcom.ifs18000springbootcashflow.framework.view;

import org.delcom.ifs18000springbootcashflow.domain.exception.DomainException;
import org.delcom.ifs18000springbootcashflow.domain.repository.IUserRepository;
import org.delcom.ifs18000springbootcashflow.framework.auth.AuthSession;
import org.delcom.ifs18000springbootcashflow.usecase.AuthUseCase;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.router.RouterLink;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

@Route("register")
@PageTitle("Daftar | Cashflow")
public class RegisterView extends VerticalLayout implements BeforeEnterObserver {
    private final AuthUseCase auth;
    private final IUserRepository users;

    private final TextField fullName = new TextField("Nama lengkap");
    private final TextField username = new TextField("Username");
    private final PasswordField password = new PasswordField("Password");
    private final ProgressBar progress = new ProgressBar();
    private final Button submit = new Button("Daftar");

    public RegisterView(AuthUseCase auth, IUserRepository users) {
        this.auth = auth;
        this.users = users;

        setSizeFull();
        setAlignItems(FlexComponent.Alignment.CENTER);
        setJustifyContentMode(FlexComponent.JustifyContentMode.CENTER);
        getElement().setAttribute("role", "main");

        submit.addThemeName("primary");
        submit.setWidthFull();
        submit.addClickListener(e -> doRegister());
        progress.setIndeterminate(true);
        progress.setVisible(false);
        fullName.setWidthFull();
        username.setWidthFull();
        password.setWidthFull();

        PageCard card = new PageCard();
        card.setWidth("380px");
        card.setMaxWidth("100%");
        card.add(new H1("Buat akun Cashflow"), fullName, username, password, progress, submit,
                new Paragraph(new Span("Sudah punya akun? "), new RouterLink("Masuk", LoginView.class)));
        add(card);
    }

    private void doRegister() {
        progress.setVisible(true);
        submit.setEnabled(false);
        try {
            var user = auth.register(username.getValue(), password.getValue(), fullName.getValue());
            AuthSession.login(user);
            Dialogs.success("Registrasi berhasil, selamat datang " + user.getFullName());
            UI.getCurrent().navigate("");
        } catch (DomainException ex) {
            Dialogs.error(ex.getMessage());
        } finally {
            progress.setVisible(false);
            submit.setEnabled(true);
        }
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        if (AuthSession.currentUser(users).isPresent()) {
            event.forwardTo(FinanceView.class);
        }
    }
}
