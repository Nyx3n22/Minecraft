package pl.matura;

import java.util.*;

/** Opis okna wysyłanego z serwera do klienta. */
public final class Ekran {
    public record Przycisk(String napis, String akcja) {}

    public String styl;          // "okno", "telefon", "dziennik", "hud"
    public String tytul;
    public String tekst;
    public List<Przycisk> przyciski = new ArrayList<>();
    public String pole;          // akcja pola tekstowego, null = brak pola

    public Ekran() {}

    public Ekran(String styl, String tytul, String tekst) {
        this.styl = styl;
        this.tytul = tytul;
        this.tekst = tekst;
    }

    public Ekran pole(String akcja) {
        pole = akcja;
        return this;
    }

    public Ekran b(String napis, String akcja) {
        przyciski.add(new Przycisk(napis, akcja));
        return this;
    }
}
