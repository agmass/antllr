package org.agmas.antllr;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.entity.Entity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.DamageSources;
import net.minecraft.entity.damage.DamageType;
import net.minecraft.entity.damage.DamageTypes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;
import org.agmas.antllr.components.AntllrPlayerComponent;
import org.agmas.antllr.components.EMPZoneWorldComponent;
import org.agmas.antllr.components.GlitchComponent;
import org.agmas.antllr.packet.SwitchAntllrStateC2SPacket;
import org.agmas.holo.Holo;
import org.agmas.holo.util.FakestPlayer;
import org.joml.Random;

import java.awt.*;
import java.util.ArrayList;

public class Antllr implements ModInitializer {

    public static String MOD_ID = "antllr";
    public static final CustomPayload.Id<SwitchAntllrStateC2SPacket> SWITCH_PACKET = SwitchAntllrStateC2SPacket.ID;

    public static final RegistryKey<DamageType> WINDOW_GLITCH_DAMAGE = RegistryKey.of(RegistryKeys.DAMAGE_TYPE, Identifier.of(MOD_ID, "window_glitch"));
    public static final RegistryKey<DamageType> EMP_DAMAGE = RegistryKey.of(RegistryKeys.DAMAGE_TYPE, Identifier.of(MOD_ID, "emp"));
    public static final RegistryKey<DamageType> EXTREME_SHOCK_DAMAGE = RegistryKey.of(RegistryKeys.DAMAGE_TYPE, Identifier.of(MOD_ID, "extreme_shock"));

    public static Color skinColor = new Color(83,34,216);
    public static final Identifier GATEWAY_AMBIENCE_ID = Identifier.of(MOD_ID, "gateway_ambience");
    public static SoundEvent GATEWAY_AMBIENCE_SOUND = SoundEvent.of(GATEWAY_AMBIENCE_ID);
    public static final Identifier GATEWAY_TRAVEL_ID = Identifier.of(MOD_ID, "gateway_travel");
    public static SoundEvent GATEWAY_TRAVEL_SOUND = SoundEvent.of(GATEWAY_TRAVEL_ID);
    public static final Identifier EMP_OPEN_ID = Identifier.of(MOD_ID, "emp_open");
    public static SoundEvent EMP_OPEN_SOUND = SoundEvent.of(EMP_OPEN_ID);

    @Override
    public void onInitialize() {
        PayloadTypeRegistry.playC2S().register(SwitchAntllrStateC2SPacket.ID, SwitchAntllrStateC2SPacket.CODEC);
        AntllrItems.init();
        AntllrEntities.init();
        AntllrBlocks.init();


        ServerPlayNetworking.registerGlobalReceiver(Antllr.SWITCH_PACKET, (payload, context) -> {
            AntllrPlayerComponent antllrPlayerComponent = AntllrPlayerComponent.KEY.get(context.player());
            antllrPlayerComponent.setEnabled(payload.enabled());
        });

        ServerPlayerEvents.LEAVE.register((player -> {
            if (GlitchComponent.KEY.get(player).empTicks > 0) {
                player.damage(new DamageSource(
                        player.getWorld().getRegistryManager()
                                .get(RegistryKeys.DAMAGE_TYPE)
                                .entryOf(Antllr.EXTREME_SHOCK_DAMAGE)),999999f);
            }
        }));

        ServerLivingEntityEvents.AFTER_DAMAGE.register(((livingEntity, damageSource, v, v1, b) -> {
            if (damageSource.isOf(WINDOW_GLITCH_DAMAGE) && livingEntity instanceof PlayerEntity p) {
                GlitchComponent glitchComponent = GlitchComponent.KEY.get(p);
                glitchComponent.start(GlitchComponent.GlitchType.GLITCH_GRENADE);
            }
            if (damageSource.isOf(EMP_DAMAGE) && livingEntity instanceof PlayerEntity p) {
                GlitchComponent glitchComponent = GlitchComponent.KEY.get(p);
                glitchComponent.empTicks = 20*20;
            }
        }));
    }

    public static boolean isCollidingWithEMPPlatforms(Entity entity) {

        for (EMPZoneWorldComponent.EMPData emp : EMPZoneWorldComponent.KEY.get(entity.getWorld()).emps) {
            float tickTime = emp.age;
            for (int i = 0; i < 16; i++) {
                Vec3d platformStart = new Vec3d(emp.pos.x,emp.pos.y,emp.pos.z);
                Vec3d platformEnd = new Vec3d(0,0,0);

                float rtTickTime = tickTime + new Random(i).nextFloat()*400;
                Random longRandom = new Random(i+(int)(rtTickTime/100));

                float angle = ((i * 15) * 360) + (tickTime * 0.01f);
                float height = (float) Math.sin(rtTickTime/100)*10;
                float xFromAngle = (float) (45f * Math.cos(angle));
                float yFromAngle = (float) (45f * Math.sin(angle));
                platformStart = platformStart.add(xFromAngle,height+40,yFromAngle);

                int widthInBlocks = longRandom.nextInt(5)+4;
                int lengthInBlocks = longRandom.nextInt(5)+4;
                platformStart = platformStart.add(-widthInBlocks/2f,0,-lengthInBlocks/2f);
                platformEnd = platformStart.add(widthInBlocks,1,lengthInBlocks);


                if (entity.getBoundingBox().offset(0,1,0).intersects(platformStart,platformEnd)) {
                    return true;
                }
            }
        }
        return false;
    }
    public static Vec3d collideWithEMPPlatforms(Vec3d og, Entity entity) {

        for (EMPZoneWorldComponent.EMPData emp : EMPZoneWorldComponent.KEY.get(entity.getWorld()).emps) {
            float tickTime = emp.age;
            for (int i = 0; i < 16; i++) {
                Vec3d platformStart = new Vec3d(emp.pos.x,emp.pos.y,emp.pos.z);
                Vec3d platformEnd = new Vec3d(0,0,0);

                float rtTickTime = tickTime + new Random(i).nextFloat()*400;
                Random longRandom = new Random(i+(int)(rtTickTime/100));

                float angle = ((i * 15) * 360) + (tickTime * 0.01f);
                float angle2 = ((i * 15) * 360) + ((tickTime+1) * 0.01f);
                float xFromAngle = (float) (45f * Math.cos(angle));
                float yFromAngle = (float) (45f * Math.sin(angle));
                float nextHeight = (float) Math.sin((rtTickTime+1)/100)*10;
                float height = (float) Math.sin(rtTickTime/100)*10;

                float movementX = (float) (45f * Math.cos(angle2));
                float movementY = (float) (45f * Math.sin(angle2));

                platformStart = platformStart.add(xFromAngle,height+40,yFromAngle);

                int widthInBlocks = longRandom.nextInt(5)+4;
                int lengthInBlocks = longRandom.nextInt(5)+4;
                platformStart = platformStart.add(-widthInBlocks/2f,0,-lengthInBlocks/2f);
                platformEnd = platformStart.add(widthInBlocks,1,lengthInBlocks);


                if (entity.getBoundingBox().offset(0,0.05,0).intersects(platformStart,platformEnd)) {
                    if (og.y <= 0) {
                        og = og.multiply(1, 0, 1);
                    }
                    entity.setPosition((movementX-xFromAngle)+entity.getX(),(nextHeight-height)+entity.getY(),(movementY-yFromAngle)+entity.getZ());
                }
            }
        }
        return og;
    }
}
