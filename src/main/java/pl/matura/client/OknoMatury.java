package pl.matura.client;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import pl.matura.Ekran;
import pl.matura.Mod;
import pl.matura.Siec;

import java.util.List;

/** Jedno okno dla rozmów, telefonu i dziennika, różni się tłem i kolorem tekstu. */
public class OknoMatury extends Screen {
    private final Ekran e;
    private EditBox pole;
    private int x, y, w, h, dolTekstu, przewiniecie;

    public OknoMatury(Ekran e) {
        super(Component.literal(e.tytul));
        this.e = e;
    }

    @Override
    protected void init() {
        w = Math.min(320, width - 12);
        h = Math.min(230, height - 8);
        x = (width - w) / 2;
        y = (height - h) / 2;

        int n = e.przyciski.size();
        int kolumny = n > 3 ? 2 : 1;
        int rzedy = (n + kolumny - 1) / kolumny;
        int gora = y + h - 10 - rzedy * 21;
        int bw = (w - 28 - (kolumny - 1) * 4) / kolumny;
        for (int i = 0; i < n; i++) {
            Ekran.Przycisk p = e.przyciski.get(i);
            addRenderableWidget(Button.builder(Component.literal(p.napis()), b -> wyslij(p.akcja()))
                    .bounds(x + 14 + (i % kolumny) * (bw + 4), gora + (i / kolumny) * 21, bw, 20).build());
        }
        if (e.pole != null) {
            gora -= 24;
            String poprzedni = pole == null ? "" : pole.getValue();
            pole = new EditBox(font, x + 14, gora, w - 28, 20, Component.literal("odpowiedź"));
            pole.setMaxLength(500);
            pole.setValue(poprzedni);
            addRenderableWidget(pole);
            setInitialFocus(pole);
        }
        dolTekstu = gora - 4;
    }

    private void wyslij(String akcja) {
        ClientPlayNetworking.send(new Siec.Akcja(akcja));
    }

    @Override
    public boolean keyPressed(int klawisz, int kod, int mod) {
        if (pole != null && (klawisz == 257 || klawisz == 335)) {
            wyslij(e.pole + pole.getValue());
            return true;
        }
        return super.keyPressed(klawisz, kod, mod);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double sx, double sy) {
        przewiniecie = Math.max(0, przewiniecie - (int) Math.signum(sy));
        return true;
    }

    @Override
    public void renderBackground(GuiGraphics g, int mx, int my, float delta) {
        g.fill(0, 0, width, height, 0x90000000);
        String tlo = e.styl.equals("telefon") ? "telefon" : e.styl.equals("dziennik") ? "dziennik" : "okno";
        g.blit(Mod.id("textures/gui/" + tlo + ".png"), x, y, 0, 0, w, h, w, h);
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float delta) {
        super.render(g, mx, my, delta);
        int kolor = e.styl.equals("dziennik") ? 0x202030 : 0xF0F0F0;
        g.drawString(font, title, x + (w - font.width(title)) / 2, y + 9, 0xFFFFFF, true);

        List<FormattedCharSequence> linie = font.split(Component.literal(e.tekst), w - 32);
        int widoczne = Math.max(1, (dolTekstu - (y + 28)) / 10);
        przewiniecie = Math.min(przewiniecie, Math.max(0, linie.size() - widoczne));
        for (int i = 0; i < widoczne && i + przewiniecie < linie.size(); i++)
            g.drawString(font, linie.get(i + przewiniecie), x + 16, y + 28 + i * 10, kolor, false);
        if (linie.size() > widoczne + przewiniecie) g.drawString(font, "▼", x + w - 14, dolTekstu - 9, 0xFFD700, true);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
