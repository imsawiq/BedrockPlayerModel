package org.sawiq.bedrockplayermodel;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.screen.ScreenTexts;
import net.minecraft.text.Text;
import org.sawiq.bedrockplayermodel.gui.ExclusionsScreen;

public class ModMenuIntegration implements ModMenuApi {

    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return ConfigScreen::new;
    }

    public static class ConfigScreen extends Screen {
        private final Screen parent;

        public ConfigScreen(Screen parent) {
            super(Text.translatable("config.bedrockplayermodel.title"));
            this.parent = parent;
        }

        @Override
        protected void init() {
            super.init();

            int centerX = this.width / 2;
            int startY = this.height / 2 - 60;

            // кнопка вкл/выкл
            this.addDrawableChild(ButtonWidget.builder(
                    Text.translatable(
                            BedrockPlayerModel.getConfig().enableSlimArmsOffset ?
                                    "config.bedrockplayermodel.enabled" :
                                    "config.bedrockplayermodel.disabled"
                    ),
                    button -> {
                        BedrockPlayerModel.getConfig().enableSlimArmsOffset =
                                !BedrockPlayerModel.getConfig().enableSlimArmsOffset;
                        BedrockPlayerModel.saveConfig();
                        button.setMessage(Text.translatable(
                                BedrockPlayerModel.getConfig().enableSlimArmsOffset ?
                                        "config.bedrockplayermodel.enabled" :
                                        "config.bedrockplayermodel.disabled"
                        ));
                    }
            ).dimensions(centerX - 150, startY, 300, 20).build());

            // слайдер смещения
            this.addDrawableChild(new SliderWidget(
                    centerX - 150,
                    startY + 30,
                    300,
                    20,
                    Text.translatable("config.bedrockplayermodel.offset",
                            String.format("%.1f", BedrockPlayerModel.getConfig().armOffsetValue)),
                    (BedrockPlayerModel.getConfig().armOffsetValue / 5.0)
            ) {
                @Override
                protected void updateMessage() {
                    float value = (float) (this.value * 5.0);
                    this.setMessage(Text.translatable("config.bedrockplayermodel.offset",
                            String.format("%.1f", value)));
                }

                @Override
                protected void applyValue() {
                    BedrockPlayerModel.getConfig().armOffsetValue = (float) (this.value * 5.0);
                    BedrockPlayerModel.saveConfig();
                }
            });

            // кнопка меню исключений
            this.addDrawableChild(ButtonWidget.builder(
                    Text.translatable("config.bedrockplayermodel.open_exclusions"),
                    button -> this.client.setScreen(new ExclusionsScreen(this))
            ).dimensions(centerX - 150, startY + 60, 300, 20).build());

            // готово
            this.addDrawableChild(ButtonWidget.builder(
                    ScreenTexts.DONE,
                    button -> this.client.setScreen(this.parent)
            ).dimensions(centerX - 100, this.height - 32, 200, 20).build());
        }

        @Override
        public void render(net.minecraft.client.gui.DrawContext context, int mouseX, int mouseY, float delta) {
            super.render(context, mouseX, mouseY, delta);
            context.drawCenteredTextWithShadow(
                    this.textRenderer,
                    this.title,
                    this.width / 2,
                    20,
                    0xFFFFFF
            );
        }
    }
}
