package com.neoloxal.movement_features.listener;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.logging.LogUtils;
import com.neoloxal.movement_features.util.ClientHelper;
import com.neoloxal.movement_features.world.entity.movement_state.PlayerMovementStateMachine;
import com.neoloxal.movement_features.world.entity.attachment.MFDataAttachments;
import com.neoloxal.movement_features.world.entity.attribute.MFAttributes;
import com.neoloxal.movement_features.world.entity.movement_state.state.AbstractPlayerMovementState;
import com.neoloxal.movement_features.world.entity.movement_state.state.BulletTimeMovementState;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.entity.living.LivingEvent;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import org.slf4j.Logger;

public class MFGameEvents {
    private static final Logger LOGGER = LogUtils.getLogger();

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        AbstractPlayerMovementState movementState = MFDataAttachments.getMovementState(player);
        if (player.hasData(MFDataAttachments.STATE_TICKS.get())) {
            player.setData(MFDataAttachments.STATE_TICKS.get(), player.getData(MFDataAttachments.STATE_TICKS.get()) + 1);
        }

        if (player.level().isClientSide()) {
            if (player.onGround()) {
                player.setData(MFDataAttachments.JUMPS_LEFT, (int) player.getAttribute(MFAttributes.JUMPS).getValue());
            }
            ClientHelper.getClientStateMachine(movementState.getStateMachineState()).getMovementState().tick(player);

            if (player.hasData(MFDataAttachments.EXTRA_VELOCITY.get()) && player.getData(MFDataAttachments.EXTRA_VELOCITY.get()).velocity() > 0) {
                player.setData(MFDataAttachments.EXTRA_VELOCITY.get(), player.getData(MFDataAttachments.EXTRA_VELOCITY.get()).tick());
            }

            if (player.hasData(MFDataAttachments.SLIDE_BUFFER.get()) && player.getData(MFDataAttachments.SLIDE_BUFFER.get()) > 0) {
                player.setData(MFDataAttachments.SLIDE_BUFFER.get(), player.getData(MFDataAttachments.SLIDE_BUFFER.get()) - 1);
            }

            if (player.onGround() || player.isInLiquid()) {
                if (player.getData(MFDataAttachments.SLIDE_BUFFER) > 0 &&
                        movementState.getStateMachineState() == PlayerMovementStateMachine.DIVE) {
                    if (movementState.getStateMachineState() != PlayerMovementStateMachine.SLIDE) {
                        PlayerMovementStateMachine.ROLL.setAsMovementState(player, false);
                    }
                } else if (movementState.getExitType().exitFromLanding()) {
                    PlayerMovementStateMachine.VANILLA.setAsMovementState(player, false);
                }
                if (player.level().isClientSide()) {
                    if (player.getData(MFDataAttachments.FALL_FLYING_TIME.get()) > 0) {
                        player.setData(MFDataAttachments.FALL_FLYING_TIME.get(), 0);
                    }
                }
            }
        } else {
            movementState.tick(player);

            if (player.hasData(MFDataAttachments.INVULNERABILITY_TICKS.get()) && player.getData(MFDataAttachments.INVULNERABILITY_TICKS.get()) > 0) {
                player.setData(MFDataAttachments.INVULNERABILITY_TICKS.get(), player.getData(MFDataAttachments.INVULNERABILITY_TICKS.get()) - 1);
            }
        }
    }

    @SubscribeEvent
    public static void onPlayerLand(LivingFallEvent event) {
        LivingEntity entity = event.getEntity();
        if (entity instanceof Player player) {
            if (player instanceof ServerPlayer) {
                AbstractPlayerMovementState currentState = MFDataAttachments.getMovementState(entity);
                if (currentState.getStateMachineState() == PlayerMovementStateMachine.ROLL) {
                    event.setDamageMultiplier(0.25f);
                }
            } else {
                if (player.getData(MFDataAttachments.SLIDE_BUFFER) > 0 && event.getDistance() > 5) {
                    if (MFDataAttachments.getMovementStateMachine(player) != PlayerMovementStateMachine.SLIDE) {
                        PlayerMovementStateMachine.ROLL.setAsMovementState(player, false);
                    }
                }
            }
        }
    }

    @SubscribeEvent
    public static void onPlayerStartUsing(LivingEntityUseItemEvent.Start event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            if (!player.onGround() && event.getItem().is(Tags.Items.TOOLS_BOW)) {
                PlayerMovementStateMachine.BULLET_TIME.setAsMovementState(player, true);
            }
        }
    }

    @SubscribeEvent
    public static void onPlayerUsing(LivingEntityUseItemEvent.Tick event) {
        if (event.getEntity() instanceof Player player) {
            boolean flag  = MFDataAttachments.getMovementStateMachine(player) == PlayerMovementStateMachine.VANILLA;
            boolean flag1 = event.getItem().is(Tags.Items.TOOLS_BOW);
            if (event.getEntity() instanceof ServerPlayer serverPlayer) {
                boolean flag2 = serverPlayer.onGround();
                boolean flag3 = serverPlayer.getFoodData().getFoodLevel() <= 6 && serverPlayer.gameMode.isSurvival();
                if (!flag && flag1 && (flag2 || flag3)) {
                    PlayerMovementStateMachine.VANILLA.setAsMovementState(player, true);
                }
            }
            if (!flag && flag1) {
                boolean isSinglePlayer;
                if (player.level() instanceof ServerLevel serverLevel) {
                    isSinglePlayer = serverLevel.getServer().isSingleplayer();
                } else {
                    isSinglePlayer = ClientHelper.isSingleplayer();
                }
                if (isSinglePlayer) {
                    float timeScale = ((BulletTimeMovementState) PlayerMovementStateMachine.BULLET_TIME.getMovementState()).timeScale;
                    int extraTicks = Math.round(1f / timeScale) - 1;
                    event.setDuration(Math.max(1, event.getDuration() - extraTicks));
                }
            }
        }
    }

    @SubscribeEvent
    public static void onPlayerStopUsing(LivingEntityUseItemEvent.Stop event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            if (MFDataAttachments.getMovementStateMachine(player) == PlayerMovementStateMachine.BULLET_TIME) {
                PlayerMovementStateMachine.VANILLA.setAsMovementState(player, true);
            }
        }
    }

    @SubscribeEvent
    public static void onDamageTaken(LivingIncomingDamageEvent event) {
        if (event.getEntity().getData(MFDataAttachments.INVULNERABILITY_TICKS.get()) > 0) {
            event.setAmount(0);
        }
    }

    @SubscribeEvent
    public static void registerCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(
                Commands.literal("movement_features")
                        .then(Commands.literal("set_movement_state")
                                .requires(commandSourceStack -> commandSourceStack.hasPermission(Commands.LEVEL_ADMINS))
                                .then(Commands.argument("player", EntityArgument.player())
                                        .then(Commands.argument("state", StringArgumentType.word())
                                                .executes(context -> {
                                                    Player player = EntityArgument.getPlayer(context, "player");
                                                    try {
                                                        PlayerMovementStateMachine stateMachine = PlayerMovementStateMachine.valueOf(StringArgumentType.getString(context, "state"));
                                                        stateMachine.setAsMovementState(player, false);
                                                    } catch (IllegalArgumentException e) {
                                                        throw new SimpleCommandExceptionType(Component.translatable("commands.movement_features.not_movement_state")).create();
                                                    }
                                                    return Command.SINGLE_SUCCESS;
                                                })
                                        )
                                )
                        )
        );
    }
}
