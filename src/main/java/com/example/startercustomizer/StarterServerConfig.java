package com.example.startercustomizer;

import net.neoforged.neoforge.common.ModConfigSpec;

final class StarterServerConfig {
    static final ModConfigSpec SPEC;
    static final ModConfigSpec.BooleanValue BAN_LEGENDARIES;
    static final ModConfigSpec.IntValue MAX_FINAL_EVOLUTION_BASE_STAT_TOTAL;

    static {
        var builder = new ModConfigSpec.Builder();
        builder.comment("Restrictions on starter claims, including Cobblemon's standard choices.")
                .push("starter_rules");
        BAN_LEGENDARIES = builder.comment("Disallow starters with Cobblemon's legendary label.")
                .define("banLegendaries", false);
        MAX_FINAL_EVOLUTION_BASE_STAT_TOTAL = builder.comment(
                        "Maximum base stat total of any reachable final evolution. Zero disables the cap.")
                .defineInRange("maxFinalEvolutionBaseStatTotal", 0, 0, Integer.MAX_VALUE);
        builder.pop();
        SPEC = builder.build();
    }

    private StarterServerConfig() {
    }
}
