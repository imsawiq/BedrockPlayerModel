package org.sawiq.bedrockplayermodel.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import org.sawiq.bedrockplayermodel.BedrockPlayerModel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerEntityModel.class)
public abstract class PlayerEntityModelMixin<T extends LivingEntity> extends BipedEntityModel<T> {

    @Shadow
    private boolean thinArms;

    @Unique
    private boolean bedrockPlayerModel$offsetApplied = false;

    public PlayerEntityModelMixin(ModelPart root) {
        super(root);
    }

    @Inject(method = "setAngles(Lnet/minecraft/entity/LivingEntity;FFFFF)V", at = @At("HEAD"))
    private void resetOffset(T livingEntity, float limbAngle, float limbDistance,
                             float animationProgress, float headYaw, float headPitch,
                             CallbackInfo ci) {
        // сбрасываем смещение перед новым кадром
        if (bedrockPlayerModel$offsetApplied && this.thinArms) {
            this.leftArm.pivotY -= BedrockPlayerModel.getConfig().armOffsetValue;
            this.rightArm.pivotY -= BedrockPlayerModel.getConfig().armOffsetValue;
            bedrockPlayerModel$offsetApplied = false;
        }
    }

    @Inject(method = "setAngles(Lnet/minecraft/entity/LivingEntity;FFFFF)V", at = @At("TAIL"))
    private void applySlimArmOffset(T livingEntity, float limbAngle, float limbDistance,
                                    float animationProgress, float headYaw, float headPitch,
                                    CallbackInfo ci) {
        // проверяем что это игрок а не стойка для брони
        if (!(livingEntity instanceof PlayerEntity playerEntity)) {
            return;
        }

        if (!BedrockPlayerModel.getConfig().enableSlimArmsOffset) {
            return;
        }

        // проверяем исключения
        try {
            String playerName = playerEntity.getGameProfile().getName();
            if (BedrockPlayerModel.getConfig().excludedPlayers.contains(playerName)) {
                return;
            }
        } catch (Exception e) {
            return;
        }

        // не трогаем руки от первого лица
        MinecraftClient client = MinecraftClient.getInstance();
        if (livingEntity == client.player && client.options.getPerspective().isFirstPerson()) {
            return;
        }

        // опускаем руки для slim скинов
        if (this.thinArms) {
            float offset = BedrockPlayerModel.getConfig().armOffsetValue;
            this.leftArm.pivotY += offset;
            this.rightArm.pivotY += offset;
            bedrockPlayerModel$offsetApplied = true;
        }
    }
}
