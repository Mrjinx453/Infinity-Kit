package dev.voidmodel.client;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.voidmodel.ModelModulesConfig;
import dev.voidmodel.VoidModelMod;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.object.armorstand
        .ArmorStandModel;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Draws pack-defined 3D armour boxes posed by the parent
 * model's part transforms, so geometry glues to every
 * vanilla animation (walk, crouch, swim, elytra). Attached
 * to player renderers (Steve + Alex + mannequins) and to
 * humanoid mob + armour-stand renderers. Pieces no pack
 * claims draw nothing and stay vanilla.
 */
public final class VmfRenderLayer<
        S extends HumanoidRenderState,
        M extends HumanoidModel<S>>
        extends RenderLayer<S, M> {

    private VmfRenderLayer(RenderLayerParent<S, M> parent) {
        super(parent);
    }

    private static final List<String> HUMANOID_MOBS = List.of(
            "zombie", "husk", "drowned", "zombie_villager",
            "skeleton", "stray", "bogged", "wither_skeleton",
            "piglin", "piglin_brute", "zombified_piglin",
            // INF-003: stands hid flat armour via mixin
            // but had no VMF layer to draw the 3D set.
            "armor_stand");

    @SuppressWarnings({"unchecked", "rawtypes"})
    public static void addLayers(
            EntityRenderersEvent.AddLayers event) {
        for (var skin : event.getSkins()) {
            attach(event.getPlayerRenderer(skin));
            attach(event.getMannequinRenderer(skin));
        }
        for (String name : HUMANOID_MOBS) {
            EntityType<?> type = BuiltInRegistries.ENTITY_TYPE
                    .getValue(Identifier.withDefaultNamespace(
                            name));
            if (type == null) continue;
            var renderer = event.getRenderer(
                    (EntityType) type);
            if (renderer instanceof LivingEntityRenderer
                    living
                    && living.getModel()
                            instanceof HumanoidModel) {
                attach(living);
            }
        }
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void attach(
            LivingEntityRenderer<?, ?, ?> renderer) {
        if (renderer == null) return;
        try {
            Method addLayer = LivingEntityRenderer.class
                    .getDeclaredMethod("addLayer",
                            RenderLayer.class);
            addLayer.setAccessible(true);
            addLayer.invoke(renderer,
                    new VmfRenderLayer(
                            (RenderLayerParent) renderer));
        } catch (ReflectiveOperationException e) {
            VoidModelMod.LOGGER.warn(
                    "VMF layer not added to {}: {}",
                    renderer, e.toString());
        }
    }

    /** Which slots VMF claims on this state, head to feet. */
    public record Worn(DefRegistry.Claim helmet,
                       DefRegistry.Claim chestplate,
                       DefRegistry.Claim leggings,
                       DefRegistry.Claim boots) {
        public boolean any() {
            return helmet != null || chestplate != null
                    || leggings != null || boots != null;
        }

        public List<DefRegistry.Claim> all() {
            List<DefRegistry.Claim> out = new ArrayList<>(4);
            if (helmet != null) out.add(helmet);
            if (chestplate != null) out.add(chestplate);
            if (leggings != null) out.add(leggings);
            if (boots != null) out.add(boots);
            return out;
        }
    }

    public static Worn worn(HumanoidRenderState state) {
        return new Worn(
                claim(state.headEquipment, "helmet"),
                claim(state.chestEquipment, "chestplate"),
                claim(state.legsEquipment, "leggings"),
                claim(state.feetEquipment, "boots"));
    }

    private static DefRegistry.Claim claim(ItemStack stack,
                                           String slot) {
        if (!ModelModulesConfig.engineEnabled()) return null;
        if (stack == null || stack.isEmpty()) return null;
        Identifier id = BuiltInRegistries.ITEM.getKey(
                stack.getItem());
        if (id == null) return null;
        return DefRegistry.claimFor(id.toString(), slot,
                stack.getHoverName().getString());
    }

    /**
     * Hide flat armour + covered skin for claimed pieces,
     * restore exact vanilla otherwise. Every flag assigned
     * every call (shared model instances leak otherwise).
     * Armour models (non-PlayerModel) only get skipDraw:
     * their visible flags encode the slot. Honest v0.1
     * limit: armour trims render on the flat layer, so
     * trims are hidden under a claimed 3D piece.
     */
    public static void applyVanillaVisibility(
            HumanoidModel<?> model,
            HumanoidRenderState state) {
        // INF-007: the stand's own body model extends the
        // armour-layer model, so hiding claimed flat armour
        // also hid the whole stand (armour floated). VMF
        // hides flat armour only, never the stand: body
        // model always draws; the separate armour-layer
        // model (ArmorStandArmorModel) still hides flat
        // pieces under the 3D set.
        if (model instanceof ArmorStandModel) {
            model.head.skipDraw = false;
            model.hat.skipDraw = false;
            model.body.skipDraw = false;
            model.rightArm.skipDraw = false;
            model.leftArm.skipDraw = false;
            model.rightLeg.skipDraw = false;
            model.leftLeg.skipDraw = false;
            return;
        }
        Worn worn = worn(state);
        boolean head = worn.helmet() != null;
        boolean chest = worn.chestplate() != null;
        boolean legs = worn.leggings() != null
                || worn.boots() != null;
        model.head.skipDraw = head;
        model.hat.skipDraw = head;
        model.body.skipDraw = chest;
        model.rightArm.skipDraw = chest;
        model.leftArm.skipDraw = chest;
        model.rightLeg.skipDraw = legs;
        model.leftLeg.skipDraw = legs;
        if (model instanceof PlayerModel player
                && state instanceof AvatarRenderState avatar) {
            player.jacket.skipDraw = chest;
            player.rightSleeve.skipDraw = chest;
            player.leftSleeve.skipDraw = chest;
            player.rightPants.skipDraw = legs;
            player.leftPants.skipDraw = legs;
            boolean body = !avatar.isSpectator;
            player.head.visible = !head;
            player.hat.visible = !head && avatar.showHat;
            player.body.visible = body && !chest;
            player.jacket.visible =
                    !chest && avatar.showJacket;
            player.rightArm.visible = body && !chest;
            player.rightSleeve.visible =
                    !chest && avatar.showRightSleeve;
            player.leftArm.visible = body && !chest;
            player.leftSleeve.visible =
                    !chest && avatar.showLeftSleeve;
            player.rightLeg.visible = body && !legs;
            player.rightPants.visible =
                    !legs && avatar.showRightPants;
            player.leftLeg.visible = body && !legs;
            player.leftPants.visible =
                    !legs && avatar.showLeftPants;
        }
    }

    @Override
    public void submit(PoseStack poseStack,
                       SubmitNodeCollector collector,
                       int lightCoords, S state,
                       float yRot, float xRot) {
        if (state.isInvisible) return;
        Worn worn = worn(state);
        if (!worn.any()) return;
        M model = getParentModel();
        model.setupAnim(state);
        long seed = state instanceof AvatarRenderState avatar
                ? avatar.id
                : Math.round(state.x) * 341873128712L
                        + Math.round(state.z) * 132897987541L;
        int overlay = LivingEntityRenderer.getOverlayCoords(
                state, 0f);
        Map<Identifier, Mesh> solid = new HashMap<>();
        Map<Identifier, Mesh> emissive = new HashMap<>();
        PoseStack scratch = new PoseStack();
        for (DefRegistry.Claim claim : worn.all()) {
            ArmourDef def = claim.def();
            Identifier tex = DefRegistry.frameTexture(
                    def, seed, state.ageInTicks);
            boolean glowOn = DefRegistry.emissiveOn(
                    def, state.ageInTicks);
            java.util.Set<String> wornSlots =
                    new java.util.HashSet<>();
            if (worn.helmet() != null) {
                wornSlots.add("helmet");
            }
            if (worn.chestplate() != null) {
                wornSlots.add("chestplate");
            }
            if (worn.leggings() != null) {
                wornSlots.add("leggings");
            }
            if (worn.boots() != null) {
                wornSlots.add("boots");
            }
            for (ArmourDef.BoxDef box : def.boxes()) {
                boolean own = box.slot().equals(claim.slot());
                boolean connected = box.slot().contains("+")
                        && claim.slot().equals(box.slot()
                                .split("\\+")[0])
                        && java.util.Arrays.stream(box.slot()
                                .split("\\+"))
                                .allMatch(wornSlots::contains);
                if (!own && !connected) continue;
                scratch.pushPose();
                model.root().translateAndRotate(scratch);
                part(model, box.part())
                        .translateAndRotate(scratch);
                Matrix4f pose =
                        new Matrix4f(scratch.last().pose());
                Matrix3f normal =
                        new Matrix3f(scratch.last().normal());
                scratch.popPose();
                boolean glow = box.emissive() && glowOn;
                Mesh mesh = (glow ? emissive : solid)
                        .computeIfAbsent(
                                glow
                                        ? def.emissiveTexture()
                                        : tex,
                                k -> new Mesh());
                emit(box, pose, normal, mesh, state.ageInTicks);
            }
        }
        solid.forEach((tex, mesh) -> submitMesh(poseStack,
                collector, mesh, tex, false, lightCoords,
                overlay));
        emissive.forEach((tex, mesh) -> submitMesh(poseStack,
                collector, mesh, tex, true,
                LightCoordsUtil.FULL_BRIGHT,
                OverlayTexture.NO_OVERLAY));
    }

    static void submitMesh(PoseStack poseStack,
                                   SubmitNodeCollector collector,
                                   Mesh mesh, Identifier tex,
                                   boolean emissive,
                                   int lightCoords, int overlay) {
        if (mesh.isEmpty()) return;
        float[] verts = mesh.verts();
        int[] colours = mesh.colours();
        collector.submitCustomGeometry(poseStack,
                emissive ? RenderTypes.eyes(tex)
                        : RenderTypes.entitySolid(tex),
                (pose, consumer) -> {
                    for (int i = 0, v = 0;
                         v < colours.length; v++) {
                        consumer.addVertex(pose, verts[i],
                                        verts[i + 1],
                                        verts[i + 2])
                                .setColor(colours[v])
                                .setUv(verts[i + 3],
                                        verts[i + 4])
                                .setOverlay(overlay)
                                .setLight(lightCoords)
                                .setNormal(pose, verts[i + 5],
                                        verts[i + 6],
                                        verts[i + 7]);
                        i += 8;
                    }
                });
    }

    private static ModelPart part(HumanoidModel<?> model,
                                  ArmourDef.Part part) {
        return switch (part) {
            case HEAD -> model.head;
            case BODY -> model.body;
            case RIGHT_ARM -> model.rightArm;
            case LEFT_ARM -> model.leftArm;
            case RIGHT_LEG -> model.rightLeg;
            case LEFT_LEG -> model.leftLeg;
        };
    }

    static final class Mesh {
        private float[] verts = new float[8 * 1024];
        private int[] colours = new int[1024];
        private int count;

        boolean isEmpty() {
            return count == 0;
        }

        float[] verts() {
            return java.util.Arrays.copyOf(verts, count * 8);
        }

        int[] colours() {
            return java.util.Arrays.copyOf(colours, count);
        }

        void vertex(Vector3f pos, float u, float v,
                    Vector3f normal, int colour) {
            if (count == colours.length) {
                verts = java.util.Arrays.copyOf(verts,
                        verts.length * 2);
                colours = java.util.Arrays.copyOf(colours,
                        colours.length * 2);
            }
            int i = count * 8;
            verts[i] = pos.x;
            verts[i + 1] = pos.y;
            verts[i + 2] = pos.z;
            verts[i + 3] = u;
            verts[i + 4] = v;
            verts[i + 5] = normal.x;
            verts[i + 6] = normal.y;
            verts[i + 7] = normal.z;
            colours[count] = colour;
            count++;
        }
    }

    private static final int[][] FACES = {
            {0, 2, 3, 1}, {4, 5, 7, 6}, {0, 4, 6, 2},
            {1, 3, 7, 5}, {0, 1, 5, 4}, {2, 6, 7, 3}};
    private static final float[][] FACE_NORMALS = {
            {0, 0, -1}, {0, 0, 1}, {-1, 0, 0}, {1, 0, 0},
            {0, -1, 0}, {0, 1, 0}};
    private static final float[] FACE_SHADE = {
            0.82f, 0.68f, 0.62f, 0.62f, 1.0f, 0.5f};

    static void emit(ArmourDef.BoxDef box,
                             Matrix4f pose, Matrix3f normalMatrix,
                             Mesh mesh, float ageInTicks) {
        float cx = (box.x0() + box.x1()) / 2f;
        float cy = (box.y0() + box.y1()) / 2f;
        float cz = (box.z0() + box.z1()) / 2f;
        float animRotX = 0, animRotY = 0, animRotZ = 0;
        float offX = 0, offY = 0, offZ = 0;
        ArmourDef.Anim anim = box.anim();
        if (anim != null) {
            double seconds = ageInTicks / 20.0;
            double wave = Math.sin(2 * Math.PI
                    * (anim.speed() * seconds + anim.phase()));
            float amount = anim.type().equals("spin")
                    ? (float) (anim.speed() * seconds
                            + anim.phase() * 360.0)
                    : (float) (wave * anim.amplitude());
            switch (anim.type()) {
                case "bob" -> {
                    if (anim.axis().equals("x")) offX = amount;
                    else if (anim.axis().equals("z")) {
                        offZ = amount;
                    } else offY = amount;
                }
                case "sway", "spin" -> {
                    if (anim.axis().equals("x")) {
                        animRotX = amount;
                    } else if (anim.axis().equals("z")) {
                        animRotZ = amount;
                    } else animRotY = amount;
                }
                default -> {
                }
            }
        }
        Quaternionf rotation = new Quaternionf().rotationZYX(
                (float) Math.toRadians(box.rotZ() + animRotZ),
                (float) Math.toRadians(box.rotY() + animRotY),
                (float) Math.toRadians(box.rotX() + animRotX));
        Vector3f[] corners = new Vector3f[8];
        for (int i = 0; i < 8; i++) {
            float x = (i & 1) == 0 ? box.x0() : box.x1();
            float y = (i & 2) == 0 ? box.y0() : box.y1();
            float z = (i & 4) == 0 ? box.z0() : box.z1();
            Vector3f local = new Vector3f(x - cx, y - cy,
                    z - cz).rotate(rotation)
                    .add(cx + offX, cy + offY, cz + offZ)
                    .mul(1f / 16f);
            corners[i] = pose.transformPosition(local,
                    new Vector3f());
        }
        float[] uv = box.uv();
        float[][] faceUv = {
                {uv[0], uv[3]}, {uv[2], uv[3]},
                {uv[2], uv[1]}, {uv[0], uv[1]}};
        for (int face = 0; face < 6; face++) {
            Vector3f normal = new Vector3f(
                    FACE_NORMALS[face][0],
                    FACE_NORMALS[face][1],
                    FACE_NORMALS[face][2]).rotate(rotation);
            normalMatrix.transform(normal).normalize();
            int colour = box.emissive() ? box.colour()
                    : 0xFF000000 | shade(box.colour(),
                            FACE_SHADE[face]);
            for (int v = 0; v < 4; v++) {
                mesh.vertex(corners[FACES[face][v]],
                        faceUv[v][0], faceUv[v][1], normal,
                        colour);
            }
        }
    }

    private static int shade(int argb, float factor) {
        int r = Math.min(255, (int) (((argb >> 16) & 0xFF)
                * factor));
        int g = Math.min(255, (int) (((argb >> 8) & 0xFF)
                * factor));
        int b = Math.min(255, (int) ((argb & 0xFF) * factor));
        return (r << 16) | (g << 8) | b;
    }
}
