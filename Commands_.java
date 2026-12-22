package com.ragnarok.fx;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import java.util.Collection;

public class Commands_ {
    static void register(RegisterCommandsEvent e) {
        LiteralArgumentBuilder<CommandSourceStack> root = Commands.literal("ragnarokefeitos").requires(s -> s.hasPermission(2));
        for (String type : new String[]{"defeito", "terremoto", "morte", "logo", "apagao", "flash", "sangue", "rachadura", "olho", "sono"}) {
            root.then(Commands.literal(type).then(Commands.argument("alvos", EntityArgument.players())
                .executes(c -> send(c.getSource(), EntityArgument.getPlayers(c, "alvos"), type, 8, 2, "", ""))
                .then(Commands.argument("segundos", IntegerArgumentType.integer(1, 600))
                    .executes(c -> send(c.getSource(), EntityArgument.getPlayers(c, "alvos"), type,
                            IntegerArgumentType.getInteger(c, "segundos"), 2, "", ""))
                    .then(Commands.argument("forca", IntegerArgumentType.integer(1, 5))
                        .executes(c -> send(c.getSource(), EntityArgument.getPlayers(c, "alvos"), type,
                                IntegerArgumentType.getInteger(c, "segundos"),
                                IntegerArgumentType.getInteger(c, "forca"), "", ""))))));
        }
        root.then(Commands.literal("alerta").then(Commands.argument("alvos", EntityArgument.players())
            .then(Commands.argument("titulo|mensagem", StringArgumentType.greedyString()).executes(c -> {
                String[] p = StringArgumentType.getString(c, "titulo|mensagem").split("\\|", 2);
                return send(c.getSource(), EntityArgument.getPlayers(c, "alvos"), "alerta", 7, 2,
                        p[0].trim(), p.length > 1 ? p[1].trim() : "");
            }))));
        root.then(Commands.literal("narrar").then(Commands.argument("alvos", EntityArgument.players())
            .then(Commands.argument("texto", StringArgumentType.greedyString()).executes(c ->
                send(c.getSource(), EntityArgument.getPlayers(c, "alvos"), "narrar", 8, 1, "",
                        StringArgumentType.getString(c, "texto"))))));
        root.then(Commands.literal("contagem").then(Commands.argument("alvos", EntityArgument.players())
            .then(Commands.argument("segundos", IntegerArgumentType.integer(1, 3600))
            .then(Commands.argument("texto", StringArgumentType.greedyString()).executes(c ->
                send(c.getSource(), EntityArgument.getPlayers(c, "alvos"), "contagem",
                        IntegerArgumentType.getInteger(c, "segundos"), 1, "",
                        StringArgumentType.getString(c, "texto")))))));
        root.then(Commands.literal("parar").then(Commands.argument("alvos", EntityArgument.players())
            .executes(c -> send(c.getSource(), EntityArgument.getPlayers(c, "alvos"), "parar", 0, 0, "", ""))));
        e.getDispatcher().register(root);
    }

    private static int send(CommandSourceStack s, Collection<ServerPlayer> list, String type,
                            int sec, int power, String title, String text) {
        for (ServerPlayer p : list) Net.send(p, new Net.Msg(type, sec * 20, power, title, text));
        s.sendSuccess(() -> Component.literal("[Ragnarok] " + type + " -> " + list.size() + " jogador(es)"), true);
        return list.size();
    }
}
