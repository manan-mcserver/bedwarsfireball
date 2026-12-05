package com.bedwarsfireball;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.hurtingprojectile.LargeFireball;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class BedwarsFireballEntity extends LargeFireball {

    // Yahan se launch tune karo
    private static final double RADIUS = 4.0;
    private static final double STRENGTH = 1.95;
    private static final double UPWARD_BOOST = 0.6;
    private static final double FORWARD_BOOST = 0.9;

    public BedwarsFireballEntity(Level level, LivingEntity owner, Vec3 movement, int power) {
        super(level, owner, movement, power);
    }

    @Override
    protected void onHit(HitResult hitResult) {
        if (this.level() instanceof ServerLevel server) {
            Vec3 center = hitResult.getLocation();
            Vec3 flight = this.getDeltaMovement();
            Vec3 forward = new Vec3(flight.x, 0, flight.z);
            forward = forward.lengthSqr() > 0.0001 ? forward.normalize() : Vec3.ZERO;

            for (LivingEntity target : server.getEntitiesOfClass(
                    LivingEntity.class, this.getBoundingBox().inflate(RADIUS))) {

                Vec3 offset = target.position()
                    .add(0, target.getBbHeight() / 2, 0)
                    .subtract(center);
                double dist = offset.length();
                if (dist > RADIUS) continue;

                double falloff = 1.0 - dist / RADIUS;
                Vec3 dir = dist < 0.001 ? new Vec3(0, 1, 0) : offset.scale(1.0 / dist);
                Vec3 push = dir.scale(STRENGTH * falloff).add(0, UPWARD_BOOST * falloff, 0).add(forward.scale(FORWARD_BOOST * falloff));

                target.setDeltaMovement(push);
                target.hurtMarked = true;
                target.resetFallDistance();
            }

            server.sendParticles(ParticleTypes.EXPLOSION_EMITTER,
                center.x, center.y, center.z, 1, 0, 0, 0, 0);

            server.playSound(null, center.x, center.y, center.z, SoundEvents.GENERIC_EXPLODE, SoundSource.BLOCKS, 4.0f, 0.8f);
            server.playSound(null, center.x, center.y, center.z, SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 3.0f, 0.9f);
            this.discard();
        }
    }
}
