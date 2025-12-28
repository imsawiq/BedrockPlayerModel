package org.sawiq.bedrockplayermodel.gui;

import com.mojang.authlib.GameProfile;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.PlayerSkinDrawer;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.AlwaysSelectedEntryListWidget;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.screen.ScreenTexts;
import net.minecraft.text.Text;
import org.sawiq.bedrockplayermodel.BedrockPlayerModel;

import java.util.ArrayList;
import java.util.Comparator;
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

        int top = 50;
        int bottom = this.height - 60;

        this.searchField = this.addDrawableChild(new TextFieldWidget(
                this.textRenderer,
                this.width / 2 - 150,
                20,
                300,
                20,
                Text.translatable("config.bedrockplayermodel.search")
        ));
        this.searchField.setMaxLength(50);

        this.playerList = this.addDrawableChild(new PlayerListWidget(
                this.client,
                this.width,
                top,
                bottom,
                36
        ));

        this.searchField.setChangedListener(s -> this.playerList.updateSearch(s));

        this.doneButton = this.addDrawableChild(ButtonWidget.builder(
                ScreenTexts.DONE,
                b -> {
                    BedrockPlayerModel.saveConfig();
                    this.client.setScreen(this.parent);
                }
        ).dimensions(this.width / 2 - 100, this.height - 32, 200, 20).build());

        this.setInitialFocus(this.searchField);
    }


    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, this.width, this.height, 0xC0000000);
        context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, 8, 0xFFFFFFFF);

        super.render(context, mouseX, mouseY, delta);
    }


    private static String profileName(GameProfile profile) {
        if (profile == null) return "";
        try {
            Object v = profile.getClass().getMethod("name").invoke(profile);
            if (v instanceof String s) return s;
        } catch (ReflectiveOperationException ignored) {}
        try {
            Object v = profile.getClass().getMethod("getName").invoke(profile);
            if (v instanceof String s) return s;
        } catch (ReflectiveOperationException ignored) {}
        return "";
    }

    private class PlayerListWidget extends AlwaysSelectedEntryListWidget<PlayerListWidget.PlayerEntry> {

        private String currentSearch = "";
        private int lastMouseX;
        private int lastMouseY;

        public PlayerListWidget(MinecraftClient client, int width, int top, int bottom, int itemHeight) {
            super(client, width, bottom - top, top, itemHeight);
            this.updateEntries();
        }

        @Override
        public void renderWidget(DrawContext context, int mouseX, int mouseY, float delta) {
            this.lastMouseX = mouseX;
            this.lastMouseY = mouseY;
            super.renderWidget(context, mouseX, mouseY, delta);
        }

        @Override
        public int getRowWidth() {
            return 300;
        }


        @Override
        protected int getScrollbarX() {
            // справа от списка
            return this.getRowRight() + 6;
        }

        @Override
        protected void drawMenuListBackground(DrawContext context) {
            // фон только под областью списка
            context.fillGradient(0, this.getY(), this.width, this.getBottom(), 0xC0101010, 0xD0101010);
        }

        public void updateSearch(String search) {
            this.currentSearch = (search == null ? "" : search).toLowerCase();
            this.updateEntries();
        }

        private void updateEntries() {
            this.clearEntries();
            if (client == null || client.getNetworkHandler() == null) return;

            List<PlayerListEntry> players = new ArrayList<>(client.getNetworkHandler().getPlayerList());
            players.sort(Comparator.comparing(e -> profileName(e.getProfile()), String.CASE_INSENSITIVE_ORDER));

            for (PlayerListEntry entry : players) {
                String playerName = profileName(entry.getProfile());
                if (this.currentSearch.isEmpty() || playerName.toLowerCase().contains(this.currentSearch)) {
                    this.addEntry(new PlayerEntry(entry, playerName));
                }
            }
        }

        private class PlayerEntry extends AlwaysSelectedEntryListWidget.Entry<PlayerEntry> {

            private final PlayerListEntry player;
            private final String playerName;
            private final ButtonWidget toggleButton;

            public PlayerEntry(PlayerListEntry player, String playerName) {
                this.player = player;
                this.playerName = playerName;

                boolean isExcluded = BedrockPlayerModel.getConfig().excludedPlayers.contains(this.playerName);

                this.toggleButton = ButtonWidget.builder(
                        Text.translatable(isExcluded
                                ? "config.bedrockplayermodel.excluded"
                                : "config.bedrockplayermodel.included"
                        ),
                        button -> {
                            List<String> excluded = BedrockPlayerModel.getConfig().excludedPlayers;
                            if (excluded.contains(this.playerName)) {
                                excluded.remove(this.playerName);
                                button.setMessage(Text.translatable("config.bedrockplayermodel.included"));
                            } else {
                                excluded.add(this.playerName);
                                button.setMessage(Text.translatable("config.bedrockplayermodel.excluded"));
                            }
                        }
                ).dimensions(0, 0, 80, 20).build();
            }

            @Override
            public void render(DrawContext context, int mouseX, int mouseY, boolean hovered, float deltaTicks) {
                int x = this.getContentX();
                int y = this.getContentY();

                // голова
                var skinTextures = this.player.getSkinTextures();
                PlayerSkinDrawer.draw(context, skinTextures, x, y + 2, 32);

                // ник
                context.drawTextWithShadow(
                        ExclusionsScreen.this.textRenderer,
                        this.playerName,
                        x + 40,
                        y + 12,
                        0xFFFFFFFF
                );

                // кнопка справа (привязка к реальным размерам entry)
                int buttonW = 80;
                int buttonH = 20;
                this.toggleButton.setX(this.getContentRightEnd() - buttonW);
                this.toggleButton.setY(y + (this.getContentHeight() - buttonH) / 2);
                this.toggleButton.render(context, mouseX, mouseY, deltaTicks);
            }


            @Override
            public boolean mouseClicked(Click click, boolean doubled) {
                return this.toggleButton.mouseClicked(click, doubled);
            }

            @Override
            public Text getNarration() {
                return Text.literal(this.playerName);
            }
        }
    }
}
