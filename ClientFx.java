package com.ragnarok.fx;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.client.DeltaTracker;
import net.minecraft.core.Holder;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import java.util.Random;

public class ClientFx {
    private static final ResourceLocation LOGO = ResourceLocation.fromNamespaceAndPath(RagnarokMod.ID, "textures/gui/logo.png");
    private static final Random RND = new Random();
    private static int glitch, glitchPow, quake, quakePow, black, logo, logoMax, death, alert, time, flash, rain, crack, eye, sleep, say, sayMax, count;
    private static String line = "", countText = "";
    private static String title = "", text = "";

    static void receive(Net.Msg m) {
        switch (m.kind()) {
            case "defeito" -> { glitch = m.ticks(); glitchPow = m.power(); sound(SoundEvents.BEACON_DEACTIVATE, 0.6F); }
            case "terremoto" -> { quake = m.ticks(); quakePow = m.power(); sound(SoundEvents.GENERIC_EXPLODE.value(), 0.5F); }
            case "apagao" -> black = m.ticks();
            case "logo" -> { logo = logoMax = m.ticks(); sound(SoundEvents.LIGHTNING_BOLT_THUNDER, 0.7F); }
            case "morte" -> { death = 1; alert = 0; }
            case "alerta" -> { alert = m.ticks(); title = m.title(); text = m.text(); sound(SoundEvents.WITHER_SPAWN, 1.4F); }
            case "flash" -> { flash = m.ticks(); sound(SoundEvents.LIGHTNING_BOLT_THUNDER, 1.4F); }
            case "sangue" -> rain = m.ticks();
            case "rachadura" -> { crack = m.ticks(); sound(SoundEvents.GLASS_BREAK, 0.6F); }
            case "olho" -> { eye = m.ticks(); sound(SoundEvents.ENDERMAN_STARE, 0.6F); }
            case "sono" -> sleep = m.ticks();
            case "narrar" -> { line = m.text(); say = sayMax = m.ticks() + line.length(); }
            case "contagem" -> { countText = m.text(); count = m.ticks(); }
            default -> glitch = quake = black = logo = death = alert = flash = rain = crack = eye = sleep = say = count = 0;
        }
    }

    private static void sound(SoundEvent s, float pitch) {
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(s, pitch, 0.8F));
    }

    private static int level(Holder<MobEffect> e) {
        LocalPlayer p = Minecraft.getInstance().player;
        if (p == null) return 0;
        MobEffectInstance i = p.getEffect(e);
        return i == null ? 0 : Math.min(i.getAmplifier() + 1, 5);
    }

    private static int quakeLevel() {
        return Math.max(quake > 0 ? quakePow : 0, level(RagnarokMod.TERREMOTO));
    }

    @EventBusSubscriber(modid = RagnarokMod.ID, value = Dist.CLIENT)
    public static class Game {
        @SubscribeEvent
        public static void tick(ClientTickEvent.Post e) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.level == null) { receive(new Net.Msg("parar", 0, 0, "", "")); return; }
            if (mc.isPaused()) return;
            time++;
            if (glitch > 0) glitch--;
            if (quake > 0) quake--;
            if (black > 0) black--;
            if (logo > 0) logo--;
            if (alert > 0) alert--;
            if (flash > 0) flash--;
            if (rain > 0) rain--;
            if (crack > 0) crack--;
            if (eye > 0) eye--;
            if (sleep > 0) sleep--;
            if (say > 0) say--;
            if (count > 0 && --count % 20 == 0) sound(SoundEvents.NOTE_BLOCK_BIT.value(), count < 200 ? 1.8F : 1.0F);
            if (death > 0) {
                if (death < 80 && death % 4 == 0) sound(SoundEvents.NOTE_BLOCK_BIT.value(), 1.6F);
                if (death == 85) sound(SoundEvents.WITHER_SPAWN, 0.6F);
                if (death == 180) sound(SoundEvents.GENERIC_EXPLODE.value(), 0.5F);
                if (++death > 240) death = 0;
            }
            if (quakeLevel() > 0 && time % 25 == 0) sound(SoundEvents.GENERIC_EXPLODE.value(), 0.3F);
            if ((level(RagnarokMod.LOUCURA) > 0 || level(RagnarokMod.SANGRAMENTO) > 0) && time % 30 == 0)
                sound(SoundEvents.WARDEN_HEARTBEAT, 1.0F);
        }

        @SubscribeEvent
        public static void camera(ViewportEvent.ComputeCameraAngles e) {
            float t = time + (float) e.getPartialTick();
            int q = quakeLevel();
            if (q > 0) {
                e.setYaw(e.getYaw() + (float) Math.sin(t * 2.3) * q * 0.7F);
                e.setPitch(e.getPitch() + (float) Math.cos(t * 3.1) * q * 0.7F);
                e.setRoll(e.getRoll() + (float) Math.sin(t * 1.7) * q * 1.2F);
            }
            int fever = level(RagnarokMod.FEBRE);
            if (fever > 0) e.setPitch(e.getPitch() + (float) Math.sin(t * 0.12) * fever * 3F);
            int demon = level(RagnarokMod.POSSESSAO);
            if (demon > 0 && (time / 30) % 3 == 0) e.setYaw(e.getYaw() + (float) Math.sin(t * 1.9) * demon * 6F);
            int mad = level(RagnarokMod.LOUCURA);
            if (mad > 0) e.setRoll(e.getRoll() + (float) Math.sin(t * 0.08) * mad * 5F);
        }
    }

    @EventBusSubscriber(modid = RagnarokMod.ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
    public static class Setup {
        @SubscribeEvent
        public static void overlays(RegisterGuiLayersEvent e) {
            e.registerAboveAll(ResourceLocation.fromNamespaceAndPath(RagnarokMod.ID, "fx"),
                    (GuiGraphics g, DeltaTracker d) -> draw(g, g.guiWidth(), g.guiHeight()));
        }
    }

    private static void draw(GuiGraphics g, int w, int h) {
        Font f = Minecraft.getInstance().font;
        int corr = level(RagnarokMod.CORRUPCAO);
        int gl = Math.max(glitch > 0 ? glitchPow : 0, level(RagnarokMod.DEFEITO));
        if (corr > 0 && (time / 20) % 3 == 0) gl = Math.max(gl, corr);
        if (corr > 0) g.fill(0, 0, w, h, 0x30400060);
        if (gl > 0) glitch(g, w, h, gl);

        int st = level(RagnarokMod.ESTATICA);
        for (int i = 0; i < st * 500; i++) {
            int x = RND.nextInt(w), y = RND.nextInt(h), c = RND.nextInt(256);
            g.fill(x, y, x + 3, y + 2, 0xB0000000 | c * 0x010101);
        }
        int blood = level(RagnarokMod.SANGRAMENTO);
        if (blood > 0) border(g, w, h, 0x900000, 60 + (int) (40 * Math.sin(time * 0.2)));
        if (level(RagnarokMod.PARALISIA) > 0) border(g, w, h, 0x2299CC, 80);
        if (level(RagnarokMod.PESO) > 0) border(g, w, h, 0x000000, 130);
        int mad = level(RagnarokMod.LOUCURA);
        if (mad > 0) {
            String[] voices = {"eles estão vendo", "não olhe pra trás", "você já morreu", "acorde", "isso não é real"};
            Random r = new Random(time / 15);
            for (int i = 0; i < mad; i++)
                g.drawString(f, voices[r.nextInt(voices.length)], r.nextInt(Math.max(1, w - 100)),
                        r.nextInt(Math.max(1, h - 10)), 0x99DDDDDD);
        }
        if (rain > 0 || level(RagnarokMod.POSSESSAO) > 0) {
            for (int i = 0; i < 60; i++) {
                Random r = new Random(i * 91L);
                int x = r.nextInt(w), len = 10 + r.nextInt(40), y = (r.nextInt(h) + time * (2 + r.nextInt(4))) % (h + len) - len;
                g.fill(x, y, x + 2, y + len, 0xA08B0000);
            }
        }
        if (crack > 0 || level(RagnarokMod.RACHADA) > 0) crack(g, w, h);
        if (level(RagnarokMod.CONGELAMENTO) > 0) border(g, w, h, 0xCCF0FF, 170);
        if (level(RagnarokMod.FEBRE) > 0) g.fill(0, 0, w, h, (35 + (int) (25 * Math.sin(time * 0.1))) << 24 | 0xFF6600);
        if (level(RagnarokMod.RADIACAO) > 0) {
            g.fill(0, 0, w, h, 0x2533FF00);
            for (int i = 0; i < 80; i++) { int x = RND.nextInt(w), y = RND.nextInt(h); g.fill(x, y, x + 2, y + 2, 0xC0AAFF66); }
        }
        int tunnel = level(RagnarokMod.TUNEL);
        if (tunnel > 0) {
            int bx = w * Math.min(40, 20 + tunnel * 5) / 100, by = h * Math.min(40, 20 + tunnel * 5) / 100;
            for (int i = 0; i < 10; i++) {
                int dx = bx - i * 6, dy = by - i * 4, a = 0x50000000;
                g.fill(0, 0, w, Math.max(0, dy), a); g.fill(0, h - Math.max(0, dy), w, h, a);
                g.fill(0, 0, Math.max(0, dx), h, a); g.fill(w - Math.max(0, dx), 0, w, h, a);
            }
        }
        if (eye > 0 || level(RagnarokMod.VIGIADO) > 0) eye(g, w / 2, h / 5);
        if (sleep > 0 || level(RagnarokMod.DESMAIO) > 0) {
            int lid = (int) (h / 2 * (0.6 + 0.4 * Math.sin(time * 0.07)));
            g.fill(0, 0, w, lid, 0xFF000000);
            g.fill(0, h - lid, w, h, 0xFF000000);
        }
        if (count > 0) {
            int s = (count + 19) / 20;
            big(g, f, countText, w / 2, 20, 1.5F, 0xFFFFFFFF);
            big(g, f, String.format("%02d:%02d", s / 60, s % 60), w / 2, 36, 3F, 0xFFFF2A40);
        }
        if (say > 0) {
            int n = Math.min(line.length(), sayMax - say);
            g.fill(0, h - 90, w, h - 62, 0xB0000000);
            big(g, f, line.substring(0, n), w / 2, h - 80, 1.5F, 0xFFFFFFFF);
        }
        if (flash > 0) g.fill(0, 0, w, h, Math.min(255, flash * 6) << 24 | 0xFFFFFF);
        if (level(RagnarokMod.MARCA) > 0) logoAt(g, w / 2 - 40, 6, 80, 0.8F);

        if (alert > 0) { g.fill(0, 0, w, h, 0x90100000); glitch(g, w, h, 1); box(g, f, w, h, "ALERTA DO SISTEMA", title, text); }
        if (death > 0) death(g, f, w, h);
        if (black > 0) g.fill(0, 0, w, h, 0xFF000000);
        if (logo > 0) {
            float a = Math.max(0.05F, Math.min(1F, Math.min(logo, logoMax - logo) / 20F));
            g.fill(0, 0, w, h, (int) (a * 220) << 24);
            int lw = Math.min(256, w - 20);
            logoAt(g, (w - lw) / 2, (h - lw / 2) / 2, lw, a);
        }
    }

    private static void logoAt(GuiGraphics g, int x, int y, int width, float alpha) {
        RenderSystem.enableBlend();
        g.setColor(1F, 1F, 1F, alpha);
        g.blit(LOGO, x, y, 0, 0, width, width / 2, width, width / 2);
        g.setColor(1F, 1F, 1F, 1F);
    }

    private static void crack(GuiGraphics g, int w, int h) {
        Random r = new Random(7);
        for (int i = 0; i < 14; i++) {
            double x = w * 0.65, y = h * 0.35, a = i * Math.PI / 7;
            for (int j = 0; j < 220; j++) {
                if (j % 12 == 0) a += (r.nextDouble() - 0.5) * 0.8;
                x += Math.cos(a) * 2; y += Math.sin(a) * 2;
                g.fill((int) x, (int) y, (int) x + 2, (int) y + 1, 0xC0E8F4FF);
            }
        }
    }

    private static void eye(GuiGraphics g, int cx, int cy) {
        int open = time % 80 < 5 ? 2 : 20;
        for (int dx = -50; dx <= 50; dx++) {
            int hh = (int) (open * (1 - dx * dx / 2500.0));
            g.fill(cx + dx, cy - hh, cx + dx + 1, cy + hh, 0xD0FFDD22);
        }
        int look = (int) (Math.sin(time * 0.05) * 15);
        g.fill(cx + look - 4, cy - open + 2, cx + look + 4, cy + open - 2, 0xFF100000);
    }

    private static void border(GuiGraphics g, int w, int h, int rgb, int alpha) {
        for (int i = 0; i < 8; i++) {
            int c = (alpha * (8 - i) / 8) << 24 | rgb, d = i * 5;
            g.fill(d, d, w - d, d + 5, c);
            g.fill(d, h - d - 5, w - d, h - d, c);
            g.fill(d, d + 5, d + 5, h - d - 5, c);
            g.fill(w - d - 5, d + 5, w - d, h - d - 5, c);
        }
    }

    private static void glitch(GuiGraphics g, int w, int h, int power) {
        for (int y = 0; y < h; y += 4) g.fill(0, y, w, y + 1, 0x30000000);
        for (int i = 0; i < power * 7; i++) {
            int x = RND.nextInt(w) - 40, y = RND.nextInt(h), bw = 20 + RND.nextInt(120), bh = 1 + RND.nextInt(5);
            int[] colors = {0x90FF1020, 0x70800010, 0x5000E5FF, 0xA0000000};
            g.fill(x, y, x + bw, y + bh, colors[RND.nextInt(colors.length)]);
        }
        border(g, w, h, 0xB00018, 25 * power);
    }

    private static String corrupt(String s, float ok) {
        StringBuilder b = new StringBuilder(s);
        for (int i = (int) (s.length() * Math.min(1F, ok)); i < s.length(); i++)
            if (b.charAt(i) != ' ') b.setCharAt(i, "#%&@/+?<>01".charAt(RND.nextInt(11)));
        return b.toString();
    }

    private static void big(GuiGraphics g, Font f, String s, int cx, int y, float scale, int color) {
        float fit = Math.min(scale, 230F / Math.max(1, f.width(s)));
        g.pose().pushPose();
        g.pose().translate(cx, y, 0);
        g.pose().scale(fit, fit, 1);
        g.drawCenteredString(f, s, 0, 0, color);
        g.pose().popPose();
    }

    private static void box(GuiGraphics g, Font f, int w, int h, String head, String main, String sub) {
        int cx = w / 2, x = cx - 125, y = h / 2 - 55;
        g.fill(x, y, x + 250, y + 90, 0xE0180004);
        g.renderOutline(x, y, 250, 90, 0xFFE0102A);
        for (int i = 0; i < 240; i += 10)
            for (int k = 0; k < 7; k++) g.fill(x + 3 + i + 6 - k, y + 4 + k, x + 3 + i + 11 - k, y + 5 + k, 0xFFE0102A);
        g.drawCenteredString(f, head, cx, y + 18, 0xFFE0102A);
        big(g, f, main, cx, y + 33, 2.5F, 0xFFFF2A40);
        g.drawCenteredString(f, "[ PROTOCOLO ATIVO ]", cx, y + 68, (time / 6) % 2 == 0 ? 0xFFFF2A40 : 0xFF80000F);
        g.drawCenteredString(f, sub, cx, y + 102, 0xFFFFFFFF);
    }

    private static void death(GuiGraphics g, Font f, int w, int h) {
        int t = death;
        g.fill(0, 0, w, h, 0xF4080002);
        if (t < 80) {
            String[] lines = {"> conectar //nucleo/ragnarok --forcar", "  handshake ........ OK", "> montar /dev/realidade",
                    "  0x02B04 9A 34 12  LDA #$1234", "> carregar fim_dos_tempos.sys", "  ERR_REVIVE_NOT_FOUND",
                    "> sobrescrever regras --sem-volta", "  PROTOCOLO_MORTE -> ATIVO"};
            int chars = t * 4;
            for (int i = 0; i < lines.length && chars > 0; i++) {
                g.drawString(f, lines[i].substring(0, Math.min(chars, lines[i].length())), 8, 8 + i * 11, 0xFFFF2A40);
                chars -= lines[i].length();
            }
        } else if (t < 90) {
            int half = (t - 79) * 12;
            g.fill(w / 2 - half, h / 2, w / 2 + half, h / 2 + 1, 0xFFFFFFFF);
        } else if (t < 180) {
            glitch(g, w, h, t > 165 ? 4 : 1);
            box(g, f, w, h, "FALHA #0013", corrupt("MORTE CANÔNICA", (t - 90) / 30F),
                    t > 120 ? corrupt("A morte não perdoa.", (t - 120) / 25F) : "");
        } else if (t < 215) {
            glitch(g, w, h, 5);
            logoAt(g, w / 2 - 80, h / 2 - 55, 160, 1F);
            big(g, f, "NÃO HÁ VOLTA.", w / 2, h / 2 + 35, 2F, 0xFFFFFFFF);
        } else {
            g.fill(0, 0, w, h, 0xFF000000);
        }
    }
}
