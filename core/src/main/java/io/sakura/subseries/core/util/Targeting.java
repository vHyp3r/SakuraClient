package io.sakura.subseries.core.util;

import io.sakura.subseries.core.platform.ClientBridge;
import io.sakura.subseries.core.platform.EntityRef;
import io.sakura.subseries.core.platform.Rotation;

import java.util.Optional;

/** Shared target picking for every combat module in every subseries. */
public final class Targeting {
    private Targeting() {
    }

    /** Closest entity inside the given range and field of view, with line of sight. */
    public static Optional<EntityRef> best(ClientBridge bridge, double range, double fovDegrees) {
        double bestAngle = Double.MAX_VALUE;
        EntityRef best = null;
        var eye = bridge.eyePosition();
        for (EntityRef e : bridge.entities(range)) {
            if (!e.alive()) {
                continue;
            }
            double angle = angleTo(bridge, e);
            if (angle > fovDegrees / 2.0) {
                continue;
            }
            if (!bridge.lineOfSight(eye, e)) {
                continue;
            }
            if (angle < bestAngle) {
                bestAngle = angle;
                best = e;
            }
        }
        return Optional.ofNullable(best);
    }

    /** Closest alive entity inside the range, ignoring where the player looks. */
    public static Optional<EntityRef> closest(ClientBridge bridge, double range) {
        EntityRef best = null;
        double bestDistance = Double.MAX_VALUE;
        for (EntityRef e : bridge.entities(range)) {
            if (!e.alive()) {
                continue;
            }
            double d = e.position().distance(bridge.position());
            if (d < bestDistance) {
                bestDistance = d;
                best = e;
            }
        }
        return Optional.ofNullable(best);
    }

    /** Rotation that points at the body centre of an entity. */
    public static Rotation rotationTo(ClientBridge bridge, EntityRef target) {
        var eye = bridge.eyePosition();
        var point = target.center();
        return new Rotation(eye.yawTo(point), eye.pitchTo(point)).wrapped();
    }

    /** Angle in degrees between the current look direction and the entity. */
    public static double angleTo(ClientBridge bridge, EntityRef target) {
        return bridge.rotation().angleTo(rotationTo(bridge, target));
    }

    /** True when the crosshair sits on the entity, with some slack in degrees. */
    public static boolean isLookingAt(ClientBridge bridge, EntityRef target, double slack) {
        return angleTo(bridge, target) <= Math.max(0.25, slack);
    }
}
