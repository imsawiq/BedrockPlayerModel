package org.sawiq.bedrockplayermodel.gui;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import org.sawiq.bedrockplayermodel.BedrockPlayerModel;
import org.sawiq.bedrockplayermodel.compat.Canvas;
import org.sawiq.bedrockplayermodel.compat.CompatScreen;
import org.sawiq.bedrockplayermodel.compat.KeyMappings;
import org.sawiq.bedrockplayermodel.compat.Players;
import org.sawiq.bedrockplayermodel.compat.Screens;
import org.sawiq.bedrockplayermodel.config.BedrockModelConfig;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;

/**
 * Pick players whose arms stay in the Java position. Lists everyone online plus everyone
 * already excluded (online or not), and the search box doubles as "exclude this name".
 */
public final class ExclusionsScreen extends CompatScreen {
    private static final int LIST_WIDTH = 300;
    private static final int ROW_HEIGHT = 24;
    private static final int HEAD_SIZE = 16;
    private static final int TOGGLE_WIDTH = 80;

    private record Row(String name, UUID onlineUuid) {
    }

    private final Screen parent;
    private final List<Button> rowButtons = new ArrayList<>();
    private List<Row> rows = List.of();
    private EditBox search;
    private Button addButton;
    private int scroll;

    public ExclusionsScreen(Screen parent) {
        super(Component.translatable("config.bedrockplayermodel.exclusions.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int left = listLeft();
        search = new EditBox(font, left, 32, LIST_WIDTH - 64, 20, Component.translatable("config.bedrockplayermodel.search"));
        search.setMaxLength(32);
        search.setHint(Component.translatable("config.bedrockplayermodel.search").withStyle(ChatFormatting.DARK_GRAY));
        search.setResponder(text -> {
            scroll = 0;
            refreshRows();
        });
        addRenderableWidget(search);

        addButton = addRenderableWidget(Button.builder(Component.translatable("config.bedrockplayermodel.add"), button -> excludeTypedName())
                .bounds(left + LIST_WIDTH - 60, 32, 60, 20)
                .build());

        addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, button -> onClose())
                .bounds(width / 2 - 100, height - 28, 200, 20)
                .build());

        setInitialFocus(search);
        refreshRows();
    }

    @Override
    protected void renderBackdrop(Canvas canvas, int mouseX, int mouseY) {
        canvas.fill(listLeft() - 4, listTop() - 4, listLeft() + LIST_WIDTH + 4, listBottom() + 4, 0x66000000);
    }

    @Override
    protected void renderForeground(Canvas canvas, int mouseX, int mouseY, float partialTick) {
        canvas.centeredText(title, width / 2, 12, 0xFFFFFFFF);

        if (rows.isEmpty()) {
            canvas.centeredText(Component.translatable("config.bedrockplayermodel.no_players"),
                    width / 2, listTop() + 12, 0xFFA0A0A0);
            return;
        }

        BedrockModelConfig config = BedrockPlayerModel.config();
        int y = listTop();
        for (Row row : visibleRows()) {
            int x = listLeft() + 4;
            int faceY = y + (ROW_HEIGHT - HEAD_SIZE) / 2;
            if (row.onlineUuid() == null || !canvas.playerFace(row.onlineUuid(), x, faceY, HEAD_SIZE)) {
                canvas.fill(x, faceY, x + HEAD_SIZE, faceY + HEAD_SIZE, 0xFF303030);
            }
            int nameColor = config.isExcluded(row.name()) ? 0xFFFFAA55 : 0xFFFFFFFF;
            canvas.text(Component.literal(row.name()), x + HEAD_SIZE + 6, y + 4, nameColor, true);
            Component status = row.onlineUuid() == null
                    ? Component.translatable("config.bedrockplayermodel.offline")
                    : Component.translatable("config.bedrockplayermodel.online");
            canvas.text(status, x + HEAD_SIZE + 6, y + 14, 0xFF808080, false);
            y += ROW_HEIGHT;
        }

        int maxScroll = maxScroll();
        if (maxScroll > 0) {
            int trackHeight = listBottom() - listTop();
            int thumbHeight = Math.max(16, trackHeight * visibleRowCount() / rows.size());
            int thumbY = listTop() + (trackHeight - thumbHeight) * scroll / maxScroll;
            int barX = listLeft() + LIST_WIDTH + 6;
            canvas.fill(barX, listTop(), barX + 3, listBottom(), 0x40FFFFFF);
            canvas.fill(barX, thumbY, barX + 3, thumbY + thumbHeight, 0xFFC0C0C0);
        }
    }

    @Override
    protected boolean onMouseScrolled(double mouseX, double mouseY, double amount) {
        int next = Math.clamp(scroll - (int) Math.signum(amount), 0, maxScroll());
        if (next != scroll) {
            scroll = next;
            rebuildRowButtons();
        }
        return true;
    }

    @Override
    protected boolean onKeyPressed(int key, int modifiers) {
        if (search.isFocused() && (key == KeyMappings.KEY_ENTER
                || key == KeyMappings.KEY_NUMPAD_ENTER)) {
            excludeTypedName();
            return true;
        }
        return false;
    }

    @Override
    public void onClose() {
        BedrockPlayerModel.saveConfig();
        Screens.open(parent);
    }

    private void excludeTypedName() {
        String name = search.getValue().strip();
        if (name.isEmpty()) {
            return;
        }
        if (!BedrockPlayerModel.config().isExcluded(name)) {
            BedrockPlayerModel.config().toggleExcluded(name);
        }
        search.setValue("");
    }

    private void refreshRows() {
        String query = search.getValue().strip().toLowerCase(Locale.ROOT);
        Map<String, Row> byName = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        ClientPacketListener connection = minecraft.getConnection();
        if (connection != null) {
            for (PlayerInfo info : connection.getOnlinePlayers()) {
                String name = Players.name(info);
                byName.put(name, new Row(name, Players.uuid(info)));
            }
        }
        for (String excluded : BedrockPlayerModel.config().excludedPlayers) {
            byName.putIfAbsent(excluded, new Row(excluded, null));
        }

        List<Row> filtered = new ArrayList<>();
        for (Row row : byName.values()) {
            if (query.isEmpty() || row.name().toLowerCase(Locale.ROOT).contains(query)) {
                filtered.add(row);
            }
        }
        rows = filtered;
        addButton.active = !query.isEmpty() && !BedrockPlayerModel.config().isExcluded(search.getValue().strip());
        scroll = Math.min(scroll, maxScroll());
        rebuildRowButtons();
    }

    /** Only visible rows get real buttons, so nothing has to be clipped or hit-tested by hand. */
    private void rebuildRowButtons() {
        rowButtons.forEach(this::removeWidget);
        rowButtons.clear();
        int y = listTop();
        for (Row row : visibleRows()) {
            Button toggle = Button.builder(toggleLabel(row.name()), button -> {
                        BedrockPlayerModel.config().toggleExcluded(row.name());
                        button.setMessage(toggleLabel(row.name()));
                    })
                    .bounds(listLeft() + LIST_WIDTH - TOGGLE_WIDTH - 2, y + 2, TOGGLE_WIDTH, 20)
                    .build();
            rowButtons.add(addRenderableWidget(toggle));
            y += ROW_HEIGHT;
        }
    }

    private static Component toggleLabel(String name) {
        return Component.translatable(BedrockPlayerModel.config().isExcluded(name)
                ? "config.bedrockplayermodel.excluded"
                : "config.bedrockplayermodel.included");
    }

    private List<Row> visibleRows() {
        int end = Math.min(rows.size(), scroll + visibleRowCount());
        return rows.subList(Math.min(scroll, end), end);
    }

    private int visibleRowCount() {
        return Math.max(1, (listBottom() - listTop()) / ROW_HEIGHT);
    }

    private int maxScroll() {
        return Math.max(0, rows.size() - visibleRowCount());
    }

    private int listLeft() {
        return width / 2 - LIST_WIDTH / 2;
    }

    private int listTop() {
        return 62;
    }

    private int listBottom() {
        return height - 40;
    }
}
