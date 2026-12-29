package net.lopymine.patpat.client.stats;

import java.util.List;
import net.lopymine.patpat.client.render.PatGraphics;
import net.lopymine.patpat.utils.*;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;
import org.jetbrains.annotations.Nullable;

public record PatStatsIcon(List<Layer> layers) {

	@Nullable
	public static PatStatsIcon find(@Nullable Identifier id, @Nullable EntityType<?> type) {
		if (id == null) {
			return null;
		}
		Identifier spawnEgg = getItemTexture(id, "%s_spawn_egg");
		if (hasResource(spawnEgg)) {
			return new PatStatsIcon(List.of(new Layer(spawnEgg, -1)));
		}
		//? if <1.21.5 {
		/*PatStatsIcon tintedSpawnEgg = findTintedSpawnEgg(id, type);
		if (tintedSpawnEgg != null) {
			return tintedSpawnEgg;
		}
		*///?}
		Identifier item = getItemTexture(id, "%s");
		return hasResource(item) ? new PatStatsIcon(List.of(new Layer(item, -1))) : null;
	}

	//? if <1.21.4 {
	/*@Nullable
	private static PatStatsIcon findTintedSpawnEgg(Identifier id, @Nullable EntityType<?> type) {
		net.minecraft.world.item.SpawnEggItem item = type == null ? null : net.minecraft.world.item.SpawnEggItem.byId(type);
		return item == null ? null : createTintedSpawnEgg(item.getColor(0), item.getColor(1));
	}
	*///?} elif <1.21.5 {
	/*@Nullable
	private static PatStatsIcon findTintedSpawnEgg(Identifier id, @Nullable EntityType<?> type) {
		var resource = Minecraft.getInstance().getResourceManager().getResource(RLUtils.id(id.getNamespace(), "items/%s_spawn_egg.json".formatted(id.getPath())));
		if (resource.isEmpty()) {
			return null;
		}
		try (java.io.Reader reader = resource.get().openAsReader()) {
			var tints = com.google.gson.JsonParser.parseReader(reader).getAsJsonObject().getAsJsonObject("model").getAsJsonArray("tints");
			return createTintedSpawnEgg(tints.get(0).getAsJsonObject().get("value").getAsInt(), tints.get(1).getAsJsonObject().get("value").getAsInt());
		} catch (Exception e) {
			return null;
		}
	}
	*///?}

	//? if <1.21.5 {
	/*private static PatStatsIcon createTintedSpawnEgg(int baseColor, int overlayColor) {
		return new PatStatsIcon(List.of(
				new Layer(RLUtils.vanillaId("textures/item/spawn_egg.png"), 0xFF000000 | baseColor),
				new Layer(RLUtils.vanillaId("textures/item/spawn_egg_overlay.png"), 0xFF000000 | overlayColor)
		));
	}
	*///?}

	private static Identifier getItemTexture(Identifier id, String name) {
		return RLUtils.id(id.getNamespace(), "textures/item/%s.png".formatted(name.formatted(id.getPath())));
	}

	private static boolean hasResource(Identifier id) {
		//? if >=1.19 {
		return Minecraft.getInstance().getResourceManager().getResource(id).isPresent();
		//?} else {
		/*return Minecraft.getInstance().getResourceManager().hasResource(id);
		*///?}
	}

	public void render(PatGraphics graphics, int x, int y, int width, int height, int color) {
		for (Layer layer : this.layers) {
			graphics.texture(layer.texture(), x, y, 0F, 0F, width, height, 16, 16, 16, 16, GuiUtils.multiplyColors(layer.color(), color));
		}
	}

	public record Layer(Identifier texture, int color) {

	}
}
