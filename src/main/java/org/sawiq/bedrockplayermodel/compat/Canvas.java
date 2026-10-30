package org.sawiq.bedrockplayermodel.compat;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.UUID;

/**
 * One drawing API over the GUI renderer of every supported version: {@code GuiGraphics} with a
 * 3D pose stack (1.21-1.21.5), with a 2D matrix stack (1.21.6-1.21.11), and
 * {@code GuiGraphicsExtractor} (26.1+). All colours are full ARGB.
 */
public final class Canvas {
    //? if >=26.1 {
    private final net.minecraft.client.gui.GuiGraphicsExtractor graphics;

    public Canvas(net.minecraft.client.gui.GuiGraphicsExtractor graphics) {
        this.graphics = graphics;
    }
    //?} else {
    /*private final net.minecraft.client.gui.GuiGraphics graphics;

    public Canvas(net.minecraft.client.gui.GuiGraphics graphics) {
        this.graphics = graphics;
    }
    *///?}

    public int width() {
        return graphics.guiWidth();
    }

    public int height() {
        return graphics.guiHeight();
    }

    public Font font() {
        return Minecraft.getInstance().font;
    }

    public int lineHeight() {
        return font().lineHeight;
    }

    public int textWidth(String text) {
        return font().width(text);
    }

    public int textWidth(Component text) {
        return font().width(text);
    }

    public void fill(int x1, int y1, int x2, int y2, int argb) {
        graphics.fill(x1, y1, x2, y2, argb);
    }

    public void gradient(int x1, int y1, int x2, int y2, int topArgb, int bottomArgb) {
        graphics.fillGradient(x1, y1, x2, y2, topArgb, bottomArgb);
    }

    /** A one pixel frame inside the given rectangle. */
    public void outline(int x, int y, int width, int height, int argb) {
        fill(x, y, x + width, y + 1, argb);
        fill(x, y + height - 1, x + width, y + height, argb);
        fill(x, y + 1, x + 1, y + height - 1, argb);
        fill(x + width - 1, y + 1, x + width, y + height - 1, argb);
    }

    public void text(String text, int x, int y, int argb, boolean shadow) {
        text(Component.literal(text), x, y, argb, shadow);
    }

    public void text(Component text, int x, int y, int argb, boolean shadow) {
        //? if >=26.1 {
        graphics.text(font(), text, x, y, argb, shadow);
        //?} else {
        /*graphics.drawString(font(), text, x, y, argb, shadow);
        *///?}
    }

    public void centeredText(Component text, int centerX, int y, int argb) {
        //? if >=26.1 {
        graphics.centeredText(font(), text, centerX, y, argb);
        //?} else {
        /*graphics.drawCenteredString(font(), text, centerX, y, argb);
        *///?}
    }

    public void item(ItemStack stack, int x, int y) {
        //? if >=26.1 {
        graphics.item(stack, x, y);
        //?} else {
        /*graphics.renderItem(stack, x, y);
        *///?}
    }

    /** Draws the skin face of an online player; returns false if they are not in the tab list. */
    public boolean playerFace(UUID player, int x, int y, int size) {
        ClientPacketListener connection = Minecraft.getInstance().getConnection();
        PlayerInfo info = connection == null ? null : connection.getPlayerInfo(player);
        if (info == null) {
            return false;
        }
        //? if >=26.1 {
        net.minecraft.client.gui.components.PlayerFaceExtractor.extractRenderState(graphics, info.getSkin(), x, y, size);
        //?} else {
        /*net.minecraft.client.gui.components.PlayerFaceRenderer.draw(graphics, info.getSkin(), x, y, size);
        *///?}
        return true;
    }

    public void enableScissor(int x1, int y1, int x2, int y2) {
        graphics.enableScissor(x1, y1, x2, y2);
    }

    public void disableScissor() {
        graphics.disableScissor();
    }

    public void push() {
        //? if >=1.21.6 {
        graphics.pose().pushMatrix();
        //?} else {
        /*graphics.pose().pushPose();
        *///?}
    }

    public void pop() {
        //? if >=1.21.6 {
        graphics.pose().popMatrix();
        //?} else {
        /*graphics.pose().popPose();
        *///?}
    }

    public void translate(float x, float y) {
        //? if >=1.21.6 {
        graphics.pose().translate(x, y);
        //?} else {
        /*graphics.pose().translate(x, y, 0);
        *///?}
    }

    public void scale(float factor) {
        //? if >=1.21.6 {
        graphics.pose().scale(factor, factor);
        //?} else {
        /*graphics.pose().scale(factor, factor, 1);
        *///?}
    }
}
