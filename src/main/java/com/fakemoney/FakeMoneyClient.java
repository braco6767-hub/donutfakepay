package com.fakemoney;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

/**
 * FakeMoney - samo klijentska simulacija. Nista se ne salje serveru.
 *   /bal set 10b      -> postavlja lazni balans (k, m, b, t, i decimale: 1.5m)
 *   /pay <igrac> 10m  -> "uplata" samo kod tebe, smanjuje lazni balans
 */
public class FakeMoneyClient implements ClientModInitializer {

    public static long balance = 0;

    @Override
    public void onInitializeClient() {
        ClientSendMessageEvents.ALLOW_COMMAND.register(this::handleCommand);

        HudRenderCallback.EVENT.register((g, tickCounter) -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null || mc.options.hideGui) return;

            String name = mc.player.getName().getString();
            String dollar = "$ ";
            String amount = format(balance);

            int moneyW = mc.font.width(dollar) + mc.font.width(amount);
            int w = Math.max(mc.font.width(name), moneyW) + 8;
            int rowH = 13;
            int x = mc.getWindow().getGuiScaledWidth() - w - 6;   // POZICIJA: desno
            int y = mc.getWindow().getGuiScaledHeight() / 2 - rowH; // POZICIJA: sredina

            // red sa imenom - malo tamnija pozadina
            g.fill(x, y, x + w, y + rowH, 0xB0101214);
            // red sa parama - malo svetlija pozadina (presek)
            g.fill(x, y + rowH, x + w, y + rowH * 2, 0x90202428);

            g.drawString(mc.font, name, x + 4, y + 3, 0xFFFFF1E6, false);
            g.drawString(mc.font, dollar, x + 4, y + rowH + 3, 0xFFA6E22E, false);
            g.drawString(mc.font, amount, x + 4 + mc.font.width(dollar), y + rowH + 3, 0xFFFFF1E6, false);
        });
    }

    private boolean handleCommand(String cmd) {
        String[] a = cmd.trim().split("\\s+");
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return true;

        try {
            if (a.length == 3 && a[0].equalsIgnoreCase("bal") && a[1].equalsIgnoreCase("set")) {
                balance = parseAmount(a[2]);
                msg("§a[Sim] Balance postavljen na $" + format(balance));
                return false; // ne salji serveru
            }
            if (a.length == 3 && a[0].equalsIgnoreCase("pay")) {
                long amt = parseAmount(a[2]);
                balance = Math.max(0, balance - amt);
                msg("§a[Sim] Uplatio si " + a[1] + " $" + format(amt));
                return false;
            }
        } catch (NumberFormatException e) {
            msg("§c[Sim] Nevalidan iznos. Primer: 10000, 5k, 10m, 2.5b, 1t");
            return false;
        }
        return true; // sve ostale komande idu normalno
    }

    private static void msg(String s) {
        Minecraft.getInstance().player.displayClientMessage(Component.literal(s), false);
    }

    public static long parseAmount(String s) {
        s = s.toLowerCase().replace(",", "");
        long mult = 1;
        char last = s.charAt(s.length() - 1);
        switch (last) {
            case 'k' -> mult = 1_000L;
            case 'm' -> mult = 1_000_000L;
            case 'b' -> mult = 1_000_000_000L;
            case 't' -> mult = 1_000_000_000_000L;
            default -> { }
        }
        if (mult != 1) s = s.substring(0, s.length() - 1);
        return (long) (Double.parseDouble(s) * mult);
    }

    public static String format(long v) {
        if (v >= 1_000_000_000_000L) return trim(v / 1e12) + "T";
        if (v >= 1_000_000_000L) return trim(v / 1e9) + "B";
        if (v >= 1_000_000L) return trim(v / 1e6) + "M";
        if (v >= 1_000L) return trim(v / 1e3) + "K";
        return String.valueOf(v);
    }

    private static String trim(double d) {
        return d == (long) d ? String.valueOf((long) d) : String.format("%.2f", d);
    }
}
