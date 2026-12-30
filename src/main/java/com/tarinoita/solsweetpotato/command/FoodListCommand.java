package com.tarinoita.solsweetpotato.command;

import static net.minecraft.commands.Commands.argument;
import static net.minecraft.commands.Commands.literal;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.tarinoita.solsweetpotato.ConfigHandler;
import com.tarinoita.solsweetpotato.SOLSweetPotato;
import com.tarinoita.solsweetpotato.communication.Network;
import com.tarinoita.solsweetpotato.lib.Localization;
import com.tarinoita.solsweetpotato.tracking.FoodList;
import com.tarinoita.solsweetpotato.tracking.benefits.BenefitsHandler;
import com.tarinoita.solsweetpotato.util.Game;
import java.util.function.Predicate;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;

/** /solapplepie: everyone for themselves, operators for others too. */
public final class FoodListCommand {
    @FunctionalInterface
    private interface CommandWithPlayer {
        int run(CommandContext<CommandSourceStack> context, ServerPlayer target) throws CommandSyntaxException;
    }

    private FoodListCommand() {
    }

    private static Predicate<CommandSourceStack> operator() {
        //? if >=26.4 {
        return Commands.hasPermission(net.minecraft.commands.CommandPermissionLevels.LEVEL_GAMEMASTERS);
        //?} else if >=26.1 {
        /*return Commands.hasPermission(Commands.LEVEL_GAMEMASTERS);
        *///?} else {
        /*return source -> source.hasPermission(2);
        *///?}
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(literal(SOLSweetPotato.MOD_ID)
            .then(withPlayer("sync", FoodListCommand::syncFoodList))
            .then(withPlayer("clear", FoodListCommand::clearFoodList))
            .then(withPlayer("diversity", FoodListCommand::displayDiversity))
            .then(literal("reload").requires(operator()).executes(FoodListCommand::reload))
            // Not needed since 3.0, but a data pack with a command that doesn't exist fails to load.
            .then(withPlayer("resetOrigin", (context, target) -> Command.SINGLE_SUCCESS))
            .then(literal("resetAllOrigins").requires(operator()).executes(context -> Command.SINGLE_SUCCESS)));
    }

    private static LiteralArgumentBuilder<CommandSourceStack> withPlayer(String name, CommandWithPlayer command) {
        return literal(name)
            .executes(context -> command.run(context, context.getSource().getPlayerOrException()))
            .then(argument("target", EntityArgument.player()).requires(operator())
                .executes(context -> command.run(context, EntityArgument.getPlayer(context, "target"))));
    }

    private static int displayDiversity(CommandContext<CommandSourceStack> context, ServerPlayer target) {
        // as text: a translation only knows %s
        String diversity = String.format("%.2f", FoodList.get(target).foodDiversity());
        context.getSource().sendSuccess(() -> message("diversity_feedback", diversity), false);
        return Command.SINGLE_SUCCESS;
    }

    private static int syncFoodList(CommandContext<CommandSourceStack> context, ServerPlayer target) {
        Network.sync(target);
        context.getSource().sendSuccess(() -> message("sync.success"), true);
        return Command.SINGLE_SUCCESS;
    }

    private static int clearFoodList(CommandContext<CommandSourceStack> context, ServerPlayer target) {
        FoodList foods = FoodList.get(target);
        foods.clearFood();
        foods.resetFoodsEaten();
        BenefitsHandler.updatePlayer(target);
        Network.syncFoodList(target);
        context.getSource().sendSuccess(() -> message("clear.success"), true);
        if (context.getSource().getEntity() != target) Game.tell(target, message("clear.success"));
        return Command.SINGLE_SUCCESS;
    }

    private static int reload(CommandContext<CommandSourceStack> context) {
        ConfigHandler.reload(context.getSource().getServer());
        context.getSource().sendSuccess(() -> message("reload.success"), true);
        return Command.SINGLE_SUCCESS;
    }

    private static MutableComponent message(String path, Object... args) {
        return Localization.localizedComponent("command", SOLSweetPotato.MOD_ID + "." + path, args).withStyle(ChatFormatting.DARK_AQUA);
    }
}
