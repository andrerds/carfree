#!/usr/bin/env python3
"""
Mockups v4 do CarFree — fiéis ao código: biblioteca larga/panorâmica
(responsivo), banner RMS de 3s com logo oficial e tela de instalação.
Favicons originais só para a prévia local (fora do git, ver .gitignore).
"""
import io, pathlib, subprocess
from PIL import Image, ImageDraw, ImageFilter, ImageFont

RAIZ = pathlib.Path(__file__).resolve().parent.parent
DESIGN, ASSETS = RAIZ / "design", RAIZ / "assets"
FB = "/usr/share/fonts/truetype/noto/NotoSans-Bold.ttf"
FR = "/usr/share/fonts/truetype/noto/NotoSans-Regular.ttf"
FUNDO = (5, 6, 11); TEXTO = (245, 246, 250); SUAVE = (167, 171, 192)
FRACO = (110, 114, 136); AMARELO = (255, 184, 1); ROXO = (91, 60, 196)
ROSA = (193, 59, 143); ESCURO = (23, 16, 46); VERMELHO = (255, 107, 97)

ATALHOS = [("YouTube", "youtube.com", 0), ("Pluto TV (grátis)", "pluto.tv", 1),
           ("CazéTV ao vivo", "youtube.com", 1), ("SBT ao vivo", "youtube.com", 1),
           ("Record ao vivo", "youtube.com", 1), ("Twitch", "twitch.tv", 1),
           ("Netflix", "netflix.com", 0), ("Prime Video", "primevideo.com", 0),
           ("Vimeo", "vimeo.com", 0), ("Spotify", "open.spotify.com", 0)]

def fonte(tam, bold=True):
    return ImageFont.truetype(FB if bold else FR, tam)

def favicon(host):
    try:
        dados = subprocess.run(
            ["curl", "-sL", f"https://www.google.com/s2/favicons?domain={host}&sz=128"],
            capture_output=True, timeout=20).stdout
        return Image.open(io.BytesIO(dados)).convert("RGBA")
    except Exception:
        return None

ICONES = {h: favicon(h) for _, h, _ in ATALHOS}

def fundo(w, h):
    img = Image.new("RGB", (w, h), FUNDO)
    camada = Image.new("RGBA", (w, h), (0, 0, 0, 0))
    d = ImageDraw.Draw(camada)
    d.ellipse([w * 0.45, -h * 0.42, w * 1.25, h * 0.28], fill=ROXO + (64,))
    d.ellipse([-w * 0.35, h * 0.72, w * 0.3, h * 1.35], fill=ROSA + (36,))
    return Image.alpha_composite(img.convert("RGBA"),
                                 camada.filter(ImageFilter.GaussianBlur(90)))

def vidro(img, caixa, raio=36, alfa=16):
    camada = Image.new("RGBA", img.size, (0, 0, 0, 0))
    dc = ImageDraw.Draw(camada)
    dc.rounded_rectangle(caixa, radius=raio, fill=(255, 255, 255, alfa),
                         outline=(255, 255, 255, 34), width=2)
    img.alpha_composite(camada)

def icone(img, host, cx, cy, tam):
    d = ImageDraw.Draw(img)
    d.rounded_rectangle([cx - tam // 2, cy - tam // 2, cx + tam // 2, cy + tam // 2],
                        radius=int(tam * 0.32), fill=(245, 246, 250, 255))
    ico = ICONES.get(host)
    if ico:
        lado = int(tam * 0.68)
        img.alpha_composite(ico.resize((lado, lado)), (cx - lado // 2, cy - lado // 2))

def faixa_rms(img, x, y, w, h=92):
    d = ImageDraw.Draw(img)
    d.rounded_rectangle([x, y, x + w, y + h], radius=28, fill=AMARELO + (255,))
    logo = Image.open(ASSETS / "rms-logo.png").convert("RGBA")
    lw, lh = 150, int(150 * logo.height / logo.width)
    d.rounded_rectangle([x + 16, y + (h - lh - 16) // 2, x + 16 + lw + 20, y + (h + lh + 16) // 2],
                        radius=18, fill=(255, 255, 255, 255))
    img.alpha_composite(logo.resize((lw, lh)), (x + 26, y + (h - lh) // 2))
    d = ImageDraw.Draw(img)
    d.rounded_rectangle([x + 206, y + h // 2 - 17, x + 356, y + h // 2 + 17],
                        radius=17, fill=ESCURO + (255,))
    d.text((x + 281, y + h // 2), "PUBLICIDADE", font=fonte(19), fill=AMARELO, anchor="mm")
    d.text((x + 380, y + h // 2),
           "Planos de saúde e seguros em Cariacica/ES  •  WhatsApp (27) 99809-8339  •  rmscorretora.com.br",
           font=fonte(27), fill=ESCURO, anchor="lm")

# ---------- 1) Biblioteca larga/panorâmica (multimídia) ----------
W, H = 1600, 900
img = fundo(W, H); d = ImageDraw.Draw(img)
d.rounded_rectangle([48, 40, 128, 120], radius=24, fill=AMARELO + (255,))
d.polygon([(78, 62), (78, 98), (108, 80)], fill=ESCURO + (255,))
d.text((148, 52), "CarFree", font=fonte(46), fill=TEXTO)
d.text((150, 104), "Boa tarde • grátis, sem mensalidade", font=fonte(23, False), fill=SUAVE)
d.text((W - 48, 52), "14:32", font=fonte(34), fill=TEXTO, anchor="ra")
for i, rotulo in enumerate(["Instalar no carro", "Sobre"]):
    x2 = W - 48 - i * 250; x1 = x2 - (300 if i == 0 else 140)
    if i == 1: x1 = W - 48 - 300 - 16 - 140; x2 = x1 + 140
    vidro(img, [x1, 100, x2, 152], raio=26); d = ImageDraw.Draw(img)
    d.text(((x1 + x2) // 2, 126), rotulo, font=fonte(21), fill=TEXTO, anchor="mm")

# Continue de onde parou
vidro(img, [48, 178, W - 48, 330], raio=42, alfa=24)
icone(img, "youtube.com", 150, 254, 108); d = ImageDraw.Draw(img)
d.text((232, 204), "CONTINUE DE ONDE PAROU", font=fonte(20), fill=AMARELO)
d.text((232, 234), "YouTube", font=fonte(42), fill=TEXTO)
d.text((232, 288), "youtube.com • parou em 12:34", font=fonte(24, False), fill=SUAVE)
d.ellipse([W - 170, 208, W - 78, 300], fill=AMARELO + (255,))
d.polygon([(W - 138, 232), (W - 138, 276), (W - 102, 254)], fill=ESCURO + (255,))

d.text((54, 362), "Canais ao vivo", font=fonte(30), fill=TEXTO)
cols, gap, x0, y0 = 5, 18, 48, 412
cw = (W - 96 - gap * (cols - 1)) // cols; ch = 238
for i, (nome, host, vivo) in enumerate(ATALHOS[:5]):
    x = x0 + i * (cw + gap)
    vidro(img, [x, y0, x + cw, y0 + ch], raio=36)
    icone(img, host, x + 72, y0 + 72, 96); d = ImageDraw.Draw(img)
    d.text((x + 28, y0 + 140), nome, font=fonte(27), fill=TEXTO)
    d.text((x + 28, y0 + 180), host, font=fonte(20, False), fill=FRACO)
    if vivo:
        d.rounded_rectangle([x + cw - 128, y0 + 24, x + cw - 24, y0 + 62], radius=19,
                            fill=(255, 59, 48, 46))
        d.text((x + cw - 76, y0 + 43), "AO VIVO", font=fonte(17), fill=VERMELHO, anchor="mm")
faixa_rms(img, 48, H - 140, W - 96)
img.convert("RGB").save(DESIGN / "v4-1-biblioteca-panoramica.png")

# ---------- 2) Banner RMS 3s com logo oficial ----------
W, H = 900, 1400
img = fundo(W, H); d = ImageDraw.Draw(img)
vidro(img, [44, 300, W - 44, 1130], raio=52, alfa=16); d = ImageDraw.Draw(img)
d.rounded_rectangle([W // 2 - 110, 348, W // 2 + 110, 396], radius=24, fill=AMARELO + (255,))
d.text((W // 2, 372), "PUBLICIDADE", font=fonte(21), fill=ESCURO, anchor="mm")
logo = Image.open(ASSETS / "rms-logo-claro.png").convert("RGBA")
lw = 560; lh = int(lw * logo.height / logo.width)
img.alpha_composite(logo.resize((lw, lh)), ((W - lw) // 2, 430)); d = ImageDraw.Draw(img)
d.text((W // 2, 700), "Ter seguro é estar seguro.\nA gente faz o seu.",
       font=fonte(33, False), fill=SUAVE, anchor="ma", align="center")
servicos = ["Planos de saúde", "Seguro auto", "Seguro residencial", "Seguro empresarial"]
for i, s in enumerate(servicos):
    x = 84 + (i % 2) * 376; y = 830 + (i // 2) * 96
    vidro(img, [x, y, x + 356, y + 80], raio=26, alfa=18); d = ImageDraw.Draw(img)
    d.text((x + 178, y + 40), s, font=fonte(25), fill=TEXTO, anchor="mm")
d.rounded_rectangle([W // 2 - 190, 1046, W // 2 + 190, 1122], radius=38, fill=AMARELO + (255,))
# (CTA dentro do cartão, contato abaixo dele)
d.text((W // 2, 1084), "Conhecer a RMS  ›", font=fonte(29), fill=ESCURO, anchor="mm")
d.text((W // 2, 1170), "Cariacica/ES • WhatsApp (27) 99809-8339\nrmscorretora.com.br",
       font=fonte(26, False), fill=SUAVE, anchor="ma", align="center")
d.text((W - 44, 70), "Fechar x", font=fonte(27), fill=SUAVE, anchor="ra")
d.rectangle([0, H - 8, W, H], fill=(255, 255, 255, 30))
d.rectangle([0, H - 8, int(W * 0.45), H], fill=AMARELO + (255,))
img.convert("RGB").save(DESIGN / "v4-2-banner-rms-logo.png")

# ---------- 3) Como instalar no carro ----------
W, H = 900, 1500
img = fundo(W, H); d = ImageDraw.Draw(img)
vidro(img, [44, 56, 136, 148], raio=46); d = ImageDraw.Draw(img)
d.text((90, 102), "‹", font=fonte(52), fill=TEXTO, anchor="mm")
d.text((164, 62), "Como instalar no carro", font=fonte(40), fill=TEXTO)
d.text((166, 116), "6 passos • uns 2 minutos • sem mensalidade", font=fonte(24, False), fill=SUAVE)
passos = [
    ("Baixe o CarFree", "Baixe o carfree.apk na página do projeto no GitHub (Releases). Grátis, sem cadastro."),
    ("Permita a instalação", "Abra o arquivo, ligue “Permitir desta fonte” e instale. Normal fora da Play Store."),
    ("Monte sua biblioteca", "YouTube e canais ao vivo já vêm prontos. Adicione seus sites e faça login uma vez."),
    ("Conecte o celular ao carro", "Carro parado, conecte como você já usa o Android Auto: cabo ou sem fio."),
    ("Ative na multimídia", "Procure o CarFree na lista do Android Auto. Não achou? Ligue “Fontes desconhecidas”."),
    ("Toque e assista", "Toque no atalho na tela do carro: abre no celular, de onde você parou."),
]
y = 196
for i, (titulo, texto) in enumerate(passos):
    vidro(img, [44, y, W - 44, y + 168], raio=36); d = ImageDraw.Draw(img)
    d.ellipse([76, y + 32, 160, y + 116], fill=AMARELO + (255,))
    d.text((118, y + 74), str(i + 1), font=fonte(38), fill=ESCURO, anchor="mm")
    d.text((192, y + 30), titulo, font=fonte(31), fill=TEXTO)
    # quebra simples em 2 linhas
    palavras, linhas, atual = texto.split(), [], ""
    for p in palavras:
        if d.textlength(atual + " " + p, font=fonte(24, False)) > 600 and atual:
            linhas.append(atual); atual = p
        else:
            atual = (atual + " " + p).strip()
    linhas.append(atual)
    for j, linha in enumerate(linhas[:3]):
        d.text((192, y + 78 + j * 34), linha, font=fonte(24, False), fill=(232, 234, 242))
    y += 188
faixa_rms(img, 44, H - 140, W - 88)
img.convert("RGB").save(DESIGN / "v4-3-instalar-no-carro.png")
print("mockups v4 gerados")
