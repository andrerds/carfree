#!/usr/bin/env python3
"""Mockups v2 do CarFree — 3 direções de design para o Andre escolher.

A: preto puro "cockpit" premium (vidro escuro, neon único, tipografia grande)
B: roxo RMS profundo/vibrante (gradiente roxo/rosa + amarelo, cards de streaming)
C: alto contraste para luz do sol (claro, alvos enormes, legibilidade máxima)

Cada direção: biblioteca no celular + Android Auto + banner RMS tela toda (3s).
Faixa RMS com scroll horizontal e selo PUBLICIDADE nas telas principais;
toque na faixa/banner abre rmscorretora.com.br. Nada copiado do CarFlix.
"""
from PIL import Image, ImageDraw, ImageFont
import os

OUT = os.path.dirname(os.path.abspath(__file__))
B = "/usr/share/fonts/truetype/noto/NotoSans-Bold.ttf"
R = "/usr/share/fonts/truetype/noto/NotoSans-Regular.ttf"

def f(path, size): return ImageFont.truetype(path, size)
def rr(d, box, rad, **kw): d.rounded_rectangle(box, radius=rad, **kw)

def grad(w, h, top, bottom, diag=False):
    img = Image.new("RGB", (w, h), top)
    px = img.load()
    for y in range(h):
        for x in range(0, w, 4):
            t = (x / w * 0.45 + y / h * 0.55) if diag else y / max(h - 1, 1)
            c = tuple(int(top[i] + (bottom[i] - top[i]) * t) for i in range(3))
            for dx in range(4):
                if x + dx < w:
                    px[x + dx, y] = c
    return img

TICKER = ("RMS Corretora  •  Planos de saúde e seguros auto, residencial e empresarial "
          "— Cariacica/ES  •  WhatsApp (27) 99809-8339  •  rmscorretora.com.br  •  "
          "Ter seguro é estar seguro. A gente faz o seu.  •  ")
ATALHOS = [
    ("Y", "YouTube", "youtube.com", (220, 38, 38)),
    ("P", "Pluto TV", "grátis • pluto.tv", (124, 58, 237)),
    ("T", "Twitch", "twitch.tv", (145, 70, 255)),
    ("V", "Vimeo", "vimeo.com", (0, 150, 200)),
    ("D", "Dailymotion", "dailymotion.com", (20, 120, 220)),
    ("S", "Spotify", "open.spotify.com", (30, 185, 84)),
    ("N", "Netflix", "netflix.com", (180, 20, 30)),
    ("P", "Prime Video", "primevideo.com", (0, 140, 200)),
]
SERVICOS = ["Planos de saúde", "Seguro auto", "Seguro residencial", "Seguro empresarial"]
AMARELO = (255, 184, 1)

def ticker(img, x, y, w, h, fundo, texto, selo_fundo=None, selo_texto=None, rad=14, size=26):
    # camada recortada: o letreiro não vaza para fora da faixa
    camada = Image.new("RGBA", (w, h), (0, 0, 0, 0))
    d = ImageDraw.Draw(camada)
    ox, oy = x, y
    x, y = 0, 0
    rr(d, [x, y, x + w, y + h], rad, fill=fundo)
    selo_fundo = selo_fundo or fundo
    selo_texto = selo_texto or texto
    if selo_fundo != fundo:
        rr(d, [x + 10, y + 10, x + 168, y + h - 10], 10, fill=selo_fundo)
    d.text((x + 89, y + h // 2), "PUBLICIDADE", font=f(B, 16), fill=selo_texto, anchor="mm")
    d.line([(x + 182, y + 10), (x + 182, y + h - 10)], fill=texto, width=2)
    # texto cortado na borda = sensação de letreiro rolando; toque abre o site
    d.text((x + 198, y + h // 2), TICKER, font=f(B, size), fill=texto, anchor="lm")
    img.paste(camada, (ox, oy), camada)

def fechar_e_progresso(d, W, H, cor_texto, cor_barra, cor_fundo_barra):
    rr(d, [W - 196, 44, W - 44, 104], 30, outline=cor_texto, width=2)
    d.text((W - 120, 74), "Fechar  ×", font=f(B, 24), fill=cor_texto, anchor="mm")
    d.rectangle([0, H - 8, W, H], fill=cor_fundo_barra)
    d.rectangle([0, H - 8, int(W * 0.38), H], fill=cor_barra)  # ~1,1s de 3s
    d.text((48, H - 52), "Some sozinho em 3 segundos", font=f(R, 23), fill=cor_texto)

# =====================================================================
# DIREÇÃO A — cockpit preto premium, neon ciano único
# =====================================================================
NEON = (0, 229, 255); PRETO = (0, 0, 0); VIDRO = (16, 18, 22); LINHA = (44, 50, 58)
BRANCO = (255, 255, 255); CINZA_A = (150, 160, 172)

def a_celular():
    W, H = 900, 1600
    img = Image.new("RGB", (W, H), PRETO); d = ImageDraw.Draw(img)
    d.text((48, 50), "9:41", font=f(B, 26), fill=CINZA_A)
    d.text((W - 48, 50), "5G", font=f(B, 24), fill=CINZA_A, anchor="ra")
    d.text((48, 108), "CARRO", font=f(B, 84), fill=BRANCO)
    d.text((48, 196), "LIVRE", font=f(B, 84), fill=NEON)
    d.text((50, 296), "GRÁTIS. SEM MENSALIDADE.", font=f(B, 26), fill=CINZA_A)
    d.line([(48, 344), (W - 48, 344)], fill=NEON, width=3)
    ticker(img, 48, 368, W - 96, 60, VIDRO, BRANCO, selo_fundo=NEON, selo_texto=PRETO, rad=8, size=25)
    tw, th, gap, x0, y0 = 388, 218, 28, 48, 472
    for i, (letra, nome, sub, _c) in enumerate(ATALHOS):
        x, y = x0 + (i % 2) * (tw + gap), y0 + (i // 2) * (th + gap)
        rr(d, [x, y, x + tw, y + th], 10, fill=VIDRO, outline=NEON if i == 0 else LINHA, width=3 if i == 0 else 2)
        d.text((x + 30, y + 26), letra, font=f(B, 72), fill=NEON if i == 0 else BRANCO)
        d.text((x + 30, y + th - 84), nome.upper(), font=f(B, 32), fill=BRANCO)
        d.text((x + 30, y + th - 42), sub, font=f(R, 22), fill=CINZA_A)
    rr(d, [48, 1452, W - 48, 1544], 10, outline=NEON, width=3)
    d.text((W // 2, 1498), "+  ADICIONAR ATALHO", font=f(B, 34), fill=NEON, anchor="mm")
    img.save(os.path.join(OUT, "direcao-a-1-celular.png"))

def a_auto():
    W, H = 1600, 900
    img = Image.new("RGB", (W, H), PRETO); d = ImageDraw.Draw(img)
    d.rectangle([0, 0, 128, H], fill=(8, 10, 12))
    d.polygon([(44, 84), (44, 140), (92, 112)], fill=NEON)
    for i, letra in enumerate(["M", "T", "N"]):
        d.text((64, 260 + i * 160), letra, font=f(B, 42), fill=CINZA_A, anchor="mm")
    d.text((64, H - 64), "9:41", font=f(B, 32), fill=BRANCO, anchor="mm")
    d.text((190, 52), "CARRO LIVRE", font=f(B, 64), fill=BRANCO)
    d.text((192, 132), "GRÁTIS, SEM MENSALIDADE", font=f(B, 26), fill=NEON)
    for i, (letra, nome, sub, _c) in enumerate(ATALHOS[:4]):
        y = 196 + i * 138
        rr(d, [190, y, W - 56, y + 118], 10, fill=VIDRO, outline=NEON if i == 0 else LINHA, width=3 if i == 0 else 2)
        d.text((232, y + 59), letra, font=f(B, 60), fill=NEON if i == 0 else BRANCO, anchor="lm")
        d.text((340, y + 24), nome.upper(), font=f(B, 44), fill=BRANCO)
        d.text((342, y + 78), sub, font=f(R, 26), fill=CINZA_A)
        d.text((W - 110, y + 59), "›", font=f(B, 64), fill=NEON, anchor="mm")
    ticker(img, 190, H - 104, W - 246, 62, VIDRO, BRANCO, selo_fundo=NEON, selo_texto=PRETO, rad=8, size=27)
    img.save(os.path.join(OUT, "direcao-a-2-android-auto.png"))

def a_splash():
    W, H = 900, 1600
    img = Image.new("RGB", (W, H), PRETO); d = ImageDraw.Draw(img)
    d.text((48, 56), "PUBLICIDADE", font=f(B, 24), fill=NEON)
    d.line([(48, 104), (220, 104)], fill=NEON, width=4)
    d.text((48, 300), "RMS", font=f(B, 150), fill=BRANCO)
    d.text((48, 452), "CORRETORA", font=f(B, 92), fill=NEON)
    d.text((50, 580), "Ter seguro é estar seguro.", font=f(B, 38), fill=BRANCO)
    d.text((50, 632), "A gente faz o seu.", font=f(B, 38), fill=BRANCO)
    y = 740
    for s in SERVICOS:
        d.line([(48, y), (W - 48, y)], fill=LINHA, width=2)
        d.text((48, y + 22), s.upper(), font=f(B, 36), fill=BRANCO)
        d.text((W - 48, y + 22), "›", font=f(B, 44), fill=NEON, anchor="ra")
        y += 96
    d.line([(48, y), (W - 48, y)], fill=LINHA, width=2)
    d.text((48, y + 44), "Cariacica/ES  •  WhatsApp (27) 99809-8339", font=f(R, 28), fill=CINZA_A)
    rr(d, [48, y + 108, W - 48, y + 204], 10, fill=NEON)
    d.text((W // 2, y + 156), "rmscorretora.com.br", font=f(B, 38), fill=PRETO, anchor="mm")
    fechar_e_progresso(d, W, H, CINZA_A, NEON, (26, 30, 36))
    img.save(os.path.join(OUT, "direcao-a-3-banner-rms-3s.png"))

# =====================================================================
# DIREÇÃO B — roxo RMS vibrante, streaming
# =====================================================================
ROXO_B = (58, 43, 122); ROSA_B = (217, 70, 160); CARD_B = (38, 24, 82)
CINZA_B = (216, 204, 255); CINZA_B2 = (178, 164, 230)

def b_celular():
    W, H = 900, 1600
    img = grad(W, H, (124, 45, 160), (30, 10, 70), diag=True)
    d = ImageDraw.Draw(img)
    d.text((48, 50), "9:41", font=f(B, 26), fill=BRANCO)
    d.text((W - 48, 50), "5G", font=f(B, 24), fill=CINZA_B, anchor="ra")
    rr(d, [48, 104, 140, 196], 30, fill=AMARELO)
    d.polygon([(80, 126), (80, 174), (120, 150)], fill=(30, 10, 70))
    d.text((168, 104), "CarFree", font=f(B, 58), fill=BRANCO)
    d.text((170, 172), "Grátis, sem mensalidade. Para sempre.", font=f(R, 27), fill=CINZA_B)
    ticker(img, 48, 232, W - 96, 62, AMARELO, (30, 10, 70), rad=31, size=26)
    d.text((48, 332), "O que vamos assistir?", font=f(B, 40), fill=BRANCO)
    # card destaque
    rr(d, [48, 400, W - 48, 620], 36, fill=(220, 38, 38))
    d.text((88, 436), "Y", font=f(B, 110), fill=BRANCO)
    d.text((88, 548), "YouTube", font=f(B, 44), fill=BRANCO)
    d.text((W - 88, 556), "youtube.com", font=f(R, 26), fill=(255, 205, 205), anchor="ra")
    tw, th, gap, x0, y0 = 388, 216, 28, 48, 652
    for i, (letra, nome, sub, cor) in enumerate(ATALHOS[1:7]):
        x, y = x0 + (i % 2) * (tw + gap), y0 + (i // 2) * (th + gap)
        rr(d, [x, y, x + tw, y + th], 36, fill=CARD_B)
        rr(d, [x + 26, y + 26, x + 118, y + 118], 28, fill=cor)
        d.text((x + 72, y + 72), letra, font=f(B, 50), fill=BRANCO, anchor="mm")
        d.text((x + 26, y + th - 76), nome, font=f(B, 34), fill=BRANCO)
        d.text((x + 26, y + th - 38), sub, font=f(R, 22), fill=CINZA_B2)
    rr(d, [48, 1416, W - 48, 1512], 48, fill=AMARELO)
    d.text((W // 2, 1464), "+  Adicionar atalho", font=f(B, 36), fill=(30, 10, 70), anchor="mm")
    img.save(os.path.join(OUT, "direcao-b-1-celular.png"))

def b_auto():
    W, H = 1600, 900
    img = grad(W, H, (76, 29, 149), (26, 8, 62), diag=True); d = ImageDraw.Draw(img)
    rr(d, [0, 0, 150, H], 0, fill=(34, 16, 78))
    rr(d, [26, 56, 124, 154], 32, fill=AMARELO)
    d.polygon([(60, 80), (60, 130), (98, 105)], fill=(30, 10, 70))
    for i, letra in enumerate(["M", "T", "N"]):
        d.text((75, 300 + i * 170), letra, font=f(B, 44), fill=CINZA_B2, anchor="mm")
    d.text((75, H - 66), "9:41", font=f(B, 34), fill=BRANCO, anchor="mm")
    d.text((206, 52), "CarFree", font=f(B, 60), fill=BRANCO)
    d.text((208, 128), "Grátis, sem mensalidade", font=f(R, 30), fill=CINZA_B)
    rr(d, [W - 420, 56, W - 56, 138], 41, fill=AMARELO)
    d.text((W - 238, 97), "Carro parado", font=f(B, 30), fill=(30, 10, 70), anchor="mm")
    for i, (letra, nome, sub, cor) in enumerate(ATALHOS[:4]):
        y = 192 + i * 140
        rr(d, [206, y, W - 56, y + 120], 34, fill=CARD_B, outline=AMARELO if i == 0 else None, width=3 if i == 0 else 1)
        rr(d, [238, y + 16, 326, y + 104], 26, fill=cor)
        d.text((282, y + 60), letra, font=f(B, 46), fill=BRANCO, anchor="mm")
        d.text((360, y + 24), nome, font=f(B, 44), fill=BRANCO)
        d.text((362, y + 78), sub, font=f(R, 26), fill=CINZA_B2)
        d.text((W - 116, y + 60), "›", font=f(B, 60), fill=AMARELO, anchor="mm")
    ticker(img, 206, H - 106, W - 262, 64, AMARELO, (30, 10, 70), rad=32, size=27)
    img.save(os.path.join(OUT, "direcao-b-2-android-auto.png"))

def b_splash():
    W, H = 900, 1600
    img = grad(W, H, (91, 33, 182), (40, 10, 86), diag=True); d = ImageDraw.Draw(img)
    rr(d, [48, 52, 268, 108], 28, fill=AMARELO)
    d.text((158, 80), "PUBLICIDADE", font=f(B, 22), fill=(30, 10, 70), anchor="mm")
    d.ellipse([W // 2 - 110, 240, W // 2 + 110, 460], fill=AMARELO)
    d.text((W // 2, 350), "RMS", font=f(B, 76), fill=(58, 43, 122), anchor="mm")
    d.text((W // 2, 510), "RMS Corretora", font=f(B, 72), fill=BRANCO, anchor="ma")
    d.text((W // 2, 606), "Ter seguro é estar seguro.", font=f(B, 36), fill=CINZA_B, anchor="ma")
    d.text((W // 2, 654), "A gente faz o seu.", font=f(B, 36), fill=CINZA_B, anchor="ma")
    y = 760
    for i in range(0, 4, 2):
        for j in range(2):
            x = 48 + j * 418
            rr(d, [x, y, x + 386, y + 128], 36, fill=CARD_B)
            d.text((x + 193, y + 64), SERVICOS[i + j], font=f(B, 30), fill=BRANCO, anchor="mm")
        y += 156
    d.text((W // 2, y + 26), "Cariacica/ES  •  WhatsApp (27) 99809-8339", font=f(R, 29), fill=CINZA_B, anchor="ma")
    rr(d, [48, y + 96, W - 48, y + 204], 54, fill=AMARELO)
    d.text((W // 2, y + 150), "rmscorretora.com.br", font=f(B, 40), fill=(30, 10, 70), anchor="mm")
    fechar_e_progresso(d, W, H, CINZA_B, AMARELO, (52, 28, 110))
    img.save(os.path.join(OUT, "direcao-b-3-banner-rms-3s.png"))

# =====================================================================
# DIREÇÃO C — alto contraste / luz do sol
# =====================================================================
FUNDO_C = (255, 255, 255); TINTA_C = (10, 10, 14); CINZA_C = (70, 74, 84)
ROXO_C = (58, 43, 122)

def c_celular():
    W, H = 900, 1600
    img = Image.new("RGB", (W, H), FUNDO_C); d = ImageDraw.Draw(img)
    d.rectangle([0, 0, W, 14], fill=AMARELO)
    d.text((48, 44), "9:41", font=f(B, 28), fill=TINTA_C)
    d.text((W - 48, 44), "5G", font=f(B, 26), fill=CINZA_C, anchor="ra")
    rr(d, [48, 104, 144, 200], 20, fill=TINTA_C)
    d.polygon([(82, 128), (82, 176), (122, 152)], fill=AMARELO)
    d.text((172, 106), "CarFree", font=f(B, 62), fill=TINTA_C)
    d.text((174, 178), "Grátis, sem mensalidade.", font=f(B, 28), fill=ROXO_C)
    ticker(img, 48, 240, W - 96, 76, AMARELO, TINTA_C, rad=16, size=30)
    d.text((48, 356), "Biblioteca", font=f(B, 44), fill=TINTA_C)
    tw, th, gap, x0, y0 = 388, 226, 24, 48, 428
    for i, (letra, nome, sub, cor) in enumerate(ATALHOS):
        x, y = x0 + (i % 2) * (tw + gap), y0 + (i // 2) * (th + gap)
        rr(d, [x, y, x + tw, y + th], 24, fill=FUNDO_C, outline=TINTA_C, width=5)
        rr(d, [x + 26, y + 26, x + 126, y + 126], 20, fill=cor)
        d.text((x + 76, y + 76), letra, font=f(B, 54), fill=BRANCO, anchor="mm")
        d.text((x + 26, y + th - 82), nome, font=f(B, 37), fill=TINTA_C)
        d.text((x + 26, y + th - 40), sub, font=f(R, 23), fill=CINZA_C)
    rr(d, [48, 1448, W - 48, 1552], 24, fill=TINTA_C)
    d.text((W // 2, 1500), "+  Adicionar atalho", font=f(B, 38), fill=AMARELO, anchor="mm")
    img.save(os.path.join(OUT, "direcao-c-1-celular.png"))

def c_auto():
    W, H = 1600, 900
    img = Image.new("RGB", (W, H), FUNDO_C); d = ImageDraw.Draw(img)
    d.rectangle([0, 0, 150, H], fill=TINTA_C)
    rr(d, [24, 52, 126, 154], 26, fill=AMARELO)
    d.polygon([(58, 76), (58, 130), (100, 103)], fill=TINTA_C)
    for i, letra in enumerate(["M", "T", "N"]):
        d.text((75, 300 + i * 170), letra, font=f(B, 46), fill=BRANCO, anchor="mm")
    d.text((75, H - 66), "9:41", font=f(B, 36), fill=BRANCO, anchor="mm")
    d.text((206, 48), "CarFree", font=f(B, 64), fill=TINTA_C)
    d.text((208, 128), "Grátis, sem mensalidade", font=f(B, 30), fill=ROXO_C)
    rr(d, [W - 430, 52, W - 56, 140], 20, fill=AMARELO, outline=TINTA_C, width=4)
    d.text((W - 243, 96), "Carro parado", font=f(B, 32), fill=TINTA_C, anchor="mm")
    for i, (letra, nome, sub, cor) in enumerate(ATALHOS[:4]):
        y = 190 + i * 142
        rr(d, [206, y, W - 56, y + 122], 24, fill=FUNDO_C, outline=TINTA_C, width=5)
        rr(d, [234, y + 15, 326, y + 107], 20, fill=cor)
        d.text((280, y + 61), letra, font=f(B, 48), fill=BRANCO, anchor="mm")
        d.text((360, y + 22), nome, font=f(B, 47), fill=TINTA_C)
        d.text((362, y + 80), sub, font=f(R, 27), fill=CINZA_C)
        d.text((W - 116, y + 61), "›", font=f(B, 66), fill=TINTA_C, anchor="mm")
    ticker(img, 206, H - 110, W - 262, 70, AMARELO, TINTA_C, rad=16, size=29)
    img.save(os.path.join(OUT, "direcao-c-2-android-auto.png"))

def c_splash():
    W, H = 900, 1600
    img = Image.new("RGB", (W, H), FUNDO_C); d = ImageDraw.Draw(img)
    d.rectangle([0, 0, W, 18], fill=ROXO_C)
    rr(d, [48, 56, 284, 118], 14, fill=TINTA_C)
    d.text((166, 87), "PUBLICIDADE", font=f(B, 24), fill=AMARELO, anchor="mm")
    d.text((48, 250), "RMS", font=f(B, 170), fill=ROXO_C)
    d.text((48, 420), "CORRETORA", font=f(B, 104), fill=TINTA_C)
    d.rectangle([48, 556, 300, 572], fill=AMARELO)
    d.text((48, 612), "Ter seguro é estar seguro.", font=f(B, 42), fill=TINTA_C)
    d.text((48, 668), "A gente faz o seu.", font=f(B, 42), fill=TINTA_C)
    y = 770
    for s in SERVICOS:
        rr(d, [48, y, W - 48, y + 104], 20, fill=FUNDO_C, outline=TINTA_C, width=5)
        d.ellipse([82, y + 34, 118, y + 70], fill=ROXO_C)
        d.text((150, y + 52), s, font=f(B, 38), fill=TINTA_C, anchor="lm")
        y += 128
    d.text((48, y + 20), "Cariacica/ES  •  WhatsApp (27) 99809-8339", font=f(B, 30), fill=CINZA_C)
    rr(d, [48, y + 84, W - 48, y + 196], 20, fill=AMARELO, outline=TINTA_C, width=5)
    d.text((W // 2, y + 140), "rmscorretora.com.br", font=f(B, 42), fill=TINTA_C, anchor="mm")
    fechar_e_progresso(d, W, H, CINZA_C, ROXO_C, (225, 225, 232))
    img.save(os.path.join(OUT, "direcao-c-3-banner-rms-3s.png"))

if __name__ == "__main__":
    a_celular(); a_auto(); a_splash()
    b_celular(); b_auto(); b_splash()
    c_celular(); c_auto(); c_splash()
    print("9 mockups v2 gerados em", OUT)
