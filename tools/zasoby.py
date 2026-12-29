"""Generuje tekstury, modele i tłumaczenia. Uruchom z katalogu projektu: python3 tools/zasoby.py"""
import json, random, pathlib
from PIL import Image, ImageDraw

R = pathlib.Path("src/main/resources")
A = R / "assets/matura"
random.seed(1)

def zapisz(p, d):
    p.parent.mkdir(parents=True, exist_ok=True)
    p.write_text(json.dumps(d, ensure_ascii=False, indent=1), encoding="utf-8")

def png(img, p):
    p.parent.mkdir(parents=True, exist_ok=True)
    img.save(p)

def szum(kolor, ile=8):
    im = Image.new("RGBA", (16, 16))
    for x in range(16):
        for y in range(16):
            d = random.randint(-ile, ile)
            im.putpixel((x, y), tuple(max(0, min(255, c + d)) for c in kolor) + (255,))
    return im

# --- tekstury bloków ---
blat = szum((196, 154, 100))
d = ImageDraw.Draw(blat)
for y in (3, 9, 13): d.line([(0, y), (15, y)], fill=(170, 130, 82))
d.line([(3, 6), (6, 5)], fill=(60, 80, 160))   # bazgroły na ławce
metal = szum((110, 116, 125), 5)
zielen = szum((34, 92, 66), 5)
d = ImageDraw.Draw(zielen)
d.line([(2, 4), (9, 4)], fill=(230, 230, 230)); d.line([(3, 8), (12, 8)], fill=(200, 200, 200)); d.point((5, 12), fill=(240, 220, 120))
szafka = szum((60, 110, 170), 5)
d = ImageDraw.Draw(szafka)
d.rectangle([0, 0, 15, 15], outline=(35, 70, 120)); d.line([(8, 0), (8, 15)], fill=(35, 70, 120))
for y in (2, 4): d.line([(2, y), (5, y)], fill=(25, 45, 80)); d.line([(10, y), (13, y)], fill=(25, 45, 80))
d.rectangle([6, 8, 6, 9], fill=(230, 210, 90)); d.rectangle([14, 8, 14, 9], fill=(230, 210, 90))
materac = szum((40, 80, 190), 7)
ImageDraw.Draw(materac).rectangle([0, 0, 15, 15], outline=(20, 45, 120))
pomarancz = szum((230, 110, 30), 6)
czerwien = szum((185, 40, 40), 6)
for n, im in dict(blat=blat, metal=metal, zielen=zielen, szafka=szafka, materac=materac, kosz=pomarancz, dzwonek=czerwien).items():
    png(im, A / f"textures/block/{n}.png")

# --- modele 3D ---
def el(a, b, t):
    return {"from": a, "to": b, "faces": {s: {"texture": "#" + t} for s in ("north", "south", "east", "west", "up", "down")}}

def nogi(x1, x2, z1, z2, h):
    return [el([x, 0, z], [x + 1.5, h, z + 1.5], "m") for x in (x1, x2) for z in (z1, z2)]

MODELE = {
    "lawka": nogi(1, 13.5, 3, 11.5, 12) + [el([0, 12, 2], [16, 14, 14], "a"), el([1, 8, 3], [15, 9, 12], "m")],
    "krzeslo": nogi(3, 11.5, 3, 11.5, 8) + [el([3, 8, 3], [13, 9.5, 13], "a"), el([3, 9.5, 11.5], [13, 18, 13], "a")],
    "biurko": [el([0, 13, 1], [16, 15, 15], "a"), el([0, 0, 2], [2, 13, 14], "a"), el([14, 0, 2], [16, 13, 14], "a"),
               el([2, 3, 2], [14, 13, 3], "a"), el([10, 15, 5], [14, 16, 10], "d")],
    "tablica": [el([0, 0, 14], [16, 16, 16], "z")],
    "szafka": [el([0, 0, 0], [16, 16, 16], "s")],
    "materac": [el([0, 0, 0], [16, 5, 16], "t")],
    "kosz": [el([1, 4, 14], [15, 16, 16], "m"), el([4, 5, 6], [12, 6, 7], "k"), el([4, 5, 13], [12, 6, 14], "k"),
             el([4, 5, 7], [5, 6, 13], "k"), el([11, 5, 7], [12, 6, 13], "k")],
    "dzwonek": [el([4, 4, 12], [12, 12, 16], "d"), el([6, 6, 10], [10, 10, 12], "m")],
}
TEX = {"a": "blat", "m": "metal", "z": "zielen", "s": "szafka", "t": "materac", "k": "kosz", "d": "dzwonek"}
NAZWY = {"lawka": "Ławka szkolna", "krzeslo": "Krzesło szkolne", "biurko": "Biurko nauczyciela", "tablica": "Tablica",
         "szafka": "Szafka", "materac": "Materac gimnastyczny", "kosz": "Kosz do koszykówki", "dzwonek": "Dzwonek"}

for n, elementy in MODELE.items():
    tex = {k: "matura:block/" + v for k, v in TEX.items()}
    tex["particle"] = tex["a"]
    zapisz(A / f"models/block/{n}.json", {"parent": "minecraft:block/block", "textures": tex, "elements": elementy})
    zapisz(A / f"models/item/{n}.json", {"parent": f"matura:block/{n}"})
    zapisz(A / f"blockstates/{n}.json", {"variants": {f"facing={f}": {"model": f"matura:block/{n}", "y": y}
           for f, y in (("north", 0), ("east", 90), ("south", 180), ("west", 270))}})

# --- telefon i dziennik (przedmioty) ---
t = Image.new("RGBA", (16, 16)); d = ImageDraw.Draw(t)
d.rounded_rectangle([3, 0, 12, 15], 2, fill=(25, 25, 30)); d.rectangle([4, 2, 11, 12], fill=(60, 140, 220))
for x, y, k in ((5, 3, (230, 70, 70)), (8, 3, (80, 200, 110)), (5, 6, (240, 200, 60)), (8, 6, (240, 240, 240))):
    d.rectangle([x, y, x + 2, y + 1], fill=k)
d.point((7, 14), fill=(200, 200, 200)); d.point((8, 14), fill=(200, 200, 200))
png(t, A / "textures/item/telefon.png")
t = Image.new("RGBA", (16, 16)); d = ImageDraw.Draw(t)
d.rectangle([2, 1, 13, 14], fill=(140, 30, 40)); d.line([(4, 1), (4, 14)], fill=(90, 15, 25))
d.rectangle([6, 3, 11, 6], fill=(240, 235, 220)); d.line([(13, 2), (13, 13)], fill=(230, 225, 210))
png(t, A / "textures/item/dziennik.png")
for n in ("telefon", "dziennik"):
    zapisz(A / f"models/item/{n}.json", {"parent": "minecraft:item/generated", "textures": {"layer0": f"matura:item/{n}"}})

# --- tła okien ---
def tlo(n, ramka, srodek, pasek, linie=None):
    im = Image.new("RGBA", (320, 230)); d = ImageDraw.Draw(im)
    d.rounded_rectangle([0, 0, 319, 229], 14, fill=ramka)
    d.rounded_rectangle([5, 5, 314, 224], 10, fill=srodek)
    d.rounded_rectangle([5, 5, 314, 24], 8, fill=pasek)
    if linie:
        for y in range(37, 224, 10): d.line([(8, y), (311, y)], fill=linie)
        d.line([(12, 25), (12, 222)], fill=(220, 90, 90))
    png(im, A / f"textures/gui/{n}.png")

tlo("okno", (220, 20, 60), (24, 32, 52, 250), (46, 60, 96))
tlo("telefon", (12, 12, 14), (20, 40, 72, 252), (8, 8, 12))
tlo("dziennik", (110, 24, 36), (246, 240, 222), (140, 30, 45), (190, 205, 225))

# --- skórki postaci ---
def skorka(n, ubranie, spodnie, wlosy, kok=False, okulary=False, dlugie=False):
    skora = (232, 188, 150)
    im = Image.new("RGBA", (64, 64)); d = ImageDraw.Draw(im)
    box = lambda x, y, w, h, k: d.rectangle([x, y, x + w - 1, y + h - 1], fill=k)
    box(8, 0, 16, 8, skora); box(0, 8, 32, 8, skora)
    box(8, 0, 8, 8, wlosy)                                   # czubek
    box(0, 8, 8, 8 if dlugie else 4, wlosy); box(16, 8, 8, 8 if dlugie else 4, wlosy)
    box(24, 8, 8, 8 if dlugie else 6, wlosy); box(8, 8, 8, 2, wlosy)
    for ox in (9, 13):
        box(ox, 12, 2, 1, (255, 255, 255)); box(ox + (1 if ox == 9 else 0), 12, 1, 1, (40, 60, 90))
        if okulary: d.rectangle([ox - 1, 11, ox + 2, 13], outline=(30, 30, 30))
    box(10, 14, 4, 1, (150, 70, 70))
    if kok: box(56, 8, 8, 4, wlosy); box(40, 0, 8, 8, wlosy)
    box(20, 16, 16, 4, ubranie); box(16, 20, 24, 12, ubranie)
    box(23, 20, 2, 3, skora)
    for ax, ay in ((40, 16), (32, 48)):
        box(ax + 4, ay, 8, 4, ubranie); box(ax, ay + 4, 16, 9, ubranie); box(ax, ay + 13, 16, 3, skora)
    for lx, ly in ((0, 16), (16, 48)):
        box(lx + 4, ly, 8, 4, spodnie); box(lx, ly + 4, 16, 10, spodnie); box(lx, ly + 14, 16, 2, (40, 30, 30))
    png(im, A / f"textures/entity/{n}.png")

skorka("polski", (130, 50, 90), (50, 40, 50), (150, 80, 50), kok=True, okulary=True, dlugie=True)
skorka("matematyka", (70, 90, 70), (40, 40, 45), (170, 170, 175), kok=True, okulary=True)
skorka("angielski", (200, 60, 60), (40, 50, 90), (225, 190, 100), dlugie=True)
skorka("historia", (120, 90, 60), (70, 55, 40), (110, 60, 40), kok=True)
skorka("wos", (40, 50, 80), (30, 30, 40), (50, 35, 30), okulary=True, dlugie=True)
skorka("biologia", (230, 235, 235), (60, 90, 70), (130, 70, 30), dlugie=True)
skorka("informatyka", (50, 50, 55), (60, 80, 120), (80, 55, 35), okulary=True)
skorka("wf", (210, 40, 40), (30, 30, 35), (90, 60, 40))
skorka("wozny", (60, 90, 130), (55, 75, 110), (140, 140, 140))
skorka("kuba", (90, 90, 95), (50, 70, 120), (60, 40, 25))
skorka("ola", (240, 170, 60), (60, 60, 90), (100, 50, 30), dlugie=True)

ikona = Image.open(A / "textures/item/dziennik.png").resize((128, 128), Image.NEAREST)
png(ikona, A / "icon.png")

lang = {"itemGroup.matura": "Matura", "entity.matura.nauczyciel": "Nauczyciel",
        "item.matura.telefon": "Telefon", "item.matura.dziennik": "Dziennik"}
for n, v in NAZWY.items():
    lang[f"block.matura.{n}"] = v
for j in ("pl_pl", "en_us"):
    zapisz(A / f"lang/{j}.json", lang)

zapisz(R / "fabric.mod.json", {
    "schemaVersion": 1, "id": "matura", "version": "1.0.0", "name": "Matura",
    "description": "Fabularny mod o polskim liceum. Cel: zdać maturę.",
    "license": "MIT", "icon": "assets/matura/icon.png", "environment": "*",
    "entrypoints": {"main": ["pl.matura.Mod"], "client": ["pl.matura.client.Klient"]},
    "depends": {"fabricloader": ">=0.16.0", "minecraft": "~1.21.1", "java": ">=21", "fabric-api": "*"}})
