package org.agmas.antllr.components;

import foundry.veil.api.client.render.VeilRenderSystem;
import foundry.veil.api.client.render.light.data.PointLightData;
import foundry.veil.api.client.render.light.renderer.LightRenderHandle;

import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.agmas.antllr.Antllr;
import org.agmas.antllr.AntllrItems;
import org.agmas.holo.state.HoloPlayerComponent;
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
        for (EMPData emp : emps) {
            emp.age++;
        }
    }

    public void serverTick() {
        for (EMPData emp : emps) {
            emp.age++;
            if (emp.age % 20 == 0) {
                sync();
            }
            for (PlayerEntity player : world.getPlayers()) {
                if (player.getPos().isWithinRangeOf(emp.pos, 40, 40)) {
                    if (!player.getInventory().armor.getLast().isOf(AntllrItems.FARADAY_CAGE_SUIT)) {
                        if (HoloPlayerComponent.KEY.get(player).inHoloMode) {
                            GlitchComponent.KEY.get(player).empTicks = 20 * 10;
                        } else {
                            player.damage(new DamageSource(
                                    player.getWorld().getRegistryManager()
                                            .get(RegistryKeys.DAMAGE_TYPE)
                                            .entryOf(Antllr.EMP_DAMAGE)),5f);
                        }
                    }
                } else if (HoloPlayerComponent.KEY.get(player).inHoloMode && player.getPos().isWithinRangeOf(emp.pos, 80, 80)) {
                    if (GlitchComponent.KEY.get(player).empTicks > 0) {
                        player.damage(new DamageSource(
                                player.getWorld().getRegistryManager()
                                        .get(RegistryKeys.DAMAGE_TYPE)
                                        .entryOf(Antllr.EMP_DAMAGE)),5f);
                    }
                }
            }
        }
        emps.removeIf(empData -> empData.age > (20*60)*30);
    }


    public void writeToNbt(@NotNull NbtCompound tag, RegistryWrapper.WrapperLookup registryLookup) {
        int i = 0;
        for (EMPData emp : emps) {
            NbtCompound empCompound = new NbtCompound();
            emp.key = i;
            emp.writeToNbt(empCompound, i);
            tag.put(i+"", empCompound);
        }
    }

    public void readFromNbt(@NotNull NbtCompound tag, RegistryWrapper.WrapperLookup registryLookup) {
        for (String key : tag.getKeys()) {
            EMPData data = new EMPData();

            data.readFromNbt(tag.getCompound(key));
            boolean cont = true;
            for (EMPData emp : emps) {
                if (emp.pos.equals(data.pos)) {
                    emp.age = data.age;
                    cont = false;
                    break;
                }
            }
            if (!cont) continue;
            emps.add(data);
        }
    }

    public static class EMPData {
        public int age = 0;
        public int key = 0;
        public Vec3d pos = new Vec3d(0,0,0);
        public void writeToNbt(@NotNull NbtCompound tag, int key) {
            tag.putDouble("x", pos.x);
            tag.putDouble("y", pos.y);
            tag.putDouble("z", pos.z);
            tag.putInt("key", key);
            tag.putInt("age", age);
        }

        public void readFromNbt(@NotNull NbtCompound tag) {
            pos = new Vec3d(tag.getDouble("x"),tag.getDouble("y"),tag.getDouble("z"));
            age = tag.getInt("age");
            key = tag.getInt("key");
        }
    }
}
