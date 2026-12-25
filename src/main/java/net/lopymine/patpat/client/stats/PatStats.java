package net.lopymine.patpat.client.stats;

import java.util.*;
import java.util.stream.Collectors;
import net.lopymine.patpat.client.config.PatPatClientStatsConfig;
import net.lopymine.patpat.client.config.PatPatClientStatsConfig.PatsCounter;
import net.lopymine.patpat.utils.VersionedThings;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.DefaultAttributes;

public record PatStats(long totalPats, List<PatStatsEntry> entries) {

	public static PatStats collect() {
		PatPatClientStatsConfig config = PatPatClientStatsConfig.getInstance();
		List<Map.Entry<String, PatsCounter>> counters = new ArrayList<>(config.getPatsPerEntity().entrySet());
		counters.sort(Comparator.comparingLong((Map.Entry<String, PatsCounter> entry) -> entry.getValue().getTotalPats()).reversed().thenComparing(Map.Entry::getKey));

		List<PatStatsEntry> entries = new ArrayList<>();
		for (Map.Entry<String, PatsCounter> counter : counters) {
			entries.add(PatStatsEntry.of(counter.getKey(), Math.max(counter.getValue().getTotalPats(), 1), entries.size() + 1));
		}
		return new PatStats(config.getTotalPatsCounter().getTotalPats(), entries);
	}

	public List<PatStatsEntry> collectAlbum() {
		List<PatStatsEntry> album = new ArrayList<>(this.entries);
		Set<String> patted = this.entries.stream().map(PatStatsEntry::id).collect(Collectors.toSet());
		for (EntityType<?> type : VersionedThings.ENTITY_TYPE) {
			Identifier id = VersionedThings.ENTITY_TYPE.getKey(type);
			if (id == null || patted.contains(id.toString()) || !DefaultAttributes.hasSupplier(type)) {
				continue;
			}
			if (type == EntityTypes.PLAYER || PatStatsEntry.findIcon(id) != null) {
				album.add(PatStatsEntry.of(id.toString(), 0L, 0));
			}
		}
		return album;
	}

	public PatRank getRank() {
		return PatRank.of(this.totalPats);
	}

	public boolean isEmpty() {
		return this.entries.isEmpty();
	}
}
