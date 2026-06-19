package com.snowymc.snowycrate.crate;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * A single reward inside a crate.
 */
@Data
@Builder
@AllArgsConstructor
public class Reward {

    private String id;
    @Builder.Default private String displayName = "&aReward";
    @Builder.Default private String itemMaterial = "DIAMOND";
    @Builder.Default private int itemData = 0;
    @Builder.Default private int amount = 1;
    @Builder.Default private double chance = 10.0;
    @Builder.Default private boolean isDisplayItem = false;

    // Reward actions
    @Builder.Default private List<String> commands = new ArrayList<>();
    @Builder.Default private int money = 0;
    @Builder.Default private int playerPoints = 0;
    @Builder.Default private int exp = 0;
    @Builder.Default private String permission = "";

    // Firework on win
    @Builder.Default private boolean firework = true;
    @Builder.Default private boolean broadcast = false;
    @Builder.Default private String broadcastMessage = "";

    // Item reward (serialized)
    @Builder.Default private String itemStackBase64 = "";
}
