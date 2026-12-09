package org.sawiq.bedrockplayermodel.compat;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * Screen base that hides the per-version render and input signatures. Subclasses draw through
 * {@link Canvas} and override the {@code on*} hooks; vanilla widgets keep working because every
 * override still calls into the real {@link Screen} method.
 */
public abstract class CompatScreen extends Screen {
    protected CompatScreen(Component title) {
        super(title);
    }

    /** Drawn after the background and before widgets. */
    protected void renderBackdrop(Canvas canvas, int mouseX, int mouseY) {
    }

    /** Drawn on top of widgets. */
    protected void renderForeground(Canvas canvas, int mouseX, int mouseY, float partialTick) {
    }

    /** False for screens that should leave the world visible, unblurred, behind them. */
    protected boolean drawsDefaultBackground() {
        return true;
    }

    /** Runs only if no widget took the click. */
    protected boolean onMouseClicked(double mouseX, double mouseY, int button) {
        return false;
    }

    protected boolean onMouseReleased(double mouseX, double mouseY, int button) {
        return false;
    }

    protected boolean onMouseDragged(double mouseX, double mouseY, int button) {
        return false;
    }

    /** Runs only if no widget scrolled. */
    protected boolean onMouseScrolled(double mouseX, double mouseY, double amount) {
        return false;
    }

    /** Runs before widgets see the key, so screens can claim Enter or a capture mode. */
    protected boolean onKeyPressed(int key, int modifiers) {
        return false;
    }

    protected static boolean isShiftDown() {
        //? if >=1.21.9 {
        return Minecraft.getInstance().hasShiftDown();
        //?} else {
        /*return Screen.hasShiftDown();
        *///?}
    }

    protected static boolean isControlDown() {
        //? if >=1.21.9 {
        return Minecraft.getInstance().hasControlDown();
        //?} else {
        /*return Screen.hasControlDown();
        *///?}
    }

    //? if >=26.4 {
    @Override
    public void extractBackground(net.minecraft.client.gui.GuiGraphicsExtractor graphics) {
        if (drawsDefaultBackground()) {
            super.extractBackground(graphics);
        }
        renderBackdrop(new Canvas(graphics), graphics.mouseX(), graphics.mouseY());
    }

    @Override
    public void extractRenderState(net.minecraft.client.gui.GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
        renderForeground(new Canvas(graphics), graphics.mouseX(), graphics.mouseY(), graphics.partialTicks());
    }
    //?} else if >=26.1 {
    /*@Override
    public void extractBackground(net.minecraft.client.gui.GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        if (drawsDefaultBackground()) {
            super.extractBackground(graphics, mouseX, mouseY, partialTick);
        }
        renderBackdrop(new Canvas(graphics), mouseX, mouseY);
    }

    @Override
    public void extractRenderState(net.minecraft.client.gui.GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        renderForeground(new Canvas(graphics), mouseX, mouseY, partialTick);
    }
    *///?} else {
    /*@Override
    public void renderBackground(net.minecraft.client.gui.GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        if (drawsDefaultBackground()) {
            super.renderBackground(graphics, mouseX, mouseY, partialTick);
        }
        renderBackdrop(new Canvas(graphics), mouseX, mouseY);
    }

    @Override
    public void render(net.minecraft.client.gui.GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        renderForeground(new Canvas(graphics), mouseX, mouseY, partialTick);
    }
    *///?}

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
        return super.mouseScrolled(mouseX, mouseY, horizontal, vertical) || onMouseScrolled(mouseX, mouseY, vertical);
    }

    //? if >=1.21.9 {
    @Override
    public boolean mouseClicked(net.minecraft.client.input.MouseButtonEvent event, boolean doubleClick) {
        return super.mouseClicked(event, doubleClick) || onMouseClicked(event.x(), event.y(), event.button());
    }

    @Override
    public boolean mouseReleased(net.minecraft.client.input.MouseButtonEvent event) {
        return onMouseReleased(event.x(), event.y(), event.button()) | super.mouseReleased(event);
    }

    @Override
    public boolean mouseDragged(net.minecraft.client.input.MouseButtonEvent event, double dragX, double dragY) {
        return onMouseDragged(event.x(), event.y(), event.button()) || super.mouseDragged(event, dragX, dragY);
    }

    @Override
    public boolean keyPressed(net.minecraft.client.input.KeyEvent event) {
        return onKeyPressed(event.key(), event.modifiers()) || super.keyPressed(event);
    }
    //?} else {
    /*@Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        return super.mouseClicked(mouseX, mouseY, button) || onMouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        return onMouseReleased(mouseX, mouseY, button) | super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        return onMouseDragged(mouseX, mouseY, button) || super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean keyPressed(int key, int scanCode, int modifiers) {
        return onKeyPressed(key, modifiers) || super.keyPressed(key, scanCode, modifiers);
    }
    *///?}
}
