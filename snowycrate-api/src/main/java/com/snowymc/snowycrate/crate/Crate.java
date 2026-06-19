package com.snowymc.snowycrate.crate;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a crate type — the container for rewards.
 */
@Data
@Builder
@AllArgsConstructor
public class Crate {

    private String id;
    @Builder.Default private String displayName = "&6Crate";
    @Builder.Default private String itemMaterial = "CHEST";
    @Builder.Default private int itemData = 0;
    @Builder.Default private List<String> lore = new ArrayList<>();
    @Builder.Default private List<Reward> rewards = new ArrayList<>();
    @Builder.Default private int dailyFreeKeys = 0;
    @Builder.Default private boolean broadcastOnWin = true;
    @Builder.Default private String openSound = "BLOCK_CHEST_OPEN";
    @Builder.Default private String animationType = "spin";
    @Builder.Default private boolean requireKey = true;
    @Builder.Default private int animationDuration = 40; // ticks
    @Builder.Default private int slot = -1; // -1 = not in GUI
}
