#!/usr/bin/env python3
"""Flor da Lua totalmente 3D: rosa de cristal azul/branca da referência."""
import json, math, random
from pathlib import Path
from PIL import Image, ImageDraw
ROOT=Path(__file__).resolve().parent.parent
A=ROOT/'src/main/resources/assets/jadetransmutavel'
random.seed(9)
# regiões do atlas 128x128 (uv em escala 0-16)
REG={'petal':(0,0),'petal_light':(32,0),'petal_deep':(64,0),'core':(96,0),
     'stem':(0,32),'leaf':(32,32),'thorn':(64,32),'spark':(96,32)}
BASE={'petal':(150,205,250),'petal_light':(235,250,255),'petal_deep':(80,150,235),
      'core':(255,255,255),'stem':(45,55,110),'leaf':(35,50,105),
      'thorn':(25,30,70),'spark':(190,235,255)}
def uv(name):
    x,y=REG[name]; return [x/8,y/8,(x+32)/8,(y+32)/8]
def atlas():
    frames=[]
    for f in range(8):
        im=Image.new('RGBA',(128,128),(0,0,0,255)); d=ImageDraw.Draw(im)
        glow=1+0.18*math.sin(f/8*math.tau)
        for name,(ox,oy) in REG.items():
            base=tuple(min(255,int(v*glow)) for v in BASE[name])
            for yy in range(32):
                f2=1-yy/32*0.35
                d.line([(ox,oy+yy),(ox+31,oy+yy)],
                       fill=tuple(int(v*f2) for v in base)+(255,))
            # facetas de cristal
            for _ in range(14):
                x,y=ox+random.randrange(28),oy+random.randrange(28)
                d.polygon([(x,y),(x+random.randrange(3,9),y+2),(x+2,y+random.randrange(3,9))],
                          fill=(255,255,255,70))
            for _ in range(10):
                d.point((ox+random.randrange(32),oy+random.randrange(32)),
                        fill=(255,255,255,255))
            if name in ('petal','petal_light','petal_deep'):
                d.line([(ox+16,oy),(ox+16,oy+31)],fill=(255,255,255,160),width=2)
                for i in range(4):
                    d.line([(ox+16,oy+6+i*7),(ox+4,oy+12+i*7)],fill=(255,255,255,90))
                    d.line([(ox+16,oy+6+i*7),(ox+28,oy+12+i*7)],fill=(255,255,255,90))
            if name=='leaf':
                d.line([(ox,oy+16),(ox+31,oy+16)],fill=(150,210,255,200),width=2)
        frames.append(im)
    strip=Image.new('RGBA',(128,128*8))
    for i,fr in enumerate(frames): strip.paste(fr,(0,i*128))
    p=A/'textures/block/moon_flower_atlas.png'; p.parent.mkdir(parents=True,exist_ok=True)
    strip.save(p,optimize=True)
    (A/'textures/block/moon_flower_atlas.png.mcmeta').write_text(json.dumps(
        {'animation':{'frametime':3,'interpolate':True}},indent=2))
def el(frm,to,mat,rot=None):
    e={'from':frm,'to':to,'faces':{f:{'uv':uv(mat),'texture':'#atlas'}
        for f in ['north','south','east','west','up','down']}}
    if rot: e['rotation']=rot
    return e
def petal(cx,cy,cz,angle,radius,length,width,mat,tilt):
    # caixa tangencial ao círculo (sem rotação fora do limite do jogo)
    x=cx+math.cos(angle)*radius; z=cz+math.sin(angle)*radius
    if abs(math.cos(angle))>abs(math.sin(angle)):
        return el([x-0.35,cy,z-width/2],[x+0.35,cy+length,z+width/2],mat)
    return el([x-width/2,cy,z-0.35],[x+width/2,cy+length,z+0.35],mat)
def flower_elements():
    els=[]
    # caule com espinhos
    els.append(el([7.55,0,7.55],[8.45,8.6,8.45],'stem'))
    for i,y in enumerate((1.6,3.4,5.2,7.0)):
        s=1 if i%2==0 else -1
        els.append(el([8+s*0.4,y,7.8],[8+s*1.7,y+0.55,8.2],'thorn',
                      {'origin':[8,y,8],'axis':'z','angle':s*22.5}))
    # folhas escuras azuladas
    for s,y in ((-1,2.6),(1,4.6)):
        els.append(el([8+s*0.4- (4.6 if s<0 else 0),y,7.55],
                      [8+s*0.4+(0 if s<0 else 4.6),y+0.45,8.45],'leaf',
                      {'origin':[8,y,8],'axis':'z','angle':s*-22.5}))
        els.append(el([8+s*3.4-(2.2 if s<0 else 0),y+0.9,7.7],
                      [8+s*3.4+(0 if s<0 else 2.2),y+1.25,8.3],'leaf',
                      {'origin':[8,y,8],'axis':'z','angle':s*-22.5}))
    # botão lateral
    els.append(el([9.6,1.8,7.5],[11.0,3.4,8.5],'petal_deep'))
    els.append(el([8.4,1.4,7.8],[9.8,2.0,8.2],'stem'))
    # sépalas sob a rosa
    for k in range(6):
        a=k/6*math.tau
        els.append(petal(8,8.2,8,a,2.2,1.8,2.0,'leaf',0))
    # camadas de pétalas de cristal
    layers=[(8,2.9,8.6,3.6,3.4,'petal'),(7,2.2,9.4,3.2,3.0,'petal_light'),
            (6,1.5,10.2,2.8,2.5,'petal'),(5,0.9,11.0,2.3,2.0,'petal_light')]
    for count,radius,y,length,width,mat in layers:
        for k in range(count):
            a=k/count*math.tau+radius
            els.append(petal(8,y,8,a,radius,length,width,mat,0))
            # ponta da pétala dobrando pra fora
            x=8+math.cos(a)*(radius+0.9); z=8+math.sin(a)*(radius+0.9)
            if abs(math.cos(a))>abs(math.sin(a)):
                els.append(el([x-0.3,y+length-0.4,z-width*0.32],
                              [x+0.3,y+length+0.9,z+width*0.32],'petal_light'))
            else:
                els.append(el([x-width*0.32,y+length-0.4,z-0.3],
                              [x+width*0.32,y+length+0.9,z+0.3],'petal_light'))
    # miolo em espiral
    els.append(el([6.9,11.6,6.9],[9.1,13.8,9.1],'core'))
    els.append(el([7.4,13.4,7.4],[8.6,14.8,8.6],'petal_light'))
    els.append(el([7.75,14.6,7.75],[8.25,15.6,8.25],'spark'))
    # faíscas flutuando
    for x,y,z in ((3.5,12.5,8),(12.5,13.5,8),(8,15,3.5),(8,11,12.5),(4.5,9.5,12)):
        els.append(el([x-0.28,y-0.28,z-0.28],[x+0.28,y+0.28,z+0.28],'spark'))
    return els
def poppy_texture():
    frames=[]
    for f in range(8):
        im=Image.new('RGBA',(128,128),(0,0,0,0)); d=ImageDraw.Draw(im)
        glow=1+0.15*math.sin(f/8*math.tau)
        def C(c): return tuple(min(255,int(v*glow)) for v in c)+(255,)
        # caule e folhas escuras
        d.line([(64,128),(64,58)],fill=C((45,55,110)),width=6)
        for s,y in ((-1,96),(1,82)):
            d.polygon([(64,y),(64+s*36,y-16),(64+s*12,y+8)],fill=C((35,50,105)))
            d.line([(64,y),(64+s*34,y-14)],fill=C((150,210,255)),width=2)
        for i,y in enumerate((112,96,80,66)):
            s=1 if i%2 else -1
            d.polygon([(64,y),(64+s*11,y-7),(64,y+5)],fill=C((25,30,70)))
        # rosa de cristal em camadas
        for count,r,rad,mat in [(8,30,20,(120,185,245)),(7,22,17,(170,220,252)),
                                (6,15,14,(205,240,255)),(5,9,10,(240,252,255))]:
            for k in range(count):
                a=k/count*math.tau+r
                x,y=64+math.cos(a)*r,42+math.sin(a)*r*0.82
                d.ellipse([x-rad,y-rad*0.8,x+rad,y+rad*0.8],fill=C(mat),
                          outline=C((255,255,255)),width=2)
                d.line([(x,y),(64,42)],fill=(255,255,255,110),width=2)
        d.ellipse([52,30,76,54],fill=C((255,255,255)))
        d.arc([56,34,72,50],20,330,fill=C((140,205,250)),width=4)
        d.ellipse([60,38,68,46],fill=C((255,255,255)))
        for x,y in ((18,20),(110,26),(24,66),(106,62),(64,8)):
            d.polygon([(x,y-7),(x+3,y),(x,y+7),(x-3,y)],fill=C((220,245,255)))
        frames.append(im)
    strip=Image.new('RGBA',(128,128*8))
    for i,fr in enumerate(frames): strip.paste(fr,(0,i*128))
    p=A/'textures/block/moon_flower.png'; strip.save(p,optimize=True)
    (A/'textures/block/moon_flower.png.mcmeta').write_text(json.dumps(
        {'animation':{'frametime':3,'interpolate':True}},indent=2))
def blood_texture():
    frames=[]
    for f in range(8):
        im=Image.new('RGBA',(128,128),(0,0,0,0)); d=ImageDraw.Draw(im)
        glow=1+0.15*math.sin(f/8*math.tau)
        def C(c): return tuple(min(255,int(v*glow)) for v in c)+(255,)
        d.line([(64,128),(64,58)],fill=C((35,10,22)),width=6)
        for s,y in ((-1,96),(1,82)):
            d.polygon([(64,y),(64+s*36,y-16),(64+s*12,y+8)],fill=C((30,6,20)))
            d.line([(64,y),(64+s*34,y-14)],fill=C((160,30,60)),width=2)
        for i,y in enumerate((112,96,80,66)):
            s=1 if i%2 else -1
            d.polygon([(64,y),(64+s*11,y-7),(64,y+5)],fill=C((15,4,12)))
        for count,r,rad,mat in [(8,30,20,(45,5,22)),(7,22,17,(90,10,38)),
                                (6,15,14,(150,18,55)),(5,9,10,(205,35,80))]:
            for k in range(count):
                a=k/count*math.tau+r
                x,y=64+math.cos(a)*r,42+math.sin(a)*r*0.82
                d.ellipse([x-rad,y-rad*0.8,x+rad,y+rad*0.8],fill=C(mat),
                          outline=C((255,90,130)),width=2)
        d.ellipse([52,30,76,54],fill=C((190,20,60)))
        d.arc([56,34,72,50],20,330,fill=C((255,80,120)),width=4)
        d.ellipse([60,38,68,46],fill=C((255,45,95)))
        for x,y in ((18,20),(110,26),(24,66),(106,62)):
            d.polygon([(x,y-7),(x+3,y),(x,y+7),(x-3,y)],fill=C((255,90,130)))
        frames.append(im)
    strip=Image.new('RGBA',(128,128*8))
    for i,fr in enumerate(frames): strip.paste(fr,(0,i*128))
    strip.save(A/'textures/block/blood_flower.png',optimize=True)
    (A/'textures/block/blood_flower.png.mcmeta').write_text(json.dumps(
        {'animation':{'frametime':3,'interpolate':True}},indent=2))
def main():
    poppy_texture()
    # papoula vanilla reduzida (planos em X menores)
    def cross_model(tex):
        els=[]
        for rot in (45,-45):
            els.append({'from':[4.6,0,7.9],'to':[11.4,9.2,8.1],
                        'rotation':{'origin':[8,0,8],'axis':'y','angle':rot},
                        'faces':{'north':{'uv':[0,0,16,16],'texture':'#cross'},
                                 'south':{'uv':[16,0,0,16],'texture':'#cross'}}})
        return {'render_type':'minecraft:cutout','textures':{'cross':tex},
                'elements':els}
    block=cross_model('jadetransmutavel:block/moon_flower')
    (A/'models/block/moon_flower.json').write_text(json.dumps(block,indent=2))
    item={'parent':'minecraft:item/generated',
          'textures':{'layer0':'jadetransmutavel:block/moon_flower'}}
    (A/'models/item/moon_flower.json').write_text(json.dumps(item,indent=2))
    blood_texture()
    (A/'models/block/blood_flower.json').write_text(json.dumps(
        cross_model('jadetransmutavel:block/blood_flower'),indent=2))
    (A/'models/item/blood_flower.json').write_text(json.dumps(
        {'parent':'minecraft:item/generated',
         'textures':{'layer0':'jadetransmutavel:block/blood_flower'}},indent=2))
    print('moon+blood flower poppy model')
if __name__=='__main__': main()
