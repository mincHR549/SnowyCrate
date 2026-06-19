package com.snowymc.snowycrate.daily;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

/**
 * A daily reward tier — unlocked when streak reaches the threshold.
 */
@Data
@AllArgsConstructor
public class DailyRewardTier {
    private int day;
    private List<String> commands;
}
