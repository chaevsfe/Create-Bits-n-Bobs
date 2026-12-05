package com.kipti.bnb.foundation.behaviour.drag;

import com.kipti.bnb.foundation.client.BnbClientHooks;
import com.kipti.bnb.mixin.client.drag.MouseHandlerAccessor;
import com.kipti.bnb.network.packets.from_client.DragInteractionUpdatePacket;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.Window;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.lwjgl.sdl.SDLKeyboard;
import org.lwjgl.sdl.SDLMouse;

import com.zurrtum.create.foundation.blockEntity.SmartBlockEntity;

@Environment(EnvType.CLIENT)
public class DragInteractionScreen extends Screen {

    private final BlockPos targetPos;
    private final int initialValue;
    private final int min;
    private final int max;

    private double lastMouseY;
    private double accumulatedDelta;
    private int currentValue;

    public DragInteractionScreen(final BlockPos blockPos, final int initialValue, final int min, final int max) {
        super(Component.empty());
        this.targetPos = blockPos;
        this.initialValue = initialValue;
        this.min = min;
        this.max = max;
        this.accumulatedDelta = 0;
        this.currentValue = initialValue;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    protected void init() {
        SDLMouse.SDL_SetWindowRelativeMouseMode(this.minecraft.getWindow().handle(), true);
        this.lastMouseY = Double.NaN;
    }

    @Override
    public void extractBackground(final GuiGraphicsExtractor extractor, final int mouseX, final int mouseY,
                                  final float partialTick) {
    }

    @Override
    public void extractRenderState(final GuiGraphicsExtractor extractor, final int mouseX, final int mouseY,
                                   final float partialTick) {
        if (!Double.isNaN(this.lastMouseY)) {
            final double delta = MouseHandler.getScaledYPos(this.minecraft.getWindow(),
                    this.lastMouseY - this.minecraft.mouseHandler.ypos());

            final double dragZone = this.height;
            final double sensitivity = (dragZone > 0) ? (this.max - this.min) / dragZone : 0;
            this.accumulatedDelta += delta * sensitivity;

            this.accumulatedDelta = Mth.clamp(
                    this.initialValue + this.accumulatedDelta, this.min, this.max
            ) - this.initialValue;

            final int newValue = Mth.clamp(
                    this.initialValue + (int) Math.round(this.accumulatedDelta), this.min, this.max
            );
            if (newValue != this.currentValue) {
                this.currentValue = newValue;
                this.sendValueUpdate();
            }
        }

        if (SDLKeyboard.SDL_GetKeyboardFocus() == this.minecraft.getWindow().handle()) {
            this.recentre();
        } else {
            this.lastMouseY = this.minecraft.mouseHandler.ypos();
        }
    }

    private void recentre() {
        final Window window = this.minecraft.getWindow();
        final double centreX = window.getScreenWidth() / 2.0;
        final double centreY = window.getScreenHeight() / 2.0;
        SDLMouse.SDL_WarpMouseInWindow(window.handle(), (float) centreX, (float) centreY);
        final MouseHandlerAccessor mouse = (MouseHandlerAccessor) this.minecraft.mouseHandler;
        mouse.bits_n_bobs$setXpos(centreX);
        mouse.bits_n_bobs$setYpos(centreY);
        this.lastMouseY = centreY;
    }

    @Override
    public void removed() {
        final Window window = this.minecraft.getWindow();
        final double centreX = window.getScreenWidth() / 2.0;
        final double centreY = window.getScreenHeight() / 2.0;
        final MouseHandlerAccessor mouse = (MouseHandlerAccessor) this.minecraft.mouseHandler;
        mouse.bits_n_bobs$setXpos(centreX);
        mouse.bits_n_bobs$setYpos(centreY);
        InputConstants.releaseMouse(window, centreX, centreY);
        super.removed();
    }

    @Override
    public boolean mouseReleased(final MouseButtonEvent event) {
        if (event.button() == InputConstants.MOUSE_BUTTON_RIGHT) {
            this.onClose();
            return false;
        }
        return super.mouseReleased(event);
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.minecraft.mouseHandler.isRightPressed()) {
            this.onClose();
            return;
        }

        if (this.minecraft.player != null
                && this.minecraft.player.blockPosition().distSqr(this.targetPos) > 36) {
            this.onClose();
        }
    }

    private void sendValueUpdate() {
        BnbClientHooks.sendToServer(new DragInteractionUpdatePacket(this.targetPos, this.currentValue));

        if (this.minecraft == null || this.minecraft.level == null) {
            return;
        }
        final BlockEntity be = this.minecraft.level.getBlockEntity(this.targetPos);
        if (be instanceof final SmartBlockEntity sbe) {
            final DragInteractionBehaviour behaviour = sbe.getBehaviour(DragInteractionBehaviour.TYPE);
            if (behaviour != null) {
                behaviour.updateTargetValue(this.currentValue);
            }
        }
    }
}
