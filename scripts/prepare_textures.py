from pathlib import Path
from PIL import Image, ImageDraw, ImageEnhance
import json, math

ROOT = Path(__file__).resolve().parents[1]
ASSETS = ROOT / "src/main/resources/assets/jadetransmutavel"
# Procedural 14x10 pixel-art sheet; each tier/form/state is drawn independently.
tiers = ["moonwood", "stone", "copper", "iron", "gold", "diamond", "netherite"]
forms = ["sword", "scythe", "pickaxe", "axe", "shovel", "bow", "trident", "spear", "shield"]
states = ["active", "idle"]
sheet = Image.new("RGBA", (224,160), (0,0,0,0))
palettes = {
 "moonwood":((44,76,51,255),(108,152,91,255),(188,224,151,255),(30,47,35,255)),
 "stone":((58,69,76,255),(128,148,155,255),(205,222,220,255),(28,39,46,255)),
 "copper":((88,50,34,255),(185,105,62,255),(245,182,112,255),(48,31,23,255)),
 "iron":((49,67,80,255),(153,180,191,255),(230,245,242,255),(25,39,51,255)),
 "gold":((93,66,21,255),(215,169,55,255),(255,235,139,255),(53,37,14,255)),
 "diamond":((25,70,83,255),(62,174,189,255),(177,255,239,255),(17,42,58,255)),
 "netherite":((34,33,45,255),(93,76,101,255),(183,145,188,255),(17,21,31,255))
}
def make_sprite(tier, form, active):
 base, metal, shine, shade = palettes[tier]
 im=Image.new("RGBA",(16,16),(0,0,0,0)); d=ImageDraw.Draw(im)
 vine=(45,150,94,255); jade=(70,206,133,255) if active else (41,132,91,255)
 if form=="sword":
  d.line([(4,13),(7,10),(10,7),(13,2)],fill=shade,width=4); d.line([(5,12),(10,7),(12,4)],fill=metal,width=2)
  d.line([(12,4),(13,2)],fill=shine); d.line([(3,11),(7,14)],fill=shine,width=2)
 elif form=="scythe":
  d.line([(5,14),(7,10),(9,6),(11,3)],fill=shade,width=2); d.line([(4,4),(6,2),(9,1),(13,2),(12,4),(9,4),(7,6)],fill=metal,width=2)
  d.line([(5,4),(8,2),(13,2)],fill=shine)
 elif form=="pickaxe":
  d.line([(4,14),(7,11),(10,8),(12,5)],fill=shade,width=3); d.line([(2,5),(4,3),(7,3),(9,5),(12,4),(14,5)],fill=shade,width=3)
  d.line([(3,4),(7,4),(10,5),(13,5)],fill=metal,width=2); d.point((4,3),fill=shine)
 elif form=="axe":
  d.line([(7,14),(8,9),(8,5)],fill=shade,width=3); d.polygon([(7,3),(9,1),(13,2),(14,5),(13,8),(10,9),(8,7)],fill=metal)
  d.line([(9,3),(12,3)],fill=shine)
 elif form=="shovel":
  d.line([(4,14),(7,11),(10,8),(11,6)],fill=shade,width=2); d.polygon([(8,2),(12,3),(13,6),(11,9),(8,8),(6,5)],fill=metal)
  d.line([(9,3),(11,4)],fill=shine)
 elif form=="bow":
  d.line([(6,2),(4,4),(3,7),(4,10),(6,13),(8,14)],fill=shade,width=2); d.line([(6,2),(9,6),(10,10),(8,14)],fill=shine)
  d.line([(6,2),(8,7),(7,10),(8,14)],fill=metal); d.line([(5,8),(12,8)],fill=vine)
 elif form=="trident":
  d.line([(8,14),(8,3)],fill=shade,width=2); d.line([(4,2),(5,5),(7,6),(8,3),(9,6),(11,5),(12,2)],fill=metal,width=2)
  d.line([(4,2),(8,2),(12,2)],fill=shine); d.line([(5,6),(8,8),(11,6)],fill=vine)
 elif form=="spear":
  d.line([(4,14),(7,11),(10,8),(12,5)],fill=shade,width=3); d.polygon([(11,1),(15,1),(14,5),(12,7),(10,5)],fill=metal)
  d.line([(12,2),(14,2)],fill=shine)
 else:
  d.polygon([(3,2),(13,2),(14,5),(13,11),(8,15),(3,11),(2,5)],fill=shade)
  d.polygon([(4,3),(12,3),(13,5),(12,10),(8,14),(4,10),(3,5)],fill=metal)
  d.line([(4,4),(7,3),(11,3)],fill=shine); d.line([(4,6),(5,10),(8,12),(11,10),(12,6)],fill=vine)
 # Living jade heart and tendrils are common to all tool shapes.
 d.line([(2,11),(3,10),(4,10),(5,9)],fill=vine); d.point((3,9),fill=(143,234,157,255))
 d.polygon([(8,5),(10,7),(9,10),(7,10),(6,8)],fill=(10,42,37,255))
 d.polygon([(8,6),(9,7),(9,9),(7,9),(7,7)],fill=jade); d.point((8,6),fill=(217,255,218,255))
 if active: d.point((13,12),fill=(154,255,194,255))
 return im
for li,tier in enumerate(tiers):
 for fi,form in enumerate(forms):
  for si,state in enumerate(states):
   idx=li*18+fi*2+si
   sheet.alpha_composite(make_sprite(tier,form,state=="active"),((idx%14)*16,(idx//14)*16))
def make_extra(name):
 im=Image.new("RGBA",(16,16),(0,0,0,0)); d=ImageDraw.Draw(im)
 if name=="moon_log":
  im=Image.new("RGBA",(16,16),(24,47,34,255)); d=ImageDraw.Draw(im)
  for x in [2,5,9,13]: d.line((x,0,x,15),fill=(68,116,73,255) if x%2 else (35,70,47,255))
  d.point((8,3),fill=(150,225,149,255))
 elif name=="moon_leaves":
  im=Image.new("RGBA",(16,16),(20,55,41,255)); d=ImageDraw.Draw(im)
  for x,y in [(2,3),(6,2),(10,4),(4,8),(8,7),(13,9),(2,13),(7,12),(11,14)]: d.rectangle((x,y,x+1,y+1),fill=(40+(x*7)%80,140+(y*5)%80,88,255))
 elif name=="moonshroom":
  d.rectangle((7,8,9,14),fill=(211,220,194,255)); d.polygon([(2,8),(3,4),(6,2),(10,2),(13,5),(14,8),(12,10),(4,10)],fill=(70,55,117,255))
  d.polygon([(3,7),(4,4),(7,3),(10,3),(13,6),(12,8),(4,8)],fill=(128,93,184,255)); d.point((5,5),fill=(191,242,255,255))
 elif name=="green_jade_ore":
  im=Image.new("RGBA",(16,16),(36,43,52,255)); d=ImageDraw.Draw(im); d.polygon([(5,5),(8,3),(11,5),(12,9),(8,12),(5,9),(4,7)],fill=(20,82,67,255))
  d.polygon([(7,4),(10,5),(11,8),(8,10),(6,8)],fill=(65,194,131,255))
 elif name=="moonshroom_soup":
  d.ellipse((2,7,14,14),fill=(53,68,70,255)); d.polygon([(2,8),(4,12),(12,12),(14,8)],fill=(145,181,171,255))
  d.ellipse((3,5,13,11),fill=(42,107,75,255)); d.ellipse((5,6,11,10),fill=(76,157,104,255))
 elif "dragon" in name or "hoverboard" in name:
  base=(28,77,60,255) if "dragon" in name else (28,67,76,255); vine=(67,161,105,255) if "dragon" in name else (62,150,149,255)
  if "chestplate" in name: d.polygon([(3,3),(6,2),(8,4),(10,2),(13,3),(14,7),(11,10),(10,14),(6,14),(5,10),(2,7)],fill=base)
  elif "leggings" in name: d.rectangle((3,2,12,6),fill=base); d.rectangle((4,6,7,14),fill=base); d.rectangle((9,6,12,14),fill=base)
  else: d.polygon([(3,3),(7,3),(7,9),(5,14),(2,14),(2,8)],fill=base); d.polygon([(9,3),(13,3),(14,8),(14,14),(11,14),(9,9)],fill=base)
  d.line((3,5,7,7,10,5,13,4),fill=vine)
 else:
  d.polygon([(8,1),(13,5),(12,12),(8,15),(3,12),(2,5)],fill=(17,52,45,255)); d.polygon([(8,2),(12,5),(11,11),(8,14),(4,11),(3,5)],fill=(54,184,127,255))
  d.line((7,2,9,5,7,8,10,11),fill=(222,255,208,255))
 return im
extra_names=["moon_log","moon_leaves","moonshroom","green_jade_ore","moonshroom_soup","dragon_wing_chestplate","dragon_vine_leggings","dragon_vine_boots","hoverboard_chestplate","hoverboard_leggings","hoverboard_boots","heart_transform"]
for idx,name in enumerate(extra_names,126): sheet.alpha_composite(make_extra(name),((idx%14)*16,(idx//14)*16))
factors = (0.94, 1.00, 1.08, 1.00)

def animated_tile(index, target, speed=6):
    col, row = index % 14, index // 14
    tile = sheet.crop((col * 16, row * 16, col * 16 + 16, row * 16 + 16))
    target.parent.mkdir(parents=True, exist_ok=True)
    strip = Image.new("RGBA", (16, 64), (0, 0, 0, 0))
    for frame, factor in enumerate(factors):
        pulse = ImageEnhance.Brightness(tile).enhance(factor)
        strip.alpha_composite(pulse, (0, frame * 16))
    strip.save(target, optimize=True)
    target.with_suffix(target.suffix + ".mcmeta").write_text(
        json.dumps({"animation": {"frametime": speed, "width": 16, "height": 16, "frames": [0, 1, 2, 3]}}),
        encoding="utf-8"
    )

for level, tier in enumerate(tiers):
    for form_index, form in enumerate(forms):
        for state_index, state in enumerate(states):
            index = level * 18 + form_index * 2 + state_index
            speed = 4 if state == "active" else 9
            animated_tile(index, ASSETS / f"textures/item/variants/{tier}_{form}_{state}.png", speed)

extras = {
    "moon_log": 126, "moon_leaves": 127, "moonshroom": 128, "green_jade_ore": 129,
    "moonshroom_soup": 130, "dragon_wing_chestplate": 131, "dragon_vine_leggings": 132,
    "dragon_vine_boots": 133, "hoverboard_chestplate": 134, "hoverboard_leggings": 135,
    "hoverboard_boots": 136, "heart_transform": 137
}
for name, index in extras.items():
    animated_tile(index, ASSETS / f"textures/item/{name}.png", 7)

# Individual block PNGs, no shared atlas references.
for name, index in [("moon_log", 126), ("moon_leaves", 127), ("moonshroom", 128), ("green_jade_ore", 129)]:
    animated_tile(index, ASSETS / f"textures/block/{name}.png", 8)

# Moonwood end grain: a distinct 16x16 ring texture with a small living-green core.
end = Image.new("RGBA", (16, 64), (0, 0, 0, 0))
for frame, factor in enumerate(factors):
    tile = Image.new("RGBA", (16, 16), (24, 46, 38, 255))
    for radius, color in [(7, (64, 109, 77, 255)), (5, (34, 73, 58, 255)),
                          (3, (92, 139, 94, 255)), (1, (118, 170, 116, 255))]:
        for x in range(16):
            for y in range(16):
                if max(abs(x - 7), abs(y - 7)) == radius:
                    tile.putpixel((x, y), color)
    tile.putpixel((7, 7), (170, 221, 157, 255))
    end.alpha_composite(ImageEnhance.Brightness(tile).enhance(factor), (0, frame * 16))
end.save(ASSETS / "textures/block/moon_log_top.png", optimize=True)
(ASSETS / "textures/block/moon_log_top.png.mcmeta").write_text(
    json.dumps({"animation": {"frametime": 8, "width": 16, "height": 16, "frames": [0, 1, 2, 3]}}),
    encoding="utf-8"
)

# Green Jade gemstone and Moon Sap vial are drawn as distinct pixel-art assets.
def jewel(frame):
    image = Image.new("RGBA", (16, 64), (0, 0, 0, 0))
    tile = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    draw = ImageDraw.Draw(tile)
    shades = [(29, 91, 74, 255), (37, 116, 86, 255), (50, 143, 105, 255), (67, 165, 119, 255)]
    draw.polygon([(8, 1), (13, 5), (12, 12), (8, 15), (3, 12), (2, 5)], fill=(17, 52, 45, 255))
    draw.polygon([(8, 2), (12, 5), (11, 11), (8, 14), (4, 11), (3, 5)], fill=shades[frame])
    draw.polygon([(8, 2), (12, 5), (8, 8), (4, 5)], fill=(143, 235, 175, 255))
    draw.polygon([(8, 8), (11, 5), (11, 11), (8, 14)], fill=(18, 88, 73, 255))
    draw.line([(5, 5), (7, 4), (8, 3)], fill=(211, 255, 214, 255), width=1)
    image.alpha_composite(tile, (0, frame * 16))
    return image

def vial(frame):
    image = Image.new("RGBA", (16, 64), (0, 0, 0, 0))
    tile = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    draw = ImageDraw.Draw(tile)
    draw.rectangle((6, 1, 9, 3), fill=(122, 82, 47, 255))
    draw.rectangle((5, 4, 10, 13), fill=(182, 227, 212, 255))
    draw.rectangle((6, 5, 9, 12), fill=(15, 77, 73, 255))
    draw.rectangle((6, 7, 9, 12), fill=[(49, 153, 111, 255), (59, 176, 128, 255),
                                        (76, 195, 145, 255), (59, 176, 128, 255)][frame])
    draw.point((7, 6), fill=(196, 255, 211, 255))
    draw.line((5, 5, 5, 11), fill=(235, 255, 240, 255))
    draw.rectangle((5, 13, 10, 14), fill=(104, 151, 127, 255))
    image.alpha_composite(tile, (0, frame * 16))
    return image

for name, factory in [("green_jade", jewel), ("moon_sap", vial)]:
    strip = Image.new("RGBA", (16, 64), (0, 0, 0, 0))
    for frame in range(4):
        strip.alpha_composite(factory(frame).crop((0, frame * 16, 16, frame * 16 + 16)), (0, frame * 16))
    path = ASSETS / f"textures/item/{name}.png"
    path.parent.mkdir(parents=True, exist_ok=True)
    strip.save(path, optimize=True)
    path.with_suffix(path.suffix + ".mcmeta").write_text(
        json.dumps({"animation": {"frametime": 7, "width": 16, "height": 16, "frames": [0, 1, 2, 3]}}),
        encoding="utf-8"
    )

# Thrown trident is rendered as its own item, never with the vanilla trident sprite.
animated_tile(12, ASSETS / "textures/item/jade_trident.png", 4)

# Repair the two existing armor material layer paths. The silhouette/design is unchanged.
def armor_layer(kind, layer):
    image = Image.new("RGBA", (64, 32), (0, 0, 0, 0))
    draw = ImageDraw.Draw(image)
    base = (23, 67, 56, 255) if kind == "dragon" else (25, 57, 65, 255)
    vine = (66, 145, 99, 255) if kind == "dragon" else (61, 143, 145, 255)
    jade = (98, 220, 158, 255) if kind == "dragon" else (85, 204, 205, 255)
    for x1, y1, x2, y2 in [(0,0,15,15),(16,0,31,15),(32,0,47,15),(48,0,63,15),
                           (0,16,15,31),(16,16,31,31),(32,16,47,31),(48,16,63,31)]:
        draw.rectangle((x1+1,y1+1,x2-1,y2-1), fill=base)
        for n in range(4):
            x, y = x1 + 3 + n * 3, y1 + 3 + ((n + layer) % 3) * 3
            draw.line((x,y,x+1,y+2,x+3,y+3), fill=vine, width=1)
        draw.point((x1+7,y1+7), fill=jade)
        if layer == 2:
            draw.point((x1+11,y1+4), fill=(152,207,197,255))
    return image
for family in ["dragon_vine", "hoverboard_vine"]:
    kind = "dragon" if family == "dragon_vine" else "hoverboard"
    for layer in (1, 2):
        path = ASSETS / f"textures/models/armor/{family}_layer_{layer}.png"
        path.parent.mkdir(parents=True, exist_ok=True)
        armor_layer(kind, layer).save(path, optimize=True)

# Crisp 256x256 wheel backing: high-contrast pixel edges, not blurred or washed out.
hud = Image.new("RGBA", (256, 256), (0, 0, 0, 0))
draw = ImageDraw.Draw(hud)
draw.ellipse((12,12,244,244), outline=(11,30,34,230), width=8)
draw.ellipse((17,17,239,239), outline=(69,187,143,255), width=2)
draw.ellipse((25,25,231,231), outline=(17,55,54,230), width=1)
draw.ellipse((79,79,177,177), fill=(6,19,27,236))
draw.ellipse((83,83,173,173), fill=(18,50,48,245), outline=(75,217,159,255), width=2)
for i in range(9):
    angle = -math.pi / 2 + i * 2 * math.pi / 9
    x1, y1 = 128 + int(math.cos(angle)*79), 128 + int(math.sin(angle)*79)
    x2, y2 = 128 + int(math.cos(angle)*105), 128 + int(math.sin(angle)*105)
    draw.line((x1,y1,x2,y2), fill=(82,208,162,255), width=2)
    px, py = 128 + int(math.cos(angle)*114), 128 + int(math.sin(angle)*114)
    draw.rectangle((px-2,py-2,px+2,py+2), fill=(179,255,218,255))
draw.polygon([(128,97),(142,108),(146,124),(137,145),(128,155),(119,145),(110,124),(114,108)],
             fill=(18,103,76,255), outline=(146,249,184,255))
draw.polygon([(128,103),(138,113),(136,128),(128,143),(120,128),(118,113)], fill=(63,187,123,255))
draw.line((128,106,128,143), fill=(202,255,208,255), width=2)
draw.line((127,124,119,116), fill=(179,255,207,255), width=2)
draw.line((129,130,137,121), fill=(179,255,207,255), width=2)
draw.ellipse((125,120,131,126), fill=(216,255,206,255))
(ASSETS / "textures/gui").mkdir(parents=True, exist_ok=True)
hud.save(ASSETS / "textures/gui/form_wheel.png", optimize=True)

print("Prepared 126 form/tier textures, 15 utility textures, 4 unique block textures, armor layers and crisp wheel HUD.")
