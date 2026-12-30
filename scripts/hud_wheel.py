#!/usr/bin/env python3
"""Fundo do HUD circular: anéis claros rosa/jade e rosa central, sem sockets
(os slots são desenhados pela tela, alinhados por construção)."""
import math
from pathlib import Path
from PIL import Image, ImageDraw
ROOT=Path(__file__).resolve().parent.parent
OUT=ROOT/'src/main/resources/assets/jadetransmutavel/textures/gui/form_wheel.png'
im=Image.new('RGBA',(512,512),(0,0,0,0)); d=ImageDraw.Draw(im)
# disco ameixa claro com borda branca/rosa
d.ellipse([6,6,506,506],fill=(46,20,56,238),outline=(255,243,248,255),width=6)
d.ellipse([18,18,494,494],outline=(255,77,141,255),width=10)
d.ellipse([36,36,476,476],outline=(53,224,200,255),width=5)
d.ellipse([58,58,454,454],fill=(58,25,63,255),outline=(255,143,184,255),width=3)
# raios suaves até os slots
for i in range(9):
    a=-math.pi/2+math.tau*i/9
    x1,y1=256+math.cos(a)*96,256+math.sin(a)*96
    x2,y2=256+math.cos(a)*196,256+math.sin(a)*196
    d.line([(x1,y1),(x2,y2)],fill=(255,77,141,150),width=5)
    d.ellipse([x2-7,y2-7,x2+7,y2+7],fill=(124,242,220,255))
# pétalas ao redor
for i in range(36):
    a=math.tau*i/36
    x,y=256+math.cos(a)*222,256+math.sin(a)*222
    d.ellipse([x-6,y-9,x+6,y+9],fill=(255,110,160,220) if i%2 else (255,200,225,220))
OUT.parent.mkdir(parents=True,exist_ok=True)
im.save(OUT,optimize=True)
print('hud wheel written')

# rosa animada: 8 quadros de pétalas abrindo/pulsando
import sys
sys.path.insert(0,str(Path(__file__).parent))
from rose_armor_textures import rose, leaf
strip=Image.new('RGBA',(128,1024),(0,0,0,0))
for f in range(8):
    fr=Image.new('RGBA',(128,128),(0,0,0,0)); fd=ImageDraw.Draw(fr)
    pulse=1+0.10*math.sin(f/8*math.tau)
    for i in range(8):
        a=i/8*math.tau+f*0.12
        leaf(fd,64+math.cos(a)*42*pulse,64+math.sin(a)*42*pulse,20,a)
    rose(fd,64,64,int(40*pulse))
    rose(fd,30,34,13); rose(fd,98,92,12)
    strip.alpha_composite(fr,(0,f*128))
strip.save(OUT.parent/'rose_anim.png',optimize=True)
print('rose anim written')
