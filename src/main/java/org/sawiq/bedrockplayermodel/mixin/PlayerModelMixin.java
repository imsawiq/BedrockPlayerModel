package org.sawiq.bedrockplayermodel.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import org.sawiq.bedrockplayermodel.BedrockPlayerModel;
import org.sawiq.bedrockplayermodel.config.BedrockModelConfig;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

//? if >=1.21.9 {
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
//?} elif >=1.21.2 {
/*import net.minecraft.client.renderer.entity.state.PlayerRenderState;
*///?} else {
/*import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
*///?}

/**
 * Lowers the arms of slim (Alex) models after the vanilla pose is set up. Every frame the game
 * resets the arm pivots first, so the offset is added once per frame and never accumulates.
 */
//? if >=1.21.11 {
@Mixin(net.minecraft.client.model.player.PlayerModel.class)
abstract class PlayerModelMixin extends HumanoidModel<AvatarRenderState> {
//?} elif >=1.21.9 {
/*@Mixin(net.minecraft.client.model.PlayerModel.class)
abstract class PlayerModelMixin extends HumanoidModel<AvatarRenderState> {
*///?} elif >=1.21.2 {
/*@Mixin(net.minecraft.client.model.PlayerModel.class)
abstract class PlayerModelMixin extends HumanoidModel<PlayerRenderState> {
*///?} else {
/*@Mixin(net.minecraft.client.model.PlayerModel.class)
abstract class PlayerModelMixin<T extends LivingEntity> extends HumanoidModel<T> {
*///?}
    @Shadow
    @Final
    private boolean slim;

    private PlayerModelMixin(ModelPart root) {
        super(root);
    }

    //? if >=1.21.9 {
    @Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;)V", at = @At("TAIL"))
    private void bedrockplayermodel$lowerSlimArms(AvatarRenderState state, CallbackInfo ci) {
        Entity entity = Minecraft.getInstance().level == null ? null : Minecraft.getInstance().level.getEntity(state.id);
        String name = entity instanceof Player player ? player.getName().getString() : null;
        bedrockplayermodel$apply(name);
    }
    //?} elif >=1.21.2 {
    /*@Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/PlayerRenderState;)V", at = @At("TAIL"))
    private void bedrockplayermodel$lowerSlimArms(PlayerRenderState state, CallbackInfo ci) {
        bedrockplayermodel$apply(state.name);
    }
    *///?} else {
    /*@Inject(method = "setupAnim(Lnet/minecraft/world/entity/LivingEntity;FFFFF)V", at = @At("TAIL"))
    private void bedrockplayermodel$lowerSlimArms(T entity, float limbSwing, float limbSwingAmount,
                                                  float ageInTicks, float netHeadYaw, float headPitch, CallbackInfo ci) {
        // Up to 1.21.1 the first-person hand is posed through this method too; leave it alone.
        Minecraft client = Minecraft.getInstance();
        if (entity == client.player && client.options.getCameraType().isFirstPerson()) {
            return;
        }
        bedrockplayermodel$apply(entity instanceof Player player ? player.getName().getString() : null);
    }
    *///?}

    @Unique
    private void bedrockplayermodel$apply(String playerName) {
        BedrockModelConfig config = BedrockPlayerModel.config();
        if (!slim || !config.enableSlimArmsOffset || config.isExcluded(playerName)) {
            return;
        }
        rightArm.y += config.armOffsetValue;
        leftArm.y += config.armOffsetValue;
    }
}
