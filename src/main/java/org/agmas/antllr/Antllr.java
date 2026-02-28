package org.agmas.antllr;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.entity.damage.DamageSources;
import net.minecraft.entity.damage.DamageType;
import net.minecraft.entity.damage.DamageTypes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;
import org.agmas.antllr.components.AntllrPlayerComponent;
import org.agmas.antllr.components.GlitchComponent;
import org.agmas.antllr.packet.SwitchAntllrStateC2SPacket;
import org.agmas.holo.Holo;
import org.agmas.holo.state.HoloNbtManager;
import org.agmas.holo.util.FakestPlayer;

import java.awt.*;

public class Antllr implements ModInitializer {

    public static String MOD_ID = "antllr";
    public static final CustomPayload.Id<SwitchAntllrStateC2SPacket> SWITCH_PACKET = SwitchAntllrStateC2SPacket.ID;

    public static final RegistryKey<DamageType> WINDOW_GLITCH_DAMAGE = RegistryKey.of(RegistryKeys.DAMAGE_TYPE, Identifier.of(MOD_ID, "window_glitch"));
    public static final RegistryKey<DamageType> EMP_DAMAGE = RegistryKey.of(RegistryKeys.DAMAGE_TYPE, Identifier.of(MOD_ID, "emp"));

    public static Color skinColor = new Color(83,34,216);
    public static final Identifier GATEWAY_AMBIENCE_ID = Identifier.of(MOD_ID, "gateway_ambience");
    public static SoundEvent GATEWAY_AMBIENCE_SOUND = SoundEvent.of(GATEWAY_AMBIENCE_ID);
    public static final Identifier GATEWAY_TRAVEL_ID = Identifier.of(MOD_ID, "gateway_travel");
    public static SoundEvent GATEWAY_TRAVEL_SOUND = SoundEvent.of(GATEWAY_TRAVEL_ID);

    @Override
    public void onInitialize() {
        PayloadTypeRegistry.playC2S().register(SwitchAntllrStateC2SPacket.ID, SwitchAntllrStateC2SPacket.CODEC);
        AntllrItems.init();
        AntllrEntities.init();


        ServerPlayNetworking.registerGlobalReceiver(Antllr.SWITCH_PACKET, (payload, context) -> {
            AntllrPlayerComponent antllrPlayerComponent = AntllrPlayerComponent.KEY.get(context.player());
            antllrPlayerComponent.setEnabled(payload.enabled());
        });



        ServerLivingEntityEvents.AFTER_DAMAGE.register(((livingEntity, damageSource, v, v1, b) -> {
            if (damageSource.isOf(WINDOW_GLITCH_DAMAGE) && livingEntity instanceof PlayerEntity p) {
                GlitchComponent glitchComponent = GlitchComponent.KEY.get(p);
                glitchComponent.start(GlitchComponent.GlitchType.GLITCH_GRENADE);
            }
            if (damageSource.isOf(EMP_DAMAGE) && livingEntity instanceof PlayerEntity p) {
                GlitchComponent glitchComponent = GlitchComponent.KEY.get(p);
                glitchComponent.empTicks = 20*20;
            }
            /*if (livingEntity instanceof FakestPlayer fp) {
                if (!fp.isHologram) {
                    ServerPlayerEntity player = livingEntity.getServer().getPlayerManager().getPlayer(fp.ownerUUID);
                    if (player == null) return;

                    GlitchComponent glitchComponent = GlitchComponent.KEY.get(player);
                    glitchComponent.start(GlitchComponent.GlitchType.HOLO_SUPER_GLITCH);

                    player.playSoundToPlayer(HOLO_SUPER_GLITCH_SOUND, SoundCategory.MASTER, 1, 1);

                }
            }*/
        }));
    }
}
