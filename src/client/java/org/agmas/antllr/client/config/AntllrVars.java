package org.agmas.antllr.client.config;

import me.shedaniel.autoconfig.AutoConfig;
import net.irisshaders.iris.api.v0.IrisApi;
import org.agmas.holidaylib.client.HolidaylibClient;

public class AntllrVars {
    public static boolean distortionMultiplierAffectsPostProcessing() {
        AntllrConfig config = AutoConfig.getConfigHolder(AntllrConfig.class).getConfig();
        return config.distortionMultiplierAffectsPostProcessing;
    }

    public static float distortionMultiplier() {
        AntllrConfig config = AutoConfig.getConfigHolder(AntllrConfig.class).getConfig();
        return config.distortionMultiplier;
    }

    public static boolean canMoveWindow() {
        AntllrConfig config = AutoConfig.getConfigHolder(AntllrConfig.class).getConfig();
        return config.windowMovement;
    }
    public static boolean renderShaders() {
        return HolidaylibClient.canUseShaders();
    }
    public static boolean enabled() {
        AntllrConfig config = AutoConfig.getConfigHolder(AntllrConfig.class).getConfig();
        return config.toggleAntllr;
    }
}
