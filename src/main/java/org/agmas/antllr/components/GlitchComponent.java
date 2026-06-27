package org.agmas.antllr.components;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.util.Identifier;
import org.agmas.antllr.Antllr;
import org.jetbrains.annotations.NotNull;
import org.ladysnake.cca.api.v3.component.ComponentKey;
import org.ladysnake.cca.api.v3.component.ComponentRegistry;
import org.ladysnake.cca.api.v3.component.sync.AutoSyncedComponent;
import org.ladysnake.cca.api.v3.component.tick.ClientTickingComponent;
import org.ladysnake.cca.api.v3.component.tick.ServerTickingComponent;

public class GlitchComponent implements AutoSyncedComponent, ServerTickingComponent, ClientTickingComponent {
    public static final ComponentKey<GlitchComponent> KEY = ComponentRegistry.getOrCreate(Identifier.of(Antllr.MOD_ID, "glitch"), GlitchComponent.class);
    private final PlayerEntity player;
    public int glitchTicks = 0;
    public int empTicks = 0;
    public int glitchType = -1;
    public int playerHitsOnBeat = 0;

    public int c_previousType = -1;
    public int c_glitchTicks = 0;

    public void reset() {
        this.glitchTicks = 0;
        this.glitchType = -1;
        this.sync();
    }

    public void start(GlitchType type) {
        glitchTicks = type.glitchTime;
        glitchType = type.ordinal();
        sync();
    }

    public GlitchComponent(PlayerEntity player) {
        this.player = player;
    }

    public void sync() {
        KEY.sync(this.player);
    }

    public void serverTick() {
        if (glitchTicks > 0) {
            if (--glitchTicks == 0) reset();

            sync();
        }
        if (empTicks > 0) {
            empTicks -= 1;
            sync();
        }
    }

    public void writeToNbt(@NotNull NbtCompound tag, RegistryWrapper.WrapperLookup registryLookup) {
        tag.putInt("glitchTicks", this.glitchTicks);
        tag.putInt("glitchType", this.glitchType);
        tag.putInt("empTicks", this.empTicks);
    }

    public void readFromNbt(@NotNull NbtCompound tag, RegistryWrapper.WrapperLookup registryLookup) {
        this.glitchTicks = tag.contains("glitchTicks") ? tag.getInt("glitchTicks") : 0;
        this.glitchType = tag.contains("glitchType") ? tag.getInt("glitchType") : 0;
        this.empTicks = tag.contains("empTicks") ? tag.getInt("empTicks") : 0;
    }

    @Override
    public void clientTick() {
        c_glitchTicks--;
    }

    public enum GlitchType {
        GLITCH_GRENADE(80),
        EMP_OPEN(25*20),
        GATEWAY_TRANSPORT(35),
        TEST_GLITCH(300);
        public final int glitchTime;

        GlitchType(int glitchTime) {
            this.glitchTime = glitchTime;
        }
    }
}
