package pl.matura;

import com.google.gson.Gson;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Mod implements ModInitializer {
    public static ResourceLocation id(String s) { return ResourceLocation.fromNamespaceAndPath("matura", s); }

    private static final Gson GSON = new Gson();
    private static final Random LOS = new Random();
    private static final List<Item> PRZEDMIOTY = new ArrayList<>();

    public static Block LAWKA, KRZESLO, BIURKO, TABLICA, SZAFKA, MATERAC, KOSZ, DZWONEK;
    public static Item TELEFON, DZIENNIK;
    public static EntityType<Nauczyciel> NAUCZYCIEL;

    private static int opoznionyStart = -1, licznik;

    private static Block blok(String nazwa, VoxelShape ksztalt) {
        Block b = Registry.register(BuiltInRegistries.BLOCK, id(nazwa),
                new Mebel(BlockBehaviour.Properties.of().strength(1.5F).sound(SoundType.WOOD).noOcclusion(), ksztalt));
        rzecz(nazwa, new BlockItem(b, new Item.Properties()));
        return b;
    }

    private static Item rzecz(String nazwa, Item item) {
        Registry.register(BuiltInRegistries.ITEM, id(nazwa), item);
        PRZEDMIOTY.add(item);
        return item;
    }

    @Override
    public void onInitialize() {
        wczytajArkusz();
        LAWKA = blok("lawka", Block.box(0, 0, 2, 16, 14, 14));
        KRZESLO = blok("krzeslo", Block.box(3, 0, 3, 13, 9, 13));
        BIURKO = blok("biurko", Block.box(0, 0, 1, 16, 15, 15));
        TABLICA = blok("tablica", Shapes.block());
        SZAFKA = blok("szafka", Shapes.block());
        MATERAC = blok("materac", Block.box(0, 0, 0, 16, 5, 16));
        KOSZ = blok("kosz", Shapes.block());
        DZWONEK = blok("dzwonek", Shapes.block());
        TELEFON = rzecz("telefon", new Telefon(new Item.Properties().stacksTo(1), "telefon"));
        DZIENNIK = rzecz("dziennik", new Telefon(new Item.Properties().stacksTo(1), "dziennik"));

        NAUCZYCIEL = Registry.register(BuiltInRegistries.ENTITY_TYPE, id("nauczyciel"),
                EntityType.Builder.<Nauczyciel>of(Nauczyciel::new, MobCategory.MISC).sized(0.6F, 1.95F).build("nauczyciel"));
        FabricDefaultAttributeRegistry.register(NAUCZYCIEL, PathfinderMob.createMobAttributes());

        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, id("matura"), FabricItemGroup.builder()
                .title(Component.translatable("itemGroup.matura"))
                .icon(() -> new ItemStack(TELEFON))
                .displayItems((parametry, wyjscie) -> PRZEDMIOTY.forEach(wyjscie::accept))
                .build());

        Siec.rejestruj();
        ServerPlayNetworking.registerGlobalReceiver(Siec.Akcja.TYPE,
                (paczka, kontekst) -> wykonaj(kontekst.player(), paczka.akcja()));
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> opoznionyStart = 60);
        ServerTickEvents.END_SERVER_TICK.register(Mod::tik);

        CommandRegistrationCallback.EVENT.register((dispatcher, dostep, srodowisko) -> dispatcher.register(
                Commands.literal("matura")
                        .then(Commands.literal("start").requires(s -> s.hasPermission(2)).executes(c -> {
                            start(c.getSource().getPlayerOrException());
                            return 1;
                        }))
                        .then(Commands.literal("nauczyciele").requires(s -> s.hasPermission(2)).executes(c -> {
                            Zapis z = Zapis.z(c.getSource().getServer());
                            if (z.zbudowana) Szkola.odswiezOsoby(c.getSource().getServer().overworld(), z.poczatek);
                            return 1;
                        }))
                        .then(Commands.literal("telefon").executes(c -> {
                            ServerPlayer g = c.getSource().getPlayerOrException();
                            g.getInventory().add(new ItemStack(TELEFON));
                            g.getInventory().add(new ItemStack(DZIENNIK));
                            return 1;
                        }))));
    }

    /** config/matura_arkusz.txt: zadania wklejone przez gracza. */
    private static void wczytajArkusz() {
        Path plik = FabricLoader.getInstance().getConfigDir().resolve("matura_arkusz.txt");
        try {
            if (Files.notExists(plik)) Files.write(plik, List.of(
                    "# Wklej zadania z arkusza, jedno w linii. Po zmianie uruchom grę ponownie.",
                    "# Zamknięte: przedmiot | treść | POPRAWNA | błędna | błędna | błędna",
                    "# Otwarte:   przedmiot | treść | odpowiedź",
                    "# Przedmioty: polski, matematyka, angielski, historia, wos, biologia, informatyka",
                    "# Przykład (usuń #):",
                    "# matematyka | 25% z 80 to: | 20 | 25 | 15 | 40"), StandardCharsets.UTF_8);
            Tresc.wczytaj(Files.readAllLines(plik, StandardCharsets.UTF_8));
        } catch (IOException e) {
            System.err.println("Matura: nie można odczytać " + plik + " (zapisz plik jako UTF-8): " + e);
        }
    }

    /** Buduje szkołę (raz) i przenosi do niej gracza. */
    private static void start(ServerPlayer gracz) {
        MinecraftServer server = gracz.getServer();
        ServerLevel swiat = server.overworld();
        Zapis z = Zapis.z(server);
        if (!z.zbudowana) {
            BlockPos spawn = swiat.getSharedSpawnPos();
            swiat.getChunk(spawn.getX() >> 4, spawn.getZ() >> 4);
            int y = swiat.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, spawn.getX(), spawn.getZ());
            z.poczatek = new BlockPos(spawn.getX(), y, spawn.getZ());
            Szkola.buduj(swiat, z.poczatek);
            z.zbudowana = true;
            z.setDirty();
            gracz.getInventory().add(new ItemStack(TELEFON));
            gracz.getInventory().add(new ItemStack(DZIENNIK));
        }
        BlockPos o = z.poczatek;
        gracz.teleportTo(swiat, o.getX() - 1.5, o.getY() + 1, o.getZ() + 11.5, -90, 0);
        if (!z.gra.rozpoczeta) wyslij(gracz, z.gra.start());
    }

    public static void wyslij(ServerPlayer gracz, Ekran e) {
        if (e == null) e = new Ekran("zamknij", "", "");
        ServerPlayNetworking.send(gracz, new Siec.Widok(GSON.toJson(e)));
    }

    public static void wykonaj(ServerPlayer gracz, String akcja) {
        Zapis z = Zapis.z(gracz.getServer());
        wyslij(gracz, z.gra.akcja(akcja));
        z.setDirty();
    }

    public static void rozmowa(ServerPlayer gracz, String kto) {
        Zapis z = Zapis.z(gracz.getServer());
        wyslij(gracz, z.gra.rozmowa(kto));
        z.setDirty();
    }

    private static void tik(MinecraftServer server) {
        List<ServerPlayer> gracze = server.getPlayerList().getPlayers();
        if (gracze.isEmpty()) return;
        ServerPlayer gracz = gracze.get(0);
        Zapis z = Zapis.z(server);

        if (opoznionyStart > 0 && --opoznionyStart == 0) {
            // automatycznie tylko w świeżym świecie, żeby nie zniszczyć czyjejś budowli
            if (!z.zbudowana && server.overworld().getGameTime() < 6000) start(gracz);
            else if (!z.zbudowana) gracz.sendSystemMessage(Component.literal("Matura: wpisz /matura start, aby postawić szkołę przy spawnie."));
        }
        if (!z.zbudowana || !z.gra.rozpoczeta) return;

        Gra gra = z.gra;
        boolean wSali = gracz.level() == server.overworld()
                && Szkola.wSali(z.poczatek, gracz.blockPosition(), gra.teraz());
        String zdarzenie = gra.tik(wSali);
        z.setDirty();

        if ("dzwonek".equals(zdarzenie)) {
            gracz.playNotifySound(SoundEvents.BELL_BLOCK, SoundSource.RECORDS, 2.0F, 1.0F);
            gracz.sendSystemMessage(Component.literal(gra.przerwa ? "DRRRYŃ! Przerwa."
                    : "DRRRYŃ! " + Tresc.nazwa(gra.teraz()) + ". Do sali!"));
        } else if ("spozniony".equals(zdarzenie)) {
            gracz.sendSystemMessage(Component.literal("Spóźnienie! Zaufanie spada."));
        }

        licznik++;
        // nauczycielki marudzą na lekcji
        if (licznik % 400 == 0 && !gra.przerwa && wSali) {
            Tresc.Osoba o = Tresc.OSOBY.get(gra.teraz());
            gracz.sendSystemMessage(Component.literal(o.imie() + ": " + o.marudzenie().get(LOS.nextInt(o.marudzenie().size()))));
        }
        if (licznik % 20 == 0) wyslij(gracz, new Ekran("hud", "", gra.hud()));
    }
}
