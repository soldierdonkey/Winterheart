package io.github.soldierdonkey2.winterheart_extra_gore;

import java.util.Locale;
import java.util.Optional;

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

    /** The name used in commands and saved NBT. */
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
