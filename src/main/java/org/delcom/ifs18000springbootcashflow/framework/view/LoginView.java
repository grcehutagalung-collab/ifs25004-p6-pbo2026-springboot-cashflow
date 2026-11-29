package org.delcom.ifs18000springbootcashflow.framework.view;

import org.delcom.ifs18000springbootcashflow.domain.entity.User;
import org.delcom.ifs18000springbootcashflow.domain.exception.DomainException;
import org.delcom.ifs18000springbootcashflow.framework.auth.AuthSession;
import org.delcom.ifs18000springbootcashflow.domain.repository.IUserRepository;
import org.delcom.ifs18000springbootcashflow.usecase.AuthUseCase;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.router.RouterLink;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

@Route("login")
@PageTitle("Masuk | Cashflow")
public class LoginView extends VerticalLayout implements BeforeEnterObserver {
    private final AuthUseCase auth;
    private final IUserRepository users;

    private final TextField username = new TextField("Username");
    private final PasswordField password = new PasswordField("Password");
    private final ProgressBar progress = new ProgressBar();
    private final Button submit = new Button("Masuk");

    public LoginView(AuthUseCase auth, IUserRepository users) {
        this.auth = auth;
        this.users = users;

        setSizeFull();
        setAlignItems(FlexComponent.Alignment.CENTER);
        setJustifyContentMode(FlexComponent.JustifyContentMode.CENTER);
        getElement().setAttribute("role", "main");

        // ID pada elemen <input> native agar bisa diakses Selenium/Cypress
        setNativeInputId(username, "login-username");
        setNativeInputId(password, "login-password");
        submit.setId("login-submit");
        submit.addThemeName("primary");
        submit.setWidthFull();
        submit.addClickListener(e -> doLogin());
        password.addKeyPressListener(com.vaadin.flow.component.Key.ENTER, e -> doLogin());

        progress.setIndeterminate(true);
        progress.setVisible(false);

        PageCard card = new PageCard();
        card.setWidth("380px");
        card.setMaxWidth("100%");
        card.add(new H1("Masuk ke Cashflow"), username, password, progress, submit,
                new Paragraph(new com.vaadin.flow.component.html.Span("Belum punya akun? "),
                        new RouterLink("Daftar", RegisterView.class)));
        username.setWidthFull();
        password.setWidthFull();
        add(card);
    }

    static void setNativeInputId(com.vaadin.flow.component.Component field, String id) {
        field.getElement().executeJs(
                "const el = this; const set = () => { const i = el.inputElement || el.querySelector('input');"
                        + " if (i) { i.id = $0; } else { setTimeout(set, 50); } }; set();", id);
    }

    private void doLogin() {
        progress.setVisible(true);
        submit.setEnabled(false);
        try {
            User user = auth.login(username.getValue(), password.getValue());
            AuthSession.login(user);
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
