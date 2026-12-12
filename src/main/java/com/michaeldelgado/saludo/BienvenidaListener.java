package com.michaeldelgado.saludo;

import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

/** Cambia el mensaje de entrada por uno configurable. */
public final class BienvenidaListener implements Listener {

    private final SaludoPlugin plugin;

    public BienvenidaListener(SaludoPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void alEntrar(PlayerJoinEvent event) {
        if (!plugin.getConfig().getBoolean("bienvenida.activada", true)) {
            return;
        }

        Player jugador = event.getPlayer();
        String ruta = jugador.hasPlayedBefore() ? "bienvenida.mensaje" : "bienvenida.primera-vez";

        event.joinMessage(plugin.mensaje(ruta, Placeholder.unparsed("jugador", jugador.getName())));
    }
}
