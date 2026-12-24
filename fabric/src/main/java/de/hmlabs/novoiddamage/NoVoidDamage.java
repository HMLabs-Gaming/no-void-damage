package de.hmlabs.novoiddamage;

import de.hmlabs.novoiddamage.command.NoVoidDamageCommand;
import de.hmlabs.novoiddamage.config.NoVoidDamageConfig;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.player.Player;

public final class NoVoidDamage implements ModInitializer {
    public static final String MOD_ID = "no_void_damage";

    @Override
    public void onInitialize() {
        ServerLifecycleEvents.SERVER_STARTING.register(NoVoidDamageConfig::load);
        ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, source, amount) ->
                !(entity instanceof Player
                        && NoVoidDamageConfig.isEnabled()
                        && source.is(DamageTypes.FELL_OUT_OF_WORLD)));

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
                NoVoidDamageCommand.register(dispatcher));
    }
}
