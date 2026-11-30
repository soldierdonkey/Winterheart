package io.github.soldierdonkey2.winterheart_extra_gore;

import java.util.Locale;
import java.util.Optional;
import java.util.Set;

/** A part that can be missing from a player corpse. Left and right are the corpse's own. */
public enum Part {
    HEAD,
    LEFT_ARM,
    RIGHT_ARM,
    LEFT_LEG,
    RIGHT_LEG,
    CHEST_SKIN,
    HEART,
    STOMACH,
    LIVER,
    INTESTINES,
    TORSO;

    /** Parts inside the torso, which are gone whenever it is. */
    private static final Set<Part> INSIDE_TORSO = Set.of(CHEST_SKIN, HEART, STOMACH, LIVER, INTESTINES);

    /** Adds to a set of removed parts whatever must be gone with them. */
    static void complete(Set<Part> removed) {
        if (removed.contains(TORSO)) {
            removed.addAll(INSIDE_TORSO);
        }
    }

    /** The name used in commands, rules and saved NBT. */
    public String id() {
        return name().toLowerCase(Locale.ROOT);
    }

    public static Optional<Part> byId(String id) {
        for (Part part : values()) {
            if (part.id().equals(id)) {
                return Optional.of(part);
            }
        }
        return Optional.empty();
    }
}
