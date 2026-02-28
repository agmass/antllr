package org.agmas.antllr.components;

import foundry.veil.api.client.render.VeilRenderSystem;
import foundry.veil.api.client.render.light.data.PointLightData;
import foundry.veil.api.client.render.light.renderer.LightRenderHandle;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.agmas.antllr.Antllr;
import org.jetbrains.annotations.NotNull;
import org.joml.Vector3d;
import org.ladysnake.cca.api.v3.component.ComponentKey;
import org.ladysnake.cca.api.v3.component.ComponentRegistry;
import org.ladysnake.cca.api.v3.component.sync.AutoSyncedComponent;
import org.ladysnake.cca.api.v3.component.tick.ClientTickingComponent;
import org.ladysnake.cca.api.v3.component.tick.ServerTickingComponent;

import java.util.ArrayList;

public class EMPZoneWorldComponent implements AutoSyncedComponent, ServerTickingComponent, ClientTickingComponent {
    public static final ComponentKey<EMPZoneWorldComponent> KEY = ComponentRegistry.getOrCreate(Identifier.of(Antllr.MOD_ID, "zones"), EMPZoneWorldComponent.class);
    private final World world;
    public ArrayList<EMPData> emps = new ArrayList<>();


    public EMPZoneWorldComponent(World world) {
        this.world = world;
    }

    public void sync() {
        KEY.sync(this.world);
    }

    public void clientTick() {
    }

    public void serverTick() {
        for (EMPData emp : emps) {
            for (PlayerEntity player : world.getPlayers()) {
                if (player.getPos().isWithinRangeOf(emp.pos, 40, 40)) {
                    GlitchComponent.KEY.get(player).empTicks = 0;
                }
            }
        }
    }


    public void writeToNbt(@NotNull NbtCompound tag, RegistryWrapper.WrapperLookup registryLookup) {
        int i = 0;
        for (EMPData emp : emps) {
            NbtCompound empCompound = new NbtCompound();
            emp.writeToNbt(empCompound);
            tag.put(i+"", empCompound);
        }
    }

    public void readFromNbt(@NotNull NbtCompound tag, RegistryWrapper.WrapperLookup registryLookup) {
        for (String key : tag.getKeys()) {
            EMPData data = new EMPData();
            data.readFromNbt(tag.getCompound(key));
            emps.add(data);
        }
    }

    public static class EMPData {
        int age = 0;
        public Vec3d pos = new Vec3d(0,0,0);
        public LightRenderHandle<PointLightData> lightHandle;

        public void createLight() {
            PointLightData pointLightData = new PointLightData();
            pointLightData.setBrightness(1.0f);
            pointLightData.setRadius(120f);
            pointLightData.setColor(Antllr.skinColor.getRed()/255.0f,Antllr.skinColor.getGreen()/255.0f,Antllr.skinColor.getBlue()/255.0f);
            pointLightData.setPosition(new Vector3d(pos.x,pos.y,pos.z));
            lightHandle = VeilRenderSystem.renderer().getLightRenderer().addLight(pointLightData);
        }
        public void destroy() {
            lightHandle.free();
        }

        public void writeToNbt(@NotNull NbtCompound tag) {
            tag.putDouble("x", pos.x);
            tag.putDouble("y", pos.y);
            tag.putDouble("z", pos.z);
            tag.putFloat("age", age);
        }

        public void readFromNbt(@NotNull NbtCompound tag) {
            pos = new Vec3d(tag.getDouble("x"),tag.getDouble("y"),tag.getDouble("z"));
            age = tag.getInt("age");
        }
    }
}
