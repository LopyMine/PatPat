package net.lopymine.patpat.client.stats;

import java.util.Locale;
import net.lopymine.patpat.utils.VersionedThings;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.*;
import org.jetbrains.annotations.Nullable;

public record PatStatsEntry(String id, @Nullable EntityType<?> type, String name, @Nullable PatStatsIcon icon, long pats, int place) {

	public static PatStatsEntry of(String id, long pats, int place) {
		Identifier location = Identifier.tryParse(id);
		EntityType<?> type = location == null ? null : VersionedThings.ENTITY_TYPE.getOptional(location).orElse(null);
		String name = type == null ? id : type.getDescription().getString();
		return new PatStatsEntry(id, type, name, PatStatsIcon.find(location, type), pats, place);
	}

	public boolean isPlayer() {
		return this.type == EntityType.PLAYER;
	}

	//? if >=1.21.9 {
	public boolean isMannequin() {
		return this.type == EntityType.MANNEQUIN;
	}
	//?}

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
