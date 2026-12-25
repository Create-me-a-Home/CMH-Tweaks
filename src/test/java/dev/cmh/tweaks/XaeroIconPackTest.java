package dev.cmh.tweaks;

import com.google.gson.JsonParser;
import net.minecraft.resource.ResourcePack;
import net.minecraft.resource.ResourceType;
import net.minecraft.resource.ZipResourcePack;
import net.minecraft.util.Identifier;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class XaeroIconPackTest {
    private static String sprite(String json) {
        return XaeroIconPack.spritePath(JsonParser.parseString(json));
    }

    @Test
    void picksTheSpriteShownForEveryVariant() {
        // CMH Minimap Icons / Icon Xaero's: a default sprite.
        assertEquals("cmh/fowlplay/pigeon.png", sprite("{\"variants\":{\"default\":\"outlined_sprite:cmh/fowlplay/pigeon.png\"}}"));
        // Naturalist: one texture-keyed variant, plus a flag to ignore.
        assertEquals("bass.png", sprite("{\"variants\":{\"naturalist:textures/entity/bass.png\":\"sprite:bass.png\",\"layersAllowed\":true}}"));
        assertEquals("x.png", sprite("{\"variants\":{\"a\":\"sprite:x.png\",\"b\":\"normal_sprite:x.png\"}}"));
    }

    @Test
    void leavesModelAndVariantIconsToEmbersAtlas() {
        assertNull(sprite("{\"variants\":{\"default\":\"model:0\"},\"modelConfigs\":[]}"));
        assertNull(sprite("{\"variants\":{\"default\":\"model:0\",\"a\":\"sprite:special.png\"}}"));
        assertNull(sprite("{\"variants\":{\"a\":\"outlined_sprite:moa/blue.png\",\"b\":\"outlined_sprite:moa/white.png\"}}"));
        assertNull(sprite("{\"variants\":{\"default\":\"sprite:\"}}"));
        assertNull(sprite("{\"variants\":[]}"));
        assertNull(sprite("[]"));
    }

    @Test
    void mapsDefinitionToRadarTexture() {
        assertEquals(new Identifier("naturalist", "textures/radar/bass.png"),
                XaeroIconPack.radarId("entity/icon/definition/naturalist/bass.json"));
        assertNull(XaeroIconPack.radarId("entity/icon/definition/stray.json"));
        assertNull(XaeroIconPack.radarId("entity/icon/definition/Bad/x.json"));
    }

    @Test
    void servesXaeroSpritesFromARealZipPackAboveIt(@TempDir Path dir) throws Exception {
        Path zip = dir.resolve("icons.zip");
        String icon = "assets/xaerominimap/entity/icon/";
        try (ZipOutputStream out = new ZipOutputStream(Files.newOutputStream(zip))) {
            put(out, "pack.mcmeta", "{\"pack\":{\"pack_format\":15,\"description\":\"\"}}");
            put(out, icon + "definition/naturalist/bass.json", "\uFEFF{\"variants\":{\"default\":\"sprite:bass.png\"}}");
            put(out, icon + "definition/aether/moa.json", "{\"variants\":{\"a\":\"sprite:moa/a.png\",\"b\":\"sprite:moa/b.png\"}}");
            put(out, icon + "definition/naturalist/broken.json", "{");
            put(out, icon + "sprite/bass.png", "PNG");
        }
        ResourcePack other = new ZipResourcePack("other", dir.resolve("missing.zip").toFile(), false);
        ResourcePack source = new ZipResourcePack("icons", zip.toFile(), false);
        List<ResourcePack> packs = XaeroIconPack.insertInto(List.of(other, source));
        assertEquals(3, packs.size());
        assertSame(source, packs.get(1));
        ResourcePack icons = packs.get(2);
        try (InputStream in = icons.open(ResourceType.CLIENT_RESOURCES, new Identifier("naturalist", "textures/radar/bass.png")).get()) {
            assertArrayEquals("PNG".getBytes(StandardCharsets.UTF_8), in.readAllBytes());
        }
        assertNull(icons.open(ResourceType.CLIENT_RESOURCES, new Identifier("aether", "textures/radar/moa.png")));
        assertEquals(java.util.Set.of("naturalist"), icons.getNamespaces(ResourceType.CLIENT_RESOURCES));
        int[] listed = {0};
        icons.findResources(ResourceType.CLIENT_RESOURCES, "naturalist", "textures/radar", (id, data) -> listed[0]++);
        assertEquals(1, listed[0]);
        List<ResourcePack> plain = List.of(other);
        assertSame(plain, XaeroIconPack.insertInto(plain));
        source.close();
    }

    private static void put(ZipOutputStream out, String name, String text) throws Exception {
        out.putNextEntry(new ZipEntry(name));
        out.write(text.getBytes(StandardCharsets.UTF_8));
        out.closeEntry();
    }
}
