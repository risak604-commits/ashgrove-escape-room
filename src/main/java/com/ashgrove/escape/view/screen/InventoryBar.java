package com.ashgrove.escape.view.screen;

import com.ashgrove.escape.content.ItemCatalog;
import com.ashgrove.escape.model.Inventory;
import com.ashgrove.escape.view.art.ItemArt;
import com.ashgrove.escape.view.ui.Theme;
import javafx.geometry.Bounds;
import javafx.geometry.Insets;
import javafx.geometry.Point2D;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.SnapshotParameters;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.effect.DropShadow;
import javafx.scene.input.ClipboardContent;
import javafx.scene.input.Dragboard;
import javafx.scene.input.MouseButton;
import javafx.scene.input.TransferMode;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;

import java.util.List;

/** Eight-slot satchel: click to select, drag to combine or use, right-click to inspect. */
final class InventoryBar {
    static final String DRAG_PREFIX = "item:";

    interface Actions {
        void select(String itemId);
        void inspect(String itemId);
        void combine(String a, String b);
        void move(int from, int to);
    }

    private final HBox root = new HBox(14);
    private final StackPane[] slots = new StackPane[Inventory.CAPACITY];
    private final Canvas[] icons = new Canvas[Inventory.CAPACITY];
    private final Label caption = new Label();
    private final Actions actions;
    private List<String> current = List.of();
    private String selected;

    InventoryBar(Actions actions) {
        this.actions = actions;
        HBox slotRow = new HBox(8);
        slotRow.setAlignment(Pos.CENTER);
        for (int i = 0; i < Inventory.CAPACITY; i++) {
            slotRow.getChildren().add(buildSlot(i));
        }
        Text label = new Text("SATCHEL");
        label.setFont(Theme.serifBold(13));
        label.setFill(Theme.BRASS);
        caption.setFont(Theme.serifItalic(15));
        caption.setTextFill(Theme.PAPER);
        caption.setPrefWidth(250);
        caption.setWrapText(true);
        VBox left = new VBox(2, label, hintText());
        left.setAlignment(Pos.CENTER_LEFT);
        left.setPrefWidth(200);
        root.getChildren().addAll(left, slotRow, caption);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(6, 18, 6, 18));
        root.setBackground(Theme.fill(Theme.vertical(Color.web("#2a180e", 0.95), Color.web("#120a05", 0.97)), 14));
        root.setBorder(Theme.border(Theme.BRASS_DARK, 2, 14));
        root.setEffect(new DropShadow(20, Color.BLACK));
        root.setLayoutX(80);
        root.setLayoutY(640);
        root.setPrefSize(1120, 76);
    }

    private Text hintText() {
        Text t = new Text("Drag onto items or objects\nRight-click to inspect");
        t.setFont(Theme.serifItalic(12));
        t.setFill(Theme.PAPER_DARK);
        return t;
    }

    HBox node() { return root; }

    private StackPane buildSlot(int i) {
        Canvas c = new Canvas(54, 54);
        icons[i] = c;
        Text num = new Text(Integer.toString(i + 1));
        num.setFont(Theme.serifBold(10));
        num.setFill(Theme.BRASS);
        StackPane.setAlignment(num, Pos.BOTTOM_LEFT);
        StackPane.setMargin(num, new Insets(0, 0, 2, 4));
        StackPane s = new StackPane(c, num);
        s.setPrefSize(62, 62);
        s.setMinSize(62, 62);
        slots[i] = s;
        styleSlot(i, false, false);

        s.setOnMouseEntered(e -> {
            String id = itemAt(i);
            if (id != null) {
                s.setCursor(Cursor.HAND);
                caption.setText(ItemCatalog.get(id).name());
            }
        });
        s.setOnMouseExited(e -> caption.setText(selected == null ? "" : ItemCatalog.get(selected).name() + " (selected)"));
        s.setOnMouseClicked(e -> {
            String id = itemAt(i);
            if (id == null) return;
            if (e.getButton() == MouseButton.SECONDARY || e.getClickCount() == 2) {
                actions.inspect(id);
            } else {
                actions.select(id.equals(selected) ? null : id);
            }
        });
        s.setOnDragDetected(e -> {
            String id = itemAt(i);
            if (id == null) return;
            Dragboard db = s.startDragAndDrop(TransferMode.MOVE);
            ClipboardContent cc = new ClipboardContent();
            cc.putString(DRAG_PREFIX + id + ":" + i);
            db.setContent(cc);
            SnapshotParameters sp = new SnapshotParameters();
            sp.setFill(Color.TRANSPARENT);
            db.setDragView(c.snapshot(sp, null), 27, 27);
            e.consume();
        });
        s.setOnDragOver(e -> {
            if (e.getDragboard().hasString() && e.getDragboard().getString().startsWith(DRAG_PREFIX)) {
                e.acceptTransferModes(TransferMode.MOVE);
            }
            e.consume();
        });
        s.setOnDragEntered(e -> styleSlot(i, true, itemAt(i) != null && itemAt(i).equals(selected)));
        s.setOnDragExited(e -> styleSlot(i, false, itemAt(i) != null && itemAt(i).equals(selected)));
        s.setOnDragDropped(e -> {
            String[] parts = e.getDragboard().getString().split(":");
            boolean done = false;
            if (parts.length == 3) {
                String dragged = parts[1];
                int from = Integer.parseInt(parts[2]);
                String target = itemAt(i);
                if (target != null && !target.equals(dragged)) {
                    actions.combine(dragged, target);
                    done = true;
                } else if (target == null) {
                    actions.move(from, i);
                    done = true;
                }
            }
            e.setDropCompleted(done);
            e.consume();
        });
        return s;
    }

    private void styleSlot(int i, boolean hot, boolean sel) {
        StackPane s = slots[i];
        s.setBackground(Theme.fill(Theme.vertical(Color.web("#3a2416"), Color.web("#1a0f08")), 8));
        s.setBorder(Theme.border(sel ? Theme.BRASS_LIGHT : hot ? Theme.CANDLE : Theme.BRASS_DARK, sel || hot ? 2.5 : 1.5, 8));
        s.setEffect(sel ? new DropShadow(18, Theme.CANDLE) : null);
    }

    private String itemAt(int i) {
        return i < current.size() ? current.get(i) : null;
    }

    void refresh(List<String> slotsContent, String selectedItem) {
        this.current = slotsContent;
        this.selected = selectedItem;
        for (int i = 0; i < Inventory.CAPACITY; i++) {
            String id = itemAt(i);
            var g = icons[i].getGraphicsContext2D();
            g.clearRect(0, 0, 54, 54);
            if (id != null) {
                ItemArt.draw(g, id, 2, 2, 50);
                Tooltip.install(slots[i], new Tooltip(ItemCatalog.get(id).name()));
            } else {
                Tooltip.uninstall(slots[i], null);
            }
            styleSlot(i, false, id != null && id.equals(selectedItem));
        }
        caption.setText(selectedItem == null ? "" : ItemCatalog.get(selectedItem).name()
                + " (selected): click an object to use it");
    }

    /** Centre of a slot in the coordinate space of {@code ancestor}. */
    Point2D slotCenter(int slot, javafx.scene.Node ancestor) {
        StackPane s = slots[Math.max(0, Math.min(Inventory.CAPACITY - 1, slot))];
        Bounds b = s.localToScene(s.getBoundsInLocal());
        Point2D p = ancestor.sceneToLocal(b.getCenterX(), b.getCenterY());
        return p;
    }
}
