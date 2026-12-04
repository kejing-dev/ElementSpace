package com.example.elementspace.p7c3a91e4.ui.common;

import com.pico.spatial.core.ecs.Entity;
import com.pico.spatial.core.ecs.resource.Resource;

/**
 * Whether an entity or a resource is still alive. The SDK (6.1.9) has isValid() on both, public in the
 * class file but not visible from Kotlin, so it is called from Java. Used before something made on a
 * build thread is handed to an entity or material that may have been destroyed meanwhile (v1.29.0).
 */
public final class SdkState {
    private SdkState() {}

    public static boolean alive(Entity entity) {
        try {
            return entity.isValid();
        } catch (RuntimeException e) {
            return false;
        }
    }

    public static boolean alive(Resource resource) {
        try {
            return resource.isValid();
        } catch (RuntimeException e) {
            return false;
        }
    }
}
