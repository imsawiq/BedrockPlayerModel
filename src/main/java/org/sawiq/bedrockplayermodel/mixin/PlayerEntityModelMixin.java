package org.sawiq.bedrockplayermodel.mixin;

import com.mojang.authlib.GameProfile;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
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

    @Unique
    private static String bedrockPlayerModel$profileName(GameProfile profile) {
        if (profile == null) return null;

        try {
            Object v = profile.getClass().getMethod("name").invoke(profile);
            if (v instanceof String s) return s;
        } catch (ReflectiveOperationException ignored) {}

        try {
            Object v = profile.getClass().getMethod("getName").invoke(profile);
            if (v instanceof String s) return s;
        } catch (ReflectiveOperationException ignored) {}

        return null;
    }

    @Unique
    private static String bedrockPlayerModel$resolvePlayerName(PlayerEntityRenderState state) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client == null || client.world == null || state == null) return null;

        Entity e = client.world.getEntityById(state.id);
        if (e instanceof PlayerEntity player) {
            return bedrockPlayerModel$profileName(player.getGameProfile());
        }

        if (state.playerName != null) {
            return state.playerName.getString();
        }

        return null;
    }

    @Inject(method = "setAngles(Lnet/minecraft/client/render/entity/state/PlayerEntityRenderState;)V", at = @At("HEAD"))
    private void bedrockPlayerModel$resetOffset(PlayerEntityRenderState state, CallbackInfo ci) {
        if (bedrockPlayerModel$offsetApplied && this.thinArms) {
            float offset = BedrockPlayerModel.getConfig().armOffsetValue;

            this.leftArm.setOrigin(this.leftArm.originX, this.leftArm.originY - offset, this.leftArm.originZ);
            this.rightArm.setOrigin(this.rightArm.originX, this.rightArm.originY - offset, this.rightArm.originZ);

            bedrockPlayerModel$offsetApplied = false;
        }
    }

    @Inject(method = "setAngles(Lnet/minecraft/client/render/entity/state/PlayerEntityRenderState;)V", at = @At("TAIL"))
    private void bedrockPlayerModel$applySlimArmOffset(PlayerEntityRenderState state, CallbackInfo ci) {
        if (!BedrockPlayerModel.getConfig().enableSlimArmsOffset) return;

        String name = bedrockPlayerModel$resolvePlayerName(state);
        if (name != null && BedrockPlayerModel.getConfig().excludedPlayers.contains(name)) {
            return;
        }

        // опускаем руки для slim скинов
        if (this.thinArms) {
            float offset = BedrockPlayerModel.getConfig().armOffsetValue;

            this.leftArm.setOrigin(this.leftArm.originX, this.leftArm.originY + offset, this.leftArm.originZ);
            this.rightArm.setOrigin(this.rightArm.originX, this.rightArm.originY + offset, this.rightArm.originZ);

            bedrockPlayerModel$offsetApplied = true;
        }
    }
}
