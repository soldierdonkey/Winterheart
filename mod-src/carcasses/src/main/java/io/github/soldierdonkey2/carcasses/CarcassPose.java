package io.github.soldierdonkey2.carcasses;

import net.minecraft.util.StringRepresentable;

public enum CarcassPose implements StringRepresentable {
    LYING("lying"),
    HANGING("hanging");

    private final String id;

    CarcassPose(String id) {
        this.id = id;
    }

    @Override
    public String getSerializedName() {
        return id;
    }
}
