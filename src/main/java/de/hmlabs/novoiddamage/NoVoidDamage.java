package de.hmlabs.novoiddamage;

import de.hmlabs.novoiddamage.command.NoVoidDamageCommand;
import de.hmlabs.novoiddamage.config.NoVoidDamageConfig;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.player.Player;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class NoVoidDamage implements ModInitializer {
    public static final String MOD_ID = "no_void_damage";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        ServerLifecycleEvents.SERVER_STARTING.register(NoVoidDamageConfig::load);
        ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, source, amount) ->
                !(entity instanceof Player
                        && NoVoidDamageConfig.isEnabled()
                        && source.is(DamageTypes.FELL_OUT_OF_WORLD)));

        NoVoidDamageCommand.register();
    }
}
