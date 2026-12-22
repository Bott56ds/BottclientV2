package com.bottmc.client;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.*;
import java.nio.file.*;
import java.util.*;
import java.util.regex.*;

public class Bott implements ClientModInitializer {
    public static final String[] SIZES = {"Totem", "Golden apple", "Ender pearl", "End crystal"};
    public static final float[] size = {1, 1, 1, 1};
    public static boolean hud = true;
    public static KeyMapping key;
    public static String item, leader;
    public static long min, best;
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("bottclient.txt");
    // Whole-line match on server messages only, so player chat can't fake a payment
    private static final Pattern PAID = Pattern.compile("^\\.?(\\w{3,16}) paid you \\$([\\d,]+(?:\\.\\d+)?)([kmb]?)\\.?$", Pattern.CASE_INSENSITIVE);
    public static final Map<String, Long> paid = new LinkedHashMap<>();
    public static float pop = 1;
    public static int glint = 0;
    public static boolean glintDirty = true;
    public static final String[] GLINTS = {"Default", "Red", "Green", "Cyan", "Yellow", "Pink", "White"};
    private static final int[] RGB = {0, 0xFF3030, 0x30FF60, 0x30E8FF, 0xFFD830, 0xFF50C0, 0xFFFFFF};

    public static float scale(Item i) {
        int n = i == Items.TOTEM_OF_UNDYING ? 0 : i == Items.GOLDEN_APPLE || i == Items.ENCHANTED_GOLDEN_APPLE ? 1
                : i == Items.ENDER_PEARL ? 2 : i == Items.END_CRYSTAL ? 3 : -1;
        return n < 0 ? 1 : Math.max(size[n], 0.001f);
    }

    public static long amount(String num, String suffix) {
        long m = switch (suffix.toLowerCase(Locale.ROOT)) { case "k" -> 1_000L; case "m" -> 1_000_000L; case "b" -> 1_000_000_000L; default -> 1L; };
        try { return Math.round(Double.parseDouble(num) * m); } catch (NumberFormatException e) { return -1; }
    }

    private static void chat(String text) {
        if (item == null) return;
        Matcher m = PAID.matcher(text.replaceAll("§.", "").trim());
        if (!m.matches()) return;
        long v = amount(m.group(2).replace(",", ""), m.group(3));
        if (v <= 0) return;
        paid.merge(m.group(1), v, Long::sum);
        if (v >= min && v > best) { best = v; leader = m.group(1); }
    }

    private static void applyGlint(Minecraft c) {
        for (String n : new String[]{"item", "armor"}) {
            Identifier id = Identifier.withDefaultNamespace("textures/misc/enchanted_glint_" + n + ".png");
            c.getTextureManager().release(id);
            if (glint == 0) continue;
            try (var in = c.getResourceManager().open(id)) {
                var img = com.mojang.blaze3d.platform.NativeImage.read(in);
                for (int x = 0; x < img.getWidth(); x++) for (int y = 0; y < img.getHeight(); y++) {
                    int p = img.getPixel(x, y);
                    int l = Math.max((p >> 16) & 255, Math.max((p >> 8) & 255, p & 255));
                    int rgb = RGB[glint];
                    img.setPixel(x, y, (p & 0xFF000000) | (((rgb >> 16 & 255) * l / 255) << 16) | (((rgb >> 8 & 255) * l / 255) << 8) | ((rgb & 255) * l / 255));
                }
                c.getTextureManager().register(id, new net.minecraft.client.renderer.texture.DynamicTexture(() -> "bott_glint", img));
            } catch (Exception e) { e.printStackTrace(); }
        }
    }

    public static void save() {
        try { Files.writeString(FILE, size[0] + " " + size[1] + " " + size[2] + " " + size[3] + " " + hud + " " + pop + " " + glint); } catch (Exception ignored) {}
    }

    @Override
    public void onInitializeClient() {
        try {
            String[] p = Files.readString(FILE).trim().split(" ");
            for (int i = 0; i < 4; i++) size[i] = Float.parseFloat(p[i]);
            hud = Boolean.parseBoolean(p[4]);
            pop = Float.parseFloat(p[5]);
            glint = Math.floorMod(Integer.parseInt(p[6]), GLINTS.length);
        } catch (Exception ignored) {}
        key = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.bottclient.menu", InputConstants.Type.KEYSYM,
                InputConstants.KEY_RSHIFT, KeyMapping.Category.register(Identifier.fromNamespaceAndPath("bottclient", "main"))));
        ClientTickEvents.END_CLIENT_TICK.register(c -> { while (key.consumeClick()) c.gui.setScreen(new Menu()); });
        ClientReceiveMessageEvents.GAME.register((msg, overlay) -> { if (!overlay) chat(msg.getString()); });
        ClientTickEvents.END_CLIENT_TICK.register(c -> { if (glintDirty && c.player != null) { glintDirty = false; applyGlint(c); } });
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("bottclient", "hud"), (g, delta) -> {
            Minecraft c = Minecraft.getInstance();
            if (c.player == null) return;
            List<String> lines = new ArrayList<>();
            if (hud) {
                var info = c.player.connection.getPlayerInfo(c.player.getUUID());
                lines.add("FPS " + c.getFps() + "  Ping " + (info == null ? "?" : info.getLatency()) + " ms");
                lines.add("XYZ " + c.player.getBlockX() + " " + c.player.getBlockY() + " " + c.player.getBlockZ());
                int totems = 0, crystals = 0;
                var inv = c.player.getInventory();
                for (int i = 0; i < inv.getContainerSize(); i++) {
                    ItemStack s = inv.getItem(i);
                    if (s.is(Items.TOTEM_OF_UNDYING)) totems += s.getCount();
                    if (s.is(Items.END_CRYSTAL)) crystals += s.getCount();
                }
                lines.add("Totems " + totems + "  Crystals " + crystals);
                for (var slot : new net.minecraft.world.entity.EquipmentSlot[]{net.minecraft.world.entity.EquipmentSlot.HEAD, net.minecraft.world.entity.EquipmentSlot.CHEST, net.minecraft.world.entity.EquipmentSlot.LEGS, net.minecraft.world.entity.EquipmentSlot.FEET}) {
                    ItemStack a = c.player.getItemBySlot(slot);
                    if (a.isDamageableItem()) lines.add(a.getHoverName().getString() + " " + (a.getMaxDamage() - a.getDamageValue()));
                }
            }
            if (item != null) {
                lines.add("AUCTION: " + item + " (min " + min + ")");
                lines.add(leader == null ? "No bids yet" : "Leader: " + leader + " - " + best);
            }
            int y = 6;
            for (String l : lines) {
                g.fill(4, y - 2, 10 + c.font.width(l), y + 10, 0xA0101014);
                g.text(c.font, l, 7, y, 0xFF2FE6D0);
                y += 12;
            }
        });
    }
}
