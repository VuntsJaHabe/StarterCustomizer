package com.example.startercustomizer;

import com.cobblemon.mod.common.api.moves.MoveTemplate;
import com.cobblemon.mod.common.api.pokemon.PokemonSpecies;
import com.cobblemon.mod.common.pokemon.FormData;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayDeque;
import java.util.Collections;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;

final class StarterLearnset {
    private StarterLearnset() {
    }

    static FormData findForm(String speciesId, String formId) {
        ResourceLocation id = ResourceLocation.tryParse(speciesId);
        var species = id == null ? null : PokemonSpecies.getByIdentifier(id);
        if (species == null || !species.getImplemented()) {
            return null;
        }
        if (formId == null || formId.isEmpty()) {
            return species.getStandardForm();
        }
        return species.getForms().stream()
                .filter(form -> form.formOnlyShowdownId().equals(formId))
                .findFirst().orElse(null);
    }

    static Set<String> moveNames(FormData first) {
        Set<String> names = new HashSet<>();
        var pending = new ArrayDeque<FormData>();
        var visited = Collections.newSetFromMap(new IdentityHashMap<FormData, Boolean>());
        pending.add(first);
        while (!pending.isEmpty()) {
            FormData form = pending.removeFirst();
            if (!visited.add(form)) {
                continue;
            }

            var moves = form.getMoves();
            addNames(names, moves.getAllLegalMoves());
            addNames(names, moves.getLegacyMoves());
            addNames(names, moves.getSpecialMoves());
            for (var evolution : form.getEvolutions()) {
                FormData result = StarterEvolution.target(form, evolution.getResult());
                if (result != null) {
                    addNames(names, evolution.getLearnableMoves());
                    pending.addLast(result);
                }
            }
        }
        return names;
    }

    static void validate(FormData form, List<String> moves) {
        if (moves == null || moves.isEmpty()) {
            return;
        }

        Set<String> allowed = moveNames(form);
        for (String move : moves) {
            if (!allowed.contains(move)) {
                throw new IllegalArgumentException("The selected Pokémon and its evolutions cannot learn " + move + ".");
            }
        }
    }

    private static void addNames(Set<String> names, Iterable<MoveTemplate> moves) {
        for (MoveTemplate move : moves) {
            names.add(move.getName());
        }
    }
}
