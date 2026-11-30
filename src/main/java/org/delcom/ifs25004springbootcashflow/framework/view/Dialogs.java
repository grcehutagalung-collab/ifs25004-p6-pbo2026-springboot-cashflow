package org.delcom.ifs25004springbootcashflow.framework.view;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;

/** Pembuat dialog/notifikasi dengan gaya seragam (header #2563EB, footer abu-abu, tombol di kanan). */
public final class Dialogs {
    private Dialogs() {
    }

    public static Dialog create(String title, String badge) {
        Dialog dialog = new Dialog();
        dialog.addClassName("cf-dialog");
        dialog.setCloseOnOutsideClick(false);
        H3 heading = new H3(title);
        heading.addClassName("cf-dialog-title");
        Span badgeSpan = new Span(badge);
        badgeSpan.addClassName("cf-badge");
        HorizontalLayout header = new HorizontalLayout(heading, badgeSpan);
        header.setAlignItems(FlexComponent.Alignment.CENTER);
        header.addClassName("cf-dialog-header");
        dialog.getHeader().add(header);
        return dialog;
    }

    public static Button button(String text, String... themes) {
        Button b = new Button(text);
        for (String theme : themes) {
            b.addThemeName(theme);
        }
        return b;
    }

    public static void confirm(String title, String message, Runnable onConfirm) {
        Dialog dialog = create(title, "Konfirmasi");
        dialog.add(new Span(message));
        Button cancel = button("Batal", "tertiary");
        cancel.addClickListener(e -> dialog.close());
        Button ok = button("Ya, Hapus", "primary", "error");
        ok.addClickListener(e -> {
            dialog.close();
            onConfirm.run();
        });
        dialog.getFooter().add(cancel, ok);
        dialog.open();
    }

    public static void success(String message) {
        Notification n = Notification.show(message, 3000, Notification.Position.TOP_CENTER);
        n.addThemeName("success");
    }

    public static void error(String message) {
        Notification n = Notification.show(message, 4500, Notification.Position.TOP_CENTER);
        n.addThemeName("error");
    }
}
