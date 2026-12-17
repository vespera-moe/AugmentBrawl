package moe.vespera.augmentbrawl;

import moe.vespera.augmentbrawl.ArrowVisuals.Frame;
import moe.vespera.augmentbrawl.ArrowVisuals.Packet;
import moe.vespera.augmentbrawl.core.Vec;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Set;
import java.util.UUID;

/**
 * Paper 1.21.11's Mojang-mapped packets. Keep these lookups isolated from gameplay. Bukkit has no
 * packet-only projectile API. Allocating IDs through the server avoids collisions with real
 * entities without spawning or ticking a projectile in the world.
 */
final class ArrowPackets implements ArrowVisuals.Transport {
    private static final String GAME = "net.minecraft.network.protocol.game.";
    private final Method allocate, handle, send;
    private final Field connection;
    private final Constructor<?> vector, add, state, teleport, destroy;
    private final Object arrow;

    ArrowPackets() throws ReflectiveOperationException {
        Class<?> entity = Class.forName("net.minecraft.world.entity.Entity");
        Class<?> type = Class.forName("net.minecraft.world.entity.EntityType");
        Class<?> vec = Class.forName("net.minecraft.world.phys.Vec3");
        Class<?> pose = Class.forName("net.minecraft.world.entity.PositionMoveRotation");
        Class<?> packet = Class.forName("net.minecraft.network.protocol.Packet");
        allocate = entity.getMethod("nextEntityId");
        arrow = type.getField("ARROW").get(null);
        vector = vec.getConstructor(double.class, double.class, double.class);
        add =
                Class.forName(GAME + "ClientboundAddEntityPacket")
                        .getConstructor(
                                int.class,
                                UUID.class,
                                double.class,
                                double.class,
                                double.class,
                                float.class,
                                float.class,
                                type,
                                int.class,
                                vec,
                                double.class);
        state = pose.getConstructor(vec, vec, float.class, float.class);
        teleport =
                Class.forName(GAME + "ClientboundTeleportEntityPacket")
                        .getConstructor(int.class, pose, Set.class, boolean.class);
        destroy =
                Class.forName(GAME + "ClientboundRemoveEntitiesPacket").getConstructor(int[].class);
        handle = Class.forName("org.bukkit.craftbukkit.entity.CraftPlayer").getMethod("getHandle");
        connection = handle.getReturnType().getField("connection");
        send = connection.getType().getMethod("send", packet);
    }

    private Object vector(Vec v) throws ReflectiveOperationException {
        return vector.newInstance(v.x(), v.y(), v.z());
    }

    private Packet deliver(Object packet) {
        return p -> send.invoke(connection.get(handle.invoke(p)), packet);
    }

    @Override
    public int nextId() throws ReflectiveOperationException {
        return (int) allocate.invoke(null);
    }

    @Override
    public Packet spawn(int id, UUID uuid, int owner, Frame frame)
            throws ReflectiveOperationException {
        Vec at = frame.position();
        // AddEntity takes pitch before yaw. PositionMoveRotation uses the opposite order.
        return deliver(
                add.newInstance(
                        id,
                        uuid,
                        at.x(),
                        at.y(),
                        at.z(),
                        frame.pitch(),
                        frame.yaw(),
                        arrow,
                        owner,
                        vector(frame.motion()),
                        (double) frame.yaw()));
    }

    @Override
    public Packet move(int id, Frame frame) throws ReflectiveOperationException {
        // Absolute changes replace client velocity as well as position on turns and pauses.
        Object pose =
                state.newInstance(
                        vector(frame.position()),
                        vector(frame.motion()),
                        frame.yaw(),
                        frame.pitch());
        return deliver(teleport.newInstance(id, pose, Set.of(), false));
    }

    @Override
    public Packet remove(int id) throws ReflectiveOperationException {
        return deliver(destroy.newInstance(new int[] {id}));
    }
}
