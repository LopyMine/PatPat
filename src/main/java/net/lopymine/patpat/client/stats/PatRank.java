package net.lopymine.patpat.client.stats;

import java.util.Locale;
import lombok.*;
import net.lopymine.patpat.translation.PatTranslation;
import net.minecraft.network.chat.MutableComponent;
import org.jetbrains.annotations.Nullable;

@Getter
@AllArgsConstructor
public enum PatRank {

	TIMID(0L),
	AMATEUR(100L),
	CONFIDENT(500L),
	MASTER(2_500L),
	GRANDMASTER(10_000L),
	LEGEND(50_000L);

	private final long requiredPats;

	public static PatRank of(long pats) {
		PatRank result = TIMID;
		for (PatRank rank : values()) {
			if (pats >= rank.requiredPats) {
				result = rank;
			}
		}
		return result;
	}

	@Nullable
	public PatRank next() {
		int next = this.ordinal() + 1;
		return next < values().length ? values()[next] : null;
	}

	public MutableComponent getText() {
		return PatTranslation.text("stats.rank." + this.name().toLowerCase(Locale.ROOT));
	}
}
