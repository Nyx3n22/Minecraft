package pl.matura.client;

import com.google.gson.Gson;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.Minecraft;
import pl.matura.Ekran;
import pl.matura.Mod;
import pl.matura.Siec;

public class Klient implements ClientModInitializer {
    private static final Gson GSON = new Gson();
    private static String hud = "";

    @Override
    public void onInitializeClient() {
        EntityRendererRegistry.register(Mod.NAUCZYCIEL, NauczycielRenderer::new);

        ClientPlayNetworking.registerGlobalReceiver(Siec.Widok.TYPE, (paczka, kontekst) -> {
            Ekran e = GSON.fromJson(paczka.json(), Ekran.class);
            Minecraft mc = kontekst.client();
            if (e.styl.equals("hud")) hud = e.tekst;
            else if (e.styl.equals("zamknij")) {
                if (mc.screen instanceof OknoMatury) mc.setScreen(null);
            } else mc.setScreen(new OknoMatury(e));
        });
        ClientPlayConnectionEvents.DISCONNECT.register((handler, mc) -> hud = "");

        HudRenderCallback.EVENT.register((g, delta) -> {
            Minecraft mc = Minecraft.getInstance();
            if (hud.isEmpty() || mc.options.hideGui) return;
            String[] linie = hud.split("\n");
            int szer = 0;
            for (String s : linie) szer = Math.max(szer, mc.font.width(s));
            g.fill(4, 4, szer + 16, linie.length * 11 + 10, 0xB0101828);
            g.fill(4, 4, 7, linie.length * 11 + 10, 0xFFDC143C);
            for (int i = 0; i < linie.length; i++) g.drawString(mc.font, linie[i], 11, 8 + i * 11, 0xFFFFFF);
        });
    }
}
