"""Icone novo do Aris (nao usa o robo/marca do AppuBot, que ficam fora da Apache - ver NOTICE).
Fundo laranja em degradê, um "A" branco geometrico e um ponto de circuito.
Gera ic_launcher.png e ic_launcher_round.png em todas as densidades do Android."""
from PIL import Image, ImageDraw, ImageFont
import os
BASE = os.path.join(os.path.dirname(__file__), "..", "res")
SIZES = {"mipmap-mdpi":48,"mipmap-hdpi":72,"mipmap-xhdpi":96,"mipmap-xxhdpi":144,"mipmap-xxxhdpi":192}
W=1024
img = Image.new("RGB",(W,W),(242,131,39))
# degradê diagonal suave laranja -> vermelho-rosado
px = img.load()
c1=(242,131,39); c2=(255,74,90)
for y in range(W):
    for x in range(0,W,4):
        t=(x+y)/(2*W)
        c=tuple(int(c1[i]+(c2[i]-c1[i])*t) for i in range(3))
        for dx in range(4):
            if x+dx<W: px[x+dx,y]=c
d = ImageDraw.Draw(img)
# A geometrico branco: duas pernas grossas + travessa, desenhado como poligono
leg = 92
apex=(512,190); left=(252,834); right=(772,834)
d.polygon([apex,left,(left[0]+leg,left[1]),(512,452),(right[0]-leg,right[1]),right], fill=(255,255,255))
# travessa
d.polygon([(392,612),(632,612),(668,706),(356,706)], fill=(255,255,255))
# ponto dentro do A (miolo)
d.ellipse([468,478,556,566], fill=(23,32,46))
# ponto de circuito no canto superior direito
d.ellipse([782,120,862,200], fill=(255,255,255))
d.ellipse([806,144,838,176], fill=(23,32,46))
for folder,size in SIZES.items():
    out=os.path.join(BASE,folder); os.makedirs(out,exist_ok=True)
    small=img.resize((size,size), Image.LANCZOS)
    small.save(os.path.join(out,"ic_launcher.png"))
    small.save(os.path.join(out,"ic_launcher_round.png"))
print("icones gerados em", BASE)
