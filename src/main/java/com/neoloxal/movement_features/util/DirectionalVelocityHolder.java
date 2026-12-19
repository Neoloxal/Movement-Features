package com.neoloxal.movement_features.util;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.phys.Vec3;

public record DirectionalVelocityHolder(double velocity, float yaw, float pitch, double damp) {
    public static final Codec<DirectionalVelocityHolder> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.DOUBLE.fieldOf("velocity").forGetter(DirectionalVelocityHolder::velocity),
            Codec.FLOAT.fieldOf("yaw").forGetter(DirectionalVelocityHolder::yaw),
            Codec.FLOAT.fieldOf("pitch").forGetter(DirectionalVelocityHolder::pitch),
            Codec.DOUBLE.fieldOf("damp").forGetter(DirectionalVelocityHolder::damp)
            ).apply(instance, DirectionalVelocityHolder::new)
    );

    public static final StreamCodec<ByteBuf, DirectionalVelocityHolder> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.DOUBLE, DirectionalVelocityHolder::velocity,
            ByteBufCodecs.FLOAT, DirectionalVelocityHolder::yaw,
            ByteBufCodecs.FLOAT, DirectionalVelocityHolder::pitch,
            ByteBufCodecs.DOUBLE, DirectionalVelocityHolder::damp,
            DirectionalVelocityHolder::new
    );

    public static final DirectionalVelocityHolder NONE = new DirectionalVelocityHolder(0, 0, 0, 0);

    public DirectionalVelocityHolder tick() {
        double newVelocity = velocity * damp;
        newVelocity = (double) Math.round(newVelocity * 10000) / 10000;
        return new DirectionalVelocityHolder(Math.max(0, newVelocity), yaw, pitch, damp);
    }

    public Vec3 getVec3() {
        return Vec3.directionFromRotation(pitch, yaw).scale(velocity);
    }
}
