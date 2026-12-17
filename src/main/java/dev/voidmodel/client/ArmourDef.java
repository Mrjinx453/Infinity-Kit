package dev.voidmodel.client;

import net.minecraft.resources.Identifier;

import java.util.List;
import java.util.Map;

/**
 * One parsed VMF armour definition from a resource pack:
 * assets/&lt;namespace&gt;/voidmodel/armour/&lt;name&gt;.json
 * See PACK-FORMAT.md. All coordinates are model pixels in
 * part-local space (front = -Z, y down), matching vanilla
 * player-model part origins.
 */
public record ArmourDef(
        Identifier id,
        Map<String, String> items,
        Identifier texture,
        Identifier emissiveTexture,
        List<Identifier> textureVariants,
        List<BoxDef> boxes,
        int priority,
        String nameContains,
        List<Identifier> textureFrames,
        int frameTimeTicks,
        int blinkPeriodTicks,
        double blinkDuty) {

    public enum Part {
        HEAD, BODY, RIGHT_ARM, LEFT_ARM, RIGHT_LEG, LEFT_LEG;

        public static Part parse(String name) {
            return switch (name.toLowerCase()) {
                case "head" -> HEAD;
                case "body" -> BODY;
                case "right_arm" -> RIGHT_ARM;
                case "left_arm" -> LEFT_ARM;
                case "right_leg" -> RIGHT_LEG;
                case "left_leg" -> LEFT_LEG;
                default -> null;
            };
        }
    }

    /** Slot names used in the "items" map, head to feet. */
    public static final List<String> SLOTS =
            List.of("helmet", "chestplate", "leggings", "boots");

    /**
     * One box. {@code slot} is which worn piece it belongs
     * to; {@code colour} is an ARGB tint over the texture;
     * {@code uv} is [u0,v0,u1,v1] in 0..1 texture space.
     */
    public record BoxDef(String slot, Part part,
                         float x0, float y0, float z0,
                         float x1, float y1, float z1,
                         int colour, boolean emissive,
                         float rotX, float rotY, float rotZ,
                         float[] uv, Anim anim) {
    }

    /**
     * Optional per-box animation (VMF core): type is
     * "bob" (translate), "sway" (rotate) or "spin"
     * (continuous rotate); axis "x"/"y"/"z"; speed in
     * cycles per second (spin: degrees per second);
     * amplitude in pixels (bob) or degrees (sway);
     * phase in cycles. Evaluated from entity age, so it
     * is deterministic and needs no packets.
     */
    public record Anim(String type, String axis, float speed,
                       float amplitude, float phase) {
    }
}
