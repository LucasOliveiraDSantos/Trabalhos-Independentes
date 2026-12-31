#!/usr/bin/env python3
"""Atlas, ícones pixel art e modelos caricatura da Armadura Dracônica."""
import json, math, random
from pathlib import Path
from PIL import Image, ImageDraw

ROOT = Path(__file__).resolve().parent.parent
ASSETS = ROOT / 'src/main/resources/assets/jadetransmutavel'
random.seed(7)

SILVER=(232,238,244,255); SHADE=(158,172,186,255); GOLD=(232,176,64,255)
DARK=(38,42,52,255); RED=(196,24,42,255); CAPE=(150,10,28,255)
FEATHER=(226,52,44,255); GEM=(255,70,90,255); BLACK=(16,14,20,255)
FEATHER_DARK=(120,16,26,255)
REGIONS=[SILVER,SHADE,GOLD,DARK,RED,CAPE,FEATHER,GEM,BLACK,FEATHER_DARK]

def shade(c,f):
    return tuple(max(0,min(255,int(v*f))) for v in c[:3])+(255,)

def atlas():
    im=Image.new('RGBA',(256,256),(0,0,0,255)); d=ImageDraw.Draw(im)
    for i,base in enumerate(REGIONS):
        ox,oy=(i%4)*64,(i//4)*32
        d.rectangle([ox,oy,ox+63,oy+31],fill=base)
        for y in range(32):
            f=1.0-y/32*0.22
            d.line([(ox,oy+y),(ox+63,oy+y)],fill=shade(base,f))
        for _ in range(90):
            x,y=ox+random.randrange(64),oy+random.randrange(32)
            d.point((x,y),fill=shade(base,random.choice([0.82,1.12,1.25])))
        if base in (SILVER,SHADE):  # escamas
            for r in range(4):
                for c in range(8):
                    x,y=ox+c*8+(4 if r%2 else 0),oy+r*8
                    d.arc([x-4,y,x+4,y+8],0,180,fill=shade(base,0.72),width=1)
        if base in (CAPE,FEATHER,FEATHER_DARK):  # fibras/penas
            for x in range(0,64,4):
                d.line([(ox+x,oy),(ox+x+6,oy+31)],fill=shade(base,0.78),width=1)
            for x in range(2,64,8):
                d.line([(ox+x,oy),(ox+x+6,oy+31)],fill=shade(base,1.22),width=1)
        if base==GEM:
            d.polygon([(ox+32,oy+3),(ox+50,oy+16),(ox+32,oy+29),(ox+14,oy+16)],fill=(255,150,165,255))
            d.polygon([(ox+32,oy+8),(ox+42,oy+16),(ox+32,oy+24),(ox+22,oy+16)],fill=(255,220,228,255))
    return im

def gem(d,cx,cy,r):
    d.polygon([(cx,cy-r),(cx+r*0.8,cy),(cx,cy+r),(cx-r*0.8,cy)],fill=GEM,outline=(90,8,20,255))
    d.polygon([(cx,cy-r*0.55),(cx+r*0.45,cy),(cx,cy+r*0.55),(cx-r*0.45,cy)],fill=(255,170,185,255))

def icon(piece):
    im=Image.new('RGBA',(128,128),(0,0,0,0)); d=ImageDraw.Draw(im)
    out=(30,30,40,255)
    if piece=='helmet':
        for s in (-1,1):
            bx=64+s*26
            d.polygon([(bx-8,52),(bx+s*22,14),(bx+s*30,4),(bx+s*10,44),(bx+8,52)],fill=GOLD,outline=out)
            d.polygon([(bx-s*16,50),(bx-s*10,22),(bx-s*4,50)],fill=GOLD,outline=out)
            d.polygon([(bx+s*14,66),(bx+s*34,84),(bx+s*16,92)],fill=RED,outline=out)
        d.polygon([(36,44),(92,44),(96,92),(80,112),(48,112),(32,92)],fill=SILVER,outline=out)
        d.rectangle([34,58,94,66],fill=GOLD)
        d.rectangle([42,72,58,80],fill=GEM); d.rectangle([70,72,86,80],fill=GEM)
        d.polygon([(50,92),(78,92),(64,116)],fill=SHADE,outline=out)
        gem(d,64,50,10)
        for i in range(3):
            d.polygon([(58+i*6,44),(64+i*6,26-i*3),(70+i*6,44)],fill=RED)
    elif piece=='chestplate':
        d.polygon([(18,30),(46,18),(82,18),(110,30),(102,58),(88,50),(88,108),(40,108),(40,50),(26,58)],fill=SILVER,outline=out)
        for s in (-1,1):
            cx=64+s*44
            d.polygon([(cx-16,34),(cx+16,34),(cx+12,56),(cx-12,56)],fill=SHADE,outline=out)
            d.polygon([(cx+s*10,32),(cx+s*26,8),(cx+s*16,38)],fill=GOLD,outline=out)
            d.rectangle([cx-16,44,cx+16,50],fill=GOLD)
        for i in range(3):
            y=52+i*16; w=40-i*8
            d.polygon([(64-w,y),(64+w,y),(64+w-8,y+13),(64-w+8,y+13)],fill=SILVER if i%2==0 else SHADE,outline=out)
            d.line([(64-w,y+13),(64+w,y+13)],fill=GOLD,width=3)
        d.rectangle([40,100,88,110],fill=GOLD)
        gem(d,64,44,13)
    elif piece=='leggings':
        d.rectangle([34,16,94,30],fill=GOLD,outline=out)
        for s in (-1,1):
            cx=64+s*22
            d.polygon([(cx-17,30),(cx+17,30),(cx+14,78),(cx+16,112),(cx-16,112),(cx-14,78)],fill=SILVER,outline=out)
            d.rectangle([cx-15,62,cx+15,70],fill=SHADE)
            d.polygon([(cx,74),(cx+10,86),(cx,98),(cx-10,86)],fill=GOLD,outline=out)
            d.polygon([(cx+s*14,36),(cx+s*28,20),(cx+s*18,48)],fill=GOLD,outline=out)
        d.polygon([(54,30),(74,30),(70,86),(58,86)],fill=RED,outline=out)
        gem(d,64,23,8)
    else:
        for s in (-1,1):
            cx=64+s*24
            d.polygon([(cx-16,24),(cx+16,24),(cx+15,84),(cx+22,108),(cx-8,108),(cx-16,88)],fill=SILVER,outline=out)
            d.rectangle([cx-16,24,cx+16,34],fill=GOLD)
            d.polygon([(cx,44),(cx+11,58),(cx,72),(cx-11,58)],fill=GOLD,outline=out)
            d.polygon([(cx+s*14,60),(cx+s*28,44),(cx+s*18,76)],fill=GOLD,outline=out)
            d.polygon([(cx-14,92),(cx+20,92),(cx+26,112),(cx-14,112)],fill=DARK,outline=out)
            d.rectangle([cx-14,88,cx+18,94],fill=GOLD)
    return im

UV={'silver':[2,2,6,4],'shade':[18,2,22,4],'gold':[34,2,38,4],'dark':[50,2,54,4],
    'red':[2,10,6,12],'cape':[18,10,22,12],'feather':[34,10,38,12],'gem':[50,10,54,12],
    'black':[2,18,6,20]}
def el(frm,to,mat):
    uv=UV[mat]
    return {'from':frm,'to':to,'faces':{f:{'uv':uv,'texture':'#atlas'}
            for f in ['north','south','east','west','up','down']}}

def item_model(elements,piece):
    panel={'from':[0.6,0.6,7.7],'to':[15.4,15.4,8.15],'faces':{
        'north':{'uv':[0,0,16,16],'texture':'#icon'},
        'south':{'uv':[16,0,0,16],'texture':'#icon'},
        'east':{'uv':[34,2,38,4],'texture':'#atlas'},
        'west':{'uv':[34,2,38,4],'texture':'#atlas'},
        'up':{'uv':[34,2,38,4],'texture':'#atlas'},
        'down':{'uv':[34,2,38,4],'texture':'#atlas'}}}
    return {'textures':{'atlas':'jadetransmutavel:models/armor/dragon_vine_layer_1',
                        'icon':f'jadetransmutavel:item/{piece}',
                        'particle':'#atlas'},
            'elements':[panel]+elements,
            'display':{
                'gui':{'rotation':[0,0,0],'translation':[0,0,0],'scale':[1,1,1]},
                'ground':{'rotation':[0,0,0],'translation':[0,2,0],'scale':[0.55,0.55,0.55]},
                'fixed':{'rotation':[0,180,0],'scale':[0.8,0.8,0.8]},
                'thirdperson_righthand':{'rotation':[0,-90,55],'translation':[0,4,0.5],'scale':[0.85,0.85,0.85]},
                'thirdperson_lefthand':{'rotation':[0,90,-55],'translation':[0,4,0.5],'scale':[0.85,0.85,0.85]},
                'firstperson_righthand':{'rotation':[0,-90,25],'translation':[1.13,3.2,1.13],'scale':[0.68,0.68,0.68]},
                'firstperson_lefthand':{'rotation':[0,90,-25],'translation':[1.13,3.2,1.13],'scale':[0.68,0.68,0.68]},
                'head':{'rotation':[0,180,0],'translation':[0,0,0],'scale':[1,1,1]}}}

PIECES={'dragon_wing_helmet':'helmet','dragon_wing_chestplate':'chestplate',
        'dragon_vine_leggings':'leggings','dragon_vine_boots':'boots'}

def models():
    helmet=[el([3.4,2.4,4.4],[12.6,11.6,11.6],'silver'),el([3.2,7.6,4.2],[12.8,8.8,11.8],'gold'),
            el([1.2,10,6.4],[3.2,16,8.6],'gold'),el([12.8,10,6.4],[14.8,16,8.6],'gold'),
            el([0.4,13.6,6.8],[2,16,8.2],'red'),el([14,13.6,6.8],[15.6,16,8.2],'red'),
            el([5.6,11,7],[7,15,8.4],'gold'),el([9,11,7],[10.4,15,8.4],'gold'),
            el([4.6,5.4,3.8],[7,7,4.6],'gem'),el([9,5.4,3.8],[11.4,7,4.6],'gem'),
            el([6.8,8.6,3.6],[9.2,11,4.4],'gem')]
    chest=[el([3.6,2.6,5.2],[12.4,12.6,10.8],'silver'),el([0.6,8.6,4.6],[4.4,13.4,11.4],'shade'),
           el([11.6,8.6,4.6],[15.4,13.4,11.4],'shade'),el([0.6,11.8,4.6],[4.4,12.8,11.4],'gold'),
           el([11.6,11.8,4.6],[15.4,12.8,11.4],'gold'),el([0.2,12.6,6.8],[2,16,8.6],'gold'),
           el([14,12.6,6.8],[15.8,16,8.6],'gold'),el([6.6,8.8,4.2],[9.4,11.6,5.2],'gem'),
           el([3.6,2,5.2],[12.4,3.4,10.8],'gold'),el([2.2,0.6,10.6],[13.8,9.6,11.4],'cape')]
    leggings=[el([2.8,11.4,5.4],[13.2,13.4,10.6],'gold'),el([3,2.6,5.2],[7.4,11.6,10.8],'silver'),
              el([8.6,2.6,5.2],[13,11.6,10.8],'silver'),el([6.8,3.4,4.6],[9.2,10.6,5.4],'red'),
              el([3.8,6.2,4.4],[6.6,9,5.2],'gold'),el([9.4,6.2,4.4],[12.2,9,5.2],'gold')]
    boots=[el([2.6,4.6,5.2],[7.2,13.6,10.8],'silver'),el([8.8,4.6,5.2],[13.4,13.6,10.8],'silver'),
           el([2.6,12.4,5.2],[7.2,13.8,10.8],'gold'),el([8.8,12.4,5.2],[13.4,13.8,10.8],'gold'),
           el([2.2,1.2,4.2],[7.4,4.8,10.8],'dark'),el([8.6,1.2,4.2],[13.8,4.8,10.8],'dark'),
           el([3.8,8,4.4],[6,10.4,5.2],'gold'),el([10,8,4.4],[12.2,10.4,5.2],'gold')]
    return {'dragon_wing_helmet':helmet,'dragon_wing_chestplate':chest,
            'dragon_vine_leggings':leggings,'dragon_vine_boots':boots}

def main():
    armor=ASSETS/'textures/models/armor'; items=ASSETS/'textures/item'
    models_dir=ASSETS/'models/item'
    for d in (armor,items,models_dir): d.mkdir(parents=True,exist_ok=True)
    a=atlas()
    a.save(armor/'dragon_vine_layer_1.png',optimize=True)
    a.save(armor/'dragon_vine_layer_2.png',optimize=True)
    for name,piece in PIECES.items():
        icon(piece).save(items/f'{name}.png',optimize=True)
        mc=items/f'{name}.png.mcmeta'
        if mc.exists(): mc.unlink()
    for name,els in models().items():
        (models_dir/f'{name}.json').write_text(json.dumps(item_model(els,name),indent=2))
    print('dragon armor atlas + icons + 3d item models written')

if __name__=='__main__':
    main()
