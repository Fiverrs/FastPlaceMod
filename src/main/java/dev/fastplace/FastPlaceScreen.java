package dev.fastplace;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class FastPlaceScreen extends Screen {
    private final Screen parent;

    /** false = "Holding" list, true = "Looking at" list. */
    private boolean lookingTab = false;
    private int page = 0;
    private String typed = "";
    private String status = "";

    public FastPlaceScreen(Screen parent) {
        super(Component.literal("Fast Place"));
        this.parent = parent;
    }

    private Set<String> currentList() {
        return lookingTab ? FastPlaceConfig.LOOKING : FastPlaceConfig.HOLDING;
    }

    private StringWidget label(String text, int centerX, int y) {
        StringWidget widget = new StringWidget(Component.literal(text), this.font);
        widget.setPosition(centerX - widget.getWidth() / 2, y);
        return widget;
    }

    @Override
    protected void init() {
        int cx = this.width / 2;
        int bottomY = this.height - 27;
        int statusY = bottomY - 13;
        int addY = statusY - 24;
        int pagerY = addY - 24;

        this.addRenderableWidget(label("Fast Place", cx, 10));

        // Tabs
        this.addRenderableWidget(Button.builder(
                Component.literal(lookingTab ? "Holding" : "> Holding <"),
                b -> switchTab(false)).bounds(cx - 155, 26, 150, 20).build());
        this.addRenderableWidget(Button.builder(
                Component.literal(lookingTab ? "> Looking at <" : "Looking at"),
                b -> switchTab(true)).bounds(cx + 5, 26, 150, 20).build());

        this.addRenderableWidget(label(lookingTab
                ? "Not while LOOKING AT these (click to remove):"
                : "Not while HOLDING these (click to remove):", cx, 52));

        // List entries (paged)
        List<String> ids = new ArrayList<>(currentList());
        int rowsPerPage = Math.max(1, Math.min(8, (pagerY - 4 - 66) / 22));
        int pages = Math.max(1, (ids.size() + rowsPerPage - 1) / rowsPerPage);
        if (page >= pages) {
            page = pages - 1;
        }
        if (page < 0) {
            page = 0;
        }

        if (ids.isEmpty()) {
            this.addRenderableWidget(label("(empty)", cx, 72));
        }
        for (int i = 0; i < rowsPerPage; i++) {
            int index = page * rowsPerPage + i;
            if (index >= ids.size()) {
                break;
            }
            String id = ids.get(index);
            this.addRenderableWidget(Button.builder(
                    Component.literal("[X]  " + id),
                    b -> remove(id)).bounds(cx - 150, 66 + i * 22, 300, 20).build());
        }

        // Pager
        this.addRenderableWidget(Button.builder(
                Component.literal("<"), b -> changePage(-1)).bounds(cx - 90, pagerY, 20, 20).build());
        this.addRenderableWidget(label("Page " + (page + 1) + "/" + pages + "  (" + ids.size() + " blocks)", cx, pagerY + 6));
        this.addRenderableWidget(Button.builder(
                Component.literal(">"), b -> changePage(1)).bounds(cx + 70, pagerY, 20, 20).build());

        // Add row
        EditBox box = new EditBox(this.font, cx - 150, addY, 220, 20, Component.literal("Block name"));
        box.setMaxLength(100);
        box.setValue(typed);
        box.setResponder(text -> typed = text);
        this.addRenderableWidget(box);
        this.addRenderableWidget(Button.builder(
                Component.literal("Add block"), b -> tryAdd()).bounds(cx + 75, addY, 75, 20).build());

        // Status line
        String shown = status.isEmpty() ? "Type part of a block name (e.g. obsidian), then press Add block" : status;
        if (shown.length() > 85) {
            shown = shown.substring(0, 82) + "...";
        }
        this.addRenderableWidget(label(shown, cx, statusY));

        // Bottom row
        if (lookingTab) {
            this.addRenderableWidget(Button.builder(
                    Component.literal("Skip chests, doors, etc: " + (FastPlaceConfig.autoSkipInteractive ? "ON" : "OFF")),
                    b -> {
                        FastPlaceConfig.autoSkipInteractive = !FastPlaceConfig.autoSkipInteractive;
                        FastPlaceConfig.save();
                        this.rebuildWidgets();
                    }).bounds(cx - 205, bottomY, 200, 20).build());
            this.addRenderableWidget(Button.builder(
                    Component.literal("Done"), b -> this.onClose()).bounds(cx + 5, bottomY, 200, 20).build());
        } else {
            this.addRenderableWidget(Button.builder(
                    Component.literal("Done"), b -> this.onClose()).bounds(cx - 100, bottomY, 200, 20).build());
        }
    }

    private void switchTab(boolean looking) {
        lookingTab = looking;
        page = 0;
        status = "";
        this.rebuildWidgets();
    }

    private void changePage(int delta) {
        page += delta;
        this.rebuildWidgets();
    }

    private void remove(String id) {
        currentList().remove(id);
        FastPlaceConfig.save();
        status = "Removed " + id;
        this.rebuildWidgets();
    }

    private void tryAdd() {
        String raw = typed.trim().toLowerCase(Locale.ROOT).replace(' ', '_');
        if (raw.isEmpty()) {
            status = "Type a block name first.";
            this.rebuildWidgets();
            return;
        }

        String exact = FastPlaceConfig.normalize(raw);
        List<String> all = FastPlaceConfig.allBlockIds();
        String chosen = null;

        if (all.contains(exact)) {
            chosen = exact;
        } else {
            List<String> matches = new ArrayList<>();
            for (String id : all) {
                if (id.contains(raw)) {
                    matches.add(id);
                }
            }
            if (matches.size() == 1) {
                chosen = matches.get(0);
            } else if (matches.isEmpty()) {
                status = "No block matches \"" + raw + "\".";
            } else {
                status = matches.size() + " matches, be more specific: "
                        + String.join(", ", matches.subList(0, Math.min(3, matches.size()))) + " ...";
            }
        }

        if (chosen != null) {
            if (currentList().add(chosen)) {
                FastPlaceConfig.save();
                status = "Added " + chosen;
            } else {
                status = chosen + " is already in the list.";
            }
            typed = "";
        }
        this.rebuildWidgets();
    }

    @Override
    public void onClose() {
        FastPlaceConfig.save();
        this.minecraft.gui.setScreen(this.parent);
    }
}
