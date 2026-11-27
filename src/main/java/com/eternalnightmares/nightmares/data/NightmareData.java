package com.eternalnightmares.nightmares.data;

public record NightmareData(String target,
                            int duration,
                            boolean neutral,
                            boolean timeoutIsLoss,
                            int spawnY,
                            boolean containsTickFunction) {}

// i dont care if this looks horrible atleast i can understand it