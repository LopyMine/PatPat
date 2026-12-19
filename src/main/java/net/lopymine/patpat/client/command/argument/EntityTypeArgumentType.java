package net.lopymine.patpat.client.command.argument;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.*;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import net.lopymine.patpat.client.command.PatPatClientCommandManager;
import net.lopymine.patpat.client.config.list.PatPatClientIgnoreMobListConfig;
import net.lopymine.patpat.utils.*;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.flag.FeatureFlagSet;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.CompletableFuture;

@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public class EntityTypeArgumentType implements ArgumentType<EntityType<?>> {

	public static final DynamicCommandExceptionType FAILED_PARSING = new DynamicCommandExceptionType(o -> CommandText.text("error.failed_when_parsing", o).finish());
	public static final DynamicCommandExceptionType UNKNOWN_ENTITY_TYPE = new DynamicCommandExceptionType(o -> CommandText.text("error.unknown_entity_type", o).finish());

	private final boolean onAdd;

	public static @NotNull EntityTypeArgumentType entityType(boolean onAdd) {
		return new EntityTypeArgumentType(onAdd);
	}

	public static <S> EntityType<?> getEntityType(String name, @NotNull CommandContext<S> context) {
		return context.getArgument(name, EntityType.class);
	}

	@Override
	public EntityType<?> parse(@NotNull StringReader reader) throws CommandSyntaxException {
		Identifier identifier;
		try {
			identifier = Identifier.read(reader);
			PatPatClientCommandManager.LOGGER.debug("Parsed EntityType from EntityTypeArgumentType: {}", identifier);
		} catch (CommandSyntaxException _) {
			throw FAILED_PARSING.createWithContext(reader, reader.getString());
		}
		EntityType<?> entityType = VersionedThings.ENTITY_TYPE.getOptional(identifier).orElse(null);
		if (entityType == null) {
			PatPatClientCommandManager.LOGGER.debug("entityType is null, cannot parse EntityType from EntityTypeArgumentType!");
			throw UNKNOWN_ENTITY_TYPE.createWithContext(reader, identifier.toString());
		}
		return entityType;
	}

	@Override
	public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> context, SuggestionsBuilder builder) {
		if (!this.onAdd) {
			return SuggestionContext.suggestResource(
					PatPatClientIgnoreMobListConfig.getInstance().getValues().stream().toList(),
					builder,
					EntityType::getKey,
					EntityType::getDescription
			);
		}
		FeatureFlagSet featureFlagSet;
		if (context.getSource() instanceof SuggestionContext source) {
			featureFlagSet = source.enabledFeatures();
		} else if (context.getSource() instanceof CommandSourceStack source) {
			featureFlagSet = source.enabledFeatures();
		} else {
			return builder.buildFuture();
		}
		return SuggestionContext.suggestResource(
				VersionedThings.ENTITY_TYPE.stream()
						.filter(entityType -> entityType.isEnabled(featureFlagSet) && entityType.canSummon()),
				builder,
				EntityType::getKey,
				EntityType::getDescription
		);
	}
}