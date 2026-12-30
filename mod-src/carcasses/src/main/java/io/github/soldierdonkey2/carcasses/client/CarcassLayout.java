package io.github.soldierdonkey2.carcasses.client;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import io.github.soldierdonkey2.carcasses.CarcassPose;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;

/**
 * One carcass layout file: joints, poses and the boxes that hang on them. The format is described in the README.
 *
 * <p>Model space is in pixels: x to the animal's left, y along the spine from neck to tail, z from belly to back.
 * tools/preview_layout.py does the same maths; change both together.
 */
final class CarcassLayout {
    private static final String LYING = CarcassPose.LYING.getSerializedName();
    private static final String HANGING = CarcassPose.HANGING.getSerializedName();
    private static final String DRAINED = "drained";
    private static final String SKIN = "skin";

    private final JsonObject json;
    private final JsonObject gore;
    private final ResourceLocation texture;
    private final float[] textureSize;
    private final float[] goreSize;
    private final Set<String> parts = new HashSet<>();

    private CarcassLayout(JsonObject json, JsonObject gore) {
        this.json = json;
        this.gore = gore;
        texture = new ResourceLocation(GsonHelper.getAsString(json, "texture"));
        textureSize = floats(json, "texture_size", 2);
        goreSize = floats(gore, "size", 2);
        for (JsonElement part : GsonHelper.getAsJsonArray(json, "parts")) {
            parts.add(part.getAsString());
        }
    }

    static CarcassLayout parse(JsonElement json, JsonObject gore) {
        return new CarcassLayout(GsonHelper.convertToJsonObject(json, "layout"), gore);
    }

    boolean hasPose(CarcassPose pose) {
        return GsonHelper.getAsJsonObject(json, "poses").has(pose.getSerializedName());
    }

    CarcassMesh bake(CarcassPose pose) {
        Map<String, Matrix4f> joints = joints(pose);
        CarcassMesh.Builder mesh = new CarcassMesh.Builder(texture);
        JsonArray elements = GsonHelper.getAsJsonArray(json, "elements");
        for (int i = 0; i < elements.size(); i++) {
            try {
                bake(GsonHelper.convertToJsonObject(elements.get(i), "element"), pose, joints, mesh);
            } catch (RuntimeException e) {
                throw new JsonParseException("element " + i + " " + elements.get(i) + ": " + e.getMessage(), e);
            }
        }
        return mesh.build();
    }

    // ---- joints ----

    /** Where each joint ends up in the given pose. */
    private Map<String, Matrix4f> joints(CarcassPose pose) {
        JsonObject posed = GsonHelper.getAsJsonObject(GsonHelper.getAsJsonObject(json, "poses"),
                pose.getSerializedName());
        JsonObject tree = GsonHelper.getAsJsonObject(json, "joints");
        for (String key : List.of("turns", "shifts")) {
            for (String name : GsonHelper.getAsJsonObject(posed, key, new JsonObject()).keySet()) {
                require(tree.has(name), "pose %s: %s has unknown joint '%s'", pose.getSerializedName(), key, name);
            }
        }
        Map<String, Matrix4f> done = new HashMap<>();
        for (String name : tree.keySet()) {
            joint(name, tree, posed, done, new HashSet<>());
        }
        return done;
    }

    private static Matrix4f joint(String name, JsonObject tree, JsonObject pose, Map<String, Matrix4f> done,
            Set<String> children) {
        Matrix4f known = done.get(name);
        if (known != null) {
            return known;
        }
        require(tree.has(name), "unknown joint '%s'", name);
        require(children.add(name), "joint '%s' is its own ancestor", name);
        JsonObject joint = GsonHelper.getAsJsonObject(tree, name);
        Matrix4f matrix;
        if (joint.has("parent")) {
            matrix = new Matrix4f(joint(GsonHelper.getAsString(joint, "parent"), tree, pose, done, children));
        } else {
            JsonObject root = GsonHelper.getAsJsonObject(pose, "root");
            matrix = turn(move(new Matrix4f(), floats(root, "at", 3)), floats(root, "turn", 3));
        }
        move(matrix, floats(joint, "at", 3));
        JsonObject shifts = GsonHelper.getAsJsonObject(pose, "shifts", new JsonObject());
        if (shifts.has(name)) {
            move(matrix, floats(shifts, name, 3));
        }
        JsonObject turns = GsonHelper.getAsJsonObject(pose, "turns", new JsonObject());
        if (turns.has(name)) {
            turn(matrix, floats(turns, name, 3));
        }
        done.put(name, matrix);
        return matrix;
    }

    private static Matrix4f move(Matrix4f matrix, float[] by) {
        return matrix.translate(by[0], by[1], by[2]);
    }

    /** Turns by degrees about x, then y, then z. */
    private static Matrix4f turn(Matrix4f matrix, float[] by) {
        return matrix.rotateZYX((float) Math.toRadians(by[2]), (float) Math.toRadians(by[1]),
                (float) Math.toRadians(by[0]));
    }

    // ---- elements ----

    private void bake(JsonObject element, CarcassPose pose, Map<String, Matrix4f> joints, CarcassMesh.Builder mesh) {
        String jointName = GsonHelper.getAsString(element, "joint");
        Matrix4f joint = joints.get(jointName);
        require(joint != null, "unknown joint '%s'", jointName);

        Set<String> present = new HashSet<>();
        Set<String> gone = new HashSet<>();
        Boolean drained = null;
        boolean inPose = true;
        if (element.has("part")) {
            present.add(part(GsonHelper.getAsString(element, "part")));
        }
        for (JsonElement entry : GsonHelper.getAsJsonArray(element, "when", new JsonArray())) {
            boolean not = entry.getAsString().startsWith("!");
            String key = entry.getAsString().substring(not ? 1 : 0);
            if (key.equals(DRAINED)) {
                drained = !not;
            } else if (key.equals(LYING) || key.equals(HANGING)) {
                inPose &= key.equals(pose.getSerializedName()) != not;
            } else {
                (not ? gone : present).add(part(key));
            }
        }

        // Read even when this pose leaves it out, so that a mistake is always reported.
        boolean meat = element.has("meat");
        if (meat && !element.has("hide")) {
            gone.add(part(SKIN));
        }
        if (!element.has("hide")) {
            List<Quad> quads = element.has("path") ? path(element, joint) : box(element, joint, false);
            add(mesh, inPose, false, new CarcassMesh.When(present, gone, drained), quads);
        } else if (!meat) {
            add(mesh, inPose, true, new CarcassMesh.When(present, gone, drained), box(element, joint, false));
        } else {
            Set<String> withSkin = new HashSet<>(present);
            withSkin.add(part(SKIN));
            Set<String> skinned = new HashSet<>(gone);
            skinned.add(SKIN);
            add(mesh, inPose, true, new CarcassMesh.When(withSkin, gone, drained), box(element, joint, false));
            add(mesh, inPose, false, new CarcassMesh.When(present, skinned, drained), box(element, joint, true));
        }
    }

    private void add(CarcassMesh.Builder mesh, boolean inPose, boolean hide, CarcassMesh.When when,
            List<Quad> quads) {
        if (inPose) {
            quads.forEach(quad -> mesh.add(hide, when, quad.corners, quad.normal, quad.uv,
                    hide ? textureSize : goreSize));
        }
    }

    private record Quad(Vector3f[] corners, Vector3f normal, float[] uv) {}

    /** A box in the joint's space, painted from the mob's texture, from skinned meat, or with a gore tile. */
    private List<Quad> box(JsonObject element, Matrix4f joint, boolean skinned) {
        float[] box = floats(element, "box", 6);
        Function<Face, float[]> uv;
        if (element.has("hide")) {
            float[] unwrap = named(json, "unwraps", GsonHelper.getAsString(element, "hide"), 5);
            float[] slice = element.has("slice") ? floats(element, "slice", 6)
                    : new float[] {0, 0, 0, unwrap[2], unwrap[3], unwrap[4]};
            if (skinned) {
                // The same place on the skinned body, which may be painted for an animal of another size.
                float[] meat = named(gore, "unwraps", GsonHelper.getAsString(element, "meat"), 5);
                for (int i = 0; i < 6; i++) {
                    slice[i] *= meat[2 + i % 3] / unwrap[2 + i % 3];
                }
                unwrap = meat;
                float inset = GsonHelper.getAsFloat(element, "inset", 0);
                box[0] += inset;
                box[2] += inset;
                box[3] -= inset;
                box[5] -= inset;
            }
            float[] from = unwrap;
            Map<Face, float[]> ends = skinned ? Map.of() : ends(element);
            uv = face -> ends.containsKey(face) ? ends.get(face) : face.unwrapUv(from, slice);
        } else if (element.has("meat")) {
            float[] meat = named(gore, "unwraps", GsonHelper.getAsString(element, "meat"), 5);
            float[] slice = element.has("slice") ? floats(element, "slice", 6)
                    : new float[] {0, 0, 0, meat[2], meat[3], meat[4]};
            uv = face -> face.unwrapUv(meat, slice);
        } else {
            float[] tile = named(gore, "tiles", GsonHelper.getAsString(element, "tile"), 4);
            boolean stretch = GsonHelper.getAsBoolean(element, "stretch", false);
            uv = face -> face.tileUv(tile, box, stretch);
        }
        List<Quad> quads = new ArrayList<>();
        faces(element, joint, new Matrix4f(), box, omitted(element), uv, quads);
        return quads;
    }

    /** A bar that follows a line of points, {@code size} thick across x and y. Its tile runs along it. */
    private List<Quad> path(JsonObject element, Matrix4f joint) {
        JsonArray list = GsonHelper.getAsJsonArray(element, "path");
        require(list.size() > 1, "a path needs two points");
        Vector3f[] points = new Vector3f[list.size()];
        float total = 0;
        for (int i = 0; i < points.length; i++) {
            float[] at = floats(list.get(i), "path", 3);
            points[i] = new Vector3f(at[0], at[1], at[2]);
            if (i > 0) {
                require(!points[i].equals(points[i - 1]), "two points of a path are the same");
                total += points[i].distance(points[i - 1]);
            }
        }
        float[] size = floats(element, "size", 2);
        float[] tile = named(gore, "tiles", GsonHelper.getAsString(element, "tile"), 4);
        boolean stretch = GsonHelper.getAsBoolean(element, "stretch", false);
        float x = size[0] / 2;
        float y = size[1] / 2;
        float lap = Math.min(x, 0.3F); // closes the outside of a bend
        float run = 0;
        List<Quad> quads = new ArrayList<>();
        for (int i = 1; i < points.length; i++) {
            Vector3f along = new Vector3f(points[i]).sub(points[i - 1]);
            float length = along.length();
            along.div(length);
            Matrix4f place = new Matrix4f().translate(new Vector3f(points[i]).add(points[i - 1]).div(2))
                    .rotateY((float) Math.atan2(along.x, along.z)).rotateX((float) Math.asin(-along.y));
            float half = length / 2 + lap;
            float[] painted = {-x, -y, run - lap, x, y, run + length + lap};
            float start = tile[0] + tile[2] * run / total;
            float end = tile[0] + tile[2] * (run + length) / total;
            Set<Face> omit = omitted(element);
            if (i > 1) {
                omit.add(Face.FRONT);
            }
            if (i < points.length - 1) {
                omit.add(Face.BACK);
            }
            faces(element, joint, place, new float[] {-x, -y, -half, x, y, half}, omit, face -> {
                if (stretch && (face == Face.LEFT || face == Face.RIGHT)) {
                    boolean left = face == Face.LEFT;
                    return new float[] {left ? start : end, tile[1], left ? end : start, tile[1] + tile[3]};
                }
                return face.tileUv(tile, painted, false);
            }, quads);
            run += length;
        }
        return quads;
    }

    /** Adds the faces of a box, turned and moved by {@code place} in the joint's space, and of its copies. */
    private static void faces(JsonObject element, Matrix4f joint, Matrix4f place, float[] box, Set<Face> omit,
            Function<Face, float[]> uv, List<Quad> quads) {
        float[] repeat = element.has("repeat") ? floats(element, "repeat", 4) : new float[] {1, 0, 0, 0};
        int sides = GsonHelper.getAsBoolean(element, "mirror", false) ? 2 : 1;
        for (int copy = 0; copy < repeat[0]; copy++) {
            for (int side = 0; side < sides; side++) {
                Matrix4f matrix = new Matrix4f(joint).scale(side == 0 ? 1 : -1, 1, 1)
                        .translate(repeat[1] * copy, repeat[2] * copy, repeat[3] * copy).mul(place);
                for (Face face : Face.values()) {
                    if (!omit.contains(face)) {
                        Vector3f[] corners = face.corners(box);
                        for (Vector3f corner : corners) {
                            matrix.transformPosition(corner);
                        }
                        Vector3f normal = matrix.transformDirection(new Vector3f(face.x, face.y, face.z)).normalize();
                        quads.add(new Quad(corners, normal, uv.apply(face)));
                    }
                }
            }
        }
    }

    private static Set<Face> omitted(JsonObject element) {
        Set<Face> faces = EnumSet.noneOf(Face.class);
        for (JsonElement name : GsonHelper.getAsJsonArray(element, "omit", new JsonArray())) {
            faces.add(Face.byId(name.getAsString()));
        }
        return faces;
    }

    /** Places in the mob's texture for the ends of a piece, where the unwrap has its own ends, such as a hoof's sole. */
    private static Map<Face, float[]> ends(JsonObject element) {
        Map<Face, float[]> ends = new EnumMap<>(Face.class);
        JsonObject json = GsonHelper.getAsJsonObject(element, "ends", new JsonObject());
        for (String name : json.keySet()) {
            Face face = Face.byId(name);
            require(face == Face.TOP || face == Face.BOTTOM, "'%s' is not an end", name);
            ends.put(face, floats(json, name, 4));
        }
        return ends;
    }

    private String part(String name) {
        require(parts.contains(name), "unknown part '%s'", name);
        return name;
    }

    // ---- reading ----

    private static float[] named(JsonObject from, String group, String name, int length) {
        JsonObject all = GsonHelper.getAsJsonObject(from, group);
        require(all.has(name), "'%s' is not in %s", name, group);
        return floats(all, name, length);
    }

    private static float[] floats(JsonObject from, String key, int length) {
        require(from.has(key), "'%s' is missing", key);
        return floats(from.get(key), key, length);
    }

    private static float[] floats(JsonElement from, String key, int length) {
        JsonArray list = GsonHelper.convertToJsonArray(from, key);
        require(list.size() == length, "'%s' needs %s numbers", key, length);
        float[] values = new float[length];
        for (int i = 0; i < length; i++) {
            values[i] = GsonHelper.convertToFloat(list.get(i), key);
        }
        return values;
    }

    private static void require(boolean holds, String message, Object... values) {
        if (!holds) {
            throw new JsonParseException(String.format(Locale.ROOT, message, values));
        }
    }

    // ---- faces ----

    /** The sides of a box, named as on the animal: front is the belly side, top the neck end. */
    private enum Face {
        FRONT(0, 0, -1), BACK(0, 0, 1), RIGHT(-1, 0, 0), LEFT(1, 0, 0), TOP(0, -1, 0), BOTTOM(0, 1, 0);

        final float x;
        final float y;
        final float z;

        Face(float x, float y, float z) {
            this.x = x;
            this.y = y;
            this.z = z;
        }

        static Face byId(String id) {
            for (Face face : values()) {
                if (face.name().toLowerCase(Locale.ROOT).equals(id)) {
                    return face;
                }
            }
            throw new JsonParseException("unknown face '" + id + "'");
        }

        /** Top left, bottom left, bottom right, top right as the texture sees them. */
        Vector3f[] corners(float[] b) {
            return switch (this) {
                case FRONT -> quad(b[0], b[1], b[2], b[0], b[4], b[2], b[3], b[4], b[2], b[3], b[1], b[2]);
                case BACK -> quad(b[3], b[1], b[5], b[3], b[4], b[5], b[0], b[4], b[5], b[0], b[1], b[5]);
                case RIGHT -> quad(b[0], b[1], b[5], b[0], b[4], b[5], b[0], b[4], b[2], b[0], b[1], b[2]);
                case LEFT -> quad(b[3], b[1], b[2], b[3], b[4], b[2], b[3], b[4], b[5], b[3], b[1], b[5]);
                case TOP -> quad(b[0], b[1], b[5], b[0], b[1], b[2], b[3], b[1], b[2], b[3], b[1], b[5]);
                case BOTTOM -> quad(b[0], b[4], b[5], b[0], b[4], b[2], b[3], b[4], b[2], b[3], b[4], b[5]);
            };
        }

        private static Vector3f[] quad(float... at) {
            Vector3f[] corners = new Vector3f[4];
            for (int i = 0; i < 4; i++) {
                corners[i] = new Vector3f(at[3 * i], at[3 * i + 1], at[3 * i + 2]);
            }
            return corners;
        }

        /** Texture rectangle of this face of a box cut out of an unwrapped one, vanilla style. */
        float[] unwrapUv(float[] unwrap, float[] b) {
            float u = unwrap[0];
            float w = unwrap[2];
            float d = unwrap[4];
            float side = unwrap[1] + d;
            return switch (this) {
                case FRONT -> new float[] {u + d + b[0], side + b[1], u + d + b[3], side + b[4]};
                case BACK -> new float[] {u + 2 * d + 2 * w - b[3], side + b[1], u + 2 * d + 2 * w - b[0], side + b[4]};
                case RIGHT -> new float[] {u + d - b[5], side + b[1], u + d - b[2], side + b[4]};
                case LEFT -> new float[] {u + d + w + b[2], side + b[1], u + d + w + b[5], side + b[4]};
                case TOP -> new float[] {u + d + b[0], side - b[5], u + d + b[3], side - b[2]};
                case BOTTOM -> new float[] {u + d + w + b[0], side - b[5], u + d + w + b[3], side - b[2]};
            };
        }

        /** Texture rectangle of a gore tile: all of it, or one texel per pixel from a place that varies. */
        float[] tileUv(float[] tile, float[] b, boolean stretch) {
            if (stretch) {
                return new float[] {tile[0], tile[1], tile[0] + tile[2], tile[1] + tile[3]};
            }
            float[] u = switch (this) {
                case FRONT, TOP, BOTTOM -> fit(b[0], b[3], tile[2]);
                case BACK -> fit(-b[3], -b[0], tile[2]);
                case RIGHT -> fit(-b[5], -b[2], tile[2]);
                case LEFT -> fit(b[2], b[5], tile[2]);
            };
            float[] v = this == TOP || this == BOTTOM ? fit(-b[5], -b[2], tile[3]) : fit(b[1], b[4], tile[3]);
            return new float[] {tile[0] + u[0], tile[1] + v[0], tile[0] + u[1], tile[1] + v[1]};
        }

        private static float[] fit(float low, float high, float size) {
            float length = Math.min(size, high - low);
            float room = size - length;
            float start = room > 1e-3F ? (low + 8) - (float) Math.floor((low + 8) / room) * room : 0;
            return new float[] {start, start + length};
        }
    }
}
