package net.lopymine.patpat.client.stats;

import java.util.Locale;
import net.lopymine.patpat.utils.*;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.*;
import org.jetbrains.annotations.Nullable;

public record PatStatsEntry(String id, @Nullable EntityType<?> type, String name, @Nullable Identifier icon, long pats, int place) {

	public static PatStatsEntry of(String id, long pats, int place) {
		Identifier identifier = Identifier.tryParse(id);
		EntityType<?> type = identifier == null ? null : VersionedThings.ENTITY_TYPE.getOptional(identifier).orElse(null);
		String name = type == null ? id : type.getDescription().getString();
		return new PatStatsEntry(id, type, name, findIcon(identifier), pats, place);
	}

	@Nullable
	public static Identifier findIcon(@Nullable Identifier id) {
		if (id == null) {
			return null;
		}
		for (String path : new String[]{"textures/item/%s_spawn_egg.png", "textures/item/%s.png"}) {
			Identifier texture = RLUtils.id(id.getNamespace(), path.formatted(id.getPath()));
			if (Minecraft.getInstance().getResourceManager().getResource(texture).isPresent()) {
				return texture;
			}
		}
		return null;
	}

	public boolean isPlayer() {
		return this.type == EntityTypes.PLAYER;
	}

	public boolean isMannequin() {
		return this.type == EntityTypes.MANNEQUIN;
	}

	public boolean isPatted() {
		return this.pats > 0;
	}

	public PatMedal getMedal() {
		return PatMedal.of(this.pats);
	}

	public String getShare(long totalPats) {
		double share = totalPats <= 0 ? 0D : Math.min(100D, this.pats * 100D / totalPats);
		return share > 0D && share < 0.1D ? "<0.1%" : String.format(Locale.ROOT, "%.1f%%", share);
	}
}
