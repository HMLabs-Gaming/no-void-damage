package de.hmlabs.novoiddamage;

import de.hmlabs.novoiddamage.command.NoVoidDamageCommand;
import de.hmlabs.novoiddamage.config.NoVoidDamageConfig;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.player.Player;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;

@Mod("no_void_damage")
public final class NoVoidDamage {
    public NoVoidDamage() {
        NeoForge.EVENT_BUS.addListener((ServerStartingEvent event) -> NoVoidDamageConfig.load(event.getServer()));
        NeoForge.EVENT_BUS.addListener((RegisterCommandsEvent event) -> NoVoidDamageCommand.register(event.getDispatcher()));
        NeoForge.EVENT_BUS.addListener(this::onDamage);
    }

    private void onDamage(LivingIncomingDamageEvent event) {
        if (event.getEntity() instanceof Player
                && event.getSource().is(DamageTypes.FELL_OUT_OF_WORLD)
                && NoVoidDamageConfig.isEnabled()) {
            event.setCanceled(true);
        }
    }
}
