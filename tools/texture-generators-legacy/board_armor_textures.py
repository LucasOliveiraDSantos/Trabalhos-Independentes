#!/usr/bin/env python3
"""Atlas, ícones e modelos do Hoverboard: vinhas + board vermelho/preto/azul."""
import json, random
from pathlib import Path
from PIL import Image, ImageDraw
ROOT=Path(__file__).resolve().parent.parent
ASSETS=ROOT/'src/main/resources/assets/jadetransmutavel'
random.seed(11)
VINE=(46,110,52,255); LEAF=(74,170,80,255); ROSE=(210,30,60,255); HEART=(255,70,110,255)
BLACK=(22,24,32,255); RED=(216,32,44,255); BLUE=(70,170,255,255); ORANGE=(255,140,40,255)
DARK=(40,44,56,255); SILVER=(190,200,212,255)
REGIONS=[VINE,LEAF,ROSE,HEART,BLACK,RED,BLUE,ORANGE,DARK,SILVER]
def shade(c,f): return tuple(max(0,min(255,int(v*f))) for v in c[:3])+(255,)
def atlas():
    im=Image.new('RGBA',(256,256),(0,0,0,255)); d=ImageDraw.Draw(im)
    for i,base in enumerate(REGIONS):
        ox,oy=(i%4)*64,(i//4)*32
        d.rectangle([ox,oy,ox+63,oy+31],fill=base)
        for y in range(32):
            d.line([(ox,oy+y),(ox+63,oy+y)],fill=shade(base,1-y/32*0.2))
        for _ in range(80):
            d.point((ox+random.randrange(64),oy+random.randrange(32)),
                    fill=shade(base,random.choice([0.8,1.15,1.3])))
        if base in (VINE,LEAF):
            for x in range(0,64,6):
                d.line([(ox+x,oy+31),(ox+x+10,oy)],fill=shade(base,0.7),width=2)
        if base==BLUE:
            for r in (6,11,15):
                d.ellipse([ox+32-r,oy+16-r//2,ox+32+r,oy+16+r//2],outline=(210,240,255,255),width=2)
    return im
def rose(d,cx,cy,r):
    for k in range(5):
        import math
        a=k/5*math.tau
        d.ellipse([cx+math.cos(a)*r*.55-r*.55,cy+math.sin(a)*r*.55-r*.55,
                   cx+math.cos(a)*r*.55+r*.55,cy+math.sin(a)*r*.55+r*.55],fill=ROSE)
    d.ellipse([cx-r*.45,cy-r*.45,cx+r*.45,cy+r*.45],fill=HEART)
def icon(piece):
    im=Image.new('RGBA',(128,128),(0,0,0,0)); d=ImageDraw.Draw(im); out=(24,30,24,255)
    if piece=='helmet':
        for s in (-1,1):
            for i in range(4):
                d.line([(64+s*(10+i*9),86-i*14),(64+s*(22+i*9),70-i*14)],fill=VINE,width=7)
                d.ellipse([64+s*(20+i*9)-8,58-i*14,64+s*(20+i*9)+8,74-i*14],fill=LEAF)
        d.arc([28,34,100,104],180,360,fill=VINE,width=8)
        rose(d,38,52,13); rose(d,90,52,13); rose(d,64,34,11)
    elif piece=='chestplate':
        for s in (-1,1):
            for i in range(5):
                y=26+i*18
                d.line([(64,y),(64+s*38,y+12)],fill=VINE,width=8)
                d.ellipse([64+s*38-9,y+2,64+s*38+9,y+20],fill=LEAF)
        rose(d,64,58,24); rose(d,34,96,12); rose(d,94,96,12)
        d.line([(64,82),(64,116)],fill=VINE,width=9)
    elif piece=='leggings':
        for s in (-1,1):
            cx=64+s*22
            for i in range(5):
                y=22+i*20
                d.line([(cx-16,y),(cx+16,y+14)],fill=VINE,width=8)
                d.ellipse([cx+8,y-2,cx+24,y+14],fill=LEAF)
            rose(d,cx,108,11)
    else:
        for s in (-1,1):
            cx=64+s*24
            for i in range(3):
                y=30+i*20
                d.line([(cx-16,y),(cx+16,y+12)],fill=VINE,width=8)
            d.polygon([(cx-18,92),(cx+20,92),(cx+26,110),(cx-18,110)],fill=BLACK,outline=out)
            d.rectangle([cx-18,88,cx+20,94],fill=RED)
            rose(d,cx,72,11)
    return im
UV={'vine':[2,2,6,4],'leaf':[18,2,22,4],'rose':[34,2,38,4],'heart':[50,2,54,4],
    'black':[2,10,6,12],'red':[18,10,22,12],'blue':[34,10,38,12],'orange':[50,10,54,12]}
def el(frm,to,mat):
    return {'from':frm,'to':to,'faces':{f:{'uv':UV[mat],'texture':'#atlas'}
            for f in ['north','south','east','west','up','down']}}
def item_model(elements,piece):
    panel={'from':[0.6,0.6,7.7],'to':[15.4,15.4,8.15],'faces':{
        'north':{'uv':[0,0,16,16],'texture':'#icon'},'south':{'uv':[16,0,0,16],'texture':'#icon'},
        'east':{'uv':[2,2,6,4],'texture':'#atlas'},'west':{'uv':[2,2,6,4],'texture':'#atlas'},
        'up':{'uv':[2,2,6,4],'texture':'#atlas'},'down':{'uv':[2,2,6,4],'texture':'#atlas'}}}
    return {'textures':{'atlas':'jadetransmutavel:models/armor/hoverboard_vine_layer_1',
                        'icon':f'jadetransmutavel:item/{piece}','particle':'#atlas'},
            'elements':[panel]+elements,
            'display':{'gui':{'rotation':[0,0,0],'scale':[1,1,1]},
                'ground':{'translation':[0,2,0],'scale':[0.55,0.55,0.55]},
                'fixed':{'rotation':[0,180,0],'scale':[0.8,0.8,0.8]},
                'thirdperson_righthand':{'rotation':[0,-90,55],'translation':[0,4,0.5],'scale':[0.85,0.85,0.85]},
                'thirdperson_lefthand':{'rotation':[0,90,-55],'translation':[0,4,0.5],'scale':[0.85,0.85,0.85]},
                'firstperson_righthand':{'rotation':[0,-90,25],'translation':[1.13,3.2,1.13],'scale':[0.68,0.68,0.68]},
                'firstperson_lefthand':{'rotation':[0,90,-25],'translation':[1.13,3.2,1.13],'scale':[0.68,0.68,0.68]},
                'head':{'rotation':[0,180,0],'scale':[1,1,1]}}}
PIECES={'hoverboard_helmet':'helmet','hoverboard_chestplate':'chestplate',
        'hoverboard_leggings':'leggings','hoverboard_boots':'boots'}
def models():
    helmet=[el([3,6,6.6],[13,8,9.4],'vine'),el([2,3,6.8],[4.4,6.4,9.2],'leaf'),
            el([11.6,3,6.8],[14,6.4,9.2],'leaf'),el([6.6,9.6,6.4],[9.4,12.4,9.6],'rose'),
            el([1.6,7.6,6.6],[4,10,9.4],'rose'),el([12,7.6,6.6],[14.4,10,9.4],'rose')]
    chest=[el([6.4,6.4,6.2],[9.6,9.6,9.8],'heart'),el([3,10,7],[6.4,11.4,9],'vine'),
           el([9.6,10,7],[13,11.4,9],'vine'),el([2,4,7],[5,7,9],'vine'),
           el([11,4,7],[14,7,9],'vine'),el([7.4,1,7.2],[8.6,6.4,8.8],'vine'),
           el([1.4,11,6.6],[4,13.6,9.4],'rose'),el([12,11,6.6],[14.6,13.6,9.4],'rose')]
    leggings=[el([3,4,7],[7,5.6,9],'vine'),el([9,4,7],[13,5.6,9],'vine'),
              el([3,8,7],[7,9.6,9],'vine'),el([9,8,7],[13,9.6,9],'vine'),
              el([3.8,11.4,6.6],[6.4,14,9.4],'rose'),el([9.6,11.4,6.6],[12.2,14,9.4],'rose')]
    boots=[el([2.6,6,7],[7.2,7.6,9],'vine'),el([8.8,6,7],[13.4,7.6,9],'vine'),
           el([2.2,2.6,6.4],[7.4,5.2,9.6],'black'),el([8.6,2.6,6.4],[13.8,5.2,9.6],'black'),
           el([2.2,5,6.4],[7.4,5.8,9.6],'red'),el([8.6,5,6.4],[13.8,5.8,9.6],'red')]
    return {'hoverboard_helmet':helmet,'hoverboard_chestplate':chest,
            'hoverboard_leggings':leggings,'hoverboard_boots':boots}
def main():
    armor=ASSETS/'textures/models/armor'; items=ASSETS/'textures/item'; md=ASSETS/'models/item'
    for d in (armor,items,md): d.mkdir(parents=True,exist_ok=True)
    a=atlas(); a.save(armor/'hoverboard_vine_layer_1.png',optimize=True)
    a.save(armor/'hoverboard_vine_layer_2.png',optimize=True)
    for name,piece in PIECES.items():
        icon(piece).save(items/f'{name}.png',optimize=True)
        mc=items/f'{name}.png.mcmeta'
        if mc.exists(): mc.unlink()
    for name,els in models().items():
        (md/f'{name}.json').write_text(json.dumps(item_model(els,name),indent=2))
    print('board atlas + icons + models written')
if __name__=='__main__': main()
