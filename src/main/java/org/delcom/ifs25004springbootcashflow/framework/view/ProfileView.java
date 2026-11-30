package org.delcom.ifs25004springbootcashflow.framework.view;

import org.delcom.ifs25004springbootcashflow.adapter.storage.FileStorage;
import org.delcom.ifs25004springbootcashflow.domain.entity.User;
import org.delcom.ifs25004springbootcashflow.domain.exception.DomainException;
import org.delcom.ifs25004springbootcashflow.domain.repository.IUserRepository;
import org.delcom.ifs25004springbootcashflow.framework.auth.AuthSession;
import org.delcom.ifs25004springbootcashflow.usecase.UserUseCase;
import com.vaadin.flow.component.AttachEvent;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.avatar.Avatar;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.upload.Upload;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.streams.UploadHandler;

import java.io.ByteArrayInputStream;

@Route(value = "profile", layout = MainLayout.class)
@PageTitle("Profil | Cashflow")
public class ProfileView extends VerticalLayout {
    private final UserUseCase userUseCase;
    private final IUserRepository users;
    private final FileStorage storage;

    private final TextField fullName = new TextField("Nama lengkap");
    private final PasswordField newPassword = new PasswordField("Password baru (kosongkan bila tidak diubah)");
    private final Avatar avatar = new Avatar();
    private final ProgressBar progress = new ProgressBar();
    private User current;

    public ProfileView(UserUseCase userUseCase, IUserRepository users, FileStorage storage) {
        this.userUseCase = userUseCase;
        this.users = users;
        this.storage = storage;

        progress.setIndeterminate(true);
        progress.setVisible(false);
        avatar.setHeight("96px");
        avatar.setWidth("96px");
        fullName.setWidthFull();
        newPassword.setWidthFull();

        Upload upload = new Upload(UploadHandler.inMemory((metadata, data) -> savePhoto(metadata.fileName(), data)));
        upload.setMaxFiles(1);
        upload.setAcceptedFileTypes("image/png", "image/jpeg", "image/gif", "image/webp");
        upload.setMaxFileSize(5 * 1024 * 1024);

        Button save = Dialogs.button("Simpan perubahan", "primary");
        save.addClickListener(e -> saveProfile(save));

        PageCard card = new PageCard();
        card.setWidth("480px");
        card.setMaxWidth("100%");
        card.add(new H2("Profil"), avatar, new Span("Foto profil"), upload, fullName, newPassword, progress, save);
        add(card);
    }

    @Override
    protected void onAttach(AttachEvent attachEvent) {
        current = AuthSession.currentUser(users).orElse(null);
        if (current != null) {
            fullName.setValue(current.getFullName());
            avatar.setName(current.getFullName());
            if (current.getPhotoPath() != null) {
                avatar.setImage("/uploads/" + current.getPhotoPath());
            }
        }
    }

    private void saveProfile(Button save) {
        progress.setVisible(true);
        save.setEnabled(false);
        try {
            userUseCase.updateProfile(current.getId(), fullName.getValue(), newPassword.getValue());
            Dialogs.success("Profil berhasil diperbarui");
            UI.getCurrent().getPage().reload(); // segarkan avatar & nama di sidebar
        } catch (DomainException ex) {
            Dialogs.error(ex.getMessage());
        } finally {
            progress.setVisible(false);
            save.setEnabled(true);
        }
    }

    private void savePhoto(String fileName, byte[] data) {
        getUI().ifPresent(ui -> ui.access(() -> {
            progress.setVisible(true);
            try {
                String stored = storage.save(fileName, new ByteArrayInputStream(data));
                storage.delete(current.getPhotoPath());
                userUseCase.updatePhoto(current.getId(), stored);
                Dialogs.success("Foto profil berhasil diperbarui");
                ui.getPage().reload();
            } catch (DomainException ex) {
                Dialogs.error(ex.getMessage());
            } finally {
                progress.setVisible(false);
            }
        }));
    }
}
