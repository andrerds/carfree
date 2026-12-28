#!/usr/bin/env python3
"""Mockups de design do CarFree (original, gerado por código com PIL).
Paleta: preto/roxo profissional, roxo RMS #3A2B7A/#5B3CC4, destaque #FFB801.
UX de carro: alvos grandes, alto contraste, poucos elementos por tela.
"""
from PIL import Image, ImageDraw, ImageFont
import os

OUT = os.path.dirname(os.path.abspath(__file__))
ASSETS = os.path.join(OUT, "..", "assets")
B = "/usr/share/fonts/truetype/noto/NotoSans-Bold.ttf"
R = "/usr/share/fonts/truetype/noto/NotoSans-Regular.ttf"

PRETO = (7, 5, 15)
ROXO_ESC = (23, 16, 46)
ROXO = (58, 43, 122)
ROXO_CLARO = (91, 60, 196)
AMARELO = (255, 184, 1)
BRANCO = (255, 255, 255)
CINZA = (190, 182, 220)
CINZA2 = (139, 132, 168)

def f(path, size): return ImageFont.truetype(path, size)
def rr(d, box, rad, **kw): d.rounded_rectangle(box, radius=rad, **kw)
def grad(w, h, top, bottom):
    img = Image.new("RGB", (w, h), top)
    d = ImageDraw.Draw(img)
    for y in range(h):
        t = y / max(h - 1, 1)
        d.line([(0, y), (w, y)], fill=tuple(int(top[i] + (bottom[i] - top[i]) * t) for i in range(3)))
    return img

TICKER = "RMS Corretora  •  Planos de saúde e seguros auto, residencial e empresarial — Cariacica/ES  •  WhatsApp (27) 99809-8339  •  rmscorretora.com.br  •  Ter seguro é estar seguro. A gente faz o seu.  •  "

def ticker(d, x, y, w, h=54, size=25):
    rr(d, [x, y, x + w, y + h], 14, fill=AMARELO)
    d.text((x + 18, y + h // 2), "PUBLICIDADE", font=f(B, 15), fill=PRETO, anchor="lm")
    d.line([(x + 150, y + 10), (x + 150, y + h - 10)], fill=PRETO, width=2)
    # texto cortado nas bordas = sensação de letreiro rolando
    d.text((x + 168, y + h // 2), TICKER, font=f(B, size), fill=PRETO, anchor="lm")

ATALHOS = [
    ("Y", "YouTube", "youtube.com", (220, 38, 38)),
    ("P", "Pluto TV", "grátis • pluto.tv", (91, 60, 196)),
    ("T", "Twitch", "twitch.tv", (145, 70, 255)),
    ("V", "Vimeo", "vimeo.com", (0, 150, 200)),
    ("D", "Dailymotion", "dailymotion.com", (20, 120, 220)),
    ("S", "Spotify", "open.spotify.com", (30, 185, 84)),
    ("N", "Netflix", "netflix.com", (180, 20, 30)),
    ("P", "Prime Video", "primevideo.com", (0, 140, 200)),
]

def tile(d, x, y, w, h, letra, nome, sub, cor):
    rr(d, [x, y, x + w, y + h], 28, fill=ROXO_ESC, outline=ROXO, width=2)
    rr(d, [x + 28, y + 28, x + 108, y + 108], 22, fill=cor)
    d.text((x + 68, y + 68), letra, font=f(B, 44), fill=BRANCO, anchor="mm")
    d.text((x + 28, y + h - 78), nome, font=f(B, 34), fill=BRANCO)
    d.text((x + 28, y + h - 38), sub, font=f(R, 22), fill=CINZA2)

# ---------- 1. Celular: biblioteca ----------
W, H = 900, 1600
img = grad(W, H, (12, 7, 28), PRETO); d = ImageDraw.Draw(img)
d.text((48, 52), "9:41", font=f(B, 26), fill=BRANCO)
d.text((W - 48, 52), "5G", font=f(B, 24), fill=CINZA, anchor="ra")
rr(d, [48, 116, 128, 196], 24, fill=ROXO)
d.polygon([(72,132),(72,180),(112,156)], fill=AMARELO)
d.text((152, 112), "CarFree", font=f(B, 52), fill=BRANCO)
d.text((154, 176), "Grátis, sem mensalidade. Para sempre.", font=f(R, 26), fill=CINZA)
rr(d, [W - 168, 124, W - 48, 188], 32, outline=AMARELO, width=2)
d.text((W - 108, 156), "Sobre", font=f(B, 26), fill=AMARELO, anchor="mm")
ticker(d, 48, 228, W - 96, 58, 26)
d.text((48, 330), "Biblioteca", font=f(B, 36), fill=BRANCO)
d.text((W - 48, 338), "toque para abrir", font=f(R, 23), fill=CINZA2, anchor="ra")
tw, th, gap, x0, y0 = 388, 238, 28, 48, 392
for i, a in enumerate(ATALHOS):
    tile(d, x0 + (i % 2) * (tw + gap), y0 + (i // 2) * (th + gap), tw, th, *a)
y = y0 + 4 * (th + gap) + 6
# (grade ocupa até ~1440; botão e aviso no rodapé sobrepostos de forma limpa)
img2 = img.crop((0, 0, W, H)); d = ImageDraw.Draw(img2)
rr(d, [48, 1452, W - 48, 1540], 44, fill=AMARELO)
d.text((W // 2, 1496), "+  Adicionar atalho", font=f(B, 34), fill=PRETO, anchor="mm")
img2.save(os.path.join(OUT, "01-celular-biblioteca.png"))

# ---------- 2. Android Auto: multimídia ----------
W, H = 1600, 900
img = grad(W, H, (10, 6, 24), PRETO); d = ImageDraw.Draw(img)
rr(d, [0, 0, 150, H], 0, fill=(14, 10, 32))
for i, (letra, ativo) in enumerate([("P", True), ("M", False), ("T", False), ("N", False)]):
    cy = 120 + i * 170
    if ativo: rr(d, [28, cy - 52, 122, cy + 52], 28, fill=ROXO)
    if i == 0:
        d.polygon([(58, cy - 26), (58, cy + 26), (98, cy)], fill=AMARELO)
    else:
        d.text((75, cy), letra, font=f(B, 44), fill=CINZA2, anchor="mm")
d.text((75, H - 70), "9:41", font=f(B, 34), fill=BRANCO, anchor="mm")
d.text((210, 58), "CarFree", font=f(B, 56), fill=BRANCO)
d.text((212, 132), "Grátis, sem mensalidade", font=f(R, 30), fill=CINZA)
rr(d, [W - 430, 58, W - 60, 140], 41, outline=AMARELO, width=2)
d.text((W - 245, 99), "Carro parado", font=f(B, 30), fill=AMARELO, anchor="mm")
# linhas grandes, leitura rápida: 4 por tela
for i, (letra, nome, sub, cor) in enumerate(ATALHOS[:4]):
    y = 196 + i * 138
    rr(d, [210, y, W - 60, y + 116], 26, fill=ROXO_ESC, outline=ROXO_CLARO if i == 0 else ROXO, width=3 if i == 0 else 2)
    rr(d, [242, y + 18, 322, y + 98], 20, fill=cor)
    d.text((282, y + 58), letra, font=f(B, 42), fill=BRANCO, anchor="mm")
    d.text((356, y + 24), nome, font=f(B, 42), fill=BRANCO)
    d.text((358, y + 76), sub, font=f(R, 26), fill=CINZA2)
    d.text((W - 110, y + 58), "›", font=f(B, 56), fill=AMARELO, anchor="mm")
ticker(d, 210, H - 108, W - 270, 62, 27)
img.save(os.path.join(OUT, "02-android-auto-multimidia.png"))

# ---------- 3. Navegador + faixa RMS em detalhe ----------
W, H = 1600, 900
img = grad(W, H, (16, 9, 36), PRETO); d = ImageDraw.Draw(img)
rr(d, [40, 36, 300, 116], 40, fill=ROXO_ESC, outline=ROXO, width=2)
d.text((170, 76), "‹  Voltar", font=f(B, 34), fill=AMARELO, anchor="mm")
d.text((340, 52), "YouTube", font=f(B, 44), fill=BRANCO)
for i, rotulo in enumerate(["Desktop", "Tela cheia"]):
    x = W - 560 + i * 270
    rr(d, [x, 36, x + 240, 116], 40, fill=ROXO_ESC, outline=ROXO, width=2)
    d.text((x + 120, 76), rotulo, font=f(B, 30), fill=BRANCO, anchor="mm")
rr(d, [40, 148, W - 40, 640], 28, fill=(26, 17, 54), outline=ROXO, width=2)
d.ellipse([W // 2 - 90, 300, W // 2 + 90, 480], fill=AMARELO)
d.polygon([(W // 2 - 28, 345), (W // 2 - 28, 435), (W // 2 + 52, 390)], fill=PRETO)
d.text((W // 2, 540), "Vídeo do serviço oficial, na conta do usuário", font=f(R, 30), fill=CINZA, anchor="ma")
d.text((40, 676), "A única propaganda do app — faixa com scroll horizontal:", font=f(B, 30), fill=BRANCO)
ticker(d, 40, 728, W - 80, 84, 36)
d.text((40, 840), "Rola sozinha, não bloqueia o uso e leva para rmscorretora.com.br ao tocar.", font=f(R, 26), fill=CINZA2)
img.save(os.path.join(OUT, "03-navegador-e-faixa-rms.png"))

# ---------- Ícone do app (original) ----------
for nome, tam in [("icon.png", 1024), ("adaptive-icon.png", 1024), ("splash.png", 1024)]:
    ic = grad(tam, tam, ROXO, (10, 6, 24)); dd = ImageDraw.Draw(ic)
    s = tam / 1024
    rr(dd, [212 * s, 300 * s, 812 * s, 724 * s], int(150 * s), fill=PRETO, outline=AMARELO, width=int(18 * s))
    dd.polygon([(442 * s, 412 * s), (442 * s, 612 * s), (622 * s, 512 * s)], fill=AMARELO)
    os.makedirs(ASSETS, exist_ok=True)
    ic.save(os.path.join(ASSETS, nome))
print("mockups + icone gerados em", OUT)
