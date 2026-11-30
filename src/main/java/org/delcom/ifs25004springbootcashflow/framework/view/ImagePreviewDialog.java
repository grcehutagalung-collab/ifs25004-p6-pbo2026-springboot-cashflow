package org.delcom.ifs25004springbootcashflow.framework.view;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;

/** Modal preview gambar: klik gambar untuk toggle zoom 1.0x / 1.8x; tombol Perkecil, Perbesar, Tutup di kanan footer. */
public class ImagePreviewDialog extends Dialog {
    private static final double MIN = 1.0;
    private static final double MAX = 1.8;
    private static final double STEP = 0.2;

    private final Image image;
    private double scale = MIN;

    public ImagePreviewDialog(String imageUrl, String title) {
        addClassName("cf-dialog");
        setWidth("min(900px, 95vw)");
        setCloseOnOutsideClick(true);

        H3 heading = new H3(title);
        heading.addClassName("cf-dialog-title");
        Span badge = new Span("Pratinjau");
        badge.addClassName("cf-badge");
        HorizontalLayout header = new HorizontalLayout(heading, badge);
        header.setAlignItems(FlexComponent.Alignment.CENTER);
        getHeader().add(header);

        image = new Image(imageUrl, title);
        image.addClassName("cf-preview-image");
        image.addClickListener(e -> zoomTo(scale > MIN ? MIN : MAX));
        Div viewport = new Div(image);
        viewport.addClassName("cf-preview-viewport");
        add(viewport);

        Button smaller = Dialogs.button("Perkecil");
        smaller.addClickListener(e -> zoomTo(scale - STEP));
        Button bigger = Dialogs.button("Perbesar");
        bigger.addClickListener(e -> zoomTo(scale + STEP));
        Button close = Dialogs.button("Tutup", "primary");
        close.addClickListener(e -> close());
        getFooter().add(smaller, bigger, close);
    }

    private void zoomTo(double target) {
        scale = Math.max(MIN, Math.min(MAX, target));
        image.getStyle().set("width", Math.round(scale * 100) + "%");
    }
}
