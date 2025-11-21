package org.sawiq.bedrockplayermodel.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import org.sawiq.bedrockplayermodel.BedrockPlayerModel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerEntityModel.class)
public abstract class PlayerEntityModelMixin extends BipedEntityModel<PlayerEntityRenderState> {

    @Shadow
    private boolean thinArms;

    @Unique
    private boolean bedrockPlayerModel$offsetApplied = false;

    public PlayerEntityModelMixin(ModelPart root) {
        super(root);
    }

    @Inject(method = "setAngles(Lnet/minecraft/client/render/entity/state/PlayerEntityRenderState;)V", at = @At("HEAD"))
    private void resetOffset(PlayerEntityRenderState state, CallbackInfo ci) {
        if (bedrockPlayerModel$offsetApplied && this.thinArms) {
            float offset = BedrockPlayerModel.getConfig().armOffsetValue;
            this.leftArm.setOrigin(
                    this.leftArm.originX,
                    this.leftArm.originY - offset,
                    this.leftArm.originZ
            );
            this.rightArm.setOrigin(
                    this.rightArm.originX,
                    this.rightArm.originY - offset,
                    this.rightArm.originZ
            );
            bedrockPlayerModel$offsetApplied = false;
        }
    }

    @Inject(method = "setAngles(Lnet/minecraft/client/render/entity/state/PlayerEntityRenderState;)V", at = @At("TAIL"))
    private void applySlimArmOffset(PlayerEntityRenderState state, CallbackInfo ci) {
        if (!BedrockPlayerModel.getConfig().enableSlimArmsOffset) {
            return;
        }

        // проверяем исключения
        try {
            if (state.name != null && BedrockPlayerModel.getConfig().excludedPlayers.contains(state.name)) {
                return;
            }
        } catch (Exception e) {
            return;
        }

        // опускаем руки для slim скинов
        if (this.thinArms) {
            float offset = BedrockPlayerModel.getConfig().armOffsetValue;
            this.leftArm.setOrigin(
                    this.leftArm.originX,
                    this.leftArm.originY + offset,
                    this.leftArm.originZ
            );
            this.rightArm.setOrigin(
                    this.rightArm.originX,
                    this.rightArm.originY + offset,
                    this.rightArm.originZ
            );
            bedrockPlayerModel$offsetApplied = true;
        }
    }

}
