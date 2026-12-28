#!/usr/bin/env python3
"""
Mockups v3 do CarFree — fiéis ao código final (tema cockpit).
Baixa os favicons originais só para desenhar a prévia local; as imagens
geradas ficam fora do git (logo de terceiro não se redistribui), igual
ao app, que carrega o ícone do próprio serviço em tempo de execução.
Também gera assets/icon.png, adaptive-icon.png e splash.png (arte nossa).
"""
import io, pathlib, urllib.request
from PIL import Image, ImageDraw, ImageFilter, ImageFont

RAIZ = pathlib.Path(__file__).resolve().parent.parent
DESIGN = RAIZ / "design"
ASSETS = RAIZ / "assets"
FB = "/usr/share/fonts/truetype/noto/NotoSans-Bold.ttf"
FR = "/usr/share/fonts/truetype/noto/NotoSans-Regular.ttf"
FS = "/usr/share/fonts/truetype/noto/NotoSans-SemiBold.ttf"

FUNDO=(5,6,11); VIDRO=(255,255,255,14); BORDA=(255,255,255,28)
TEXTO=(245,246,250); SUAVE=(167,171,192); FRACO=(110,114,136)
AMARELO=(255,184,1); ROXO=(91,60,196); ROSA=(193,59,143); ESCURO=(23,16,46)

ATALHOS=[("YouTube","youtube.com"),("Pluto TV (grátis)","pluto.tv"),("Twitch","twitch.tv"),
("Vimeo","vimeo.com"),("Dailymotion","dailymotion.com"),("Spotify","open.spotify.com"),
("Netflix","netflix.com"),("Prime Video","primevideo.com")]

def fonte(tam,bold=True): return ImageFont.truetype(FB if bold else FR,tam)
def favicon(host):
    try:
        req=urllib.request.Request(f"https://www.google.com/s2/favicons?domain={host}&sz=128",headers={"User-Agent":"Mozilla/5.0"})
        return Image.open(io.BytesIO(urllib.request.urlopen(req,timeout=10).read())).convert("RGBA")
    except Exception:
        return None
ICONES={h:favicon(h) for _,h in ATALHOS}

def fundo(w,h,brilhos=((ROXO,60),(ROSA,34))):
    img=Image.new("RGB",(w,h),FUNDO)
    camada=Image.new("RGBA",(w,h),(0,0,0,0)); d=ImageDraw.Draw(camada)
    (c1,a1),(c2,a2)=brilhos
    d.ellipse([w*0.45,-h*0.42,w*1.25,h*0.28],fill=c1+(a1,))
    d.ellipse([-w*0.45,h*0.62,w*0.3,h*1.3],fill=c2+(a2,))
    img.paste(Image.alpha_composite(img.convert("RGBA"),camada.filter(ImageFilter.GaussianBlur(90))).convert("RGB"),(0,0))
    return img

def cartao(img,caixa,raio=44,preenchimento=VIDRO):
    camada=Image.new("RGBA",img.size,(0,0,0,0)); d=ImageDraw.Draw(camada)
    d.rounded_rectangle(caixa,radius=raio,fill=preenchimento,outline=BORDA,width=2)
    img.paste(Image.alpha_composite(img.convert("RGBA"),camada).convert("RGB"),(0,0))
    return ImageDraw.Draw(img)

def tile_icone(img,x,y,tam,host,nome):
    d=ImageDraw.Draw(img)
    d.rounded_rectangle([x,y,x+tam,y+tam],radius=int(tam*0.32),fill=(245,246,250))
    ic=ICONES.get(host)
    if ic:
        lado=int(tam*0.68); ic2=ic.resize((lado,lado),Image.LANCZOS)
        img.paste(ic2,(x+(tam-lado)//2,y+(tam-lado)//2),ic2)
    else:
        d.text((x+tam/2,y+tam/2),nome[0],font=fonte(int(tam*0.42)),fill=(42,27,94),anchor="mm")
    return ImageDraw.Draw(img)

def faixa_rms(img,x,y,w):
    d=ImageDraw.Draw(img); h=92
    d.rounded_rectangle([x,y,x+w,y+h],radius=32,fill=AMARELO)
    d.rounded_rectangle([x+20,y+26,x+196,y+66],radius=20,fill=ESCURO)
    d.text((x+108,y+46),"PUBLICIDADE",font=fonte(19),fill=AMARELO,anchor="mm")
    mascara=Image.new("L",img.size,0); md=ImageDraw.Draw(mascara)
    md.rounded_rectangle([x+210,y+8,x+w-64,y+h-8],radius=24,fill=255)
    camada=Image.new("RGBA",img.size,(0,0,0,0)); cd=ImageDraw.Draw(camada)
    cd.text((x+220,y+h/2),"RMS Corretora — planos de saúde e seguros  •  WhatsApp (27) 99809-8339  •  rmscorretora.com.br",
           font=fonte(27),fill=ESCURO+(255,),anchor="lm")
    alfa=camada.split()[3]
    from PIL import ImageChops
    camada.putalpha(ImageChops.multiply(alfa,mascara))
    img.paste(camada,(0,0),camada); d=ImageDraw.Draw(img)
    d.text((x+w-34,y+h/2),"›",font=fonte(44),fill=ESCURO,anchor="mm")
    return d

# ---------- 1. Celular / biblioteca ----------
W,H=780,1680; img=fundo(W,H); d=ImageDraw.Draw(img)
d.rounded_rectangle([40,84,136,180],radius=30,fill=AMARELO)
d.polygon([(78,112),(78,152),(112,132)],fill=ESCURO)
d.text((156,102),"CarFree",font=fonte(50),fill=TEXTO)
d.text((158,158),"Boa tarde • grátis",font=fonte(26,False),fill=SUAVE)
d.text((740,102),"14:22",font=fonte(40),fill=TEXTO,anchor="ra")
d.rounded_rectangle([622,152,740,202],radius=25,outline=(255,255,255,60),width=2)
d.text((681,177),"Sobre",font=fonte(26),fill=TEXTO,anchor="mm")
# destaque
d=cartao(img,[32,232,748,456],56,(255,255,255,24))
d=tile_icone(img,68,278,152,"youtube.com","YouTube")
d.text((252,292),"ABRIR AGORA",font=fonte(22),fill=AMARELO)
d.text((252,326),"YouTube",font=fonte(54),fill=TEXTO)
d.text((252,392),"youtube.com",font=fonte(28,False),fill=SUAVE)
d.ellipse([622,288,734,400],fill=AMARELO)
d.polygon([(662,322),(662,366),(700,344)],fill=ESCURO)
d.text((40,496),"Sua biblioteca",font=fonte(38),fill=TEXTO)
y=556
for i in range(0,8,2):
    for j in range(2):
        nome,host=ATALHOS[i+j]; x=32+j*368
        d=cartao(img,[x,y,x+348,y+284],48)
        d=tile_icone(img,x+32,y+32,120,host,nome)
        d.text((x+32,y+176),nome,font=fonte(33),fill=TEXTO)
        d.text((x+32,y+222),host,font=fonte(24,False),fill=FRACO)
    y+=304
    if y>1240: break
d=faixa_rms(img,32,1548,716)
img.save(DESIGN/"v3-1-celular-biblioteca.png")

# ---------- 2. Android Auto ----------
W,H=1600,900; img=fundo(W,H); d=ImageDraw.Draw(img)
d.text((56,44),"CarFree",font=fonte(46),fill=TEXTO)
d.text((56,104),"Grátis, sem mensalidade",font=fonte(27,False),fill=SUAVE)
d.text((1544,52),"14:22",font=fonte(40),fill=TEXTO,anchor="ra")
y=168
for nome,host in ATALHOS[:4]:
    d=cartao(img,[48,y,1552,y+138],40,(255,255,255,18))
    d=tile_icone(img,76,y+19,100,host,nome)
    d.text((212,y+34),nome,font=fonte(40),fill=TEXTO)
    d.text((212,y+88),host,font=fonte(26,False),fill=SUAVE)
    d.text((1496,y+69),"›",font=fonte(56),fill=FRACO,anchor="mm")
    y+=156
d=faixa_rms(img,48,792,1504)
img.save(DESIGN/"v3-2-android-auto.png")

# ---------- 3. Banner RMS 3s ----------
W,H=780,1680; img=fundo(W,H,((ROXO,88),(ROSA,50))); d=ImageDraw.Draw(img)
d.text((716,96),"Fechar X",font=fonte(30),fill=SUAVE,anchor="ra")
d=cartao(img,[44,300,736,1380],64,(255,255,255,16))
d.rounded_rectangle([286,372,494,424],radius=26,fill=AMARELO)
d.text((390,398),"PUBLICIDADE",font=fonte(21),fill=ESCURO,anchor="mm")
d.ellipse([338,452,392,506],fill=(150,90,220)); d.ellipse([388,452,442,506],fill=(150,90,220))
d.polygon([(340,486),(440,486),(390,556)],fill=(150,90,220))
d.text((390,622),"RMS Corretora",font=fonte(72),fill=TEXTO,anchor="mm")
d.text((390,706),"Ter seguro é estar seguro.",font=fonte(36,False),fill=SUAVE,anchor="mm")
d.text((390,754),"A gente faz o seu.",font=fonte(36,False),fill=SUAVE,anchor="mm")
servicos=[("+","Planos de saúde"),("O","Seguro auto"),("^","Seguro residencial"),("#","Seguro empresarial")]
for i,(ic,nome) in enumerate(servicos):
    x=84+(i%2)*316; y=824+(i//2)*168
    d=cartao(img,[x,y,x+296,y+148],36,(255,255,255,18))
    d.text((x+148,y+44),ic,font=fonte(40),fill=AMARELO,anchor="mm")
    d.text((x+148,y+102),nome,font=fonte(27),fill=TEXTO,anchor="mm")
d.rounded_rectangle([196,1196,584,1288],radius=46,fill=AMARELO)
d.text((390,1242),"Conhecer a RMS  ›",font=fonte(34),fill=ESCURO,anchor="mm")
d.text((390,1336),"Cariacica/ES • WhatsApp (27) 99809-8339",font=fonte(27,False),fill=SUAVE,anchor="mm")
d.rectangle([0,H-8,W*0.45,H],fill=AMARELO)
img.save(DESIGN/"v3-3-banner-rms-3s.png")

# ---------- 4. Navegador ----------
W,H=780,1680; img=fundo(W,H); d=ImageDraw.Draw(img)
d.ellipse([28,84,132,188],fill=(28,30,42),outline=(90,94,116),width=2)
d.text((80,136),"‹",font=fonte(56),fill=TEXTO,anchor="mm")
d=tile_icone(img,150,92,88,"youtube.com","YouTube")
d.text((260,100),"YouTube",font=fonte(36),fill=TEXTO)
d.text((260,146),"youtube.com",font=fonte(24,False),fill=FRACO)
d.rounded_rectangle([560,92,752,180],radius=44,outline=(90,94,116),width=2,fill=(28,30,42))
d.text((656,136),"Celular",font=fonte(28),fill=TEXTO,anchor="mm")
# área web simulada (conteúdo do serviço, genérico)
d.rounded_rectangle([24,224,756,1508],radius=48,fill=(16,16,20),outline=BORDA,width=2)
d.rounded_rectangle([56,264,724,760],radius=32,fill=(38,30,66))
d.ellipse([330,430,450,550],fill=AMARELO)
d.polygon([(372,468),(372,512),(412,490)],fill=ESCURO)
d.text((56,800),"Vídeo do serviço oficial, na sua conta",font=fonte(32),fill=TEXTO)
d.text((56,852),"Tela cheia • modo desktop opcional",font=fonte(26,False),fill=SUAVE)
for i in range(3):
    y=940+i*176
    d.rounded_rectangle([56,y,300,y+140],radius=24,fill=(42,44,58))
    d.rounded_rectangle([328,y+16,724,y+44],radius=14,fill=(70,73,92))
    d.rounded_rectangle([328,y+64,620,y+88],radius=12,fill=(52,54,70))
d=faixa_rms(img,32,1548,716)
img.save(DESIGN/"v3-4-navegador.png")

# ---------- Ícone / splash (arte original nossa) ----------
def arte_icone(tam,fundo_opaco=True):
    img=Image.new("RGBA",(tam,tam),(0,0,0,0))
    if fundo_opaco:
        base=fundo(tam,tam,((ROXO,70),(ROSA,40))).convert("RGBA"); img.paste(base,(0,0))
    d=ImageDraw.Draw(img); m=tam*0.20
    d.rounded_rectangle([m,m,tam-m,tam-m],radius=tam*0.20,fill=AMARELO+(255,))
    cx,cy=tam/2,tam/2; r=tam*0.13
    d.polygon([(cx-r*0.7,cy-r),(cx-r*0.7,cy+r),(cx+r*1.1,cy)],fill=ESCURO+(255,))
    # estrada sob o play
    d.line([(tam*0.30,tam*0.78),(tam*0.70,tam*0.78)],fill=TEXTO+(200,),width=max(4,int(tam*0.016)))
    return img
arte_icone(1024).convert("RGB").save(ASSETS/"icon.png")
arte_icone(1024,False).save(ASSETS/"adaptive-icon.png")
splash=fundo(1242,2436,((ROXO,80),(ROSA,46)))
ic=arte_icone(520,False); splash.paste(ic,((1242-520)//2,760),ic)
d=ImageDraw.Draw(splash)
d.text((621,1400),"CarFree",font=fonte(96),fill=TEXTO,anchor="mm")
d.text((621,1500),"Grátis, sem mensalidade",font=fonte(44,False),fill=SUAVE,anchor="mm")
splash.save(ASSETS/"splash.png")
print("mockups v3 + ícone/splash gerados; ícones:",{h:bool(v) for h,v in ICONES.items()})
