package pl.matura;

import java.util.*;
import pl.matura.Tresc.Osoba;
import pl.matura.Tresc.Pytanie;

/** Stan i zasady gry. Czysta Java, bez Minecrafta, żeby dało się to testować. */
public final class Gra {
    public static final int LEKCJA = 20 * 75, PRZERWA = 20 * 35, SPOZNIENIE = 20 * 25;
    public static final int LEKCJI = 5, DNI = 20, DZIEN_PROBNEJ = 6, DZIEN_STUDNIOWKI = 15;

    public boolean rozpoczeta, koniec;
    public String imie = "Uczeń", sciezka = "";
    public List<String> rozszerzenia = new ArrayList<>();
    public Map<String, Integer> wiedza = new LinkedHashMap<>();
    public Map<String, Integer> zaufanie = new LinkedHashMap<>();
    public List<String> wiadomosci = new ArrayList<>();
    public int dzien = 1, lekcja = 0, tik = 0;
    public boolean przerwa = true, obecny, spozniony, zaliczona;
    public int zl = 20, podejrzenie, sciagi, kondycja, talent, znajomi, nieobecnosci;
    public boolean probnaZrobiona, studniowkaZrobiona, uzylSciagi;
    public Map<String, Boolean> zadaniaDzis = new LinkedHashMap<>();

    // trwające pytanie / egzamin
    public String tryb = "";              // lekcja, tablica, egzamin
    public List<String> egzPrzedmioty = new ArrayList<>();
    public int egzPrzedmiot, egzNr, egzDobre;
    public Map<String, Integer> wyniki = new LinkedHashMap<>();
    public String pytaniePrzedmiot = "";
    public int pytanieNr;
    public List<String> opcje = new ArrayList<>();
    public boolean probny;

    private transient Random los = new Random();
    private Random los() { if (los == null) los = new Random(); return los; }

    public int wiedza(String p) { return wiedza.getOrDefault(p, 0); }
    public int zaufanie(String p) { return zaufanie.getOrDefault(p, 50); }
    private void dodaj(Map<String, Integer> m, String k, int start, int ile) {
        m.put(k, Math.max(0, Math.min(100, m.getOrDefault(k, start) + ile)));
    }
    private void wiedzaPlus(String p, int ile) { dodaj(wiedza, p, 0, ile); }
    private void ufa(String p, int ile) { dodaj(zaufanie, p, 50, ile); }

    public List<String> przedmioty() {
        List<String> l = new ArrayList<>(Tresc.PODSTAWA);
        l.addAll(rozszerzenia);
        return l;
    }

    /** Plan lekcji: 5 dni, 5 lekcji. */
    public String plan(int dzienNr, int nr) {
        List<String> r = rozszerzenia.size() == 2 ? rozszerzenia : List.of("historia", "wos");
        String[][] p = {
            {"polski", "matematyka", "angielski", r.get(0), "wf"},
            {"matematyka", "polski", r.get(1), "angielski", "matematyka"},
            {"angielski", r.get(0), "matematyka", "polski", "wf"},
            {"polski", "polski", "matematyka", r.get(1), "angielski"},
            {"matematyka", "angielski", r.get(0), r.get(1), "polski"}};
        return p[(dzienNr - 1) % 5][nr];
    }
    public String teraz() { return plan(dzien, lekcja); }

    public String dzienTygodnia() {
        return new String[]{"Poniedziałek", "Wtorek", "Środa", "Czwartek", "Piątek"}[(dzien - 1) % 5];
    }

    public String hud() {
        if (!rozpoczeta) return "";
        if (koniec) return "Matura za Tobą";
        int zostalo = ((przerwa ? PRZERWA : LEKCJA) - tik) / 20;
        return dzienTygodnia() + " (dzień " + dzien + "/" + DNI + ")\n"
                + (przerwa ? "Przerwa, potem: " : "Lekcja: ") + Tresc.nazwa(teraz()) + "\n"
                + String.format("%d:%02d", zostalo / 60, zostalo % 60) + "  |  " + zl + " zł  |  podejrzenia " + podejrzenie + "%";
    }

    /** Wywoływane co tik. Zwraca "dzwonek", "spozniony" albo null. */
    public String tik(boolean wSali) {
        if (!rozpoczeta || koniec || tryb.equals("egzamin")) return null;
        tik++;
        if (przerwa) {
            if (tik >= PRZERWA) {
                przerwa = false; tik = 0; obecny = false; spozniony = false; zaliczona = false;
                return "dzwonek";
            }
            return null;
        }
        String p = teraz();
        if (wSali) obecny = true;
        if (tik == SPOZNIENIE && !obecny) {
            spozniony = true; ufa(p, -5);
            return "spozniony";
        }
        if (tik >= LEKCJA) {
            koniecLekcji();
            return "dzwonek";
        }
        return null;
    }

    private void koniecLekcji() {
        if (!obecny) {
            nieobecnosci++; ufa(teraz(), -5); podejrzenie = Math.min(100, podejrzenie + 6);
            wiadomosci.add("Dziennik: nieobecność, " + Tresc.nazwa(teraz()));
        }
        przerwa = true; tik = 0; lekcja++;
        if (tryb.equals("lekcja")) tryb = "";
        if (lekcja >= LEKCJI) nowyDzien();
        kontrolaPodejrzen();
    }

    private void nowyDzien() {
        lekcja = 0; dzien++; zadaniaDzis.clear();
        podejrzenie = Math.max(0, podejrzenie - 5);
        zl += 5;
        if (dzien == DZIEN_PROBNEJ) wiadomosci.add("Sekretariat: dziś możesz pisać próbną maturę (telefon).");
        if (dzien == DZIEN_STUDNIOWKI) wiadomosci.add("Ola: studniówka! Zajrzyj do mnie.");
        if (dzien > DNI) {
            dzien = DNI;
            przerwa = true;
            if (!czasMatury()) wiadomosci.add("Dyrekcja: czas na MATURĘ. Otwórz telefon.");
        }
    }

    private void kontrolaPodejrzen() {
        if (podejrzenie < 100) return;
        podejrzenie = 40; sciagi = 0; zl = Math.max(0, zl - 20);
        for (String id : przedmioty()) ufa(id, -15);
        wiadomosci.add("Dyrektor: dywanik! Konfiskata ściąg i -20 zł.");
    }

    public boolean czasMatury() {
        return dzien >= DNI && wiadomosci.stream().anyMatch(s -> s.contains("MATURĘ"));
    }

    // ---------- ekrany ----------

    public Ekran start() {
        return new Ekran("okno", "MATURA – pierwszy dzień",
                "Wrzesień. Stoisz przed liceum z plecakiem cięższym od Ciebie. Za 4 tygodnie matura. Wpisz swoje imię i naciśnij Enter.")
                .pole("imie:");
    }

    private Ekran wyborSciezki() {
        Ekran e = new Ekran("okno", "Kim chcesz być?", imie + ", wybierz ścieżkę.\nKujon: więcej wiedzy. Sportowiec: bonusy z WF. Artysta: lepsze wypracowania. "
                + "Dusza towarzystwa: szybsze przyjaźnie. Kombinator: ściągi i handel, ale z ryzykiem.");
        for (String s : Tresc.SCIEZKI) e.b(Tresc.nazwa(s), "sciezka:" + s);
        return e;
    }

    private Ekran wyborRozszerzen() {
        Ekran e = new Ekran("okno", "Rozszerzenia (" + rozszerzenia.size() + "/2)", "Wybierz dwa przedmioty.");
        for (String r : Tresc.ROZSZERZENIA) if (!rozszerzenia.contains(r)) e.b(Tresc.nazwa(r), "rozsz:" + r);
        return e;
    }

    public Ekran telefon() {
        if (!rozpoczeta) return start();
        Ekran e = new Ekran("telefon", "Telefon", dzienTygodnia() + ", dni do matury: " + Math.max(0, DNI - dzien + 1)
                + "\nŚcieżka: " + Tresc.nazwa(sciezka) + "\nKasa: " + zl + " zł, ściągi: " + sciagi);
        e.b("Plan lekcji", "plan").b("Dziennik", "dziennik").b("Wiadomości", "sms").b("Zadania", "zadania");
        e.b("Poczekaj na dzwonek", "czekaj");
        if (dzien >= DZIEN_PROBNEJ && !probnaZrobiona && !czasMatury()) e.b("Próbna matura", "probna");
        if (czasMatury() && !koniec) e.b("PISZ MATURĘ", "matura");
        if (koniec) e.b("Wyniki", "wyniki");
        return e;
    }

    private Ekran okno(String t, String s) { return new Ekran("okno", t, s).b("OK", "zamknij"); }

    public Ekran rozmowa(String id) {
        Osoba o = Tresc.OSOBY.get(id);
        if (o == null) return null;
        if (!rozpoczeta) return start();
        if (!tryb.isEmpty()) return biezacePytanie("");
        String maruda = o.marudzenie().get(los().nextInt(o.marudzenie().size()));
        Ekran e = new Ekran("okno", o.imie(), "„" + o.powitanie() + "”\n„" + maruda + "”");
        if (!o.przedmiot().isEmpty()) {
            String p = o.przedmiot();
            e.tekst += "\nZaufanie: " + zaufanie(p) + "%";
            if (!przerwa && teraz().equals(p) && !zaliczona) e.b(p.equals("wf") ? "Ćwicz" : "Uważaj na lekcji", "lekcja:" + p);
            if (!p.equals("wf") && !zadaniaDzis.containsKey(p)) e.b("Poproś o zadanie dodatkowe", "dodatkowe:" + p);
            if (p.equals("wf")) e.b("Trening po lekcjach", "trening");
        } else if (id.equals("wozny")) {
            e.b("Kup ściągę (15 zł)", "kupsciage");
            if (przerwa) e.b("Wagary: wymknij się tylnym wyjściem", "wagary");
            if (!zadaniaDzis.containsKey("przysluga")) e.b("Zanieś klucze (10 zł)", "przysluga");
        } else if (id.equals("kuba")) {
            if (!zadaniaDzis.containsKey("kuba")) e.b("Pogadaj", "kuba");
            if (sciagi > 0) e.b("Sprzedaj ściągę (25 zł)", "sprzedaj");
        } else {
            if (!zadaniaDzis.containsKey("ola")) e.b("Ucz się z Olą", "ola");
            if (dzien >= DZIEN_STUDNIOWKI && !studniowkaZrobiona) e.b("Studniówka!", "studniowka");
        }
        return e.b("Do widzenia", "zamknij");
    }

    private Ekran zadaj(String p) {
        pytaniePrzedmiot = p;
        List<Pytanie> l = Tresc.PYTANIA.get(p);
        if (!tryb.equals("egzamin")) pytanieNr = los().nextInt(l.size());
        opcje = new ArrayList<>(l.get(pytanieNr).opcje());
        Collections.shuffle(opcje, los());
        return biezacePytanie("");
    }

    private Ekran biezacePytanie(String naglowek) {
        if (tryb.equals("egzamin") && pytaniePrzedmiot.equals("wypracowanie")) return wypracowanie();
        Pytanie q = Tresc.PYTANIA.get(pytaniePrzedmiot).get(pytanieNr);
        String info = tryb.equals("lekcja") ? "Notatka z tablicy: " + q.lekcja() + "\n\n" : "";
        Ekran e = new Ekran(tryb.equals("egzamin") ? "dziennik" : "okno", Tresc.nazwa(pytaniePrzedmiot), naglowek + info + q.tresc());
        if (q.otwarte()) e.pole("odp:");
        else for (int i = 0; i < opcje.size(); i++) e.b(opcje.get(i), "wybor:" + i);
        if (sciagi > 0) e.b("Zerknij na ściągę (" + sciagi + ")", "sciaga");
        return e;
    }

    // ---------- akcje ----------

    public Ekran akcja(String a) {
        int k = a.indexOf(':');
        String co = k < 0 ? a : a.substring(0, k);
        String arg = k < 0 ? "" : a.substring(k + 1);

        if (co.equals("zamknij")) return null;
        if (co.equals("imie")) {
            if (rozpoczeta) return null;
            if (!arg.isBlank()) imie = arg.trim().substring(0, Math.min(16, arg.trim().length()));
            return wyborSciezki();
        }
        if (co.equals("sciezka")) {
            if (rozpoczeta || !Tresc.SCIEZKI.contains(arg)) return null;
            sciezka = arg;
            return wyborRozszerzen();
        }
        if (co.equals("rozsz")) {
            if (rozpoczeta || sciezka.isEmpty()) return null;
            if (Tresc.ROZSZERZENIA.contains(arg) && !rozszerzenia.contains(arg)) rozszerzenia.add(arg);
            if (rozszerzenia.size() < 2) return wyborRozszerzen();
            rozpoczeta = true;
            if (sciezka.equals("kombinator")) sciagi = 2;
            wiadomosci.add("Wychowawczyni: witaj w klasie maturalnej, " + imie + ".");
            return okno("Witaj w szkole", "Sale mają nauczycielki, woźny ma sekrety, a telefon ma plan. Po dzwonku idź na lekcję i kliknij nauczyciela prawym przyciskiem.");
        }
        if (!rozpoczeta) return start();

        switch (co) {
            case "telefon": return telefon();
            case "plan": {
                StringBuilder s = new StringBuilder();
                String[] d = {"Pn", "Wt", "Śr", "Cz", "Pt"};
                for (int i = 0; i < 5; i++) {
                    s.append(d[i]).append(": ");
                    for (int j = 0; j < LEKCJI; j++) s.append(j > 0 ? ", " : "").append(Tresc.nazwa(plan(i + 1, j)));
                    s.append('\n');
                }
                return new Ekran("telefon", "Plan lekcji", s.toString()).b("Wróć", "telefon");
            }
            case "dziennik": {
                StringBuilder s = new StringBuilder();
                for (String p : przedmioty())
                    s.append(Tresc.nazwa(p)).append(": wiedza ").append(wiedza(p)).append("%, ocena ").append(ocena(wiedza(p)))
                     .append(", zaufanie ").append(zaufanie(p)).append("%\n");
                s.append("Nieobecności: ").append(nieobecnosci).append("\nKondycja: ").append(kondycja)
                 .append(", talent: ").append(talent).append(", znajomi: ").append(znajomi);
                return new Ekran("dziennik", "Dziennik – " + imie, s.toString()).b("Wróć", "telefon");
            }
            case "sms": {
                List<String> l = new ArrayList<>(wiadomosci);
                Collections.reverse(l);
                return new Ekran("telefon", "Wiadomości", String.join("\n\n", l.subList(0, Math.min(8, l.size())))).b("Wróć", "telefon");
            }
            case "zadania": return new Ekran("telefon", "Zadania", "Cel: zdać maturę (min. 30% z polskiego, matematyki i angielskiego).\n"
                    + "Dziś: bądź na lekcjach, weź zadanie dodatkowe, pogadaj z Kubą i Olą.").b("Wróć", "telefon");
            case "czekaj": {
                if (!tryb.isEmpty() || koniec || !przerwa) return okno("Telefon", "Teraz nie da się przewinąć czasu.");
                tik = PRZERWA - 60;
                return null;
            }
            case "lekcja": {
                if (przerwa || !teraz().equals(arg) || zaliczona || !tryb.isEmpty()) return null;
                obecny = true; zaliczona = true;
                if (arg.equals("wf")) {
                    kondycja += sciezka.equals("sportowiec") ? 3 : 1;
                    ufa("wf", 8);
                    return okno("WF", "Dwutakt, kozłowanie i trzy kółka. Kondycja: " + kondycja);
                }
                tryb = "lekcja";
                return zadaj(arg);
            }
            case "dodatkowe": {
                if (!przedmioty().contains(arg) || zadaniaDzis.containsKey(arg) || !tryb.isEmpty()) return null;
                zadaniaDzis.put(arg, true);
                tryb = "tablica";
                return zadaj(arg);
            }
            case "wybor": {
                if (tryb.isEmpty()) return null;
                int i;
                try { i = Integer.parseInt(arg); } catch (NumberFormatException x) { return null; }
                return i >= 0 && i < opcje.size() ? odpowiedz(opcje.get(i)) : null;
            }
            case "odp": return tryb.isEmpty() ? null : odpowiedz(arg);
            case "sciaga": return sciaga();
            case "trening": {
                if (zadaniaDzis.containsKey("trening")) return okno("Pan Marek", "Na dziś wystarczy.");
                zadaniaDzis.put("trening", true);
                kondycja += sciezka.equals("sportowiec") ? 3 : 1;
                return okno("Trening", "Kondycja: " + kondycja);
            }
            case "kupsciage": {
                if (zl < 15) return okno("Pan Zenek", "Bez gotówki nie ma rozmowy.");
                zl -= 15; sciagi++;
                return okno("Pan Zenek", "Tylko nie mów, skąd masz. Ściągi: " + sciagi);
            }
            case "sprzedaj": {
                if (sciagi < 1) return null;
                sciagi--; zl += sciezka.equals("kombinator") ? 35 : 25; znajomi++;
                podejrzenie = Math.min(100, podejrzenie + 20);
                kontrolaPodejrzen();
                return okno("Kuba", "Interes życia. Tylko ktoś nas chyba widział…");
            }
            case "wagary": {
                if (!przerwa) return null;
                nieobecnosci++; ufa(teraz(), -8); zl += 10; talent++; znajomi++;
                podejrzenie = Math.min(100, podejrzenie + (sciezka.equals("kombinator") ? 10 : 20));
                wiadomosci.add("Dziennik: nieobecność, " + Tresc.nazwa(teraz()));
                lekcja++; tik = 0;
                if (lekcja >= LEKCJI) nowyDzien();
                kontrolaPodejrzen();
                return okno("Wagary", "Kebab, park i 10 zł za ulotki. Jedna lekcja przepadła.");
            }
            case "przysluga": {
                if (zadaniaDzis.containsKey("przysluga")) return null;
                zadaniaDzis.put("przysluga", true); zl += 10;
                return okno("Pan Zenek", "Dzięki. Masz dychę.");
            }
            case "kuba": case "ola": {
                if (zadaniaDzis.containsKey(co)) return null;
                zadaniaDzis.put(co, true);
                znajomi += sciezka.equals("dusza") ? 2 : 1;
                if (co.equals("ola")) {
                    String p = przedmioty().stream().min(Comparator.comparingInt(this::wiedza)).orElse("polski");
                    wiedzaPlus(p, 5);
                    return okno("Ola", "Przerobiliśmy razem: " + Tresc.nazwa(p) + " (+5 wiedzy).");
                }
                talent++;
                return okno("Kuba", "Pół przerwy o niczym. Znajomi: " + znajomi);
            }
            case "studniowka": {
                if (studniowkaZrobiona || dzien < DZIEN_STUDNIOWKI) return null;
                return new Ekran("okno", "Studniówka", "Jak się bawisz?").b("Poloneza z Olą", "bal:polonez")
                        .b("Całą noc na parkiecie", "bal:parkiet").b("Kujesz w szatni", "bal:szatnia");
            }
            case "bal": {
                if (studniowkaZrobiona || dzien < DZIEN_STUDNIOWKI) return null;
                studniowkaZrobiona = true;
                if (arg.equals("szatnia")) { for (String p : przedmioty()) wiedzaPlus(p, 4); return okno("Szatnia", "Nudno, ale +4 wiedzy ze wszystkiego."); }
                znajomi += 3;
                if (arg.equals("polonez") && znajomi >= 8) talent += 3;
                return okno("Studniówka", "Noc, którą będziesz pamiętać. Znajomi: " + znajomi);
            }
            case "probna": {
                if (tryb.equals("egzamin") && probny) return biezacePytanie("");
                if (dzien < DZIEN_PROBNEJ || probnaZrobiona || !tryb.isEmpty() || czasMatury()) return null;
                return zacznijEgzamin(true);
            }
            case "matura": {
                if (!czasMatury() || koniec) return null;
                if (tryb.equals("egzamin")) return biezacePytanie("");
                return zacznijEgzamin(false);
            }
            case "wypr": return tryb.equals("egzamin") && pytaniePrzedmiot.equals("wypracowanie") ? ocenWypracowanie(arg) : null;
            case "wyniki": return wynikiEkran();
            default: return null;
        }
    }

    private Ekran sciaga() {
        if (tryb.isEmpty() || sciagi < 1 || pytaniePrzedmiot.equals("wypracowanie")) return null;
        sciagi--;
        int ryzyko = sciezka.equals("kombinator") ? 15 : 30;
        podejrzenie = Math.min(100, podejrzenie + 10);
        if (los().nextInt(100) < ryzyko) {
            ufa(pytaniePrzedmiot, -20); podejrzenie = Math.min(100, podejrzenie + 20);
            if (tryb.equals("egzamin") && !probny) {
                wyniki.put(pytaniePrzedmiot, 0);
                return nastepnyPrzedmiot("WPADKA! Arkusz unieważniony.\n\n");
            }
            kontrolaPodejrzen();
            return biezacePytanie("WPADKA! „A co my tu mamy?” Zaufanie spada.\n\n");
        }
        uzylSciagi = true;
        return biezacePytanie("Na ściądze: " + Tresc.PYTANIA.get(pytaniePrzedmiot).get(pytanieNr).odpowiedz() + "\n\n");
    }

    private Ekran odpowiedz(String odp) {
        if (pytaniePrzedmiot.equals("wypracowanie")) return null;
        Pytanie q = Tresc.PYTANIA.get(pytaniePrzedmiot).get(pytanieNr);
        boolean ok = odp.trim().equalsIgnoreCase(q.odpowiedz());
        if (tryb.equals("egzamin")) {
            if (ok) egzDobre++;
            egzNr++;
            if (egzNr < Tresc.PYTANIA.get(pytaniePrzedmiot).size()) { pytanieNr = egzNr; return zadaj(pytaniePrzedmiot); }
            int procent = egzDobre * 100 / egzNr;
            // nauka z lekcji daje do 20 punktów zapasu
            procent = Math.min(100, procent + wiedza(pytaniePrzedmiot) / 5);
            wyniki.put(pytaniePrzedmiot, procent);
            if (pytaniePrzedmiot.equals("polski")) {
                pytaniePrzedmiot = "wypracowanie";
                return wypracowanie();
            }
            return nastepnyPrzedmiot("");
        }
        String p = pytaniePrzedmiot;
        tryb = "";
        int zysk = sciezka.equals("kujon") ? 11 : 8;
        if (ok) { wiedzaPlus(p, zysk); ufa(p, 6); return okno("Dobrze!", "Wiedza " + wiedza(p) + "%, zaufanie " + zaufanie(p) + "%."); }
        wiedzaPlus(p, 3); ufa(p, -2);
        return okno("Źle", "Poprawnie: " + q.odpowiedz() + ". Coś jednak zostało w głowie (+3).");
    }

    private Ekran wypracowanie() {
        return new Ekran("dziennik", "Wypracowanie", "Czy warto poświęcić się dla innych? Odwołaj się do lektury. "
                + "Napisz kilka zdań (min. 100 znaków), wymień bohatera lub tytuł i użyj słowa „ponieważ”. Enter wysyła.").pole("wypr:");
    }

    private Ekran ocenWypracowanie(String t) {
        String s = t.toLowerCase(Locale.ROOT);
        int pkt = 0;
        if (s.length() >= 100) pkt += 40;
        if (s.length() >= 220) pkt += 20;
        for (String slowo : List.of("lalk", "wokulski", "dziad", "konrad", "judym", "tadeusz", "wesel", "kamieni", "antygon"))
            if (s.contains(slowo)) { pkt += 25; break; }
        if (s.contains("ponieważ")) pkt += 15;
        if (sciezka.equals("artysta")) pkt += 10;
        wyniki.put("polski", (wyniki.getOrDefault("polski", 0) + Math.min(100, pkt)) / 2);
        return nastepnyPrzedmiot("");
    }

    private Ekran zacznijEgzamin(boolean probna) {
        probny = probna; tryb = "egzamin"; wyniki.clear();
        egzPrzedmioty = przedmioty(); egzPrzedmiot = 0; egzNr = 0; egzDobre = 0; pytanieNr = 0;
        return zadaj(egzPrzedmioty.get(0));
    }

    private Ekran nastepnyPrzedmiot(String info) {
        egzPrzedmiot++; egzNr = 0; egzDobre = 0; pytanieNr = 0;
        if (egzPrzedmiot < egzPrzedmioty.size()) {
            Ekran e = zadaj(egzPrzedmioty.get(egzPrzedmiot));
            e.tekst = info + e.tekst;
            return e;
        }
        tryb = "";
        if (probny) probnaZrobiona = true; else koniec = true;
        return wynikiEkran();
    }

    public boolean zdana() {
        return Tresc.PODSTAWA.stream().allMatch(p -> wyniki.getOrDefault(p, 0) >= 30);
    }

    private Ekran wynikiEkran() {
        StringBuilder s = new StringBuilder();
        wyniki.forEach((p, v) -> s.append(Tresc.nazwa(p)).append(": ").append(v).append("%\n"));
        String t = probny ? "Próbna matura" : zdana() ? "MATURA ZDANA!" : "Do zobaczenia w sierpniu…";
        if (!probny) {
            s.append('\n').append(!zdana() ? "Poprawka. Pani Halina już zaciera ręce."
                    : sciezka.equals("kombinator") && uzylSciagi ? "Zdane sposobem. Zakładasz firmę z Panem Zenkiem."
                    : sciezka.equals("sportowiec") && kondycja >= 15 ? "Stypendium sportowe!"
                    : sciezka.equals("artysta") && talent >= 8 ? "Dostajesz się na akademię sztuk."
                    : sciezka.equals("dusza") && znajomi >= 20 ? "Cała szkoła świętuje razem z Tobą."
                    : "Studia stoją otworem.");
        }
        return okno(t, s.toString());
    }

    public static int ocena(int w) { return w >= 85 ? 5 : w >= 65 ? 4 : w >= 45 ? 3 : w >= 25 ? 2 : 1; }
}
