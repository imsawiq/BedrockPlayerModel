package org.sawiq.bedrockplayermodel.gui;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.PlayerSkinDrawer;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.screen.ScreenTexts;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import com.mojang.blaze3d.systems.RenderSystem;
import org.sawiq.bedrockplayermodel.BedrockPlayerModel;

import java.util.ArrayList;
import java.util.List;

public class ExclusionsScreen extends Screen {
    private final Screen parent;
    private PlayerListWidget playerList;
    private TextFieldWidget searchField;
    private ButtonWidget doneButton;

    public ExclusionsScreen(Screen parent) {
        super(Text.translatable("config.bedrockplayermodel.exclusions.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        super.init();

        // поле поиска
        this.searchField = new TextFieldWidget(
                this.textRenderer,
                this.width / 2 - 150,
                20,
                300,
                20,
                Text.translatable("config.bedrockplayermodel.search")
        );
        this.searchField.setMaxLength(50);
        this.searchField.setChangedListener(search -> {
            if (this.playerList != null) {
                this.playerList.updateSearch(search);
            }
        });
        this.addSelectableChild(this.searchField);

        // список игроков
        this.playerList = new PlayerListWidget(
                this.client,
                this.width,
                this.height,
                50,
                this.height - 60,
                36
        );
        this.addSelectableChild(this.playerList);

        // кнопка готово
        this.doneButton = ButtonWidget.builder(
                ScreenTexts.DONE,
                button -> {
                    BedrockPlayerModel.saveConfig();
                    this.client.setScreen(this.parent);
                }
        ).dimensions(this.width / 2 - 100, this.height - 32, 200, 20).build();
        this.addDrawableChild(this.doneButton);

        // ставим фокус на поиск
        this.setInitialFocus(this.searchField);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        // простой чёрный полупрозрачный фон без блюра
        context.fill(0, 0, this.width, this.height, 0xC0000000);

        // заголовок
        context.drawCenteredTextWithShadow(
                this.textRenderer,
                this.title,
                this.width / 2,
                8,
                0xFFFFFF
        );

        this.searchField.render(context, mouseX, mouseY, delta);
        this.playerList.render(context, mouseX, mouseY, delta);
        this.doneButton.render(context, mouseX, mouseY, delta);

        // НЕ вызываем super.render() - он добавляет блюр
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (this.doneButton.mouseClicked(mouseX, mouseY, button)) {
            return true;
        }
        if (this.searchField.mouseClicked(mouseX, mouseY, button)) {
            return true;
        }
        return this.playerList.mouseClicked(mouseX, mouseY, button) || super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (this.searchField.keyPressed(keyCode, scanCode, modifiers)) {
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean charTyped(char chr, int modifiers) {
        if (this.searchField.charTyped(chr, modifiers)) {
            return true;
        }
        return super.charTyped(chr, modifiers);
    }

    private class PlayerListWidget extends net.minecraft.client.gui.widget.AlwaysSelectedEntryListWidget<PlayerListWidget.PlayerEntry> {
        private String currentSearch = "";
        private final int listTop;
        private final int listBottom;

        public PlayerListWidget(MinecraftClient client, int width, int height, int top, int bottom, int itemHeight) {
            super(client, width, height, top, itemHeight);
            this.listTop = top;
            this.listBottom = bottom;
            this.updateEntries();
        }

        @Override
        public int getBottom() {
            return this.listBottom;
        }

        @Override
        public void setSelected(PlayerEntry entry) {
        }

        @Override
        public boolean mouseClicked(double mouseX, double mouseY, int button) {
            for (PlayerEntry entry : this.children()) {
                if (entry.mouseClicked(mouseX, mouseY, button)) {
                    return true;
                }
            }
            return false;
        }

        public void updateSearch(String search) {
            this.currentSearch = search.toLowerCase();
            this.updateEntries();
        }

        private void updateEntries() {
            this.clearEntries();

            if (client.getNetworkHandler() == null) return;

            List<PlayerListEntry> players = new ArrayList<>(
                    client.getNetworkHandler().getPlayerList()
            );

            players.sort((a, b) -> {
                String nameA = a.getProfile().getName();
                String nameB = b.getProfile().getName();
                return nameA.compareToIgnoreCase(nameB);
            });

            for (PlayerListEntry entry : players) {
                String playerName = entry.getProfile().getName();

                if (currentSearch.isEmpty() || playerName.toLowerCase().contains(currentSearch)) {
                    this.addEntry(new PlayerEntry(entry));
                }
            }
        }

        @Override
        protected void renderList(DrawContext context, int mouseX, int mouseY, float delta) {
            context.enableScissor(0, this.listTop, this.width, this.listBottom);
            super.renderList(context, mouseX, mouseY, delta);
            context.disableScissor();
        }

        public int getRowWidth() {
            return 300;
        }

        protected int getScrollbarPositionX() {
            return this.width / 2 + 160;
        }

        protected void renderBackground(DrawContext context) {
            // темный фон списка
            context.fillGradient(0, this.listTop, this.width, this.listBottom, 0xC0101010, 0xD0101010);
        }

        private class PlayerEntry extends Entry<PlayerEntry> {
            private final PlayerListEntry player;
            private final ButtonWidget toggleButton;

            public PlayerEntry(PlayerListEntry player) {
                this.player = player;
                String playerName = player.getProfile().getName();
                boolean isExcluded = BedrockPlayerModel.getConfig().excludedPlayers.contains(playerName);

                this.toggleButton = ButtonWidget.builder(
                        Text.translatable(isExcluded ?
                                "config.bedrockplayermodel.excluded" :
                                "config.bedrockplayermodel.included"),
                        button -> {
                            List<String> excluded = BedrockPlayerModel.getConfig().excludedPlayers;
                            if (excluded.contains(playerName)) {
                                excluded.remove(playerName);
                                button.setMessage(Text.translatable("config.bedrockplayermodel.included"));
                            } else {
                                excluded.add(playerName);
                                button.setMessage(Text.translatable("config.bedrockplayermodel.excluded"));
                            }
                        }
                ).dimensions(0, 0, 80, 20).build();
            }

            @Override
            public void render(DrawContext context, int index, int y, int x, int entryWidth, int entryHeight,
                               int mouseX, int mouseY, boolean hovered, float tickDelta) {
                // голова игрока
                var skinTextures = this.player.getSkinTextures();
                PlayerSkinDrawer.draw(context, skinTextures, x, y + 2, 32);

                // ник
                context.drawTextWithShadow(
                        client.textRenderer,
                        this.player.getProfile().getName(),
                        x + 40,
                        y + 12,
                        0xFFFFFF
                );

                // кнопка
                this.toggleButton.setX(x + entryWidth - 85);
                this.toggleButton.setY(y + 8);
                this.toggleButton.render(context, mouseX, mouseY, tickDelta);
            }


            @Override
            public boolean mouseClicked(double mouseX, double mouseY, int button) {
                if (this.toggleButton.mouseClicked(mouseX, mouseY, button)) {
                    return true;
                }
                return false;
            }

            @Override
            public Text getNarration() {
                return Text.literal(this.player.getProfile().getName());
            }
        }
    }
}
