package pl.matura;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/**
 * Buduje liceum. Układ (x, z względem początku):
 * sale północne z 0..8, korytarz z 9..13, sale południowe z 14..22, sala gimnastyczna x 36..54.
 */
public final class Szkola {
    private Szkola() {}

    private static final String[] SALE = {"polski", "matematyka", "angielski", "historia",
            "wos", "biologia", "informatyka", "biblioteka"};

    private static void daj(ServerLevel l, BlockPos o, int x, int y, int z, BlockState s) {
        l.setBlock(o.offset(x, y, z), s, Block.UPDATE_CLIENTS);
    }

    private static BlockState mebel(Block b, Direction d) {
        return b.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, d);
    }

    private static void wypelnij(ServerLevel l, BlockPos o, int x1, int y1, int z1, int x2, int y2, int z2, BlockState s) {
        for (int x = x1; x <= x2; x++)
            for (int y = y1; y <= y2; y++)
                for (int z = z1; z <= z2; z++) daj(l, o, x, y, z, s);
    }

    public static void buduj(ServerLevel l, BlockPos o) {
        BlockState powietrze = Blocks.AIR.defaultBlockState();
        BlockState cegla = Blocks.BRICKS.defaultBlockState();
        BlockState sciana = Blocks.WHITE_TERRACOTTA.defaultBlockState();
        BlockState szyba = Blocks.GLASS.defaultBlockState();

        wypelnij(l, o, -3, 1, -3, 57, 12, 25, powietrze);
        wypelnij(l, o, -3, -1, -3, 57, -1, 25, Blocks.STONE.defaultBlockState());
        wypelnij(l, o, -3, 0, -3, 57, 0, 25, Blocks.STONE_BRICKS.defaultBlockState());
        wypelnij(l, o, 0, 0, 0, 36, 0, 22, Blocks.OAK_PLANKS.defaultBlockState());
        wypelnij(l, o, 0, 0, 9, 36, 0, 13, Blocks.POLISHED_ANDESITE.defaultBlockState());

        // ściany korytarzowe i działowe
        wypelnij(l, o, 0, 1, 8, 36, 4, 8, sciana);
        wypelnij(l, o, 0, 1, 14, 36, 4, 14, sciana);
        for (int i = 1; i < 4; i++) {
            wypelnij(l, o, i * 9, 1, 0, i * 9, 4, 8, sciana);
            wypelnij(l, o, i * 9, 1, 14, i * 9, 4, 22, sciana);
        }
        // ściany zewnętrzne
        wypelnij(l, o, 0, 1, 0, 54, 4, 0, cegla);
        wypelnij(l, o, 0, 1, 22, 54, 4, 22, cegla);
        wypelnij(l, o, 0, 1, 0, 0, 4, 22, cegla);
        wypelnij(l, o, 36, 1, 0, 36, 4, 22, cegla);
        for (int x = 2; x <= 52; x += 2) {
            if (x % 9 == 0) continue;
            wypelnij(l, o, x, 2, 0, x, 3, 0, szyba);
            wypelnij(l, o, x, 2, 22, x, 3, 22, szyba);
        }
        wypelnij(l, o, 0, 1, 10, 0, 3, 12, powietrze);   // wejście
        wypelnij(l, o, 36, 1, 10, 36, 3, 12, powietrze); // na salę gimnastyczną

        // dach z lampami
        wypelnij(l, o, 0, 5, 0, 36, 5, 22, Blocks.SMOOTH_STONE.defaultBlockState());
        for (int x = 3; x <= 35; x += 4)
            for (int z = 3; z <= 19; z += 4) daj(l, o, x, 5, z, Blocks.SEA_LANTERN.defaultBlockState());
        for (int x = 2; x <= 34; x += 5) daj(l, o, x, 5, 11, Blocks.SEA_LANTERN.defaultBlockState());

        for (int i = 0; i < 8; i++) sala(l, o, i);
        salaGimnastyczna(l, o);

        // szafki i dzwonek na korytarzu (drzwi są na przesunięciu 6..7 każdej sali)
        for (int i = 0; i < 4; i++)
            for (int dx = 1; dx <= 4; dx++) {
                daj(l, o, i * 9 + dx, 1, 9, mebel(Mod.SZAFKA, Direction.SOUTH));
                daj(l, o, i * 9 + dx, 1, 13, mebel(Mod.SZAFKA, Direction.NORTH));
            }
        daj(l, o, 18, 3, 9, mebel(Mod.DZWONEK, Direction.SOUTH));

        osoby(l, o);
    }

    private static void sala(ServerLevel l, BlockPos o, int i) {
        boolean polnoc = i < 4;
        int x0 = (i % 4) * 9;
        Direction doKlasy = polnoc ? Direction.SOUTH : Direction.NORTH;
        Direction doTablicy = doKlasy.getOpposite();

        wypelnij(l, o, x0 + 6, 1, polnoc ? 8 : 14, x0 + 7, 3, polnoc ? 8 : 14, Blocks.AIR.defaultBlockState());

        if (SALE[i].equals("biblioteka")) {
            for (int x = x0 + 1; x <= x0 + 8; x++)
                wypelnij(l, o, x, 1, 21, x, 3, 21, Blocks.BOOKSHELF.defaultBlockState());
            for (int x = x0 + 2; x <= x0 + 4; x++) {
                daj(l, o, x, 1, 18, mebel(Mod.LAWKA, Direction.NORTH));
                daj(l, o, x, 1, 17, mebel(Mod.KRZESLO, Direction.SOUTH));
            }
            return;
        }
        for (int x = x0 + 2; x <= x0 + 6; x++)
            for (int y = 2; y <= 3; y++) daj(l, o, x, y, polnoc ? 1 : 21, mebel(Mod.TABLICA, doKlasy));
        daj(l, o, x0 + 4, 1, polnoc ? 3 : 19, mebel(Mod.BIURKO, doTablicy));
        for (int x = x0 + 2; x <= x0 + 6; x += 2)
            for (int rzad = 4; rzad <= 6; rzad += 2) {
                int z = polnoc ? rzad : 22 - rzad;
                int zk = polnoc ? rzad + 1 : 21 - rzad;
                daj(l, o, x, 1, z, mebel(Mod.LAWKA, doTablicy));
                daj(l, o, x, 1, zk, mebel(Mod.KRZESLO, doTablicy));
                if (SALE[i].equals("informatyka"))
                    daj(l, o, x, 2, z, Blocks.BLACK_STAINED_GLASS_PANE.defaultBlockState());
            }
    }

    private static void salaGimnastyczna(ServerLevel l, BlockPos o) {
        wypelnij(l, o, 37, 0, 1, 53, 0, 21, Blocks.STRIPPED_OAK_WOOD.defaultBlockState());
        for (int x = 37; x <= 53; x++) daj(l, o, x, 0, 11, Blocks.WHITE_CONCRETE.defaultBlockState());
        for (int z = 1; z <= 21; z++) {
            daj(l, o, 39, 0, z, Blocks.RED_CONCRETE.defaultBlockState());
            daj(l, o, 51, 0, z, Blocks.RED_CONCRETE.defaultBlockState());
        }
        wypelnij(l, o, 54, 1, 0, 54, 8, 22, Blocks.BRICKS.defaultBlockState());
        wypelnij(l, o, 36, 5, 0, 36, 8, 22, Blocks.BRICKS.defaultBlockState());
        wypelnij(l, o, 36, 5, 0, 54, 8, 0, Blocks.BRICKS.defaultBlockState());
        wypelnij(l, o, 36, 5, 22, 54, 8, 22, Blocks.BRICKS.defaultBlockState());
        wypelnij(l, o, 36, 9, 0, 54, 9, 22, Blocks.SMOOTH_STONE.defaultBlockState());
        for (int x = 39; x <= 51; x += 4)
            for (int z = 3; z <= 19; z += 4) daj(l, o, x, 9, z, Blocks.SEA_LANTERN.defaultBlockState());

        daj(l, o, 45, 4, 1, mebel(Mod.KOSZ, Direction.SOUTH));
        daj(l, o, 45, 4, 21, mebel(Mod.KOSZ, Direction.NORTH));
        for (int z = 3; z <= 7; z++) daj(l, o, 53, 1, z, mebel(Mod.MATERAC, Direction.WEST));
        for (int z = 14; z <= 19; z++) daj(l, o, 53, 1, z, mebel(Mod.KRZESLO, Direction.WEST));
    }

    private static void osoby(ServerLevel l, BlockPos o) {
        for (int i = 0; i < 7; i++) postaw(l, o, SALE[i], (i % 4) * 9 + 4.5, i < 4 ? 2.5 : 20.5, i < 4 ? 0 : 180);
        postaw(l, o, "ola", 30.5, 19.5, 180);
        postaw(l, o, "wf", 45.5, 8.5, 0);
        postaw(l, o, "wozny", 34.5, 11.5, 90);
        postaw(l, o, "kuba", 7.5, 11.5, 90);
    }

    private static void postaw(ServerLevel l, BlockPos o, String kto, double x, double z, float obrot) {
        Nauczyciel n = new Nauczyciel(Mod.NAUCZYCIEL, l);
        n.ustaw(kto);
        n.moveTo(o.getX() + x, o.getY() + 1, o.getZ() + z, obrot, 0);
        n.setYHeadRot(obrot);
        n.setYBodyRot(obrot);
        l.addFreshEntity(n);
    }

    public static void odswiezOsoby(ServerLevel l, BlockPos o) {
        AABB obszar = new AABB(o.getX() - 5, o.getY() - 2, o.getZ() - 5, o.getX() + 60, o.getY() + 12, o.getZ() + 28);
        l.getEntitiesOfClass(Nauczyciel.class, obszar).forEach(Nauczyciel::discard);
        osoby(l, o);
    }

    /** Czy gracz jest w sali danego przedmiotu. */
    public static boolean wSali(BlockPos o, BlockPos gracz, String przedmiot) {
        int x = gracz.getX() - o.getX(), y = gracz.getY() - o.getY(), z = gracz.getZ() - o.getZ();
        if (y < 0 || y > 6) return false;
        if (przedmiot.equals("wf")) return x > 36 && x < 54 && z > 0 && z < 22;
        for (int i = 0; i < 7; i++) {
            if (!SALE[i].equals(przedmiot)) continue;
            int x0 = (i % 4) * 9;
            return x > x0 && x < x0 + 9 && (i < 4 ? z > 0 && z < 8 : z > 14 && z < 22);
        }
        return false;
    }
}
