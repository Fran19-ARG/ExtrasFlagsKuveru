package com.kuveru.extraflags.rewards;

public enum RewardCategory {

    CONSUMABLES("consumables", "Consumibles"),
    EQUIPMENT("equipment", "Equipamiento");

    private final String configKey;
    private final String displayName;

    RewardCategory(String configKey, String displayName) {
        this.configKey = configKey;
        this.displayName = displayName;
    }

    public String getConfigKey() {
        return configKey;
    }

    public String getDisplayName() {
        return displayName;
    }
}