package org.sawiq.bedrockplayermodel.gui;

import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import org.sawiq.bedrockplayermodel.BedrockPlayerModel;
import org.sawiq.bedrockplayermodel.compat.Canvas;
import org.sawiq.bedrockplayermodel.compat.CompatScreen;
import org.sawiq.bedrockplayermodel.compat.Screens;
import org.sawiq.bedrockplayermodel.config.BedrockModelConfig;

/** Vanilla-widget settings: on/off, arm offset slider, and the way into the exclusions list. */
public final class SettingsScreen extends CompatScreen {
    private static final int ROW_WIDTH = 240;

    private final Screen parent;

    public SettingsScreen(Screen parent) {
        super(Component.translatable("config.bedrockplayermodel.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        BedrockModelConfig config = BedrockPlayerModel.config();
        int x = width / 2 - ROW_WIDTH / 2;
        int y = height / 2 - 40;

        addRenderableWidget(CycleButton.onOffBuilder(config.enableSlimArmsOffset)
                .create(x, y, ROW_WIDTH, 20, Component.translatable("config.bedrockplayermodel.enabled"),
                        (button, value) -> config.enableSlimArmsOffset = value));
        addRenderableWidget(new OffsetSlider(x, y + 24, config));
        addRenderableWidget(Button.builder(Component.translatable("config.bedrockplayermodel.open_exclusions"),
                        button -> Screens.open(new ExclusionsScreen(this)))
                .bounds(x, y + 48, ROW_WIDTH, 20)
                .build());
        addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, button -> onClose())
                .bounds(width / 2 - 100, height - 28, 200, 20)
                .build());
    }

    @Override
    protected void renderForeground(Canvas canvas, int mouseX, int mouseY, float partialTick) {
        canvas.centeredText(title, width / 2, 20, 0xFFFFFFFF);
    }

    @Override
    public void onClose() {
        BedrockPlayerModel.saveConfig();
        Screens.open(parent);
    }

    private static final class OffsetSlider extends AbstractSliderButton {
        private final BedrockModelConfig config;

        OffsetSlider(int x, int y, BedrockModelConfig config) {
            super(x, y, ROW_WIDTH, 20, Component.empty(), config.armOffsetValue / BedrockModelConfig.MAX_ARM_OFFSET);
            this.config = config;
            updateMessage();
        }

        @Override
        protected void updateMessage() {
            setMessage(Component.translatable("config.bedrockplayermodel.offset", config.formattedOffset()));
        }

        /** Snaps to tenths of a pixel; finer steps are invisible on the model. */
        @Override
        protected void applyValue() {
            config.armOffsetValue = Math.round(value * BedrockModelConfig.MAX_ARM_OFFSET * 10) / 10.0F;
        }
    }
}
