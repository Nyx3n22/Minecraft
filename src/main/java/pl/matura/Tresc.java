package pl.matura;

import java.util.*;

/** Cała treść fabuły: przedmioty, nauczycielki, pytania, teksty. */
public final class Tresc {
    private Tresc() {}

    public record Pytanie(String tresc, List<String> opcje, String odpowiedz, String lekcja) {
        public boolean otwarte() { return opcje.isEmpty(); }
    }

    public record Osoba(String id, String imie, String przedmiot, String powitanie, List<String> marudzenie) {}

    public static final List<String> PODSTAWA = List.of("polski", "matematyka", "angielski");
    public static final List<String> ROZSZERZENIA = List.of("historia", "wos", "biologia", "informatyka");
    public static final List<String> SCIEZKI = List.of("kujon", "sportowiec", "artysta", "dusza", "kombinator");

    public static final Map<String, Osoba> OSOBY = new LinkedHashMap<>();
    static {
        o("polski", "Pani Grażyna", "polski", "Siadaj. I wyjmij zeszyt, a nie telefon.",
                "Co autor miał na myśli? No właśnie, nie wiesz.", "Ja w twoim wieku czytałam dwie lektury tygodniowo.", "Dzwonek jest dla nauczyciela!", "Kto ci tak pozwolił trzymać długopis?");
        o("matematyka", "Pani Halina", "matematyka", "Kartki wyciągamy. Żartuję. Na razie.",
                "To było w podstawówce.", "Widzę, że ktoś tu nie ćwiczył w domu.", "Delta sama się nie policzy.", "Czemu się uśmiechasz? Do tablicy chcesz?");
        o("angielski", "Pani Jolanta", "angielski", "Good morning. In English, please!",
                "Sit down properly!", "Po polsku to możesz na przerwie.", "Gdzie twoja praca domowa? My homework? Nie znam.", "Repeat after me. Głośniej!");
        o("historia", "Pani Bożena", "historia", "Daty same do głowy nie wejdą.",
                "Rok 966 to nie jest numer autobusu.", "Za moich czasów nie było Wikipedii.");
        o("wos", "Pani Teresa", "wos", "Dziś porozmawiamy o obowiązkach ucznia.",
                "Konstytucję czytałeś? Cała klasa nie czytała.", "Masz prawo milczeć i właśnie z niego korzystasz.");
        o("biologia", "Pani Iwona", "biologia", "Nie dotykaj szkieletu. Ma na imię Stefan.",
                "Mitochondrium płacze, jak to słyszy.", "Guma do żucia? Do kosza.");
        o("informatyka", "Pan Darek", "informatyka", "Komputery włączamy, gier nie.",
                "Próbowałeś wyłączyć i włączyć?", "Ja wszystko widzę na moim monitorze.");
        o("wf", "Pan Marek", "wf", "Trzy kółka na rozgrzewkę!",
                "Zwolnienie od mamy? Znowu?", "Ruszaj się, to nie muzeum.");
        o("wozny", "Pan Zenek (woźny)", "", "Psst. Ja tu nic nie widziałem.",
                "Po mokrym nie chodzić!");
        o("kuba", "Kuba", "", "Siema. Masz spisać matmę?", "Stary, ja też nic nie umiem.");
        o("ola", "Ola", "", "Hej! Uczymy się razem?", "Studniówka się sama nie zorganizuje.");
    }

    private static void o(String id, String imie, String przedmiot, String powitanie, String... m) {
        OSOBY.put(id, new Osoba(id, imie, przedmiot, powitanie, List.of(m)));
    }

    public static final Map<String, List<Pytanie>> PYTANIA = new LinkedHashMap<>();
    private static void z(String p, String lekcja, String tresc, String dobra, String zla1, String zla2) {
        PYTANIA.computeIfAbsent(p, k -> new ArrayList<>()).add(new Pytanie(tresc, List.of(dobra, zla1, zla2), dobra, lekcja));
    }
    private static void w(String p, String lekcja, String tresc, String odp) {
        PYTANIA.computeIfAbsent(p, k -> new ArrayList<>()).add(new Pytanie(tresc, List.of(), odp, lekcja));
    }

    static {
        z("polski", "„Pan Tadeusz” to epopeja narodowa Adama Mickiewicza.", "Kto napisał „Pana Tadeusza”?", "Adam Mickiewicz", "Juliusz Słowacki", "Cyprian Norwid");
        z("polski", "„Lalka” Prusa pokazuje społeczeństwo Warszawy XIX wieku.", "Główny bohater „Lalki” to:", "Stanisław Wokulski", "Tomasz Judym", "Andrzej Kmicic");
        z("polski", "„Dziady” cz. III powstały po powstaniu listopadowym.", "W której części „Dziadów” jest Wielka Improwizacja?", "III", "II", "IV");
        z("polski", "Oksymoron łączy wyrazy o przeciwnych znaczeniach.", "„Gorący lód” to:", "oksymoron", "epitet stały", "onomatopeja");
        z("polski", "„Wesele” Wyspiańskiego ma premierę w 1901 roku.", "Kto napisał „Wesele”?", "Stanisław Wyspiański", "Władysław Reymont", "Stefan Żeromski");
        w("polski", "Balladyna to tytułowa bohaterka dramatu Słowackiego.", "Podaj tytuł dramatu Słowackiego o siostrze, która zabiła Alinę.", "Balladyna");

        z("matematyka", "Procent to setna część liczby.", "20% z 150 to:", "30", "20", "35");
        z("matematyka", "Delta = b² − 4ac.", "Delta równania x² − 5x + 6 = 0 wynosi:", "1", "49", "-1");
        w("matematyka", "Równanie liniowe rozwiązujemy, przenosząc liczby na drugą stronę.", "Rozwiąż: 3x − 7 = 8. x = ?", "5");
        w("matematyka", "Twierdzenie Pitagorasa: a² + b² = c².", "Przyprostokątne mają 6 i 8. Przeciwprostokątna = ?", "10");
        w("matematyka", "Potęgi o tej samej podstawie mnożymy, dodając wykładniki.", "2³ · 2² = ?", "32");
        z("matematyka", "Średnia to suma podzielona przez liczbę elementów.", "Średnia liczb 2, 4, 9 to:", "5", "4", "6");

        z("angielski", "Present Perfect: have/has + III forma.", "I ___ never been to London.", "have", "has", "am");
        z("angielski", "Po 'enjoy' stawiamy formę -ing.", "I enjoy ___ books.", "reading", "to read", "read");
        z("angielski", "Drugi tryb warunkowy: If + Past Simple, would + czasownik.", "If I ___ rich, I would travel.", "were", "am", "will be");
        w("angielski", "Stopniowanie: good – better – the best.", "Stopień wyższy od 'bad' to:", "worse");
        w("angielski", "Czasowniki nieregularne trzeba znać na pamięć.", "II forma czasownika 'go' to:", "went");
        z("angielski", "'Library' to biblioteka, a księgarnia to 'bookshop'.", "'Library' znaczy:", "biblioteka", "księgarnia", "liceum");

        z("historia", "Chrzest Polski datujemy na 966 rok.", "Rok chrztu Polski:", "966", "1025", "1410");
        z("historia", "Bitwa pod Grunwaldem odbyła się w 1410 roku.", "Kto dowodził wojskami polsko-litewskimi pod Grunwaldem?", "Władysław Jagiełło", "Kazimierz Wielki", "Jan III Sobieski");
        w("historia", "Konstytucję 3 maja uchwalił Sejm Wielki w 1791 r.", "W którym roku uchwalono Konstytucję 3 maja?", "1791");
        w("historia", "Polska odzyskała niepodległość w 1918 r.", "Rok odzyskania niepodległości:", "1918");

        z("wos", "Władzę ustawodawczą sprawują Sejm i Senat.", "Władzę ustawodawczą w Polsce sprawują:", "Sejm i Senat", "Rada Ministrów", "sądy");
        w("wos", "Sejm liczy 460 posłów.", "Ilu posłów liczy Sejm?", "460");
        w("wos", "Senat liczy 100 senatorów.", "Ilu senatorów liczy Senat?", "100");
        z("wos", "Prezydenta RP wybiera Naród na 5 lat.", "Kadencja Prezydenta RP trwa:", "5 lat", "4 lata", "6 lat");

        z("biologia", "Mitochondria wytwarzają ATP.", "„Elektrownia” komórki to:", "mitochondrium", "rybosom", "wakuola");
        z("biologia", "Fotosynteza zachodzi w chloroplastach.", "Fotosynteza zachodzi w:", "chloroplastach", "jądrze", "lizosomach");
        w("biologia", "Człowiek ma w komórce somatycznej 46 chromosomów.", "Ile chromosomów ma ludzka komórka somatyczna?", "46");
        z("biologia", "Czerwone krwinki przenoszą tlen.", "Tlen we krwi przenoszą głównie:", "erytrocyty", "leukocyty", "płytki");

        w("informatyka", "System binarny używa cyfr 0 i 1.", "Liczba 101 (binarnie) dziesiętnie to:", "5");
        w("informatyka", "Jeden bajt to 8 bitów.", "Ile bitów ma bajt?", "8");
        z("informatyka", "Pętla powtarza instrukcje.", "Do powtarzania instrukcji służy:", "pętla", "zmienna", "komentarz");
        z("informatyka", "Wyszukiwanie binarne wymaga posortowanych danych.", "Wyszukiwanie binarne działa na danych:", "posortowanych", "losowych", "tylko tekstowych");
    }

    /**
     * Zadania z pliku gracza. Format: przedmiot | treść | poprawna | błędna | błędna...
     * albo (zadanie otwarte): przedmiot | treść | odpowiedź.
     * Jeśli plik ma zadania z danego przedmiotu, zastępują one wbudowane. Zwraca liczbę zadań.
     */
    public static int wczytaj(List<String> linie) {
        Map<String, List<Pytanie>> nowe = new LinkedHashMap<>();
        int ile = 0;
        for (String linia : linie) {
            String l = linia.replace("\uFEFF", "").trim();
            if (l.isEmpty() || l.startsWith("#")) continue;
            List<String> c = Arrays.stream(l.split("\\|")).map(String::trim).filter(x -> !x.isEmpty()).toList();
            if (c.size() < 3) continue;
            String p = c.get(0).toLowerCase(Locale.ROOT);
            if (!PYTANIA.containsKey(p)) continue;
            List<String> opcje = c.size() == 3 ? List.of() : List.copyOf(c.subList(2, Math.min(c.size(), 6)));
            nowe.computeIfAbsent(p, k -> new ArrayList<>())
                    .add(new Pytanie(c.get(1), opcje, c.get(2), "Zadanie z arkusza."));
            ile++;
        }
        PYTANIA.putAll(nowe);
        return ile;
    }

    public static String nazwa(String id) {
        return switch (id) {
            case "polski" -> "Język polski";
            case "matematyka" -> "Matematyka";
            case "angielski" -> "Język angielski";
            case "historia" -> "Historia";
            case "wos" -> "WOS";
            case "biologia" -> "Biologia";
            case "informatyka" -> "Informatyka";
            case "wf" -> "WF";
            case "kujon" -> "Kujon";
            case "sportowiec" -> "Sportowiec";
            case "artysta" -> "Artysta";
            case "dusza" -> "Dusza towarzystwa";
            case "kombinator" -> "Kombinator (pół-legalnie)";
            default -> id;
        };
    }
}
