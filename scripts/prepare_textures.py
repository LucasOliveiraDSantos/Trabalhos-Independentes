from pathlib import Path
from PIL import Image, ImageDraw, ImageEnhance
import json, math

ROOT = Path(__file__).resolve().parents[1]
ASSETS = ROOT / "src/main/resources/assets/jadetransmutavel"
SOURCE = ROOT / "assets/source/jade_sprite_source.png"
sheet = Image.open(SOURCE).convert("RGBA")
if sheet.size != (224, 160):
    raise SystemExit(f"Expected 224x160 jade sprite sheet, got {sheet.size}")

tiers = ["moonwood", "stone", "copper", "iron", "gold", "diamond", "netherite"]
forms = ["sword", "scythe", "pickaxe", "axe", "shovel", "bow", "trident", "spear", "shield"]
states = ["active", "idle"]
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
hud.save(ASSETS / "textures/gui/form_wheel.png", optimize=True)

print("Prepared 126 form/tier textures, 15 utility textures, 4 unique block textures, armor layers and crisp wheel HUD.")
