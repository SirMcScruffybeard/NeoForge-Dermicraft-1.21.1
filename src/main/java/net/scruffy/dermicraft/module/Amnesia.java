package net.scruffy.dermicraft.module;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;

/**
 * What the Amnesia Module does to a mob the host just hit: the mob forgets it was hit, so it does not retaliate. It clears the
 * "last hurt by" record, a target that is the host's attacker, anger at it and the brain memories of it. It deliberately leaves the
 * last-hurt-by-player data alone, so loot and experience credit are unaffected. A mob hunting someone else is untouched.
 *
 * <p>The attacker is whoever the host is responsible for hitting with: for Mr. Hunter its fake player, for a gadget its wielder, for
 * a suit its wearer.
 */
public final class Amnesia {

    private Amnesia() {}

    public static void forget(LivingEntity victim, LivingEntity attacker) {
        if (victim.getLastHurtByMob() == attacker) victim.setLastHurtByMob(null);

        if (victim instanceof NeutralMob neutral) {
            java.util.UUID angry = neutral.getPersistentAngerTarget();
            if (angry != null && angry.equals(attacker.getUUID())) neutral.stopBeingAngry();
        }

        if (victim instanceof Mob mob) {
            if (mob.getTarget() == attacker) mob.setTarget(null);
            if (mob.getNavigation().getTargetPos() != null && mob.getTarget() == null) mob.getNavigation().stop();
        }

        var brain = victim.getBrain();
        brain.eraseMemory(MemoryModuleType.ATTACK_TARGET);
        brain.eraseMemory(MemoryModuleType.ANGRY_AT);
        brain.eraseMemory(MemoryModuleType.HURT_BY);
        brain.eraseMemory(MemoryModuleType.HURT_BY_ENTITY);
    }
}
