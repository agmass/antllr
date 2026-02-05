package org.agmas.antllr.client.config;

import me.shedaniel.autoconfig.AutoConfig;
import me.shedaniel.autoconfig.ConfigData;
import me.shedaniel.autoconfig.annotation.Config;
import me.shedaniel.autoconfig.annotation.ConfigEntry;
import me.shedaniel.cloth.clothconfig.shadowed.blue.endless.jankson.Comment;

@Config(name = "antllr")
public class AntllrConfig implements ConfigData {

    @ConfigEntry.Gui.Tooltip()
    public boolean toggleAntllr = false;
    @ConfigEntry.Gui.Tooltip()
    public float distortionMultiplier = 1;
    @ConfigEntry.Gui.Tooltip()
    public boolean distortionMultiplierAffectsPostProcessing = false;
    @ConfigEntry.Gui.Tooltip()
    public boolean windowMovement = true;


}
