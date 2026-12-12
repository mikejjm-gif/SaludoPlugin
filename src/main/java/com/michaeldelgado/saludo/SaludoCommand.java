package com.michaeldelgado.saludo;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.tree.LiteralCommandNode;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import io.papermc.paper.command.brigadier.argument.ArgumentTypes;
import io.papermc.paper.command.brigadier.argument.resolvers.selector.PlayerSelectorArgumentResolver;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * /hola <jugador>  -> manda un saludo a otro jugador (con tiempo de espera).
 * /hola recargar   -> recarga config.yml (solo administradores).
 */
public final class SaludoCommand {

    private final SaludoPlugin plugin;
    private final Map<UUID, Long> ultimoUso = new HashMap<>();

    public SaludoCommand(SaludoPlugin plugin) {
        this.plugin = plugin;
    }

    public LiteralCommandNode<CommandSourceStack> construir() {
        return Commands.literal("hola")
                .requires(source -> source.getSender().hasPermission("saludo.usar"))
                .then(Commands.literal("recargar")
                        .requires(source -> source.getSender().hasPermission("saludo.admin"))
                        .executes(this::recargar))
                .then(Commands.argument("jugador", ArgumentTypes.player())
                        .requires(source -> source.getExecutor() instanceof Player)
                        .executes(this::saludar))
                .build();
    }

    private int recargar(CommandContext<CommandSourceStack> ctx) {
        plugin.reloadConfig();
        ctx.getSource().getSender().sendMessage(plugin.mensaje("recargado"));
        return Command.SINGLE_SUCCESS;
    }

    private int saludar(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        Player remitente = (Player) ctx.getSource().getExecutor();
        Player destinatario = ctx.getArgument("jugador", PlayerSelectorArgumentResolver.class)
                .resolve(ctx.getSource())
                .getFirst();

        if (remitente.equals(destinatario)) {
            remitente.sendMessage(plugin.mensaje("saludo.a-si-mismo"));
            return 0;
        }

        long esperaMs = plugin.getConfig().getLong("saludo.espera-segundos", 10) * 1000L;
        long ahora = System.currentTimeMillis();
        long restanteMs = ultimoUso.getOrDefault(remitente.getUniqueId(), 0L) + esperaMs - ahora;

        if (restanteMs > 0) {
            long segundos = (restanteMs + 999) / 1000;
            remitente.sendMessage(plugin.mensaje("saludo.en-espera",
                    Placeholder.unparsed("segundos", String.valueOf(segundos))));
            return 0;
        }

        ultimoUso.put(remitente.getUniqueId(), ahora);
        destinatario.sendMessage(plugin.mensaje("saludo.al-destinatario",
                Placeholder.unparsed("remitente", remitente.getName())));
        remitente.sendMessage(plugin.mensaje("saludo.al-remitente",
                Placeholder.unparsed("jugador", destinatario.getName())));
        return Command.SINGLE_SUCCESS;
    }
}
