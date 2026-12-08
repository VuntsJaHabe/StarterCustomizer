package com.example.startercustomizer;

import com.cobblemon.mod.common.api.pokemon.PokemonProperties;
import com.cobblemon.mod.common.api.pokemon.PokemonSpecies;
import com.cobblemon.mod.common.api.pokemon.stats.Stats;
import com.cobblemon.mod.common.pokemon.FormData;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;

record StarterPolicy(boolean banLegendaries, int finalEvolutionCap) {
    static StarterPolicy current() {
        return new StarterPolicy(StarterServerConfig.BAN_LEGENDARIES.get(),
                StarterServerConfig.MAX_FINAL_EVOLUTION_BASE_STAT_TOTAL.get());
    }

    List<String> blockedForms() {
        if (!banLegendaries && finalEvolutionCap == 0) {
            return List.of();
        }

        List<String> blocked = new ArrayList<>();
        for (var species : PokemonSpecies.getImplemented()) {
            String id = species.getResourceIdentifier().toString();
            if (rejection(species.getStandardForm()) != null) {
                blocked.add(id + "=");
            }
            for (FormData form : species.getForms()) {
                String formId = form.formOnlyShowdownId();
                if (!formId.isEmpty() && rejection(form) != null) {
                    blocked.add(id + "=" + formId);
                }
            }
        }
        return blocked;
    }

    String rejection(PokemonProperties properties) {
        if (!banLegendaries && finalEvolutionCap == 0) {
            return null;
        }
        var species = PokemonSpecies.getByIdentifier(ResourceLocation.parse(properties.getSpecies()));
        if (properties.getForm() != null) {
            for (FormData form : species.getForms()) {
                if (form.formOnlyShowdownId().equals(properties.getForm())) {
                    return rejection(form);
                }
            }
        }
        return rejection(species.getStandardForm());
    }

    String rejection(FormData form) {
        if (banLegendaries && (form.getLabels().contains("legendary")
                || form.getSpecies().getLabels().contains("legendary"))) {
            return "This server bans legendary starters.";
        }
        if (finalEvolutionCap == 0) {
            return null;
        }

        int highest = highestFinalTotal(form);
        if (highest < 0) {
            return "This server could not verify the starter's final evolution.";
        }
        if (highest > finalEvolutionCap) {
            return "Final evolution BST " + highest + " exceeds the server limit of " + finalEvolutionCap + ".";
        }
        return null;
    }

    private static int highestFinalTotal(FormData first) {
        var pending = new ArrayDeque<FormData>();
        var visited = Collections.newSetFromMap(new IdentityHashMap<FormData, Boolean>());
        pending.add(first);
        int highest = -1;
        while (!pending.isEmpty()) {
            FormData form = pending.removeFirst();
            if (!visited.add(form)) {
                continue;
            }

            var evolutions = form.getEvolutions();
            if (evolutions.isEmpty()) {
                var stats = form.getBaseStats();
                int total = Stats.Companion.getPERMANENT().stream()
                        .mapToInt(stat -> stats.getOrDefault(stat, 0)).sum();
                highest = Math.max(highest, total);
            }
            for (var evolution : evolutions) {
                FormData result = evolutionTarget(form, evolution.getResult());
                if (result == null) {
                    return -1;
                }
                pending.addLast(result);
            }
        }
        return highest;
    }

    private static FormData evolutionTarget(FormData source, PokemonProperties result) {
        String name = result.getSpecies();
        var species = source.getSpecies();
        if (name != null) {
            var id = ResourceLocation.tryParse(name.contains(":") ? name : "cobblemon:" + name);
            species = id == null ? null : PokemonSpecies.getByIdentifier(id);
            if (species == null) {
                return null;
            }
        }

        if (result.getForm() != null) {
            return species.getForms().stream()
                    .filter(form -> form.formOnlyShowdownId().equalsIgnoreCase(result.getForm()))
                    .findFirst().orElse(null);
        }
        if (!result.getAspects().isEmpty()) {
            return species.getForm(result.getAspects());
        }
        return species == source.getSpecies() ? source : species.getStandardForm();
    }
}
