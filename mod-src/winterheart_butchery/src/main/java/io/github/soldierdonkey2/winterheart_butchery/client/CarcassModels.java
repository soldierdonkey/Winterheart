package io.github.soldierdonkey2.winterheart_butchery.client;

import io.github.soldierdonkey2.winterheart_butchery.WinterheartButchery;
import net.minecraft.nbt.TagParser;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.RenderShape;
import com.mojang.authlib.GameProfile;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraftforge.client.model.data.ModelData;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * Draws the live animal and Butchery's own carcass blocks, from their block models or block entity renderers, so none
 * of its assets are copied.
 */
final class CarcassModels {
    /** Centre and dimensions of a block model, in blocks. */
    private record Bounds(float x, float y, float z, float width, float height, float depth) {
        static Bounds between(float[] min, float[] max) {
            return new Bounds((min[0] + max[0]) / 2, (min[1] + max[1]) / 2, (min[2] + max[2]) / 2,
                    max[0] - min[0], max[1] - min[1], max[2] - min[2]);
        }

        float size() {
            return Math.max(0.1F, Math.max(width, Math.max(height, depth)));
        }
    }

    private static final float FRONT = 205;
    private static final float SWAY = 30;
    private static final long SWAY_MILLIS = 8000;
    /** Vanilla's default water blue. The pack recolours water by biome, and outside one it comes out olive. */
    private static final int WATER_TINT = 0xFF3F76E4;

    /** How a block is shown: tilted `pitch` degrees towards the viewer, `brightness` times as bright. */
    private record Look(float pitch, float brightness, boolean water) {}

    private static final Look PLAIN = new Look(20, 1, false);
    /** Steep enough to see the bottom of a basin. */
    private static final Look BASIN = new Look(50, 1, true);

    private final Carcass carcass;
    private final Map<BlockState, Optional<Bounds>> bounds = new HashMap<>();
    /** The block entities of stages that have a renderer and no block model. */
    private final Map<BlockState, BlockEntity> blockEntities = new HashMap<>();
    private LivingEntity entity;
    private boolean entityTried;

    CarcassModels(Carcass carcass) {
        this.carcass = carcass;
    }

    /** Draws the mob standing on (x, y), scaled to fit a width x height pixel box. */
    void drawEntity(GuiGraphics graphics, int x, int y, int width, int height) {
        Minecraft minecraft = Minecraft.getInstance();
        if (!entityTried && minecraft.level != null) {
            entityTried = true;
            entity = create(minecraft.level);
        }
        if (entity != null) {
            // Entities differ from silverfish to ender dragon, so size each one by its hitbox.
            // Many models are longer than their hitbox, hence the margin on the width. The ender dragon's hitbox is far
            // wider than what shows from this angle, so it gets a fixed scale.
            float scale = entity.getType() == EntityType.ENDER_DRAGON ? 3
                    : Math.min(width / (entity.getBbWidth() * 1.8F), height / Math.max(0.1F, entity.getBbHeight()));
            Quaternionf upright = new Quaternionf().rotateZ((float) Math.PI);
            InventoryScreen.renderEntityInInventory(graphics, x, y, Math.max(1, Math.min(40, (int) scale)), upright,
                    null, entity);
        }
    }

    private LivingEntity create(Level level) {
        try {
            Entity created = carcass.entity().equals("minecraft:player") ? player(level)
                    : BuiltInRegistries.ENTITY_TYPE.get(new ResourceLocation(carcass.entity())).create(level);
            if (!(created instanceof LivingEntity living)) {
                return null;
            }
            if (carcass.entityNbt() != null) {
                living.load(TagParser.parseTag(carcass.entityNbt())); // picks the colour variant or slime size
            }
            living.yBodyRot = living.yHeadRot = living.yHeadRotO = 135;
            living.setYRot(135);
            return living;
        } catch (Exception e) {
            WinterheartButchery.LOGGER.error("[Butchery] could not create {} for its JEI page", carcass.entity(), e);
            return null;
        }
    }

    /** Players can't be created from their entity type. This one has a default skin and sits far off, so no name tag. */
    private static Entity player(Level level) {
        if (!(level instanceof ClientLevel client)) {
            return null;
        }
        RemotePlayer player = new RemotePlayer(client, new GameProfile(new UUID(0, 0), "Player"));
        player.setPos(0, -10000, 0);
        return player;
    }

    /**
     * Draws a carcass stage (block ID, blockstate) facing the viewer and swaying, centred on (x, y) and fitted into
     * `size` pixels. A stage with no block model is drawn by its block entity renderer, or as its item if that fails.
     */
    void drawBlock(GuiGraphics graphics, List<String> stage, int x, int y, int size) {
        drawColumn(graphics, List.of(state(stage.get(0), stage.get(1))), x, y, size);
    }

    /** Like drawBlock, for blocks stacked bottom first (a rose bush is two tall). Water is drawn as a cube. */
    void drawColumn(GuiGraphics graphics, List<BlockState> column, int x, int y, int size) {
        draw(graphics, column, x, y, size, PLAIN);
    }

    /** Like drawColumn, for a block whose texture is too dark to make out as it is. */
    void drawBrightened(GuiGraphics graphics, List<BlockState> column, int x, int y, int size, float brightness) {
        draw(graphics, column, x, y, size, new Look(PLAIN.pitch(), brightness, false));
    }

    /**
     * Like drawBlock, seen from higher up and with water blue on the block's tinted faces: a basin takes its water
     * colour from the biome.
     */
    void drawHoldingWater(GuiGraphics graphics, List<String> stage, int x, int y, int size) {
        draw(graphics, List.of(state(stage.get(0), stage.get(1))), x, y, size, BASIN);
    }

    private void draw(GuiGraphics graphics, List<BlockState> column, int x, int y, int size, Look look) {
        Optional<Bounds> measured = union(column);
        PoseStack pose = graphics.pose();
        pose.pushPose();
        if (measured.isEmpty()) {
            pose.translate(x, y, 0);
            pose.scale(2.5F, 2.5F, 1);
            graphics.renderItem(new ItemStack(column.get(0).getBlock()), -8, -8);
        } else {
            Bounds box = measured.get();
            float scale = size * 0.85F / box.size();
            pose.translate(x, y, 150);
            pose.scale(scale, -scale, scale);
            pose.mulPose(Axis.XP.rotationDegrees(look.pitch()));
            pose.mulPose(Axis.YP.rotationDegrees(angle()));
            pose.translate(-box.x(), -box.y(), -box.z());
            graphics.flush(); // so the lighting and brightness apply to these blocks only
            Lighting.setupFor3DItems();
            if (look.water()) {
                lightFromAbove(look.pitch());
            }
            graphics.setColor(look.brightness(), look.brightness(), look.brightness(), 1);
            for (BlockState state : column) {
                if (state.is(Blocks.WATER)) {
                    drawWater(graphics, pose);
                } else if (blockEntities.containsKey(state)) {
                    render(blockEntities.get(state), pose, graphics.bufferSource());
                } else if (look.water()) {
                    drawTinted(graphics, pose, state);
                } else {
                    Minecraft.getInstance().getBlockRenderer().renderSingleBlock(state, pose, graphics.bufferSource(),
                            LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, ModelData.EMPTY, null);
                }
                pose.translate(0, 1, 0);
            }
            graphics.flush();
            graphics.setColor(1, 1, 1, 1);
            Lighting.setupFor3DItems();
        }
        pose.popPose();
    }

    /** The item lights leave top faces dim, which hides what lies in a basin. This points one straight at them. */
    private static void lightFromAbove(float pitch) {
        float angle = (float) Math.toRadians(pitch);
        // On screen y points down and z towards the viewer.
        Vector3f up = new Vector3f(0, -(float) Math.cos(angle), (float) Math.sin(angle));
        RenderSystem.setShaderLights(up, new Vector3f(0.3F, -0.5F, 0.8F).normalize());
    }

    private static void drawTinted(GuiGraphics graphics, PoseStack pose, BlockState state) {
        var blocks = Minecraft.getInstance().getBlockRenderer();
        blocks.getModelRenderer().renderModel(pose.last(), graphics.bufferSource().getBuffer(Sheets.cutoutBlockSheet()),
                state, blocks.getBlockModel(state), (WATER_TINT >> 16 & 255) / 255F, (WATER_TINT >> 8 & 255) / 255F,
                (WATER_TINT & 255) / 255F, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, ModelData.EMPTY, null);
    }

    /** The box around the whole column; empty if any block has nothing to measure. */
    private Optional<Bounds> union(List<BlockState> column) {
        float[] min = {Float.MAX_VALUE, Float.MAX_VALUE, Float.MAX_VALUE};
        float[] max = {-Float.MAX_VALUE, -Float.MAX_VALUE, -Float.MAX_VALUE};
        for (int height = 0; height < column.size(); height++) {
            BlockState state = column.get(height);
            Optional<Bounds> one = state.is(Blocks.WATER) ? Optional.of(new Bounds(0.5F, 0.5F, 0.5F, 1, 1, 1))
                    : bounds.computeIfAbsent(state, this::measure);
            if (one.isEmpty()) {
                return Optional.empty();
            }
            Bounds box = one.get();
            float[] centre = {box.x(), box.y() + height, box.z()};
            float[] extent = {box.width(), box.height(), box.depth()};
            for (int axis = 0; axis < 3; axis++) {
                min[axis] = Math.min(min[axis], centre[axis] - extent[axis] / 2);
                max[axis] = Math.max(max[axis], centre[axis] + extent[axis] / 2);
            }
        }
        return Optional.of(Bounds.between(min, max));
    }

    /** Fluids have no block model, so this draws the top and sides of a source block. */
    private static void drawWater(GuiGraphics graphics, PoseStack pose) {
        IClientFluidTypeExtensions water = IClientFluidTypeExtensions.of(Fluids.WATER);
        TextureAtlasSprite sprite = Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS)
                .apply(water.getStillTexture());
        VertexConsumer buffer = graphics.bufferSource().getBuffer(Sheets.translucentCullBlockSheet());
        float top = 14 / 16F;
        // Each face is anticlockwise seen from outside: its normal, then its four corners.
        float[][][] faces = {
                {{0, 1, 0}, {0, top, 0}, {0, top, 1}, {1, top, 1}, {1, top, 0}},
                {{0, 0, 1}, {0, top, 1}, {0, 0, 1}, {1, 0, 1}, {1, top, 1}},
                {{0, 0, -1}, {1, top, 0}, {1, 0, 0}, {0, 0, 0}, {0, top, 0}},
                {{1, 0, 0}, {1, top, 1}, {1, 0, 1}, {1, 0, 0}, {1, top, 0}},
                {{-1, 0, 0}, {0, top, 0}, {0, 0, 0}, {0, 0, 1}, {0, top, 1}}};
        float[][] uv = {{sprite.getU0(), sprite.getV0()}, {sprite.getU0(), sprite.getV1()},
                {sprite.getU1(), sprite.getV1()}, {sprite.getU1(), sprite.getV0()}};
        for (float[][] face : faces) {
            for (int corner = 0; corner < 4; corner++) {
                float[] at = face[corner + 1];
                buffer.vertex(pose.last().pose(), at[0], at[1], at[2])
                        .color(WATER_TINT >> 16 & 255, WATER_TINT >> 8 & 255, WATER_TINT & 255, WATER_TINT >>> 24)
                        .uv(uv[corner][0], uv[corner][1])
                        .overlayCoords(OverlayTexture.NO_OVERLAY)
                        .uv2(LightTexture.FULL_BRIGHT)
                        .normal(pose.last().normal(), face[0][0], face[0][1], face[0][2])
                        .endVertex();
            }
        }
    }

    /** The models face north, away from the viewer: turn them to a front quarter view and sway either side of it. */
    private static float angle() {
        double phase = Util.getMillis() % SWAY_MILLIS / (double) SWAY_MILLIS * 2 * Math.PI;
        return FRONT + SWAY * (float) Math.sin(phase);
    }

    private static BlockState state(String block, String value) {
        BlockState state = BuiltInRegistries.BLOCK.get(new ResourceLocation(block)).defaultBlockState();
        Property<?> property = state.getBlock().getStateDefinition().getProperty("blockstate");
        return property == null ? state : with(state, property, value);
    }

    private static <T extends Comparable<T>> BlockState with(BlockState state, Property<T> property, String value) {
        Optional<T> parsed = property.getValue(value);
        return parsed.map(v -> state.setValue(property, v)).orElse(state);
    }

    /** Carcass models stick well out of their block, so fit the view to the model's actual vertices. */
    private Optional<Bounds> measure(BlockState state) {
        if (state.getRenderShape() != RenderShape.MODEL) {
            return measureRendered(state);
        }
        BakedModel model = Minecraft.getInstance().getBlockRenderer().getBlockModel(state);
        float[] min = {Float.MAX_VALUE, Float.MAX_VALUE, Float.MAX_VALUE};
        float[] max = {-Float.MAX_VALUE, -Float.MAX_VALUE, -Float.MAX_VALUE};
        Direction[] sides = {null, Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST,
                Direction.EAST};
        for (Direction side : sides) {
            List<BakedQuad> quads = model.getQuads(state, side, RandomSource.create(0), ModelData.EMPTY, null);
            for (BakedQuad quad : quads) {
                int[] vertices = quad.getVertices();
                int stride = vertices.length / 4;
                for (int v = 0; v < 4; v++) {
                    for (int axis = 0; axis < 3; axis++) {
                        float value = Float.intBitsToFloat(vertices[v * stride + axis]);
                        min[axis] = Math.min(min[axis], value);
                        max[axis] = Math.max(max[axis], value);
                    }
                }
            }
        }
        if (min[0] > max[0]) {
            return Optional.empty();
        }
        return Optional.of(Bounds.between(min, max));
    }

    /**
     * Makes the stage's block entity and measures what its renderer draws, by rendering it once into a buffer that only
     * records positions. The player corpse is drawn this way. Empty if there is no renderer or it fails.
     */
    private Optional<Bounds> measureRendered(BlockState state) {
        Level level = Minecraft.getInstance().level;
        if (level == null || !(state.getBlock() instanceof EntityBlock block)) {
            return Optional.empty();
        }
        try {
            BlockEntity created = block.newBlockEntity(BlockPos.ZERO, state);
            if (created == null) {
                return Optional.empty();
            }
            created.setLevel(level);
            Recorder recorder = new Recorder();
            render(created, new PoseStack(), type -> recorder);
            Optional<Bounds> drawn = recorder.bounds();
            drawn.ifPresent(box -> blockEntities.put(state, created));
            return drawn;
        } catch (Exception e) {
            WinterheartButchery.LOGGER.error("[Butchery] could not draw {} for its JEI page", state, e);
            return Optional.empty();
        }
    }

    /** Draws a block entity at the pose's origin with whatever renderer is registered for it, if any. */
    private static <T extends BlockEntity> void render(T blockEntity, PoseStack pose, MultiBufferSource buffers) {
        BlockEntityRenderer<T> renderer = Minecraft.getInstance().getBlockEntityRenderDispatcher()
                .getRenderer(blockEntity);
        if (renderer != null) {
            renderer.render(blockEntity, 0, pose, buffers, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
        }
    }

    /** A vertex buffer that keeps only the box around the vertices put into it. */
    private static final class Recorder implements VertexConsumer {
        private final float[] min = {Float.MAX_VALUE, Float.MAX_VALUE, Float.MAX_VALUE};
        private final float[] max = {-Float.MAX_VALUE, -Float.MAX_VALUE, -Float.MAX_VALUE};

        Optional<Bounds> bounds() {
            return min[0] > max[0] ? Optional.empty() : Optional.of(Bounds.between(min, max));
        }

        @Override
        public VertexConsumer vertex(double x, double y, double z) {
            float[] at = {(float) x, (float) y, (float) z};
            for (int axis = 0; axis < 3; axis++) {
                min[axis] = Math.min(min[axis], at[axis]);
                max[axis] = Math.max(max[axis], at[axis]);
            }
            return this;
        }

        @Override
        public VertexConsumer color(int red, int green, int blue, int alpha) {
            return this;
        }

        @Override
        public VertexConsumer uv(float u, float v) {
            return this;
        }

        @Override
        public VertexConsumer overlayCoords(int u, int v) {
            return this;
        }

        @Override
        public VertexConsumer uv2(int u, int v) {
            return this;
        }

        @Override
        public VertexConsumer normal(float x, float y, float z) {
            return this;
        }

        @Override
        public void endVertex() {}

        @Override
        public void defaultColor(int red, int green, int blue, int alpha) {}

        @Override
        public void unsetDefaultColor() {}
    }
}
