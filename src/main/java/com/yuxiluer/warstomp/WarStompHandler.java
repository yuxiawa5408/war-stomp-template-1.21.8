package com.yuxiluer.warstomp;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.block.BlockState;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.boss.BossBar;
import net.minecraft.entity.boss.ServerBossBar;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * @author 雨汐Lur
 */
public final class WarStompHandler {
    private static final Map<UUID, Double> MAX_Y = new HashMap<>();
    private static final Set<UUID> WAS_ON_GROUND = new HashSet<>();
    private static final Map<UUID, Long> CHARGE_START = new HashMap<>();
    private static final Set<UUID> CHARGED_JUMP = new HashSet<>();
    private static final Set<UUID> CHARGED_AIRBORNE = new HashSet<>();
    private static final Map<UUID, ServerBossBar> CHARGE_BARS = new HashMap<>();

    private WarStompHandler() {
    }

    public static void init() {
        ServerTickEvents.END_SERVER_TICK.register(WarStompHandler::tick);
    }

    private static void tick(MinecraftServer server) {
        WarStompConfig config = WarStompConfig.get();

        for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
            UUID id = player.getUuid();

            if (player.isDead()) {
                hideChargeBar(id);
                CHARGE_START.remove(id);
                CHARGED_JUMP.remove(id);
                CHARGED_AIRBORNE.remove(id);
                continue;
            }

            if (!hasWarStomp(player)) {
                hideChargeBar(id);
                MAX_Y.remove(id);
                WAS_ON_GROUND.remove(id);
                CHARGE_START.remove(id);
                CHARGED_JUMP.remove(id);
                CHARGED_AIRBORNE.remove(id);
                continue;
            }

            ServerWorld world = player.getWorld();
            boolean onGround = player.isOnGround();
            boolean wasOnGround = WAS_ON_GROUND.contains(id);

            // ===== 蓄力 =====
            if (onGround && player.isSneaking()) {
                long start = CHARGE_START.computeIfAbsent(id, k -> world.getTime());
                long ticks = world.getTime() - start;

                updateChargeBar(player, ticks, config);
            } else {
                Long start = CHARGE_START.remove(id);

                if (start != null) {
                    long ticks = world.getTime() - start;
                    hideChargeBar(id);

                    if (onGround && ticks >= config.minChargeTicks) {
                        launch(player, ticks, config);
                    }
                }
            }

            // ===== 下落 / 落地 =====
            if (!onGround) {
                MAX_Y.merge(id, player.getY(), Math::max);

                if (CHARGED_JUMP.contains(id)) {
                    CHARGED_AIRBORNE.add(id);
                }

                player.fallDistance = 0.0F;
            } else {
                double maxY = MAX_Y.getOrDefault(id, player.getY());
                double drop = maxY - player.getY();

                boolean chargedLanding =
                        CHARGED_JUMP.contains(id) && CHARGED_AIRBORNE.contains(id);

                if (drop >= config.minFall) {
                    if (chargedLanding || (!wasOnGround && player.isSneaking())) {
                        double radius = Math.min(
                                config.baseRadius + drop * config.radiusPerBlock,
                                config.maxRadius
                        );

                        float damage = (float) Math.min(
                                config.baseDamage + drop * config.damagePerBlock,
                                config.maxDamage
                        );

                        double knockback = Math.min(
                                config.baseKnockback + drop * config.knockbackPerBlock,
                                config.maxKnockback
                        );

                        explodeAt(
                                player,
                                player.getPos().add(0.0, 0.5, 0.0),
                                radius,
                                damage,
                                knockback
                        );
                    }
                }

                MAX_Y.remove(id);

                if (CHARGED_AIRBORNE.contains(id)) {
                    CHARGED_JUMP.remove(id);
                    CHARGED_AIRBORNE.remove(id);
                }

                player.fallDistance = 0.0F;
            }

            if (onGround) {
                WAS_ON_GROUND.add(id);
            } else {
                WAS_ON_GROUND.remove(id);
            }
        }
    }

    private static void updateChargeBar(
            ServerPlayerEntity player,
            long ticks,
            WarStompConfig config
    ) {
        UUID id = player.getUuid();

        double barRatio = Math.min(
                1.0,
                ticks / (double) Math.max(1, config.chargeBarTicks)
        );

        int maxSeconds = Math.max(1, config.maxChargeTicks / 20);
        int seconds = Math.min(maxSeconds, (int) (ticks / 20));

        ServerBossBar bar = CHARGE_BARS.computeIfAbsent(id, k -> {
            ServerBossBar newBar = new ServerBossBar(
                    Text.literal("战争践踏蓄力"),
                    BossBar.Color.GREEN,
                    BossBar.Style.NOTCHED_10
            );
            newBar.addPlayer(player);
            return newBar;
        });

        bar.setVisible(true);
        bar.setPercent((float) barRatio);
        bar.setName(Text.literal("蓄力 " + seconds + "s / " + maxSeconds + "s"));
    }

    private static void hideChargeBar(UUID id) {
        ServerBossBar bar = CHARGE_BARS.remove(id);

        if (bar != null) {
            bar.setVisible(false);
            bar.clearPlayers();
        }
    }

    private static void launch(
            ServerPlayerEntity player,
            long ticks,
            WarStompConfig config
    ) {
        double chargeRatio = Math.min(
                1.0,
                ticks / (double) Math.max(1, config.maxChargeTicks)
        );

        double jump = config.jumpBase + chargeRatio * config.jumpPerCharge;

        Vec3d velocity = player.getVelocity();
        player.setVelocity(velocity.x, jump, velocity.z);
        player.velocityModified = true;

        CHARGED_JUMP.add(player.getUuid());
        CHARGED_AIRBORNE.remove(player.getUuid());

        explodeAt(
                player,
                player.getPos().add(0.0, 0.5, 0.0),
                Math.max(0.1, config.takeoffRadius),
                (float) Math.max(0.0, config.takeoffDamage),
                Math.max(0.0, config.takeoffKnockback)
        );
    }

    private static boolean hasWarStomp(ServerPlayerEntity player) {
        var stack = player.getEquippedStack(EquipmentSlot.FEET);

        if (stack.isEmpty()) {
            return false;
        }

        Registry<Enchantment> registry =
                player.getWorld().getRegistryManager().getOrThrow(RegistryKeys.ENCHANTMENT);

        RegistryEntry<Enchantment> entry =
                registry.getEntry(Identifier.of(WarStomp.MOD_ID, "war_stomp")).orElse(null);

        return entry != null && EnchantmentHelper.getLevel(entry, stack) > 0;
    }

    private static void explodeAt(
            ServerPlayerEntity player,
            Vec3d center,
            double radius,
            float damage,
            double knockback
    ) {
        ServerWorld world = player.getWorld();

        radius = Math.max(0.1, radius);
        double verticalRadius = radius * 0.7;

        BlockPos min = BlockPos.ofFloored(
                center.x - radius,
                center.y - verticalRadius,
                center.z - radius
        );

        BlockPos max = BlockPos.ofFloored(
                center.x + radius,
                center.y + verticalRadius,
                center.z + radius
        );

        for (BlockPos pos : BlockPos.iterate(min, max)) {
            double dx = pos.getX() + 0.5 - center.x;
            double dy = pos.getY() + 0.5 - center.y;
            double dz = pos.getZ() + 0.5 - center.z;

            double norm =
                    (dx * dx + dz * dz) / (radius * radius)
                            + (dy * dy) / (verticalRadius * verticalRadius);

            if (norm > 1.0) {
                continue;
            }

            if (norm > 0.8 && player.getRandom().nextFloat() < 0.35F) {
                continue;
            }

            BlockState state = world.getBlockState(pos);

            if (state.isAir()) {
                continue;
            }

            if (!state.getFluidState().isEmpty()) {
                continue;
            }

            if (state.getHardness(world, pos) < 0.0F) {
                continue;
            }

            world.breakBlock(pos, true, player);
        }

        Box box = new Box(
                center.x - radius, center.y - radius, center.z - radius,
                center.x + radius, center.y + radius, center.z + radius
        );

        for (Entity entity : world.getOtherEntities(player, box)) {
            double distance = entity.getPos().distanceTo(center);

            if (distance > radius) {
                continue;
            }

            double falloff = 1.0 - distance / radius;

            if (entity instanceof LivingEntity living && living != player) {
                living.damage(
                        world,
                        world.getDamageSources().explosion(player, player),
                        damage * (float) falloff
                );
            }

            Vec3d push = entity.getPos().subtract(center);

            if (push.lengthSquared() < 0.01) {
                push = new Vec3d(0.0, 1.0, 0.0);
            }

            push = push.normalize().multiply(knockback * falloff);
            entity.addVelocity(push.x, Math.max(0.4, push.y + 0.6), push.z);
            entity.velocityModified = true;
        }

        player.playSoundToPlayer(
                SoundEvents.ENTITY_GENERIC_EXPLODE.value(),
                SoundCategory.PLAYERS,
                4.0F,
                0.8F
        );

        world.spawnParticles(
                ParticleTypes.EXPLOSION,
                center.x, center.y + 0.2, center.z,
                1, 0.0, 0.0, 0.0, 0.0
        );

        world.spawnParticles(
                ParticleTypes.CLOUD,
                center.x, center.y + 0.2, center.z,
                40, radius * 0.4, 0.2, radius * 0.4, 0.05
        );
    }
}
