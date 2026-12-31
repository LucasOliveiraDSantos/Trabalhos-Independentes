#!/usr/bin/env python3
"""Jade corrompida, rosa de sangue engarrafada, árvore/flores da lua."""
import json, math, random
from pathlib import Path
from PIL import Image, ImageDraw
ROOT=Path(__file__).resolve().parent.parent
A=ROOT/'src/main/resources/assets/jadetransmutavel'
D=ROOT/'src/main/resources/data/jadetransmutavel'
random.seed(5)

def crystal(d,cx,cy,w,h):
    d.polygon([(cx,cy-h//2),(cx+w//2,cy-h//6),(cx+w//3,cy+h//2),(cx-w//3,cy+h//2),(cx-w//2,cy-h//6)],
              fill=(196,80,240,255),outline=(70,10,110,255))
    d.polygon([(cx,cy-h//2),(cx+w//4,cy),(cx,cy+h//2),(cx-w//4,cy)],fill=(235,150,255,255))
    d.polygon([(cx-w//3,cy+h//2),(cx,cy+h//6),(cx+w//3,cy+h//2)],fill=(150,30,200,255))
    # simbionte vivo enrolado
    pts=[]
    for i in range(41):
        t=i/40; a=t*math.tau*2.2
        pts.append((cx+math.cos(a)*w*0.42, cy-h//2+t*h))
    d.line(pts,fill=(18,10,26,255),width=max(3,w//9))
    d.line([(x,y-2) for x,y in pts],fill=(90,40,130,255),width=2)
    for t in (0.25,0.55,0.8):
        x,y=cx+math.cos(t*math.tau*2.2)*w*0.42,cy-h//2+t*h
        d.ellipse([x-5,y-5,x+5,y+5],fill=(255,120,220,255))
    d.arc([cx-9,cy-h//2-16,cx+9,cy-h//2+2],0,180,fill=(18,10,26,255),width=4)

def rose(d,cx,cy,r,dark=False):
    base=(30,4,18,255) if dark else (120,8,34,255)
    for k in range(6):
        a=k/6*math.tau
        d.ellipse([cx+math.cos(a)*r*.55-r*.6,cy+math.sin(a)*r*.55-r*.6,
                   cx+math.cos(a)*r*.55+r*.6,cy+math.sin(a)*r*.55+r*.6],fill=base)
    d.ellipse([cx-r*.55,cy-r*.55,cx+r*.55,cy+r*.55],fill=(190,16,54,255))
    d.arc([cx-r*.35,cy-r*.35,cx+r*.35,cy+r*.35],20,320,fill=(255,70,120,255),width=4)
    d.ellipse([cx-r*.16,cy-r*.16,cx+r*.16,cy+r*.16],fill=(255,40,90,255))

def flask(d,cx,cy,w,h,content):
    d.rounded_rectangle([cx-w//2,cy-h//2+14,cx+w//2,cy+h//2],radius=16,
                        fill=(200,230,245,70),outline=(220,240,250,255),width=4)
    d.rectangle([cx-11,cy-h//2,cx+11,cy-h//2+18],fill=(200,230,245,90),outline=(220,240,250,255),width=3)
    d.rectangle([cx-13,cy-h//2-7,cx+13,cy-h//2+3],fill=(70,40,30,255))
    content(d,cx,cy+12)
    d.line([(cx-w//2+9,cy-h//2+26),(cx-w//2+9,cy+h//2-16)],fill=(255,255,255,200),width=5)

def item_tex(name,draw):
    im=Image.new('RGBA',(128,128),(0,0,0,0)); draw(ImageDraw.Draw(im))
    p=A/f'textures/item/{name}.png'; p.parent.mkdir(parents=True,exist_ok=True)
    im.save(p,optimize=True)
    mc=p.with_suffix('.png.mcmeta')
    if mc.exists(): mc.unlink()
    model={'parent':'minecraft:item/generated','textures':{'layer0':f'jadetransmutavel:item/{name}'}}
    (A/f'models/item/{name}.json').write_text(json.dumps(model,indent=2))

def block_tex(name,draw,size=128):
    im=Image.new('RGBA',(size,size),(0,0,0,0)); draw(ImageDraw.Draw(im))
    p=A/f'textures/block/{name}.png'; p.parent.mkdir(parents=True,exist_ok=True)
    im.save(p,optimize=True)

def main():
    item_tex('green_jade',lambda d: crystal(d,64,68,58,104))
    item_tex('moon_sap',lambda d: flask(d,64,66,74,112,lambda dd,x,y: rose(dd,x,y-4,30,True)))
    item_tex('bottled_blood_rose',lambda d: flask(d,64,66,74,112,lambda dd,x,y: rose(dd,x,y-4,30,True)))
    def moon_flower_bottle(d):
        def c(dd,x,y):
            dd.line([(x,y+34),(x,y-8)],fill=(90,200,255,255),width=5)
            for k in range(6):
                a=k/6*math.tau
                dd.ellipse([x+math.cos(a)*17-13,y-22+math.sin(a)*17-13,
                            x+math.cos(a)*17+13,y-22+math.sin(a)*17+13],fill=(170,225,255,255))
            dd.ellipse([x-10,y-32,x+10,y-12],fill=(255,250,210,255))
        flask(d,64,66,74,112,c)
    item_tex('bottled_moon_flower',moon_flower_bottle)

    def ore(d):
        d.rectangle([0,0,127,127],fill=(52,54,62,255))
        for _ in range(260):
            x,y=random.randrange(128),random.randrange(128)
            d.rectangle([x,y,x+5,y+3],fill=random.choice([(38,40,48,255),(70,72,82,255),(90,92,104,255)]))
        crystal(d,40,44,34,58); crystal(d,90,88,28,48); crystal(d,94,34,20,34)
    block_tex('green_jade_ore',ore)
    def log(d):
        # estilo vanilla: casca em faixas verticais 16x16
        im=Image.new('RGBA',(16,16)); px=im.load()
        cols=[(150,205,235,255),(120,185,225,255),(175,225,245,255),(95,165,215,255)]
        for x in range(16):
            base=cols[x%4]
            for y in range(16):
                px[x,y]=base if (x*7+y*3)%11 else (210,245,255,255)
        im.resize((128,128),Image.NEAREST).save(A/'textures/block/moon_log.png',optimize=True)
    log(None)
    def log_top(d):
        im=Image.new('RGBA',(16,16)); px=im.load()
        for x in range(16):
            for y in range(16):
                r=max(abs(x-7.5),abs(y-7.5))
                px[x,y]=(120,185,225,255) if int(r)%2 else (205,240,252,255)
                if r>7: px[x,y]=(95,165,215,255)
        im.resize((128,128),Image.NEAREST).save(A/'textures/block/moon_log_top.png',optimize=True)
    log_top(None)
    def leaves(d):
        im=Image.new('RGBA',(16,16)); px=im.load()
        cols=[(165,220,245,255),(135,205,240,255),(195,238,252,255),(110,190,232,255)]
        for x in range(16):
            for y in range(16):
                px[x,y]=cols[(x*5+y*9)%4] if (x+y)%7 else (235,252,255,255)
        im.resize((128,128),Image.NEAREST).save(A/'textures/block/moon_leaves.png',optimize=True)
    leaves(None)
    def flower(d,blood=False):
        d.line([(64,128),(64,58)],fill=(30,8,20,255) if blood else (70,180,235,255),width=6)
        for s in (-1,1):
            d.polygon([(64,96),(64+s*34,78),(64+s*10,104)],fill=(40,10,26,255) if blood else (140,220,250,255))
        if blood: rose(d,64,42,36,True)
        else:
            for k in range(6):
                a=k/6*math.tau
                d.ellipse([64+math.cos(a)*24-19,42+math.sin(a)*24-19,
                           64+math.cos(a)*24+19,42+math.sin(a)*24+19],fill=(175,228,255,255))
            d.ellipse([50,28,78,56],fill=(255,250,210,255))
    block_tex('moon_flower',lambda d: flower(d,False))
    block_tex('blood_flower',lambda d: flower(d,True))

    # blockstates/modelos das flores (cross) e loot vazio: só frasco colhe
    for name in ('moon_flower','blood_flower'):
        (A/f'blockstates/{name}.json').write_text(json.dumps(
            {'variants':{'':{'model':f'jadetransmutavel:block/{name}'}}},indent=2))
        (A/f'models/block/{name}.json').write_text(json.dumps(
            {'parent':'minecraft:block/cross','render_type':'minecraft:cutout','textures':{'cross':f'jadetransmutavel:block/{name}'}},indent=2))
        (A/f'models/item/{name}.json').write_text(json.dumps(
            {'parent':'minecraft:item/generated','textures':{'layer0':f'jadetransmutavel:block/{name}'}},indent=2))
        loot=D/f'loot_table/blocks/{name}.json'; loot.parent.mkdir(parents=True,exist_ok=True)
        loot.write_text(json.dumps({'type':'minecraft:block','pools':[]},indent=2))
    animated_3d_items()
    print('corrupted items + moon tree/flower textures written')

UV={'crystal':[0,0,4,4],'sym':[4,0,8,4],'rose':[8,0,12,4],'dark':[12,0,16,4],
    'glass':[0,4,4,8],'blue':[4,4,8,8],'white':[8,4,12,8],'cork':[12,4,16,8]}
def atlas_tex(name):
    frames=[]
    for f in range(8):
        im=Image.new('RGBA',(64,64),(0,0,0,0)); d=ImageDraw.Draw(im)
        cols=[(196,80,240,255),(20,12,28,255),(200,20,60,255),(35,6,20,255),
              (205,235,250,110),(120,210,255,255),(245,252,255,255),(90,55,35,255)]
        for i,c in enumerate(cols):
            x,y=(i%4)*16,(i//4)*16
            glow=1+0.25*math.sin(f/8*math.tau)
            cc=tuple(min(255,int(v*glow)) for v in c[:3])+(c[3],)
            d.rectangle([x,y,x+15,y+15],fill=cc)
            d.rectangle([x,y,x+15,y+3],fill=(255,255,255,90))
        frames.append(im)
    strip=Image.new('RGBA',(64,64*8))
    for i,fr in enumerate(frames): strip.paste(fr,(0,i*64))
    p=A/f'textures/item/{name}_atlas.png'; strip.save(p,optimize=True)
    (A/f'textures/item/{name}_atlas.png.mcmeta').write_text(json.dumps(
        {'animation':{'frametime':3,'interpolate':True}},indent=2))
def el3(frm,to,mat,rot=None):
    e={'from':frm,'to':to,'faces':{f:{'uv':UV[mat],'texture':'#atlas'}
        for f in ['north','south','east','west','up','down']}}
    if rot: e['rotation']=rot
    return e
def model3(name,elements):
    atlas_tex(name)
    m={'textures':{'atlas':f'jadetransmutavel:item/{name}_atlas','particle':'#atlas'},
       'elements':elements,
       'display':{'gui':{'rotation':[18,32,0],'scale':[0.92,0.92,0.92]},
        'ground':{'translation':[0,3,0],'scale':[0.55,0.55,0.55]},
        'fixed':{'rotation':[0,180,0],'scale':[0.9,0.9,0.9]},
        'thirdperson_righthand':{'rotation':[0,-90,45],'translation':[0,3,1],'scale':[0.85,0.85,0.85]},
        'thirdperson_lefthand':{'rotation':[0,90,-45],'translation':[0,3,1],'scale':[0.85,0.85,0.85]},
        'firstperson_righthand':{'rotation':[0,-90,25],'translation':[1.13,3.2,1.13],'scale':[0.68,0.68,0.68]},
        'firstperson_lefthand':{'rotation':[0,90,-25],'translation':[1.13,3.2,1.13],'scale':[0.68,0.68,0.68]}}}
    (A/f'models/item/{name}.json').write_text(json.dumps(m,indent=2))
def flask3(content):
    els=[el3([4,1,4],[12,11,12],'glass'),el3([6.4,11,6.4],[9.6,14,9.6],'glass'),
         el3([6.1,14,6.1],[9.9,15.4,9.9],'cork')]
    return els+content
def animated_3d_items():
    jade=[el3([5.6,1.5,5.6],[10.4,11.5,10.4],'crystal'),
          el3([6.6,11.5,6.6],[9.4,15,9.4],'crystal'),
          el3([4.2,3,7.4],[11.8,4.6,8.6],'sym',{'origin':[8,3.8,8],'axis':'z','angle':22.5}),
          el3([4.2,6.4,7.4],[11.8,8,8.6],'sym',{'origin':[8,7.2,8],'axis':'z','angle':-22.5}),
          el3([4.6,9.6,7.4],[11.4,11,8.6],'sym',{'origin':[8,10.3,8],'axis':'z','angle':22.5}),
          el3([7,5,4.6],[9,7,6],'rose'),el3([7,12,9.8],[9,14,11.6],'rose')]
    model3('green_jade',jade)
    rose=[el3([5,4,5],[11,10,11],'dark'),el3([6,5,4.2],[10,9,5.4],'rose'),
          el3([7.4,1.2,7.4],[8.6,4.4,8.6],'sym')]
    model3('moon_sap',flask3(rose)); model3('bottled_blood_rose',flask3(rose))
    flower=[el3([7.6,1.2,7.6],[8.4,6.4,8.4],'blue'),
            el3([5,6,5],[11,8,11],'blue'),el3([6,8,6],[10,10.4,10],'white'),
            el3([7,10.4,7],[9,12,9],'white')]
    model3('bottled_moon_flower',flask3(flower))
    # bloco do frasco decorativo + sapling
    (A/'blockstates/bottled_moon_flower.json').write_text(json.dumps(
        {'variants':{'':{'model':'jadetransmutavel:block/bottled_moon_flower'}}},indent=2))
    bm={'textures':{'atlas':'jadetransmutavel:item/bottled_moon_flower_atlas','particle':'#atlas'},
        'elements':flask3(flower)}
    (A/'models/block/bottled_moon_flower.json').write_text(json.dumps(bm,indent=2))
    # muda 3D: tronquinho retorcido + copa de esferas azuis + gotas
    sap=[el3([7.2,0,7.2],[8.8,6,8.8],'blue'),
         el3([6.4,5,6.4],[9.6,8,9.6],'blue'),
         el3([3.4,8,3.4],[12.6,12.4,12.6],'blue'),
         el3([4.6,11.6,4.6],[11.4,15,11.4],'white'),
         el3([6.2,14.2,6.2],[9.8,16,9.8],'white'),
         el3([2.6,6.4,7.4],[3.6,8.2,8.6],'white'),
         el3([12.4,6.8,7.4],[13.4,8.6,8.6],'white'),
         el3([7.4,5.6,12.4],[8.6,7.4,13.4],'white')]
    atlas_tex('moon_sapling')
    sm={'textures':{'atlas':'jadetransmutavel:item/moon_sapling_atlas','particle':'#atlas'},
        'elements':sap}
    (A/'blockstates/moon_sapling.json').write_text(json.dumps(
        {'variants':{'':{'model':'jadetransmutavel:block/moon_sapling'}}},indent=2))
    (A/'models/block/moon_sapling.json').write_text(json.dumps(sm,indent=2))
    model3('moon_sapling',sap)
    loot=D/'loot_table/blocks/bottled_moon_flower.json'
    loot.write_text(json.dumps({'type':'minecraft:block','pools':[{'rolls':1,'entries':[
        {'type':'minecraft:item','name':'jadetransmutavel:bottled_moon_flower'}],
        'conditions':[{'condition':'minecraft:survives_explosion'}]}]},indent=2))
    loot=D/'loot_table/blocks/moon_sapling.json'
    loot.write_text(json.dumps({'type':'minecraft:block','pools':[{'rolls':1,'entries':[
        {'type':'minecraft:item','name':'jadetransmutavel:moon_sapling'}],
        'conditions':[{'condition':'minecraft:survives_explosion'}]}]},indent=2))

if __name__=='__main__': main()
