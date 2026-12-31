from pathlib import Path
from PIL import Image, ImageDraw, ImageFilter, ImageEnhance
import json
import math
import random

ROOT = Path(__file__).resolve().parents[1]
ASSETS = ROOT / "src/main/resources/assets/jadetransmutavel"
ITEMS = ASSETS / "textures/item"
BLOCKS = ASSETS / "textures/block"
MODELS = ASSETS / "models/item"
SIZE = 128

TIERS = ["moonwood", "stone", "copper", "iron", "gold", "diamond", "netherite"]
FORMS = ["sword", "scythe", "pickaxe", "axe", "shovel", "bow", "trident", "spear", "shield"]
STATES = ["active", "idle"]
TRIM = {
    "moonwood": (89, 171, 125), "stone": (172, 194, 198),
    "copper": (217, 131, 91), "iron": (198, 219, 225),
    "gold": (246, 207, 112), "diamond": (145, 241, 239),
    "netherite": (181, 135, 191)
}
DARK = (5, 24, 28, 255)
TEAL = (24, 92, 91, 255)
JADE = (44, 184, 166, 255)
JADE_LIGHT = (147, 255, 233, 255)
JADE_DARK = (12, 56, 62, 255)
WINE = (75, 4, 31, 255)
CRIMSON = (164, 9, 48, 255)
ROSE = (236, 34, 83, 255)
PINK = (255, 111, 157, 255)
PURPLE = (25, 16, 38, 255)


def canvas(size=SIZE):
    return Image.new("RGBA", (size, size), (0, 0, 0, 0))


def glow_layer(size, center, radius, color, alpha=150):
    layer = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    d = ImageDraw.Draw(layer)
    x, y = center
    d.ellipse((x-radius, y-radius, x+radius, y+radius), fill=(*color, alpha))
    return layer.filter(ImageFilter.GaussianBlur(max(2, radius // 3)))


def rose(draw, cx, cy, radius, phase=0):
    draw.ellipse((cx-radius-2, cy-radius+2, cx+radius+2, cy+radius+6), fill=(4, 12, 18, 175))
    for layer, count in [(0, 7), (1, 6), (2, 5)]:
        r = radius * (1.0 - layer * 0.26)
        for i in range(count):
            angle = phase + (math.tau * i / count) + layer * 0.42
            px = cx + math.cos(angle) * r * 0.43
            py = cy + math.sin(angle) * r * 0.37
            pr = r * (0.45 if layer == 0 else 0.39)
            shade = max(0, min(26, i * 3 + layer * 7))
            color = (max(70, 190-shade), max(2, 15-layer*4), max(24, 57-layer*7), 255)
            draw.ellipse((px-pr, py-pr*0.75, px+pr, py+pr*0.75),
                         fill=color, outline=(45, 1, 20, 255), width=max(1, radius//9))
            draw.arc((px-pr*0.65, py-pr*0.54, px+pr*0.65, py+pr*0.54),
                     195, 335, fill=(255, 85+layer*14, 132, 230), width=max(1, radius//12))
    draw.ellipse((cx-radius*0.26, cy-radius*0.25, cx+radius*0.26, cy+radius*0.25),
                 fill=(64, 1, 25, 255), outline=(255, 81, 124, 255), width=1)
    draw.arc((cx-radius*0.18, cy-radius*0.17, cx+radius*0.18, cy+radius*0.17),
             20, 300, fill=(255, 137, 167, 255), width=2)
    draw.polygon([(cx-radius*0.7, cy+radius*0.1), (cx-radius*1.35, cy-radius*0.5),
                  (cx-radius*0.9, cy+radius*0.55)], fill=(7, 52, 47, 255))
    draw.polygon([(cx+radius*0.7, cy+radius*0.1), (cx+radius*1.35, cy-radius*0.5),
                  (cx+radius*0.95, cy+radius*0.6)], fill=(7, 52, 47, 255))


def thorn_vine(draw, points, width=5, color=CRIMSON):
    dark = (19, 18, 29, 255)
    draw.line(points, fill=dark, width=width+4, joint="curve")
    draw.line(points, fill=color, width=width, joint="curve")
    draw.line([(x-1, y-1) for x, y in points], fill=(255, 73, 119, 190),
              width=max(1, width//3), joint="curve")
    for index in range(1, len(points)-1):
        x, y = points[index]
        before, after = points[index-1], points[index+1]
        dx, dy = after[0]-before[0], after[1]-before[1]
        length = math.hypot(dx, dy) or 1
        nx, ny = -dy/length, dx/length
        size = width * 0.9
        draw.polygon([(x, y), (x+nx*size, y+ny*size),
                      (x+nx*size*1.9+dx*0.1, y+ny*size*1.9+dy*0.1)],
                     fill=(24, 21, 30, 255))
        draw.line((x, y, x+nx*size, y+ny*size), fill=(207, 24, 69, 255), width=1)


def crystal(draw, points, trim):
    draw.polygon(points, fill=(4, 27, 36, 255), outline=(2, 15, 24, 255))
    draw.polygon(points[1:-1], fill=(20, 106, 105, 255), outline=JADE_LIGHT)
    cx = sum(p[0] for p in points)/len(points)
    cy = sum(p[1] for p in points)/len(points)
    draw.line((points[0], (cx, cy), points[len(points)//2]), fill=JADE_LIGHT, width=2)
    draw.line((points[1], (cx, cy), points[-1]), fill=trim+(255,), width=2)
    draw.polygon([(cx, cy), (cx+7, cy-5), (cx+3, cy+10)], fill=(9, 67, 79, 255))
    draw.line((cx-4, cy-8, cx+1, cy-13), fill=(232, 255, 249, 255), width=2)


def draw_handle(draw, points, accent):
    draw.line(points, fill=(5, 15, 24, 255), width=15, joint="curve")
    draw.line(points, fill=(39, 49, 56, 255), width=9, joint="curve")
    draw.line(points, fill=(116, 47, 67, 255), width=4, joint="curve")
    draw.line([(x-2, y) for x, y in points], fill=accent+(255,), width=1, joint="curve")
    for i in range(2, len(points)-1, 2):
        x, y = points[i]
        draw.line((x-5, y-3, x+5, y+3), fill=(13, 28, 35, 255), width=2)
    thorn_vine(draw, [(points[0][0]-4, points[0][1]+4), (points[1][0]+2, points[1][1]-4),
                (points[-2][0]-2, points[-2][1]+2), (points[-1][0]+3, points[-1][1]-5)],
               3, CRIMSON)


def make_weapon(tier, form, active=True):
    accent = TRIM[tier]
    im = canvas()
    center = (64, 62 if form != "shield" else 65)
    im = Image.alpha_composite(im, glow_layer(SIZE, center, 39 if active else 27, (22, 219, 188), 105 if active else 55))
    im = Image.alpha_composite(im, glow_layer(SIZE, (65, 72), 31, (227, 13, 68), 72 if active else 42))
    d = ImageDraw.Draw(im)

    if form == "sword":
        crystal(d, [(64, 5), (81, 30), (76, 64), (65, 96), (54, 70), (47, 31)], accent)
        d.polygon([(64, 10), (72, 34), (66, 76), (59, 59), (57, 33)],
                  fill=(87, 221, 203, 255))
        d.polygon([(64, 10), (72, 34), (66, 76)], fill=(191, 255, 244, 210))
        d.polygon([(59, 59), (66, 76), (65, 96), (54, 70)], fill=(11, 68, 75, 255))
        d.line((63, 15, 69, 37, 63, 60), fill=(232, 255, 247, 255), width=2)
        d.polygon([(31, 83), (49, 78), (64, 85), (80, 77), (99, 84),
                   (89, 96), (66, 92), (45, 100)], fill=(4, 33, 42, 255), outline=JADE_LIGHT)
        d.line((38, 87, 54, 86, 64, 90, 80, 85, 94, 88), fill=accent+(255,), width=4)
        draw_handle(d, [(64, 91), (66, 103), (62, 116), (66, 125)], accent)
        thorn_vine(d, [(48, 79), (54, 64), (69, 57), (73, 43), (67, 30)], 5)
        thorn_vine(d, [(78, 84), (72, 70), (60, 62), (55, 47)], 4)
        rose(d, 65, 44, 12, 0.1)
        rose(d, 53, 77, 8, 0.4)

    elif form == "scythe":
        draw_handle(d, [(89, 119), (80, 91), (70, 65), (60, 38)], accent)
        d.polygon([(59, 39), (46, 23), (31, 14), (13, 12), (9, 4),
                   (31, 2), (50, 11), (67, 25), (78, 43), (73, 54),
                   (62, 44), (48, 36)], fill=(5, 33, 43, 255), outline=JADE_LIGHT)
        d.polygon([(14, 9), (31, 7), (49, 16), (66, 32), (73, 43),
                   (64, 38), (46, 31), (29, 22)], fill=(67, 209, 196, 255))
        d.polygon([(14, 9), (34, 12), (51, 23), (64, 34), (47, 28)], fill=(183, 255, 242, 220))
        d.line((18, 9, 36, 14, 55, 27), fill=(234, 255, 250, 255), width=2)
        thorn_vine(d, [(59, 47), (72, 60), (83, 78), (91, 99)], 4)
        rose(d, 59, 44, 11, 0.3)
        rose(d, 82, 86, 6, 0.1)

    elif form == "pickaxe":
        draw_handle(d, [(38, 119), (47, 97), (58, 75), (70, 48)], accent)
        d.polygon([(25, 43), (19, 30), (30, 16), (48, 15), (65, 23),
                   (80, 28), (100, 16), (113, 23), (100, 38),
                   (80, 44), (64, 37), (49, 32)], fill=(4, 31, 42, 255), outline=JADE_LIGHT)
        d.polygon([(22, 31), (35, 20), (50, 23), (66, 33), (83, 35),
                   (101, 22), (108, 25), (95, 35), (78, 40), (61, 35),
                   (45, 31), (33, 37)], fill=(70, 206, 193, 255))
        d.polygon([(35, 20), (50, 23), (66, 33), (53, 29)], fill=(196, 255, 243, 230))
        thorn_vine(d, [(35, 43), (48, 51), (65, 47), (79, 39)], 4)
        rose(d, 67, 35, 10, 0.2)

    elif form == "axe":
        draw_handle(d, [(62, 119), (64, 94), (67, 69), (69, 43)], accent)
        d.polygon([(65, 44), (68, 22), (89, 12), (112, 21),
                   (117, 45), (105, 68), (86, 74), (69, 60)],
                  fill=(4, 31, 42, 255), outline=JADE_LIGHT)
        d.polygon([(68, 27), (90, 17), (110, 25), (111, 42),
                   (99, 61), (83, 64), (70, 52)], fill=(71, 211, 197, 255))
        d.polygon([(68, 27), (91, 17), (101, 31), (82, 38)], fill=(197, 255, 244, 225))
        d.line((73, 29, 90, 21, 100, 31), fill=(242, 255, 253, 255), width=2)
        thorn_vine(d, [(56, 65), (73, 57), (87, 64), (96, 78)], 4)
        rose(d, 88, 45, 10, 0.1)

    elif form == "shovel":
        draw_handle(d, [(62, 15), (64, 45), (65, 74), (66, 101)], accent)
        d.polygon([(64, 88), (45, 99), (40, 116), (49, 126),
                   (80, 126), (90, 114), (84, 98)], fill=(4, 31, 42, 255), outline=JADE_LIGHT)
        d.polygon([(64, 92), (50, 102), (47, 115), (55, 120),
                   (77, 120), (84, 111), (79, 102)], fill=(68, 201, 190, 255))
        d.polygon([(64, 94), (50, 103), (64, 108)], fill=(193, 255, 242, 220))
        thorn_vine(d, [(50, 101), (57, 87), (70, 76), (75, 56)], 3)
        rose(d, 68, 76, 8, 0.2)

    elif form == "bow":
        d.line([(47, 7), (31, 17), (23, 39), (25, 66), (37, 94), (58, 119)],
               fill=(4, 28, 39, 255), width=16, joint="curve")
        d.line([(47, 7), (31, 17), (23, 39), (25, 66), (37, 94), (58, 119)],
               fill=(57, 205, 190, 255), width=8, joint="curve")
        d.line([(46, 11), (34, 23), (29, 43), (31, 66), (42, 91), (58, 112)],
               fill=(202, 255, 247, 255), width=2, joint="curve")
        d.line([(47, 7), (65, 62), (58, 119)], fill=(242, 238, 232, 255), width=2)
        thorn_vine(d, [(40, 28), (51, 44), (54, 62), (64, 81), (57, 100)], 4)
        d.ellipse((52, 51, 77, 76), fill=(7, 29, 43, 255), outline=JADE_LIGHT, width=3)
        d.ellipse((57, 56, 72, 71), fill=(51, 205, 195, 255), outline=(213, 255, 249, 255), width=2)
        d.ellipse((61, 60, 68, 67), fill=(255, 43, 109, 255))
        d.line((63, 59, 67, 62), fill=(255, 235, 243, 255), width=2)
        rose(d, 42, 38, 7, 0.3)

    elif form == "trident":
        draw_handle(d, [(64, 120), (64, 92), (64, 65), (64, 36)], accent)
        for x in (35, 64, 93):
            d.polygon([(x-8, 42), (x-7, 19), (x, 5), (x+7, 19), (x+8, 42),
                       (x+3, 51), (x-3, 51)], fill=(5, 31, 42, 255), outline=JADE_LIGHT)
            d.polygon([(x-4, 38), (x-3, 20), (x, 10), (x+4, 21), (x+4, 39)],
                      fill=(68, 212, 200, 255))
            d.line((x, 12, x, 35), fill=(220, 255, 250, 255), width=2)
        d.polygon([(32, 42), (47, 34), (64, 41), (81, 34), (96, 42),
                   (85, 55), (64, 51), (43, 55)], fill=(5, 29, 39, 255), outline=JADE_LIGHT)
        thorn_vine(d, [(42, 61), (55, 55), (70, 61), (84, 55), (92, 70)], 4)
        rose(d, 64, 54, 9, 0.1)

    elif form == "spear":
        draw_handle(d, [(58, 30), (62, 57), (66, 86), (70, 119)], accent)
        crystal(d, [(66, 4), (84, 25), (77, 48), (66, 59), (53, 42), (49, 21)], accent)
        d.polygon([(66, 7), (77, 27), (66, 51), (59, 35)], fill=(182, 255, 243, 220))
        thorn_vine(d, [(48, 52), (61, 62), (72, 80), (77, 100)], 4)
        rose(d, 73, 68, 8, 0.1)

    else:  # shield
        d.polygon([(23, 12), (105, 12), (112, 55), (102, 90),
                   (64, 123), (26, 90), (16, 55)], fill=(3, 24, 34, 255), outline=JADE_LIGHT)
        d.polygon([(27, 17), (101, 17), (105, 55), (95, 85),
                   (64, 115), (33, 85), (23, 55)], fill=(35, 116, 112, 255), outline=(150, 252, 230, 255), width=3)
        d.polygon([(64, 23), (93, 39), (89, 75), (64, 104),
                   (39, 75), (35, 39)], fill=(6, 51, 62, 255), outline=(82, 225, 207, 255), width=2)
        d.line((64, 25, 64, 99), fill=(178, 255, 240, 255), width=2)
        thorn_vine(d, [(27, 32), (38, 51), (28, 71), (46, 94), (64, 105)], 4)
        thorn_vine(d, [(101, 32), (91, 53), (101, 72), (82, 95), (64, 105)], 4)
        rose(d, 64, 62, 18, 0.05)

    # Red petals and metallic glints unify every form with the reference sword.
    rng = random.Random(sum(ord(c) for c in tier + form + str(active)))
    for _ in range(7 if active else 4):
        x, y = rng.randint(10, 117), rng.randint(8, 119)
        if rng.random() > 0.45:
            d.ellipse((x-2, y-4, x+2, y+4), fill=(219, 19, 67, 220))
        else:
            d.point((x, y), fill=(183, 255, 237, 230))
    if active:
        d.line((10, 111, 17, 105), fill=(255, 66, 119, 230), width=2)
        d.line((110, 13, 117, 8), fill=(255, 87, 138, 230), width=2)

    # Tier is visible in the filigree, while the jade/crimson visual identity stays consistent.
    d.line((8, 121, 21, 115), fill=accent+(255,), width=2)
    d.line((107, 14, 119, 8), fill=accent+(255,), width=2)
    return im


def make_blood_rose():
    im = canvas()
    im = Image.alpha_composite(im, glow_layer(SIZE, (65, 68), 43, (223, 12, 76), 150))
    d = ImageDraw.Draw(im)
    # Black-violet vessel, crimson liquid rings, and a rose growing from its center.
    d.ellipse((12, 76, 116, 118), fill=(5, 8, 20, 255), outline=(65, 42, 84, 255), width=4)
    d.polygon([(14, 87), (22, 108), (48, 121), (83, 121), (108, 106), (116, 86),
               (106, 97), (83, 108), (47, 108), (24, 97)], fill=(13, 10, 25, 255))
    d.ellipse((17, 76, 111, 100), fill=(22, 10, 37, 255), outline=(135, 30, 81, 255), width=3)
    for i, color in enumerate([(83, 4, 45, 255), (149, 8, 61, 255), (221, 20, 83, 255)]):
        d.arc((25+i*4, 78+i*3, 103-i*4, 99-i*2), 5, 175, fill=color, width=3)
    d.line((64, 84, 64, 54, 59, 42), fill=(20, 62, 50, 255), width=5)
    d.line((64, 66, 82, 59), fill=(15, 60, 49, 255), width=4)
    d.ellipse((74, 54, 89, 67), fill=(8, 60, 45, 255))
    d.ellipse((48, 64, 60, 74), fill=(8, 65, 46, 255))
    rose(d, 61, 36, 20, 0.3)
    for x, y in [(32, 56), (93, 71), (41, 82), (84, 87)]:
        d.ellipse((x-2, y-4, x+2, y+4), fill=(255, 56, 124, 230))
    return im


def make_soup():
    im=canvas()
    im=Image.alpha_composite(im,glow_layer(SIZE,(64,72),39,(212,9,78),105))
    d=ImageDraw.Draw(im)
    d.ellipse((14,49,114,118),fill=(3,8,22,255),outline=(93,46,104,255),width=4)
    d.polygon([(18,77),(28,105),(49,120),(80,120),(102,105),(110,77),
               (97,93),(79,103),(49,103),(30,92)],fill=(13,10,27,255))
    d.ellipse((18,47,110,88),fill=(31,11,42,255),outline=(179,21,85,255),width=4)
    d.ellipse((27,54,101,79),fill=(176,8,61,255),outline=(255,75,137,255),width=2)
    d.arc((34,58,94,78),190,350,fill=(255,147,180,255),width=3)
    d.ellipse((52,47,77,69),fill=(23,93,71,255),outline=(144,255,218,255),width=2)
    d.ellipse((58,43,70,55),fill=(223,24,87,255),outline=(255,126,167,255),width=2)
    for x,y in [(40,68),(84,67),(64,75)]:
        d.ellipse((x-3,y-2,x+3,y+2),fill=(255,104,153,255))
    return im


def make_jade():
    im = canvas()
    im = Image.alpha_composite(im, glow_layer(SIZE, (65, 63), 38, (17, 224, 178), 120))
    d = ImageDraw.Draw(im)
    crystal(d, [(63, 8), (93, 30), (84, 86), (63, 119), (34, 88), (28, 31)], (103, 239, 207))
    thorn_vine(d, [(35, 79), (49, 64), (72, 56), (84, 38)], 5)
    rose(d, 65, 57, 9, 0.1)
    d.line((43, 33, 55, 23, 67, 19), fill=(234, 255, 245, 255), width=3)
    return im


def make_heart():
    im = canvas()
    im = Image.alpha_composite(im, glow_layer(SIZE, (64, 64), 49, (193, 8, 73), 140))
    d = ImageDraw.Draw(im)
    d.ellipse((11, 11, 117, 117), fill=(3, 5, 17, 255), outline=(75, 35, 80, 255), width=5)
    d.ellipse((18, 18, 110, 110), fill=(15, 9, 33, 255), outline=(121, 23, 73, 255), width=3)
    for rad, col, width in [(42,(92,5,48,255),3),(34,(177,11,73,255),3),(24,(232,24,90,255),2)]:
        d.arc((64-rad,64-rad//2,64+rad,64+rad//2), 0, 360, fill=col, width=width)
    d.polygon([(64, 29), (83, 45), (79, 73), (64, 94), (49, 73), (45, 45)],
              fill=(3, 36, 43, 255), outline=(91, 225, 203, 255))
    d.polygon([(64, 33), (76, 47), (72, 71), (64, 85), (56, 71), (52, 47)],
              fill=(28, 133, 124, 255))
    rose(d, 64, 57, 15, 0.2)
    return im


def make_block(name):
    im = Image.new("RGBA", (SIZE, SIZE), (0, 0, 0, 255))
    d = ImageDraw.Draw(im)
    rng = random.Random(sum(ord(c) for c in name))
    if name == "moon_log":
        d.rectangle((0, 0, 127, 127), fill=(23, 39, 44, 255))
        for x in range(0, 128, 13):
            col = rng.choice([(42, 76, 72, 255), (31, 61, 58, 255), (61, 89, 81, 255)])
            d.rectangle((x, 0, x+7, 127), fill=col)
            d.line((x+2, 0, x+2, 127), fill=(102, 145, 127, 255), width=1)
        for y in range(8, 128, 22):
            d.line((0, y, 127, y+4), fill=(12, 30, 37, 255), width=2)
            d.line((5, y-2, 43, y-1), fill=(105, 143, 123, 255), width=1)
        for x, y in [(19, 29), (74, 73), (107, 34), (40, 108)]:
            d.ellipse((x-6, y-6, x+6, y+6), fill=(8, 38, 44, 255), outline=(53, 112, 93, 255), width=2)
            d.point((x, y), fill=(186, 54, 103, 255))
    elif name == "moon_leaves":
        d.rectangle((0,0,127,127), fill=(8, 24, 35, 255))
        for row in range(0, 128, 18):
            for col in range(0, 128, 20):
                x, y = col+rng.randint(-5,5), row+rng.randint(-5,5)
                color = rng.choice([(13,65,60,255),(26,91,76,255),(53,83,92,255),(72,28,56,255)])
                d.ellipse((x-13,y-9,x+13,y+9), fill=color, outline=(5,24,31,255), width=2)
                d.line((x-8,y+4,x+6,y-4), fill=(113,195,156,255), width=2)
        rose(d, 62, 66, 13, 0.2)
    elif name == "moonshroom":
        d.rectangle((0,0,127,127), fill=(17, 12, 35, 255))
        d.ellipse((18, 34, 112, 91), fill=(6, 11, 24, 255), outline=(103, 45, 111, 255), width=4)
        d.polygon([(48, 58),(45,89),(56,119),(74,119),(84,87),(79,58)], fill=(185, 177, 194, 255))
        d.ellipse((12, 7, 116, 78), fill=(35, 8, 41, 255), outline=(197, 24, 87, 255), width=5)
        d.ellipse((23, 15, 104, 66), fill=(102, 12, 65, 255), outline=(255, 80, 140, 255), width=3)
        for x,y in [(37,31),(71,22),(90,47),(50,55)]:
            d.ellipse((x-4,y-4,x+4,y+4), fill=(237, 116, 165, 255))
    else:  # green_jade_ore
        d.rectangle((0,0,127,127), fill=(27, 30, 42, 255))
        for _ in range(80):
            x,y=rng.randint(0,127),rng.randint(0,127)
            c=rng.choice([(51,57,68,255),(39,45,56,255),(75,68,82,255)])
            d.rectangle((x,y,x+rng.randint(2,7),y+rng.randint(2,6)), fill=c)
        d.polygon([(62, 12),(94, 37),(83, 91),(62, 117),(34, 87),(27, 37)],
                  fill=(4, 54, 54, 255), outline=(135, 245, 218, 255), width=4)
        d.polygon([(62, 17),(84, 40),(76, 83),(62, 104),(43, 80),(39, 42)],
                  fill=(45, 181, 162, 255))
        d.line((47, 39, 61, 25, 72, 34), fill=(219, 255, 248, 255), width=4)
        thorn_vine(d, [(34, 91),(49, 80),(70, 73),(92, 54)], 4)
        rose(d, 64, 68, 8, 0.2)
    return im


def armor_icon(family, piece):
    im = canvas()
    d = ImageDraw.Draw(im)
    if family == "hoverboard":
        path=[(64,58),(38,40),(24,17),(19,10)]
        d.line(path,fill=(8,13,27,255),width=9,joint="curve")
        d.line(path,fill=(178,13,70,255),width=4,joint="curve")
        d.line([(64,58),(88,41),(104,17),(110,10)],fill=(8,13,27,255),width=9,joint="curve")
        d.line([(64,58),(88,41),(104,17),(110,10)],fill=(178,13,70,255),width=4,joint="curve")
        d.line([(64,58),(48,88),(28,111)],fill=(8,13,27,255),width=7,joint="curve")
        d.line([(64,58),(48,88),(28,111)],fill=(56,211,194,255),width=3,joint="curve")
        d.line([(64,58),(80,88),(101,111)],fill=(8,13,27,255),width=7,joint="curve")
        d.line([(64,58),(80,88),(101,111)],fill=(56,211,194,255),width=3,joint="curve")
        d.ellipse((44,37,84,78),fill=(5,8,21,255),outline=(72,230,213,255),width=4)
        rose(d,64,56,13,0.2)
        for x,y in [(29,24),(99,26),(37,98),(92,96)]:
            d.polygon([(x,y),(x+7,y-4),(x+3,y+5)],fill=(24,17,32,255))
        return im
    is_dragon = family == "dragon"
    base = (7, 37, 47, 255) if is_dragon else ((9, 31, 43, 255) if family == "hoverboard" else (13, 23, 38, 255))
    if piece == "helmet":
        d.polygon([(28,18),(46,8),(82,8),(100,18),(107,49),(91,87),(64,111),(37,87),(21,49)],
                  fill=(3,17,27,255), outline=(100,232,208,255), width=4)
        d.polygon([(35,22),(48,17),(80,17),(94,24),(95,49),(82,75),(64,94),(45,75),(32,48)],
                  fill=base, outline=(162,255,239,255), width=2)
        d.polygon([(45,41),(83,41),(79,68),(64,83),(49,68)], fill=(15,65,73,255))
        d.line((46,43,82,43), fill=(255,49,110,255), width=5)
    elif piece == "chestplate":
        d.polygon([(22,19),(43,12),(58,24),(70,24),(86,12),(106,19),(113,51),(95,74),(90,112),(38,112),(33,74),(15,51)],
                  fill=(3,17,27,255), outline=(106,236,211,255), width=4)
        d.polygon([(29,24),(44,20),(59,32),(69,32),(84,20),(99,24),(103,50),(86,70),(82,103),(45,103),(40,70),(24,50)],
                  fill=base, outline=(154,255,235,255), width=2)
    elif piece == "leggings":
        d.polygon([(24,10),(104,10),(98,54),(88,117),(68,120),(64,71),(58,120),(38,117),(28,54)],
                  fill=(3,17,27,255), outline=(101,221,198,255), width=4)
        d.line((64,22,64,103), fill=(255,44,110,255), width=5)
    else:
        d.polygon([(21,23),(58,15),(65,26),(73,15),(107,23),(112,110),(76,116),(64,82),(51,116),(16,110)],
                  fill=(3,17,27,255), outline=(112,232,213,255), width=4)
        d.line((24,35,51,45,64,38,78,45,103,35), fill=(255,47,112,255), width=5)
    if is_dragon:
        thorn_vine(d, [(26,93),(46,66),(63,57),(91,32)], 5)
        rose(d, 65, 53 if piece != "boots" else 69, 12, 0.2)
        d.line((83,96,103,76), fill=(255,58,111,255), width=4)
    elif family == "hoverboard":
        d.arc((24,26,105,104), 195, 342, fill=(255,49,127,255), width=7)
        d.line((36,90,64,66,93,88), fill=(75,220,212,255), width=5)
    else:
        thorn_vine(d, [(28,89),(49,66),(64,55),(92,33)], 4)
        rose(d, 64, 56, 11, 0.1)
    return im


def make_wings():
    im = canvas()
    im = Image.alpha_composite(im, glow_layer(SIZE, (68, 68), 48, (209, 13, 77), 110))
    d = ImageDraw.Draw(im)
    d.polygon([(62,64),(18,8),(5,17),(15,45),(3,72),(28,65),(38,102),(58,84)],
              fill=(4, 20, 33, 255), outline=(88, 235, 209, 255), width=3)
    d.polygon([(65,64),(110,8),(123,17),(113,45),(125,72),(100,65),(90,102),(69,84)],
              fill=(4, 20, 33, 255), outline=(88, 235, 209, 255), width=3)
    for side in (-1,1):
        pts=[(64,64),(64+side*16,14),(64+side*52,20),(64+side*40,44),(64+side*58,70),(64+side*28,66)]
        d.line(pts, fill=(228,39,92,255), width=5, joint="curve")
        for i in range(1,len(pts)):
            d.line((64,64,pts[i][0],pts[i][1]), fill=(70,205,183,255), width=2)
        for x,y in [(64+side*27,32),(64+side*42,55),(64+side*20,79)]:
            d.ellipse((x-3,y-3,x+3,y+3), fill=(255,79,133,255))
    rose(d,64,66,12,0.15)
    return im


def make_hoverboard():
    im=canvas()
    im=Image.alpha_composite(im,glow_layer(SIZE,(64,65),48,(231,13,85),120))
    d=ImageDraw.Draw(im)
    d.polygon([(10,56),(31,35),(95,35),(118,56),(105,87),(64,108),(23,87)],
              fill=(2,10,21,255),outline=(94,235,215,255),width=4)
    d.polygon([(18,57),(35,43),(92,43),(110,57),(99,80),(64,98),(29,80)],
              fill=(26,17,41,255),outline=(255,45,115,255),width=3)
    d.line((24,59,104,59),fill=(65,230,216,255),width=5)
    d.line((31,73,63,89,97,73),fill=(204,15,79,255),width=5,joint="curve")
    rose(d,64,58,13,0.2)
    d.polygon([(27,87),(101,87),(92,104),(36,104)],fill=(8,18,31,255),outline=(60,188,190,255),width=2)
    for x in (31,97):
        d.ellipse((x-5,92,x+5,102),fill=(57,236,218,255),outline=(239,255,255,255),width=2)
    return im


def make_light_bolt():
    im=canvas()
    im=Image.alpha_composite(im,glow_layer(SIZE,(63,63),43,(34,233,221),185))
    im=Image.alpha_composite(im,glow_layer(SIZE,(64,66),23,(245,13,97),180))
    d=ImageDraw.Draw(im)
    d.polygon([(65,4),(90,43),(78,74),(63,121),(43,75),(37,43)],
              fill=(4,25,43,255),outline=(190,255,244,255),width=4)
    d.polygon([(65,10),(82,43),(72,71),(63,105),(49,72),(46,43)],
              fill=(39,198,194,255))
    d.polygon([(65,10),(82,43),(64,53),(46,43)],fill=(217,255,248,255))
    d.line((65,10,64,105),fill=(242,255,255,255),width=3)
    rose(d,64,65,10,0.25)
    d.line((14,108,35,89,44,72),fill=(255,44,115,255),width=6)
    d.line((88,54,104,39,117,21),fill=(255,61,130,255),width=4)
    return im


def make_bow_charge(stage):
    im = make_weapon("diamond", "bow", True)
    d = ImageDraw.Draw(im)
    radius = 7 + stage * 5
    d.ellipse((64-radius,64-radius,64+radius,64+radius),
              fill=(11,52,66,230), outline=(196,255,248,255), width=3)
    d.ellipse((64-radius//2,64-radius//2,64+radius//2,64+radius//2),
              fill=(255,25+stage*16,106,255), outline=(255,224,243,255), width=2)
    for i in range(stage * 2 + 2):
        a = math.tau * i / (stage * 2 + 2)
        x = 64 + math.cos(a) * (radius+7)
        y = 64 + math.sin(a) * (radius+7)
        d.ellipse((x-2,y-2,x+2,y+2), fill=(214,255,246,255))
    return im


def save_animated(image, path, frametime=6, frames=4):
    path.parent.mkdir(parents=True, exist_ok=True)
    factors=[0.93,1.0,1.08,1.0][:frames]
    strip=Image.new("RGBA",(SIZE,SIZE*frames),(0,0,0,0))
    for i,factor in enumerate(factors):
        frame=ImageEnhance.Brightness(image).enhance(factor)
        if i == 2:
            frame=ImageEnhance.Color(frame).enhance(1.08)
        strip.alpha_composite(frame,(0,i*SIZE))
    strip.save(path,optimize=True)
    path.with_suffix(path.suffix+".mcmeta").write_text(
        json.dumps({"animation":{"frametime":frametime,"width":SIZE,"height":SIZE,"frames":list(range(frames))}}),
        encoding="utf-8")


def save_static(image,path):
    path.parent.mkdir(parents=True,exist_ok=True)
    image.save(path,optimize=True)


def item_model(texture, handheld=True):
    display={
      "gui":{"rotation":[25,225,0],"translation":[0,1,0],"scale":[0.86,0.86,0.86]},
      "ground":{"translation":[0,2,0],"scale":[0.52,0.52,0.52]},
      "fixed":{"rotation":[0,180,0],"scale":[0.82,0.82,0.82]},
      "thirdperson_righthand":{"rotation":[0,-90,55],"translation":[0,3,1],"scale":[0.9,0.9,0.9]},
      "thirdperson_lefthand":{"rotation":[0,90,-55],"translation":[0,3,1],"scale":[0.9,0.9,0.9]},
      "firstperson_righthand":{"rotation":[0,-90,25],"translation":[1,3,1.25],"scale":[0.82,0.82,0.82]},
      "firstperson_lefthand":{"rotation":[0,90,-25],"translation":[1,3,1.25],"scale":[0.82,0.82,0.82]}
    }
    if not handheld:
        display["head"]={"translation":[0,13,0],"scale":[1,1,1]}
    return {
      "textures":{"layer0":texture},
      "elements":[{
        "from":[0,0,6.4],"to":[16,16,9.6],"shade":True,
        "faces":{
          "north":{"uv":[0,0,16,16],"texture":"#layer0"},
          "south":{"uv":[0,0,16,16],"texture":"#layer0"},
          "east":{"uv":[0,0.5,0.45,15.5],"texture":"#layer0"},
          "west":{"uv":[15.55,0.5,16,15.5],"texture":"#layer0"},
          "up":{"uv":[0.5,0,15.5,0.45],"texture":"#layer0"},
          "down":{"uv":[0.5,15.55,15.5,16],"texture":"#layer0"}
        }
      }],
      "display":display
    }


def write_item_model(name, texture, handheld=True):
    path=MODELS/f"{name}.json"
    path.parent.mkdir(parents=True,exist_ok=True)
    path.write_text(json.dumps(item_model(texture,handheld),indent=2),encoding="utf-8")


def create_armor_layers():
    for family in ("basic_rose","dragon_vine","hoverboard_vine"):
        dragon=family=="dragon_vine"
        board=family=="hoverboard_vine"
        for layer in (1,2):
            im=Image.new("RGBA",(128,64),(0,0,0,0))
            d=ImageDraw.Draw(im)
            base=(9,30,43,255) if board else ((6,28,40,255) if dragon else (13,23,39,255))
            trim=(70,209,193,255) if board else ((90,224,193,255) if dragon else (79,184,163,255))
            # Eight UV islands receive a dark plated base and distinct luminous seams.
            islands=[(1,1,30,30),(33,1,62,30),(65,1,94,30),(97,1,126,30),
                     (1,33,30,62),(33,33,62,62),(65,33,94,62),(97,33,126,62)]
            for idx,(x1,y1,x2,y2) in enumerate(islands):
                if board:
                    # Hoverboard suit is not armor plating: only thorned living vines remain visible.
                    path=[(x1+3,y2-4),(x1+9,y1+20),(x1+16,y1+14),(x2-6,y1+5)]
                    d.line(path,fill=(8,13,27,255),width=5,joint="curve")
                    d.line(path,fill=(177,13,68,255),width=2,joint="curve")
                    d.line([(x1+5,y1+4),(x1+13,y1+12),(x2-3,y2-5)],
                           fill=(54,209,196,230),width=2,joint="curve")
                    for n in range(3):
                        xx=x1+7+n*7
                        yy=y1+9+(n%2)*7
                        d.polygon([(xx,yy),(xx+4,yy-4),(xx+2,yy+3)],fill=(24,18,32,255))
                    if idx in (1,5):
                        d.ellipse((x1+10,y1+9,x1+19,y1+18),fill=(255,28,105,255),outline=(18,12,31,255),width=2)
                else:
                    d.rounded_rectangle((x1,y1,x2,y2),radius=3,fill=base,outline=(3,12,22,255),width=2)
                    d.line((x1+4,y1+5,x2-4,y1+7,x2-6,y2-5),fill=trim,width=3)
                    d.line((x1+5,y2-5,x1+9,y1+12),fill=(255,36,99,255),width=2)
                    if dragon:
                        for n in range(3):
                            xx=x1+6+n*7
                            d.polygon([(xx,y1+3),(xx+3,y1-1),(xx+6,y1+5),(xx+3,y1+10)],fill=(17,46,47,255),outline=trim)
                    else:
                        rose(d,(x1+x2)//2,(y1+y2)//2,5,idx*0.2)
            path=ASSETS/f"textures/models/armor/{family}_layer_{layer}.png"
            path.parent.mkdir(parents=True,exist_ok=True)
            im.save(path,optimize=True)


# Weapon family: 128px high-resolution textures with 3D-style facet shading and thorn/rose detailing.
for tier in TIERS:
    for form in FORMS:
        for state in STATES:
            active=state=="active"
            name=f"{tier}_{form}_{state}"
            texture=f"jadetransmutavel:item/variants/{name}"
            save_animated(make_weapon(tier,form,active),ITEMS/"variants"/f"{name}.png",
                          4 if active else 9)
            write_item_model(f"variants/{name}",texture,form not in ("shield",))
            write_item_model(f"texture_test_{name}",texture,form not in ("shield",))

# Utility assets and their matching independent 3D item models.
extra_images={
 "green_jade":make_jade(),
 "moon_sap":make_blood_rose(),
 "moon_log":make_block("moon_log"),
 "moon_leaves":make_block("moon_leaves"),
 "moonshroom":make_block("moonshroom"),
 "green_jade_ore":make_block("green_jade_ore"),
 "moonshroom_soup":make_soup(),
 "heart_transform":make_heart(),
 "dragon_wing_chestplate":armor_icon("dragon","chestplate"),
 "dragon_vine_leggings":armor_icon("dragon","leggings"),
 "dragon_vine_boots":armor_icon("dragon","boots"),
 "dragon_wing_helmet":armor_icon("dragon","helmet"),
 "hoverboard_chestplate":armor_icon("hoverboard","chestplate"),
 "hoverboard_leggings":armor_icon("hoverboard","leggings"),
 "hoverboard_boots":armor_icon("hoverboard","boots"),
 "hoverboard_helmet":armor_icon("hoverboard","helmet"),
 "basic_rose_helmet":armor_icon("basic","helmet"),
 "basic_rose_chestplate":armor_icon("basic","chestplate"),
 "basic_rose_leggings":armor_icon("basic","leggings"),
 "basic_rose_boots":armor_icon("basic","boots"),
 "hoverboard":make_hoverboard(),
 "dragon_wings":make_wings(),
 "jade_light_bolt":make_light_bolt(),
 "jade_trident":make_weapon("diamond","trident",True)
}
for name,image in extra_images.items():
    if name=="moon_log" or name=="moon_leaves" or name=="moonshroom" or name=="green_jade_ore":
        save_static(image,BLOCKS/f"{name}.png")
    save_animated(image,ITEMS/f"{name}.png",7)
    write_item_model(name,f"jadetransmutavel:item/{name}",name not in {
        "moonshroom_soup","moon_sap","green_jade","heart_transform","hoverboard","jade_light_bolt"
    })
    write_item_model(f"texture_test_{name}",f"jadetransmutavel:item/{name}",True)

# Separate end grain gives the moon log a recognizable 3D cut surface.
top=Image.new("RGBA",(SIZE,SIZE),(22,42,43,255))
td=ImageDraw.Draw(top)
for r,col in [(55,(46,104,83,255)),(42,(20,71,65,255)),(28,(75,137,101,255)),(14,(18,69,63,255)),(5,(196,40,91,255))]:
    td.ellipse((64-r,64-r,64+r,64+r),outline=col,width=5)
td.ellipse((55,55,73,73),fill=(14,83,72,255),outline=(186,255,228,255),width=3)
save_static(top,BLOCKS/"moon_log_top.png")
save_animated(top,ITEMS/"moon_log_top.png",8)
write_item_model("moon_log_top","jadetransmutavel:item/moon_log_top",False)
write_item_model("texture_test_moon_log_top","jadetransmutavel:item/moon_log_top",False)

# Additional environmental textures.
wood_side=make_block("moon_log")
save_static(wood_side,BLOCKS/"moon_log.png")
save_static(make_wings(),ASSETS/"textures/entity/dragon_wings.png")
save_static(make_hoverboard(),ASSETS/"textures/entity/hoverboard.png")
for stage in (1,2,3):
    save_animated(make_bow_charge(stage),ITEMS/f"bow_charge_{stage}.png",3)
    write_item_model(f"bow_charge_{stage}",f"jadetransmutavel:item/bow_charge_{stage}",True)
    write_item_model(f"texture_test_bow_charge_{stage}",f"jadetransmutavel:item/bow_charge_{stage}",True)

# Layered armor textures are applied to Minecraft's 3D biped armor model.
create_armor_layers()
for family in ("basic_rose","dragon_vine","hoverboard_vine"):
    for layer in (1,2):
        layer_name=f"{family}_layer_{layer}"
        atlas=Image.open(ASSETS/f"textures/models/armor/{layer_name}.png").convert("RGBA")
        preview=canvas()
        preview.alpha_composite(atlas,(0,32))
        save_animated(preview,ITEMS/f"{layer_name}.png",8)
        write_item_model(f"texture_test_{layer_name}",f"jadetransmutavel:item/{layer_name}",False)

# Build the heart model's charging states without changing its 126 form/material overrides.
heart_model=MODELS/"transmutable_heart.json"
if heart_model.exists():
    data=json.loads(heart_model.read_text(encoding="utf-8"))
    overrides=data.setdefault("overrides",[])
    overrides=[entry for entry in overrides if entry.get("predicate",{}).get("custom_model_data") not in (9101,9102,9103)]
    for stage in (1,2,3):
        overrides.append({"predicate":{"custom_model_data":9100+stage},
                          "model":f"jadetransmutavel:item/bow_charge_{stage}"})
    data["overrides"]=overrides
    heart_model.write_text(json.dumps(data,indent=2),encoding="utf-8")

# 512px circular rose-and-jade interface backing: opaque contrast, layered rings, nine clear selection sockets.
hud=Image.new("RGBA",(512,512),(0,0,0,0))
hd=ImageDraw.Draw(hud)
hd.ellipse((9,9,503,503),fill=(5,5,16,246),outline=(7,23,32,255),width=14)
hd.ellipse((21,21,491,491),outline=(105,14,54,255),width=7)
hd.ellipse((31,31,481,481),outline=(67,224,205,255),width=3)
hd.ellipse((54,54,458,458),outline=(125,26,70,235),width=2)
hd.ellipse((151,151,361,361),fill=(4,8,21,250),outline=(87,11,51,255),width=8)
hd.ellipse((165,165,347,347),fill=(19,13,34,255),outline=(90,227,207,255),width=4)
for i in range(9):
    a=-math.pi/2+math.tau*i/9
    x,y=256+math.cos(a)*203,256+math.sin(a)*203
    hd.ellipse((x-36,y-36,x+36,y+36),fill=(4,9,21,252),outline=(171,24,75,255),width=5)
    hd.ellipse((x-28,y-28,x+28,y+28),outline=(90,226,208,255),width=3)
    hd.ellipse((x-21,y-21,x+21,y+21),outline=(255,76,134,225),width=1)
    hd.line((256+math.cos(a)*171,256+math.sin(a)*171,
             256+math.cos(a)*184,256+math.sin(a)*184),fill=(230,39,98,255),width=4)
rose(hd,256,253,58,0.1)
for i in range(18):
    a=math.tau*i/18
    x,y=256+math.cos(a)*238,256+math.sin(a)*238
    hd.ellipse((x-3,y-5,x+3,y+5),fill=(255,42,111,255))
    hd.point((256+math.cos(a)*218,256+math.sin(a)*218),fill=(171,255,237,255))
(ASSETS/"textures/gui").mkdir(parents=True,exist_ok=True)
hud.save(ASSETS/"textures/gui/form_wheel.png",optimize=True)

print("Generated high-resolution rose/jade set: 126 animated weapon textures, 3D item models, all armor layers, Blood Rose, block textures, wing/board meshes and the new radial HUD.")

# Armadura de Rosas 3D (atlas + ícones + modelos) sobrescreve a versão antiga.
import runpy as _runpy
_runpy.run_path(str(Path(__file__).with_name("rose_armor_textures.py")), run_name="__main__")
_runpy.run_path(str(Path(__file__).with_name("hud_wheel.py")), run_name="__main__")
_runpy.run_path(str(Path(__file__).with_name("dragon_armor_textures.py")), run_name="__main__")
_runpy.run_path(str(Path(__file__).with_name("board_armor_textures.py")), run_name="__main__")
_runpy.run_path(str(Path(__file__).with_name("corrupted_items.py")), run_name="__main__")
_runpy.run_path(str(Path(__file__).with_name("moon_flower_3d.py")), run_name="__main__")
