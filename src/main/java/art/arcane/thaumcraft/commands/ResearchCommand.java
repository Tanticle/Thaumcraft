package art.arcane.thaumcraft.commands;

import art.arcane.thaumcraft.api.capabilities.IResearchCapability;
import art.arcane.thaumcraft.registries.ConfigDataAttachments;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.server.permissions.Permissions;
import net.minecraft.world.entity.player.Player;

public final class ResearchCommand {

	public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
		dispatcher.register(Commands.literal("thaumcraft")
				.requires(source -> source.permissions().hasPermission(Permissions.COMMANDS_OWNER) && source.isPlayer())
				.then(Commands.literal("research")
						.then(Commands.literal("list")
								.executes(ctx -> listResearch(ctx, ctx.getSource().getPlayer())))
				)
		);
	}

	private static int listResearch(CommandContext<CommandSourceStack> context, Player player) {
		CommandSourceStack source = context.getSource();
		source.sendSystemMessage(Component.literal("Research Progress:").setStyle(Style.EMPTY.applyFormat(ChatFormatting.DARK_PURPLE)));
		player.getData(ConfigDataAttachments.PLAYER_RESEARCH.get()).stateMap().forEach((entry, state) -> {
			source.sendSystemMessage(Component.literal(String.format("- %s: %s" + (state.state() == IResearchCapability.ResearchCompletion.IN_PROGRESS ? "(%d)" : ""), entry.getKey().identifier(), state.state(), state.progress())));
		});
		source.sendSystemMessage(Component.literal("Research Tags:").setStyle(Style.EMPTY.applyFormat(ChatFormatting.DARK_PURPLE)));
		player.getData(ConfigDataAttachments.PLAYER_RESEARCH.get()).tags().forEach((tag) -> {
			source.sendSystemMessage(Component.literal("- " + tag.toString()));
		});
		return 1;
	}
}
