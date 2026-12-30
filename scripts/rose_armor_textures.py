#!/usr/bin/env python3
"""Atlas 256x256 da Armadura de Rosas 3D + ícones dos itens.
Regiões de 64x32 combinando com RoseArmorModel.java."""
import math, random
from pathlib import Path
from PIL import Image, ImageDraw

ROOT = Path(__file__).resolve().parent.parent
ASSETS = ROOT / "src/main/resources/assets/jadetransmutavel"
random.seed(7)

WHITE=(238,242,240,255); WHITE2=(198,212,210,255); SHADE=(150,168,170,255)
RED=(178,18,52,255); RED_D=(110,8,38,255); PINK=(255,70,120,255)
DARK=(22,24,34,255); DARK2=(38,40,54,255); BURG=(96,16,44,255); BURG2=(140,24,62,255)
LEAF=(34,110,66,255); LEAF2=(74,170,96,255); JADE=(64,230,205,255); JADE_D=(16,140,130,255)
BLACK=(14,14,20,255)

def grad(d,x,y,w,h,top,bottom):
    for i in range(h):
        t=i/max(1,h-1)
        c=tuple(int(top[j]+(bottom[j]-top[j])*t) for j in range(3))+(255,)
        d.line([(x,y+i),(x+w,y+i)],fill=c)

def plate(d,x,y,base,edge):
    grad(d,x,y,64,32,base,edge)
    d.rectangle([x,y,x+63,y+31],outline=(40,44,52,255),width=2)
    d.line([(x+3,y+4),(x+60,y+4)],fill=(255,255,255,160),width=2)
    d.line([(x+6,y+26),(x+30,y+10),(x+44,y+22)],fill=(120,140,142,255),width=2)
    # rachadura de jade
    pts=[(x+12,y+6),(x+20,y+13),(x+17,y+20),(x+26,y+27)]
    d.line(pts,fill=JADE,width=2)
    d.line([(x+20,y+13),(x+30,y+16)],fill=JADE_D,width=2)
    for _ in range(26):
        px,py=x+random.randrange(64),y+random.randrange(32)
        d.point((px,py),fill=(255,255,255,70))

def rose(d,cx,cy,r):
    for k in range(5,0,-1):
        rr=r*k/5
        col=[RED_D,RED,(205,28,66,255),PINK,(255,120,160,255)][5-k]
        for a in range(0,360,24):
            ang=math.radians(a+k*17)
            px,py=cx+math.cos(ang)*rr*0.55,cy+math.sin(ang)*rr*0.55
            d.ellipse([px-rr*0.52,py-rr*0.52,px+rr*0.52,py+rr*0.52],fill=col)
    d.ellipse([cx-r*0.30,cy-r*0.30,cx+r*0.30,cy+r*0.30],fill=(90,6,32,255))
    d.arc([cx-r*0.34,cy-r*0.34,cx+r*0.34,cy+r*0.34],20,300,fill=PINK,width=max(2,r//7))
    d.arc([cx-r*0.18,cy-r*0.18,cx+r*0.18,cy+r*0.18],120,430,fill=(255,170,200,255),width=max(2,r//8))

def leaf(d,cx,cy,r,ang):
    pts=[]
    for t in [i/12 for i in range(13)]:
        w=math.sin(t*math.pi)*r*0.45
        pts.append((cx+math.cos(ang)*(t-0.5)*2*r-math.sin(ang)*w,
                    cy+math.sin(ang)*(t-0.5)*2*r+math.cos(ang)*w))
    for t in [i/12 for i in range(12,-1,-1)]:
        w=math.sin(t*math.pi)*r*0.45
        pts.append((cx+math.cos(ang)*(t-0.5)*2*r+math.sin(ang)*w,
                    cy+math.sin(ang)*(t-0.5)*2*r-math.cos(ang)*w))
    d.polygon(pts,fill=LEAF)
    d.line([(cx-math.cos(ang)*r,cy-math.sin(ang)*r),(cx+math.cos(ang)*r,cy+math.sin(ang)*r)],fill=LEAF2,width=2)

def atlas():
    im=Image.new('RGBA',(256,256),(0,0,0,0)); d=ImageDraw.Draw(im)
    plate(d,0,0,WHITE,WHITE2)                       # WHITE
    plate(d,64,0,WHITE2,SHADE)                      # WHITE_SHADE
    grad(d,128,0,64,32,(215,34,74,255),RED_D)       # RED
    d.rectangle([128,0,191,31],outline=(60,4,24,255),width=2)
    d.line([(131,5),(188,5)],fill=PINK,width=2)
    grad(d,192,0,64,32,DARK2,DARK)                  # DARK
    for i in range(0,64,8): d.line([(192+i,0),(192+i,32)],fill=(52,56,74,255),width=1)
    grad(d,0,32,64,32,BURG2,BURG)                   # BURGUNDY
    for i in range(0,64,7): d.line([(i,32),(i-6,64)],fill=(70,10,34,255),width=2)
    grad(d,64,32,64,32,(70,14,34,255),(40,6,22,255))# ROSE bg
    rose(d,96,48,15); rose(d,74,40,7); rose(d,118,58,8)
    grad(d,128,32,64,32,(16,52,34,255),(10,34,24,255)) # LEAF
    for cx,cy,a in [(146,44,0.6),(168,54,-0.5),(182,42,0.9),(156,60,0.2)]:
        leaf(d,cx,cy,11,a)
    d.line([(130,62),(152,46),(172,52),(190,36)],fill=(24,80,48,255),width=3)
    grad(d,192,32,64,32,(120,255,238,255),JADE_D)   # JADE
    d.polygon([(224,36),(240,48),(224,60),(208,48)],fill=(190,255,248,255))
    d.polygon([(224,42),(233,48),(224,54),(215,48)],fill=JADE)
    grad(d,0,64,64,32,(34,34,46,255),BLACK)         # BLACK
    d.line([(3,68),(60,68)],fill=(90,96,116,255),width=2)
    grad(d,64,64,64,32,(120,16,48,255),(66,6,30,255)) # ROSE_DARK
    rose(d,96,80,13)
    return im

def icon(piece):
    im=Image.new('RGBA',(128,128),(0,0,0,0)); d=ImageDraw.Draw(im)
    if piece=='helmet':  # tiara de espinhos
        for s in (-1,1):
            bx=64+s*30
            d.polygon([(bx-9,92),(bx+s*16,26),(bx+s*26,8),(bx+s*8,60),(bx+9,92)],fill=BLACK)
            d.line([(bx,90),(bx+s*20,18)],fill=RED,width=5)
            d.polygon([(bx+s*4,66),(bx+s*34,40),(bx+s*38,34),(bx+s*12,58)],fill=BLACK)
            d.polygon([(bx-s*14,88),(bx-s*8,34),(bx-s*2,20),(bx-s*2,88)],fill=BLACK)
            d.line([(bx-s*8,86),(bx-s*4,28)],fill=RED,width=4)
        d.polygon([(22,92),(106,92),(102,106),(26,106)],fill=BLACK)
        d.rectangle([24,102,104,108],fill=RED)
        d.polygon([(56,106),(72,106),(64,124)],fill=BLACK)
        d.polygon([(64,84),(74,94),(64,104),(54,94)],fill=JADE)
        rose(d,30,92,14); rose(d,98,92,14); leaf(d,44,104,10,0.7); leaf(d,84,104,10,-0.7)
    elif piece=='chestplate':
        d.polygon([(18,30),(44,16),(84,16),(110,30),(104,58),(92,52),(92,104),(36,104),(36,52),(24,58)],fill=DARK)
        d.polygon([(36,104),(36,30),(52,20),(76,20),(92,30),(92,104)],fill=WHITE,outline=(40,44,52,255))
        d.polygon([(36,34),(92,34),(92,44),(36,44)],fill=RED)
        d.polygon([(64,48),(76,62),(64,78),(52,62)],fill=JADE,outline=JADE_D)
        d.line([(40,86),(88,104)],fill=WHITE2,width=7); d.line([(88,86),(40,104)],fill=WHITE2,width=7)
        for cx in (24,104):
            d.ellipse([cx-17,12,cx+17,46],fill=WHITE,outline=RED,width=4)
        rose(d,104,26,16); rose(d,24,30,12); leaf(d,96,52,11,-0.7); leaf(d,32,54,11,0.7)
    elif piece=='leggings':
        d.rectangle([30,14,98,34],fill=BURG)
        d.polygon([(32,34),(62,34),(60,104),(38,104)],fill=WHITE,outline=(40,44,52,255))
        d.polygon([(66,34),(96,34),(90,104),(68,104)],fill=WHITE2,outline=(40,44,52,255))
        d.rectangle([34,66,94,76],fill=RED)
        d.polygon([(52,34),(76,34),(70,92),(58,92)],fill=BURG)
        rose(d,34,44,13); rose(d,94,48,11); rose(d,64,24,10)
        leaf(d,28,66,11,0.9); leaf(d,100,70,11,-0.9)
    else: # boots
        for x in (26,72):
            d.polygon([(x,18),(x+30,18),(x+30,88),(x+40,104),(x+40,114),(x,114)],fill=WHITE,outline=(40,44,52,255))
            d.rectangle([x,80,x+30,92],fill=RED)
            d.polygon([(x,98),(x+40,98),(x+40,114),(x,114)],fill=BLACK)
            rose(d,x+15,42,11)
        leaf(d,20,70,11,0.8); leaf(d,108,70,11,-0.8)
    return im


# ---- modelos 3D dos itens (JSON com elements) ----
import json
REG={'white':(0,0),'shade':(4,0),'red':(8,0),'dark':(12,0),'burg':(0,2),
     'rose':(4,2),'leaf':(8,2),'jade':(12,2),'black':(0,4),'rosed':(4,4)}
def el(frm,to,reg):
    u,v=REG[reg]
    face={'uv':[u,v,u+4,v+2],'texture':'#atlas'}
    return {'from':frm,'to':to,'faces':{k:dict(face) for k in
            ['north','south','east','west','up','down']}}
def item_model(elements,piece='chestplate'):
    panel={'from':[0.6,0.6,7.7],'to':[15.4,15.4,8.15],'faces':{
        'north':{'uv':[0,0,16,16],'texture':'#icon'},
        'south':{'uv':[16,0,0,16],'texture':'#icon'},
        'east':{'uv':[8,0,12,2],'texture':'#atlas'},
        'west':{'uv':[8,0,12,2],'texture':'#atlas'},
        'up':{'uv':[8,0,12,2],'texture':'#atlas'},
        'down':{'uv':[8,0,12,2],'texture':'#atlas'}}}
    return {'textures':{'atlas':'jadetransmutavel:models/armor/basic_rose_layer_1',
                        'icon':f'jadetransmutavel:item/basic_rose_{piece}',
                        'particle':'#atlas'},
            'elements':[panel]+elements,
            'display':{
                'gui':{'rotation':[0,0,0],'translation':[0,0,0],'scale':[1,1,1]},
                'ground':{'translation':[0,3,0],'scale':[0.6,0.6,0.6]},
                'fixed':{'rotation':[0,180,0],'scale':[0.9,0.9,0.9]},
                'thirdperson_righthand':{'rotation':[0,0,0],'translation':[0,3,1],'scale':[0.7,0.7,0.7]},
                'firstperson_righthand':{'rotation':[0,-90,25],'translation':[1.13,3.2,1.13],'scale':[0.68,0.68,0.68]}}}
def write_item_models():
    models=ASSETS/'models/item'; models.mkdir(parents=True,exist_ok=True)
    helmet=[el([2.6,5.2,6.4],[13.4,7.2,9.6],'black'),el([2.6,4.6,6.2],[13.4,5.4,7.2],'red'),
            el([3.2,7,7],[4.8,13.5,8.6],'black'),el([11.2,7,7],[12.8,13.5,8.6],'black'),
            el([2.2,12.8,7.2],[3.6,16,8.4],'red'),el([12.4,12.8,7.2],[13.8,16,8.4],'red'),
            el([5.4,7,7.2],[6.6,11.6,8.4],'black'),el([9.4,7,7.2],[10.6,11.6,8.4],'black'),
            el([1.2,9.6,7.2],[3.2,12.6,8.4],'black'),el([12.8,9.6,7.2],[14.8,12.6,8.4],'black'),
            el([7.2,2.6,6.6],[8.8,5.4,7.6],'black'),el([7.4,4.8,6.2],[8.6,6.2,7],'jade'),
            el([1.6,5.8,5.8],[4.6,8.8,8.8],'rose'),el([11.4,5.8,5.8],[14.4,8.8,8.8],'rose')]
    chest=[el([4,2,5],[12,13,11],'white'),el([4,11.8,4.7],[12,13.2,11.3],'red'),
           el([7.2,7,4.2],[8.8,9.4,5],'jade'),el([4,2,4.7],[12,3.4,11.3],'shade'),
           el([0.4,10,3.6],[4.4,14.4,12.4],'white'),el([11.6,10,3.6],[15.6,14.4,12.4],'white'),
           el([0.2,9,3.4],[4.6,10.2,12.6],'red'),el([11.4,9,3.4],[15.8,10.2,12.6],'red'),
           el([12,12.4,3],[15.6,16,6.6],'rose'),el([0.6,12.2,3.2],[3.8,15.4,6.4],'rosed'),
           el([5,0.4,6],[11,2.2,10],'burg')]
    legs=[el([3,11,5],[13,14.6,11],'burg'),el([3.4,2,5.4],[7.6,11.4,10.6],'white'),
          el([8.4,2,5.4],[12.6,11.4,10.6],'shade'),el([6.8,3,4.6],[9.2,11,6],'burg'),
          el([3.2,6.4,5.2],[12.8,7.8,10.8],'red'),
          el([1.6,10,4],[4.6,13,7],'rose'),el([11.4,10,4],[14.4,13,7],'rose')]
    boots=[]
    for x in (2.2,9.4):
        boots+=[el([x,3.4,5.4],[x+4.4,13,10.6],'white'),el([x-0.2,3.2,5.2],[x+4.6,4.6,10.8],'red'),
                el([x,0.6,3.4],[x+4.4,3.6,10.6],'black'),el([x+0.8,8.6,4.4],[x+3.6,11.4,6],'rose')]
    for name,els in [('helmet',helmet),('chestplate',chest),('leggings',legs),('boots',boots)]:
        (models/f'basic_rose_{name}.json').write_text(
            json.dumps(item_model(els,name),indent=2),encoding='utf-8')

if __name__=='__main__':
    a=atlas()
    armor=ASSETS/'textures/models/armor'; armor.mkdir(parents=True,exist_ok=True)
    a.save(armor/'basic_rose_layer_1.png'); a.save(armor/'basic_rose_layer_2.png')
    items=ASSETS/'textures/item'; items.mkdir(parents=True,exist_ok=True)
    for piece in ['helmet','chestplate','leggings','boots']:
        icon(piece).save(items/f'basic_rose_{piece}.png')
    for piece in ['helmet','chestplate','leggings','boots']:
        mc=items/f'basic_rose_{piece}.png.mcmeta'
        if mc.exists(): mc.unlink()
    write_item_models()
    print('rose armor atlas + icons + 3d item models written')
