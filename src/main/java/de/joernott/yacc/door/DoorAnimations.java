package de.joernott.yacc.door;

import de.joernott.yacc.blockentity.DoorBlockEntity;
import de.joernott.yacc.platform.Platform;
import java.util.ArrayList;
import java.util.List;

/**
 * The door blocks that swing on the client (task 11.4). While a block swings, its static model is hidden and the
 * block entity renderer draws it; when the swing ends, the model is built again. Called on the client only.
 */
public final class DoorAnimations {
    private static final List<DoorBlockEntity> SWINGING = new ArrayList<>();

    private DoorAnimations() {}

    /** A block started to swing: rebuild its model (hidden) now and again when the swing ends. */
    public static synchronized void started(DoorBlockEntity entity) {
        if (!SWINGING.contains(entity)) {
            SWINGING.add(entity);
        }
    }

    /** Called every client tick: shows the static models of the blocks whose swing has ended. */
    public static synchronized void tick() {
        if (SWINGING.isEmpty()) {
            return;
        }
        List<DoorBlockEntity> ended = new ArrayList<>();
        for (DoorBlockEntity entity : SWINGING) {
            if (entity.isRemoved() || !entity.swinging()) {
                ended.add(entity);
            }
        }
        SWINGING.removeAll(ended);
        for (DoorBlockEntity entity : ended) {
            if (!entity.isRemoved()) {
                Platform.INSTANCE.refreshModel(entity);
            }
        }
    }
}
