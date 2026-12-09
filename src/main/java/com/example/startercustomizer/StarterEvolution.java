package com.example.startercustomizer;

import com.cobblemon.mod.common.api.pokemon.PokemonProperties;
import com.cobblemon.mod.common.api.pokemon.PokemonSpecies;
import com.cobblemon.mod.common.pokemon.FormData;
import net.minecraft.resources.ResourceLocation;

final class StarterEvolution {
    private StarterEvolution() {
    }

    static FormData target(FormData source, PokemonProperties result) {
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
