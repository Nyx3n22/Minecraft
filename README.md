# Matura – fabularny mod (Minecraft Java 1.21.1, Fabric)

## Jak dostać plik .jar
**GitHub (bez instalowania narzędzi):** wrzuć całą zawartość folderu do nowego repozytorium
(razem z ukrytym folderem `.github`). Zakładka **Actions** → "Zbuduj moda" → po zakończeniu
pobierz **matura-jar**. Rozpakuj i weź `matura-1.0.0.jar` (nie ten z `-sources`).

**Na komputerze:** Java 21 + Gradle 8.10, w folderze projektu `gradle build`. Wynik w `build/libs/`.

## Instalacja
1. Zainstaluj Fabric Loader dla 1.21.1.
2. Do folderu `mods` wrzuć Fabric API (1.21.1) i `matura-1.0.0.jar`.
3. Utwórz **nowy** świat (najlepiej płaski, tryb przygodowy lub kreatywny, z cheatami).

Szkoła stawia się sama przy spawnie. W starszym świecie: `/matura start`
(UWAGA: czyści teren około 60×28 bloków przy spawnie).

Komendy: `/matura telefon` (oddaje telefon i dziennik), `/matura nauczyciele` (przywraca postacie).

## Jak grać
Po dzwonku idź do właściwej sali i kliknij nauczyciela prawym przyciskiem → "Uważaj na lekcji".
Telefon: plan, dziennik, wiadomości, zadania, przewijanie przerwy, matura.
Po 20 dniach piszesz maturę. Zdajesz od 30% z polskiego, matematyki i angielskiego.
Tryb dla jednego gracza.

## Zadania z prawdziwych arkuszy
Pobierz arkusz i zasady oceniania ze strony cke.gov.pl. Po pierwszym uruchomieniu gry otwórz
`config/matura_arkusz.txt` i wpisz zadania (format jest opisany w pliku). Zadania z danego
przedmiotu zastępują wbudowane (w lekcjach i na maturze). Zapisz jako UTF-8 i uruchom grę ponownie.
