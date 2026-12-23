package net.alkanphel.kryptonite.power.ability;

import net.alkanphel.kryptonite.KryptoniteConfig;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;
import java.util.List;

public class ScareMobsGoal extends Goal {

    private final PathfinderMob target;
    private @Nullable LivingEntity source;
    private @Nullable Path fleePath;
    private double walkSpeed;
    private double sprintSpeed;
    private double sprintDistance;

    public ScareMobsGoal(PathfinderMob target) {
        this.target = target;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        this.source = this.findSource();
        if (this.source == null) return false;

        Vec3 away = DefaultRandomPos.getPosAway(this.target, 16, 7, this.source.position());
        if (away == null || this.source.distanceToSqr(away.x, away.y, away.z) < this.source.distanceToSqr(this.target)) return false;

        this.fleePath = this.target.getNavigation().createPath(away.x, away.y, away.z, 0);
        return this.fleePath != null;
    }

    @Override
    public boolean canContinueToUse() {
        return this.source != null && this.source.isAlive() && !this.target.getNavigation().isDone();
    }

    @Override
    public void start() {
        this.target.getNavigation().moveTo(this.fleePath, this.walkSpeed);
    }

    @Override
    public void tick() {
        if (this.source != null && this.target.distanceToSqr(this.source) < this.sprintDistance * this.sprintDistance) {
            this.target.getNavigation().setSpeedModifier(this.sprintSpeed);
        } else {
            this.target.getNavigation().setSpeedModifier(this.walkSpeed);
        }
    }

    @Override
    public void stop() {
        this.source = null;
        this.fleePath = null;
    }

    private @Nullable LivingEntity findSource() {
        AABB area = this.target.getBoundingBox().inflate(KryptoniteConfig.Server.SCARE_MOBS_SEARCH_RADIUS.get());
        List<LivingEntity> entities = this.target.level().getEntitiesOfClass(LivingEntity.class, area, entity -> entity != this.target && entity.isAlive());

        LivingEntity nearest = null;
        double nearestDistance = Double.MAX_VALUE;

        for (LivingEntity entity : entities) {
            double distance = entity.distanceToSqr(this.target);
            if (distance >= nearestDistance) continue;

            double walkSpeed = ScareMobsAbility.getScareWalkSpeed(entity, this.target);
            if (walkSpeed <= 0.0) continue;

            nearest = entity;
            nearestDistance = distance;
            this.walkSpeed = walkSpeed;
            this.sprintSpeed = ScareMobsAbility.getScareSprintSpeed(entity, this.target);
            this.sprintDistance = ScareMobsAbility.getScareSprintDistance(entity, this.target);
        }

        return nearest;
    }

}