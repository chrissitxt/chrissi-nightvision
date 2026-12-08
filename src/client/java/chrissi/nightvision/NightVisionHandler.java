package chrissi.nightvision;

import net.minecraft.client.Minecraft;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

public class NightVisionHandler {
    private static boolean appliedByMod = false;

    public static void setNightVision(Minecraft client, boolean enabled) {
        if (client.player == null) {
            appliedByMod = false;
            return;
        }

        if (enabled) {
            boolean showIcon = NightVisionClient.config != null && NightVisionClient.config.showStatusEffect;
            client.player.addEffect(new MobEffectInstance(
                    MobEffects.NIGHT_VISION,
                    -1,
                    0,
                    false,
                    false,
                    showIcon
            ));
            appliedByMod = true;
        } else {
            if (appliedByMod) {
                MobEffectInstance active = client.player.getEffect(MobEffects.NIGHT_VISION);
                if (active != null && active.isInfiniteDuration()) {
                    client.player.removeEffect(MobEffects.NIGHT_VISION);
                }
                appliedByMod = false;
            }
        }
    }

    public static void refresh(Minecraft client) {
        if (client.player == null || !appliedByMod) return;

        MobEffectInstance active = client.player.getEffect(MobEffects.NIGHT_VISION);
        if (active != null && active.isInfiniteDuration()) {
            client.player.removeEffect(MobEffects.NIGHT_VISION);
        }
        setNightVision(client, true);
    }

    public static boolean isAppliedByMod() {
        return appliedByMod;
    }

    public static void resetTracking() {
        appliedByMod = false;
    }
}