package io.github.soldierdonkey2.winterheart_extra_gore.client;

import io.github.soldierdonkey2.winterheart_extra_gore.ButcheryCorpse;
import io.github.soldierdonkey2.winterheart_extra_gore.CorpseState;
import io.github.soldierdonkey2.winterheart_extra_gore.CorpseStates;
import io.github.soldierdonkey2.winterheart_extra_gore.Network;
import io.github.soldierdonkey2.winterheart_extra_gore.Part;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import static io.github.soldierdonkey2.winterheart_extra_gore.Part.*;

/**
 * Sets what a corpse is missing and, optionally, the order the rest is cut in: a button per part to remove it, one
 * beside it to give it the next place in the order, and the saved presets. Nothing changes until Apply.
 */
public final class CorpseEditorScreen extends Screen {
    private static final List<Part> ROWS = List.of(HEAD, RIGHT_ARM, LEFT_ARM, RIGHT_LEG, LEFT_LEG, CHEST_SKIN, HEART,
            STOMACH, LIVER, INTESTINES, TORSO);
    private static final int WIDTH = 312;
    private static final int HEIGHT = 224;
    private static final int ROW = 15;
    private static final int PRESET_COLUMN = 168;
    private static final int PRESETS_SHOWN = 8;
    private static final int TEXT = 0xFFFFFF;
    private static final int FAINT = 0xA0A0A0;
    private static final int WARNING = 0xFFB040;

    private final BlockPos pos;
    private final boolean hanging;
    /** The parts ticked as removed. Those inside the torso go with it without being ticked. */
    private final Set<Part> removed = EnumSet.noneOf(Part.class);
    private final List<Part> order = new ArrayList<>();
    private final Presets presets = Presets.load();
    private String presetName = "";
    private int page;
    private Component status = Component.empty();

    private CorpseEditorScreen(BlockEntity corpse) {
        super(Component.translatable("winterheart_extra_gore.editor.title"));
        this.pos = corpse.getBlockPos();
        this.hanging = ButcheryCorpse.isHanging(corpse.getBlockState());
        corpse.getCapability(CorpseStates.CAPABILITY).filter(CorpseState::isSaved).ifPresent(state -> {
            removed.addAll(state.removed());
            order.addAll(state.order());
        });
        if (!presets.readable()) {
            status = text("presets_unreadable");
        }
    }

    public static void open(BlockEntity corpse) {
        Minecraft.getInstance().setScreen(new CorpseEditorScreen(corpse));
    }

    @Override
    protected void init() {
        int left = left(), top = top();
        for (int i = 0; i < ROWS.size(); i++) {
            Part part = ROWS.get(i);
            int y = top + 28 + i * ROW;
            boolean gone = isGone(part);
            Button toggle = button((gone ? "[x] " : "[  ] "), name(part), left, y, 124, () -> toggle(part));
            // A part inside a removed torso can't be kept.
            toggle.active = part == TORSO || !removed.contains(TORSO) || !TORSO_PARTS.contains(part);
            int place = order.indexOf(part);
            button("", Component.literal(place < 0 ? "-" : Integer.toString(place + 1)), left + 128, y, 28,
                    () -> place(part)).active = !gone;
        }

        int column = left + PRESET_COLUMN;
        EditBox name = new EditBox(font, column + 1, top + 29, 100, 12, text("preset_name"));
        name.setMaxLength(32);
        name.setValue(presetName);
        name.setHint(text("preset_name"));
        name.setResponder(value -> presetName = value);
        addRenderableWidget(name);
        button("", text("save"), column + 106, top + 28, 38, this::savePreset).active = presets.readable();

        int pages = Math.max(1, (presets.all().size() + PRESETS_SHOWN - 1) / PRESETS_SHOWN);
        page = Math.min(page, pages - 1);
        for (int i = 0; i < PRESETS_SHOWN && page * PRESETS_SHOWN + i < presets.all().size(); i++) {
            Presets.Preset preset = presets.all().get(page * PRESETS_SHOWN + i);
            int y = top + 46 + i * ROW;
            button("", Component.literal(preset.name()), column, y, 128, () -> loadPreset(preset));
            button("", Component.literal("x"), column + 130, y, 14, () -> deletePreset(preset));
        }
        if (pages > 1) {
            int y = top + 46 + PRESETS_SHOWN * ROW;
            button("", Component.literal("<"), column, y, 20, () -> turn(-1)).active = page > 0;
            button("", Component.literal(">"), column + 124, y, 20, () -> turn(1)).active = page < pages - 1;
        }

        int bottom = top + HEIGHT - 16;
        button("", text("clear_order"), left, bottom, 100, () -> {
            order.clear();
            rebuildWidgets();
        }).active = !order.isEmpty();
        button("", text("apply"), left + 106, bottom, 100, this::apply);
        button("", Component.translatable("gui.cancel"), left + 212, bottom, 100, this::onClose);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        int left = left(), top = top();
        graphics.drawCenteredString(font, Component.translatable("winterheart_extra_gore.editor.heading", title,
                text(hanging ? "hanging" : "lying"), pos.toShortString()), width / 2, top, TEXT);
        graphics.drawString(font, text("removed"), left, top + 16, FAINT);
        graphics.drawString(font, text("order"), left + 128, top + 16, FAINT);
        graphics.drawString(font, text("presets"), left + PRESET_COLUMN, top + 16, FAINT);
        super.render(graphics, mouseX, mouseY, partialTick);
        Component line = ROWS.stream().allMatch(this::isGone) ? text("removes_corpse") : status;
        graphics.drawCenteredString(font, line, width / 2, top + HEIGHT - 28, WARNING);
    }

    /** The corpse may be broken or cut away while the editor is open. */
    @Override
    public void tick() {
        BlockEntity corpse = minecraft == null || minecraft.level == null ? null : minecraft.level.getBlockEntity(pos);
        if (corpse == null || !ButcheryCorpse.is(corpse)) {
            onClose();
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private boolean isGone(Part part) {
        return removed.contains(part) || removed.contains(TORSO) && TORSO_PARTS.contains(part);
    }

    private void toggle(Part part) {
        if (!removed.remove(part)) {
            removed.add(part);
        }
        order.removeIf(this::isGone);
        rebuildWidgets();
    }

    /** Gives a part the next place in the order, or takes it out and closes the gap. */
    private void place(Part part) {
        if (!order.remove(part)) {
            order.add(part);
        }
        rebuildWidgets();
    }

    private void savePreset() {
        String name = presetName.trim();
        if (name.isEmpty()) {
            status = text("needs_name");
        } else {
            boolean saved = presets.put(new Presets.Preset(name, ROWS.stream().filter(this::isGone).toList(),
                    List.copyOf(order)));
            status = text(saved ? "preset_saved" : "preset_not_saved");
        }
        rebuildWidgets();
    }

    private void loadPreset(Presets.Preset preset) {
        removed.clear();
        removed.addAll(preset.removed());
        order.clear();
        order.addAll(preset.order());
        order.removeIf(this::isGone);
        presetName = preset.name();
        status = Component.empty();
        rebuildWidgets();
    }

    private void deletePreset(Presets.Preset preset) {
        status = presets.remove(preset) ? Component.empty() : text("preset_not_saved");
        rebuildWidgets();
    }

    private void turn(int by) {
        page += by;
        rebuildWidgets();
    }

    private void apply() {
        Network.setCorpse(pos, ROWS.stream().filter(this::isGone).toList(), List.copyOf(order));
        onClose();
    }

    private Button button(String prefix, Component label, int x, int y, int width, Runnable action) {
        Component text = prefix.isEmpty() ? label : Component.literal(prefix).append(label);
        return addRenderableWidget(Button.builder(text, pressed -> action.run()).bounds(x, y, width, ROW - 1).build());
    }

    private int left() {
        return (width - WIDTH) / 2;
    }

    private int top() {
        return Math.max(2, (height - HEIGHT) / 2);
    }

    private static Component name(Part part) {
        return Component.translatable("winterheart_extra_gore.part." + part.id());
    }

    private static Component text(String key) {
        return Component.translatable("winterheart_extra_gore.editor." + key);
    }
}
