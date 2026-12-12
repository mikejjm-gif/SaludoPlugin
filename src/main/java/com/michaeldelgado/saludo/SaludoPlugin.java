package com.michaeldelgado.saludo;

import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * Punto de entrada del plugin: carga la configuración, registra el listener
 * de bienvenida y el comando /hola.
 */
public final class SaludoPlugin extends JavaPlugin {

    private final MiniMessage miniMessage = MiniMessage.miniMessage();

    @Override
    public void onEnable() {
        saveDefaultConfig();

        getServer().getPluginManager().registerEvents(new BienvenidaListener(this), this);

        SaludoCommand comando = new SaludoCommand(this);
        getLifecycleManager().registerEventHandler(LifecycleEvents.COMMANDS, event ->
                event.registrar().register(comando.construir(), "Saluda a otro jugador"));

        getLogger().info("SaludoPlugin activado.");
    }

    /** Lee un mensaje de config.yml y lo convierte en texto con formato. */
    public Component mensaje(String ruta, TagResolver... marcadores) {
        String texto = getConfig().getString(ruta, "<red>Falta el mensaje: " + ruta + "</red>");
        return miniMessage.deserialize(texto, marcadores);
    }
}
