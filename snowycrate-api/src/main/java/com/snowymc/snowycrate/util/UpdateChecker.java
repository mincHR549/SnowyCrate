package com.snowymc.snowycrate.util;

import com.snowymc.snowycrate.SnowyCrate;
import org.bukkit.Bukkit;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

/**
 * Basic update checker — fetches latest version from GitHub.
 */
public class UpdateChecker {

    private final SnowyCrate plugin;

    public UpdateChecker(SnowyCrate plugin) {
        this.plugin = plugin;
    }

    public void checkAsync() {
        Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {
            try {
                URL url = new URL("https://api.github.com/repos/SnowyMC/SnowyCrate/releases/latest");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setConnectTimeout(5000);
                conn.setReadTimeout(5000);

                try (BufferedReader reader = new BufferedReader(
                        new InputStreamReader(conn.getInputStream()))) {
                    StringBuilder response = new StringBuilder();
                    String line;
                    while ((line = reader.readLine()) != null) {
                        response.append(line);
                    }

                    // Simple JSON parsing — find tag_name
                    String json = response.toString();
                    String tagKey = "\"tag_name\":\"";
                    int start = json.indexOf(tagKey);
                    if (start != -1) {
                        start += tagKey.length();
                        int end = json.indexOf("\"", start);
                        String latest = json.substring(start, end);
                        String current = plugin.getDescription().getVersion();

                        if (!current.equals(latest)) {
                            plugin.getLogger().info("New version available: " + latest
                                    + " (current: " + current + ")");
                            plugin.getLogger().info("Download: https://snowymc.top");
                        }
                    }
                }
            } catch (Exception ignored) {
                // Ignore update check failures
            }
        });
    }
}
