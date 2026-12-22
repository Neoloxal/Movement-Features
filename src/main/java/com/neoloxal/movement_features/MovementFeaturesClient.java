package com.neoloxal.movement_features;

import com.neoloxal.movement_features.client.CapeAttachmentModifier;
import com.neoloxal.movement_features.keymapping.MFKeyMappings;
import com.neoloxal.movement_features.listener.MFClientGameEvents;
import com.neoloxal.movement_features.listener.MFClientModEvents;
import com.neoloxal.movement_features.util.ClientHelper;
import com.neoloxal.movement_features.world.entity.movement_state.ClientPlayerMovementStateMachine;
import com.neoloxal.movement_features.world.entity.movement_state.PlayerMovementStateMachine;
import com.zigythebird.playeranim.animation.PlayerAnimationController;
import com.zigythebird.playeranim.api.PlayerAnimationFactory;
import com.zigythebird.playeranimcore.enums.PlayState;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.common.NeoForge;

@Mod(value = MovementFeatures.MODID, dist = Dist.CLIENT)
public class MovementFeaturesClient {
    public static final ResourceLocation ANIMATION_LAYER_ID = ResourceLocation.fromNamespaceAndPath(MovementFeatures.MODID, "movement_animations");

    public MovementFeaturesClient(IEventBus modEventBus, ModContainer modContainer) {
        modEventBus.register(MFClientModEvents.class);
        NeoForge.EVENT_BUS.register(MFClientGameEvents.class);
        MFKeyMappings.register();

        modContainer.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);

        PlayerAnimationFactory.ANIMATION_DATA_FACTORY.registerFactory(ANIMATION_LAYER_ID, 1501,
                player -> new PlayerAnimationController(player,
                        (animationController, animationData, animationSetter) -> PlayState.STOP).addModifierLast(new CapeAttachmentModifier()));

        ClientHelper.registerClientStateMachine(PlayerMovementStateMachine.VANILLA, ClientPlayerMovementStateMachine.VANILLA);
        ClientHelper.registerClientStateMachine(PlayerMovementStateMachine.CRAWL, ClientPlayerMovementStateMachine.CRAWL);
        ClientHelper.registerClientStateMachine(PlayerMovementStateMachine.DIVE, ClientPlayerMovementStateMachine.DIVE);
        ClientHelper.registerClientStateMachine(PlayerMovementStateMachine.SLIDE, ClientPlayerMovementStateMachine.SLIDE);
        ClientHelper.registerClientStateMachine(PlayerMovementStateMachine.ROLL, ClientPlayerMovementStateMachine.ROLL);
        ClientHelper.registerClientStateMachine(PlayerMovementStateMachine.DODGE_LEFT, ClientPlayerMovementStateMachine.DODGE_LEFT);
        ClientHelper.registerClientStateMachine(PlayerMovementStateMachine.DODGE_RIGHT, ClientPlayerMovementStateMachine.DODGE_RIGHT);
        ClientHelper.registerClientStateMachine(PlayerMovementStateMachine.BULLET_TIME, ClientPlayerMovementStateMachine.BULLET_TIME);
    }
}
