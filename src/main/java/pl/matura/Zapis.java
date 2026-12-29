package pl.matura;

import com.google.gson.Gson;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.saveddata.SavedData;

public class Zapis extends SavedData {
    private static final Gson GSON = new Gson();

    public Gra gra = new Gra();
    public boolean zbudowana;
    public BlockPos poczatek = BlockPos.ZERO;

    private static final SavedData.Factory<Zapis> FABRYKA =
            new SavedData.Factory<>(Zapis::new, Zapis::wczytaj, DataFixTypes.SAVED_DATA_COMMAND_STORAGE);

    public static Zapis z(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(FABRYKA, "matura");
    }

    private static Zapis wczytaj(CompoundTag tag, HolderLookup.Provider rejestry) {
        Zapis z = new Zapis();
        if (tag.contains("gra")) z.gra = GSON.fromJson(tag.getString("gra"), Gra.class);
        z.zbudowana = tag.getBoolean("zbudowana");
        z.poczatek = BlockPos.of(tag.getLong("poczatek"));
        return z;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider rejestry) {
        tag.putString("gra", GSON.toJson(gra));
        tag.putBoolean("zbudowana", zbudowana);
        tag.putLong("poczatek", poczatek.asLong());
        return tag;
    }
}
