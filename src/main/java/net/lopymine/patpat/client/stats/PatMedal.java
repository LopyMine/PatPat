package net.lopymine.patpat.client.stats;

import java.util.Locale;
import lombok.*;
import net.lopymine.patpat.translation.PatTranslation;
import net.minecraft.network.chat.MutableComponent;
import org.jetbrains.annotations.Nullable;

@Getter
@AllArgsConstructor
public enum PatMedal {

	NONE(0L, 0xFF555555),
	BRONZE(10L, 0xFFC77B45),
	SILVER(100L, 0xFFC9D3DD),
	GOLD(500L, 0xFFFFC83D),
	DIAMOND(1_000L, 0xFF5CE8E0);

	private final long requiredPats;
	private final int color;

	public static PatMedal of(long pats) {
		PatMedal result = NONE;
		for (PatMedal medal : values()) {
			if (pats >= medal.requiredPats) {
				result = medal;
			}
		}
		return result;
	}

	@Nullable
	public PatMedal next() {
		int next = this.ordinal() + 1;
		return next < values().length ? values()[next] : null;
	}

	public MutableComponent getText() {
		return PatTranslation.text("stats.medal." + this.name().toLowerCase(Locale.ROOT));
	}
}
