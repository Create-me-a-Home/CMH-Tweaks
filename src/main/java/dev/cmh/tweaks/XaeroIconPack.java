package dev.cmh.tweaks;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.resource.InputSupplier;
import net.minecraft.resource.ResourcePack;
import net.minecraft.resource.ResourceType;
import net.minecraft.resource.metadata.ResourceMetadataReader;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Lets Ember's Atlas read Xaero's Minimap entity icon packs. For each pack with Xaero icon definitions
 * (assets/xaerominimap/entity/icon/definition/&lt;namespace&gt;/&lt;mob&gt;.json), a virtual pack placed just above it
 * serves the icon's sprite at assets/&lt;namespace&gt;/textures/radar/&lt;mob&gt;.png, where Ember's Atlas looks for a
 * custom mob icon. The pack order is kept: a pack higher in the list still wins, as for any texture.
 * <p>
 * Converted: the "default" sprite, or the sprite every variant shares. Skipped: icons drawn from the 3D model and
 * icons that change with the variant, since Ember's Atlas has no variant key and already cuts those faces from the
 * mob's own texture.
 */
public final class XaeroIconPack implements ResourcePack {
    private static final Logger LOGGER = LoggerFactory.getLogger("CMH Tweaks");
    private static final String XAERO = "xaerominimap";
    private static final String DEFINITIONS = "entity/icon/definition";
    private static final String SPRITES = "entity/icon/sprite/";

    private final String name;
    private final Map<Identifier, InputSupplier<InputStream>> icons;
    private final Set<String> namespaces = new HashSet<>();

    private XaeroIconPack(String name, Map<Identifier, InputSupplier<InputStream>> icons) {
        this.name = name;
        this.icons = icons;
        icons.keySet().forEach(id -> namespaces.add(id.getNamespace()));
    }

    /** `packs` (lowest priority first) with a converted pack after each pack holding Xaero icons. */
    public static List<ResourcePack> insertInto(List<ResourcePack> packs) {
        List<ResourcePack> out = new ArrayList<>(packs.size() + 4);
        for (ResourcePack pack : packs) {
            out.add(pack);
            XaeroIconPack icons = of(pack);
            if (icons != null) out.add(icons);
        }
        return out.size() == packs.size() ? packs : out;
    }

    @Nullable
    private static XaeroIconPack of(ResourcePack source) {
        if (!source.getNamespaces(ResourceType.CLIENT_RESOURCES).contains(XAERO)) return null;
        Map<Identifier, InputSupplier<InputStream>> icons = new HashMap<>();
        source.findResources(ResourceType.CLIENT_RESOURCES, XAERO, DEFINITIONS, (definition, data) -> {
            try {
                Identifier radar = radarId(definition.getPath());
                if (radar == null) return;
                String text;
                try (InputStream in = data.get()) {
                    text = new String(in.readAllBytes(), StandardCharsets.UTF_8);
                }
                String sprite = spritePath(JsonParser.parseString(text.replace("\uFEFF", "")));
                Identifier spriteId = sprite == null ? null : Identifier.of(XAERO, SPRITES + sprite);
                // shortcut: the sprite must sit in the same pack as its definition, like in every known Xaero icon pack.
                InputSupplier<InputStream> image = spriteId == null ? null : source.open(ResourceType.CLIENT_RESOURCES, spriteId);
                if (image != null) icons.put(radar, image);
            } catch (Exception e) {
                LOGGER.warn("Skipped Xaero's Minimap icon {} in {}: {}", definition, source.getName(), e.toString());
            }
        });
        if (icons.isEmpty()) return null;
        LOGGER.info("{} Xaero's Minimap icons from {} shown on Ember's Atlas", icons.size(), source.getName());
        return new XaeroIconPack("cmh_tweaks/xaero_icons/" + source.getName(), icons);
    }

    /** entity/icon/definition/&lt;namespace&gt;/&lt;mob&gt;.json -> &lt;namespace&gt;:textures/radar/&lt;mob&gt;.png, or null. */
    @Nullable
    static Identifier radarId(String definitionPath) {
        String rest = definitionPath.substring(DEFINITIONS.length() + 1);
        int slash = rest.indexOf('/');
        if (slash <= 0 || !rest.endsWith(".json")) return null;
        return Identifier.of(rest.substring(0, slash), "textures/radar/" + rest.substring(slash + 1, rest.length() - 5) + ".png");
    }

    /** The sprite path (under entity/icon/sprite/) to show for every variant of the mob, or null. */
    @Nullable
    static String spritePath(JsonElement definition) {
        if (!definition.isJsonObject() || !definition.getAsJsonObject().has("variants")) return null;
        JsonElement variantsElement = definition.getAsJsonObject().get("variants");
        if (!variantsElement.isJsonObject()) return null;
        JsonObject variants = variantsElement.getAsJsonObject();
        if (variants.has("default")) return sprite(variants.get("default"));
        String shared = null;
        for (Map.Entry<String, JsonElement> variant : variants.entrySet()) {
            String sprite = sprite(variant.getValue());
            if (sprite == null) continue; // flags such as "layersAllowed", or a variant drawn from the model
            if (shared != null && !shared.equals(sprite)) return null;
            shared = sprite;
        }
        return shared;
    }

    /** "sprite:x.png", "outlined_sprite:x.png"... -> "x.png"; anything else (model:0, flags) -> null. */
    @Nullable
    private static String sprite(JsonElement value) {
        if (!value.isJsonPrimitive() || !value.getAsJsonPrimitive().isString()) return null;
        String text = value.getAsString();
        int colon = text.indexOf(':');
        return colon > 0 && text.substring(0, colon).endsWith("sprite") && colon < text.length() - 1
                ? text.substring(colon + 1) : null;
    }

    @Override
    public @Nullable InputSupplier<InputStream> openRoot(String... segments) {
        return null;
    }

    @Override
    public @Nullable InputSupplier<InputStream> open(ResourceType type, Identifier id) {
        return type == ResourceType.CLIENT_RESOURCES ? icons.get(id) : null;
    }

    @Override
    public void findResources(ResourceType type, String namespace, String prefix, ResultConsumer consumer) {
        if (type != ResourceType.CLIENT_RESOURCES) return;
        String folder = prefix.isEmpty() || prefix.endsWith("/") ? prefix : prefix + "/";
        icons.forEach((id, image) -> {
            if (id.getNamespace().equals(namespace) && id.getPath().startsWith(folder)) consumer.accept(id, image);
        });
    }

    @Override
    public Set<String> getNamespaces(ResourceType type) {
        return type == ResourceType.CLIENT_RESOURCES ? namespaces : Set.of();
    }

    @Override
    public <T> @Nullable T parseMetadata(ResourceMetadataReader<T> metaReader) {
        return null;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public void close() {
        // The images belong to the source pack, which its owner closes.
    }
}
