package ddraig.net.entropica.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import ddraig.net.entropica.entity.ai.PackChorusMelodies;
import ddraig.net.entropica.entity.vapor_mist_wolf.VaporMistWolfEntity;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;

import java.util.List;

public class MistWolfCommands {

    private static final SuggestionProvider<CommandSourceStack> SUGGEST_GAMES = (context, builder) ->
            SharedSuggestionProvider.suggest(List.of(
                    "mirror_match", "hot_potato", "king_of_the_hill", "leapfrog",
                    "ambush", "mist_tag", "hide_and_seek",
                    "night_gathering", "mist_fetch"
            ), builder);

    private static final SuggestionProvider<CommandSourceStack> SUGGEST_MELODIES = (context, builder) ->
            SharedSuggestionProvider.suggest(PackChorusMelodies.commandMelodySuggestions(), builder);

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("entropica")
                .then(Commands.literal("mist_wolf_commands")
                        .then(Commands.literal("behaviors")
                                .then(Commands.literal("howling")
                                        .then(Commands.argument("melody_type", StringArgumentType.word())
                                                .suggests(SUGGEST_MELODIES)
                                                .executes(context -> {
                                                    String raw = StringArgumentType.getString(context, "melody_type");
                                                    return forceBehavior(
                                                            context.getSource(),
                                                            "howling",
                                                            PackChorusMelodies.parseMelodyArgument(raw),
                                                            raw
                                                    );
                                                })
                                        )
                                        .executes(context -> forceBehavior(
                                                context.getSource(),
                                                "howling",
                                                PackChorusMelodies.MELODY_RANDOM_ANY,
                                                "random"
                                        ))
                                )
                                .then(Commands.argument("game", StringArgumentType.string())
                                        .suggests(SUGGEST_GAMES)
                                        .executes(context -> forceBehavior(
                                                context.getSource(),
                                                StringArgumentType.getString(context, "game"),
                                                PackChorusMelodies.MELODY_RANDOM_ANY,
                                                ""
                                        ))
                                )
                        )
                )
        );
    }

    private static int forceBehavior(CommandSourceStack source, String game, int melodyType, String melodyLabel) {
        if (source.getEntity() instanceof Player player) {
            ServerLevel level = source.getLevel();
            List<VaporMistWolfEntity> wolves = level.getEntitiesOfClass(
                    VaporMistWolfEntity.class, player.getBoundingBox().inflate(32.0D));

            if (wolves.isEmpty()) {
                source.sendFailure(Component.translatable("msg.entropica.no_mist_wolves_found_nearby"));
                return 0;
            }

            for (VaporMistWolfEntity wolf : wolves) {
                wolf.forcedPackGame = game;
                wolf.forcedMelody = melodyType;
                wolf.setSleeping(false);
                wolf.setOrderedToSit(false);
            }

            String suffix = "howling".equals(game) ? " (Melody: " + (melodyLabel.isEmpty() ? melodyType : melodyLabel) + ")" : "";
            source.sendSuccess(() -> Component.literal("Forced behavior '" + game + "'" + suffix + " on " + wolves.size() + " nearby Vapor-Mist Wolves!"), true);
            return wolves.size();
        }
        return 0;
    }
}
