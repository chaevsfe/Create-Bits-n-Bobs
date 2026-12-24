package com.kipti.bnb.content.kinetics.encased_blocks.cogwheel;

import com.zurrtum.create.api.schematic.requirement.SchematicRequirementRegistries;
import com.zurrtum.create.content.kinetics.simpleRelays.encased.EncasedCogwheelBlock;

public final class EncasedCogwheelRequirement {

    private EncasedCogwheelRequirement() {
    }

    public static void register() {
        SchematicRequirementRegistries.BLOCKS.registerProvider(block -> block instanceof final EncasedCogwheelBlock encased
                ? (state, blockEntity) -> encased.getRequiredItems(state, null)
                : null);
    }
}
