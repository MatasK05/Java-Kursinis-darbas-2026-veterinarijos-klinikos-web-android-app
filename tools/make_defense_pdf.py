#builds Gynimo_atmintine.pdf in the repo root
#usage: python -I tools/make_defense_pdf.py   (needs: pip install reportlab)
import os
import sys
from xml.sax.saxutils import escape

from reportlab.graphics.shapes import Drawing, Line, Polygon, Rect, String
from reportlab.lib import colors
from reportlab.lib.enums import TA_CENTER
from reportlab.lib.pagesizes import A4
from reportlab.lib.styles import ParagraphStyle
from reportlab.lib.units import mm
from reportlab.pdfbase import pdfmetrics
from reportlab.pdfbase.ttfonts import TTFont
from reportlab.platypus import (BaseDocTemplate, CondPageBreak, Frame, KeepTogether, NextPageTemplate, PageBreak,
                                PageTemplate, Paragraph, Spacer, Table, TableStyle)

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
OUTPUT = os.path.join(ROOT, "Gynimo_atmintine.pdf")
FONTS = r"C:\Windows\Fonts"

TEAL = colors.HexColor("#2f6f6a")
TEAL_DARK = colors.HexColor("#1f4f4b")
TEAL_LIGHT = colors.HexColor("#e3efed")
CREAM = colors.HexColor("#fbf7f0")
TERRA = colors.HexColor("#d9734e")
TERRA_LIGHT = colors.HexColor("#fbe6dc")
INK = colors.HexColor("#26302f")
GREY = colors.HexColor("#6b7775")
LINE = colors.HexColor("#cfd8d6")
GREEN_LIGHT = colors.HexColor("#dcefd9")
YELLOW_LIGHT = colors.HexColor("#fff4cc")

pdfmetrics.registerFont(TTFont("UI", os.path.join(FONTS, "segoeui.ttf")))
pdfmetrics.registerFont(TTFont("UIB", os.path.join(FONTS, "segoeuib.ttf")))
pdfmetrics.registerFont(TTFont("UIL", os.path.join(FONTS, "segoeuisl.ttf")))
pdfmetrics.registerFont(TTFont("Mono", os.path.join(FONTS, "consola.ttf")))
pdfmetrics.registerFont(TTFont("MonoB", os.path.join(FONTS, "consolab.ttf")))
pdfmetrics.registerFontFamily("UI", normal="UI", bold="UIB", italic="UI", boldItalic="UIB")

PAGE_W, PAGE_H = A4
MARGIN = 20 * mm
FRAME_W = PAGE_W - 2 * MARGIN

BODY = ParagraphStyle("body", fontName="UI", fontSize=10.5, leading=15, textColor=INK, spaceAfter=6)
SMALL = ParagraphStyle("small", parent=BODY, fontSize=9, leading=12.5, spaceAfter=0)
CELL = ParagraphStyle("cell", parent=BODY, fontSize=9.3, leading=12.8, spaceAfter=0)
CELL_HEAD = ParagraphStyle("cellhead", parent=CELL, fontName="UIB", textColor=colors.white)
CODE = ParagraphStyle("code", fontName="Mono", fontSize=8.8, leading=12.2, textColor=TEAL_DARK)
H1 = ParagraphStyle("h1", fontName="UIB", fontSize=19, leading=24, textColor=colors.white)
H2 = ParagraphStyle("h2", fontName="UIB", fontSize=13.5, leading=18, textColor=TEAL_DARK, spaceBefore=10, spaceAfter=5, keepWithNext=1)
H3 = ParagraphStyle("h3", fontName="UIB", fontSize=11, leading=15, textColor=TERRA, spaceBefore=6, spaceAfter=3, keepWithNext=1)
LABEL = ParagraphStyle("label", fontName="UIB", fontSize=9.5, leading=13, textColor=TEAL, spaceBefore=5, keepWithNext=1)


#---------- small building blocks ----------

def p(text, style=BODY):
    return Paragraph(text, style)


def h1(number, title):
    #coloured band with the chapter title
    cell = Paragraph(("<font color='#fbe6dc'>%s</font>&nbsp;&nbsp;%s" % (number, title)) if number else title, H1)
    table = Table([[cell]], colWidths=[FRAME_W])
    table.setStyle(TableStyle([
        ("BACKGROUND", (0, 0), (-1, -1), TEAL),
        ("LEFTPADDING", (0, 0), (-1, -1), 14),
        ("TOPPADDING", (0, 0), (-1, -1), 10),
        ("BOTTOMPADDING", (0, 0), (-1, -1), 12),
    ]))
    return [table, Spacer(1, 10)]


def h2(text):
    #moves to the next page when there is no room for the heading and some content
    return KeepTogether([CondPageBreak(130), Paragraph(text, H2)])


def h3(text):
    return KeepTogether([CondPageBreak(90), Paragraph(text, H3)])


def section_label(text):
    return KeepTogether([CondPageBreak(80), Paragraph(text, LABEL)])


def bullets(items, style=BODY):
    rows = []
    for item in items:
        rows.append([Paragraph("<font color='#d9734e'>●</font>", style), Paragraph(item, style)])
    table = Table(rows, colWidths=[12, FRAME_W - 12])
    table.setStyle(TableStyle([
        ("VALIGN", (0, 0), (-1, -1), "TOP"),
        ("LEFTPADDING", (0, 0), (-1, -1), 0),
        ("RIGHTPADDING", (0, 0), (-1, -1), 0),
        ("TOPPADDING", (0, 0), (-1, -1), 0),
        ("BOTTOMPADDING", (0, 0), (-1, -1), 1),
    ]))
    return table


def steps(items):
    rows = []
    for index, item in enumerate(items, 1):
        badge = Paragraph("<font color='white'><b>%d</b></font>" % index, ParagraphStyle("b", parent=CELL, alignment=TA_CENTER))
        rows.append([badge, Paragraph(item, BODY)])
    table = Table(rows, colWidths=[20, FRAME_W - 28])
    style = [
        ("VALIGN", (0, 0), (-1, -1), "TOP"),
        ("LEFTPADDING", (1, 0), (1, -1), 8),
        ("TOPPADDING", (0, 0), (-1, -1), 2),
        ("BOTTOMPADDING", (0, 0), (-1, -1), 3),
    ]
    for row in range(len(rows)):
        style.append(("BACKGROUND", (0, row), (0, row), TEAL))
    table.setStyle(TableStyle(style))
    return table


def code(text):
    lines = [escape(line).replace(" ", "&nbsp;") for line in text.strip("\n").split("\n")]
    cell = Paragraph("<br/>".join(lines), CODE)
    table = Table([[cell]], colWidths=[FRAME_W])
    table.setStyle(TableStyle([
        ("BACKGROUND", (0, 0), (-1, -1), TEAL_LIGHT),
        ("LINEBEFORE", (0, 0), (0, -1), 3, TEAL),
        ("LEFTPADDING", (0, 0), (-1, -1), 10),
        ("TOPPADDING", (0, 0), (-1, -1), 7),
        ("BOTTOMPADDING", (0, 0), (-1, -1), 8),
    ]))
    return KeepTogether([table, Spacer(1, 7)])


def callout(title, text, color=TERRA, background=TERRA_LIGHT):
    content = [Paragraph("<b>%s</b>" % title, ParagraphStyle("ct", parent=BODY, textColor=color, spaceAfter=2))]
    if isinstance(text, str):
        content.append(Paragraph(text, ParagraphStyle("cb", parent=BODY, spaceAfter=0)))
    else:
        content.append(text)
    table = Table([[content]], colWidths=[FRAME_W])
    table.setStyle(TableStyle([
        ("BACKGROUND", (0, 0), (-1, -1), background),
        ("LINEBEFORE", (0, 0), (0, -1), 4, color),
        ("LEFTPADDING", (0, 0), (-1, -1), 12),
        ("RIGHTPADDING", (0, 0), (-1, -1), 10),
        ("TOPPADDING", (0, 0), (-1, -1), 8),
        ("BOTTOMPADDING", (0, 0), (-1, -1), 9),
    ]))
    return KeepTogether([table, Spacer(1, 8)])


def grid(rows, widths, header=True, zebra=True):
    #rows are lists of strings (paragraph markup allowed)
    data = []
    for index, row in enumerate(rows):
        style = CELL_HEAD if header and index == 0 else CELL
        data.append([Paragraph(str(value), style) for value in row])
    total = sum(widths)
    table = Table(data, colWidths=[FRAME_W * width / total for width in widths], repeatRows=1 if header else 0)
    style = [
        ("VALIGN", (0, 0), (-1, -1), "TOP"),
        ("GRID", (0, 0), (-1, -1), 0.4, LINE),
        ("LEFTPADDING", (0, 0), (-1, -1), 6),
        ("RIGHTPADDING", (0, 0), (-1, -1), 6),
        ("TOPPADDING", (0, 0), (-1, -1), 4),
        ("BOTTOMPADDING", (0, 0), (-1, -1), 5),
    ]
    if header:
        style.append(("BACKGROUND", (0, 0), (-1, 0), TEAL))
    start = 1 if header else 0
    if zebra:
        for row in range(start, len(data)):
            if (row - start) % 2 == 1:
                style.append(("BACKGROUND", (0, row), (-1, row), CREAM))
    table.setStyle(TableStyle(style))
    return KeepTogether([table, Spacer(1, 9)]) if len(rows) <= 12 else table


def labelled(label, content):
    return [section_label(label), content if not isinstance(content, str) else p(content)]


#---------- diagrams ----------

def box(drawing, x, y, width, height, lines, fill=TEAL_LIGHT, stroke=TEAL, title_color=TEAL_DARK, bold_first=True):
    drawing.add(Rect(x, y, width, height, rx=7, ry=7, fillColor=fill, strokeColor=stroke, strokeWidth=1.2))
    line_height = 12.5
    top = y + height / 2 + (len(lines) - 1) * line_height / 2 - 3
    for index, text in enumerate(lines):
        font = "UIB" if index == 0 and bold_first else "UI"
        size = 10.5 if index == 0 and bold_first else 8.6
        color = title_color if index == 0 else INK
        drawing.add(String(x + width / 2, top - index * line_height, text, fontName=font, fontSize=size,
                           fillColor=color, textAnchor="middle"))


def arrow(drawing, x1, y1, x2, y2, color=TERRA, width=1.6, dashed=False):
    line = Line(x1, y1, x2, y2, strokeColor=color, strokeWidth=width)
    if dashed:
        line.strokeDashArray = [4, 3]
    drawing.add(line)
    dx = x2 - x1
    dy = y2 - y1
    length = (dx * dx + dy * dy) ** 0.5
    ux = dx / length
    uy = dy / length
    size = 7
    left = (x2 - ux * size - uy * size * 0.55, y2 - uy * size + ux * size * 0.55)
    right = (x2 - ux * size + uy * size * 0.55, y2 - uy * size - ux * size * 0.55)
    drawing.add(Polygon([x2, y2, left[0], left[1], right[0], right[1]], fillColor=color, strokeColor=color))


def label(drawing, x, y, text, size=8.4, color=TERRA, anchor="middle", font="UIB"):
    drawing.add(String(x, y, text, fontName=font, fontSize=size, fillColor=color, textAnchor=anchor))


def architecture_diagram():
    drawing = Drawing(FRAME_W, 270)
    #background zone for the computer
    drawing.add(Rect(150, 4, FRAME_W - 152, 262, rx=10, ry=10, fillColor=CREAM, strokeColor=LINE, strokeWidth=1))
    label(drawing, 162, 252, "TAVO KOMPIUTERIS (Windows) – viskas be konteinerių", 8.2, GREY, "start")
    #emulator zone
    drawing.add(Rect(2, 120, 136, 120, rx=10, ry=10, fillColor=colors.white, strokeColor=LINE, strokeWidth=1))
    label(drawing, 70, 226, "EMULIATORIUS", 8.2, GREY)
    box(drawing, 12, 134, 116, 82, ["Android", "programėlė", "savininkui ir", "prižiūrėtojui"])
    box(drawing, 182, 150, 140, 80, ["Backend", "Spring Boot REST API", "klauso :8080", "viduje: core modulis"])
    box(drawing, 182, 30, 140, 80, ["Desktop", "JavaFX programa", "adminui ir vadovui", "viduje: core modulis"])
    box(drawing, 372, 86, 118, 90, ["MariaDB", "(XAMPP MySQL)", "klauso :3306", "bazė kursinis_mkam"],
        fill=TERRA_LIGHT, stroke=TERRA, title_color=TERRA)
    arrow(drawing, 128, 186, 182, 190)
    label(drawing, 155, 200, "HTTP + JSON", 7.6)
    label(drawing, 155, 172, "10.0.2.2:8080", 7.2, GREY, font="UI")
    arrow(drawing, 322, 182, 372, 150)
    label(drawing, 352, 176, "JDBC", 7.6)
    arrow(drawing, 322, 70, 372, 112)
    label(drawing, 352, 76, "JDBC", 7.6)
    label(drawing, 431, 66, "localhost:3306", 7.4, GREY, font="UI")
    label(drawing, 252, 128, "nesikalba tarpusavyje", 7.6, GREY, font="UI")
    return drawing


def request_trip_diagram():
    drawing = Drawing(FRAME_W, 120)
    names = [["Android", "ServiceActivity"], ["HTTP", "POST /api/", "reservations"], ["Backend", "Reservation-", "Controller"],
             ["core", "Reservation-", "Service"], ["Hibernate", "INSERT INTO", "reservations"], ["MariaDB", "eilutė", "įrašyta"]]
    width = 70
    gap = (FRAME_W - width * len(names)) / (len(names) - 1)
    for index, lines in enumerate(names):
        x = index * (width + gap)
        fill = TERRA_LIGHT if index == len(names) - 1 else TEAL_LIGHT
        stroke = TERRA if index == len(names) - 1 else TEAL
        box(drawing, x, 40, width, 62, lines, fill=fill, stroke=stroke)
        if index < len(names) - 1:
            arrow(drawing, x + width + 1, 71, x + width + gap - 1, 71)
    label(drawing, FRAME_W / 2, 16, "atsakymas grįžta tuo pačiu keliu atgal: 201 Created + JSON → Android parodo pranešimą", 8.4, GREY, font="UI")
    arrow(drawing, FRAME_W - 30, 30, 30, 30, color=GREY, width=1, dashed=True)
    return drawing


def login_sequence_diagram():
    drawing = Drawing(FRAME_W, 360)
    columns = {"android": 60, "backend": 250, "db": 430}
    titles = {"android": ["Android", "LoginActivity"], "backend": ["Backend", "AuthController"], "db": ["MariaDB", "app_users"]}
    for key, x in columns.items():
        fill = TERRA_LIGHT if key == "db" else TEAL_LIGHT
        stroke = TERRA if key == "db" else TEAL
        box(drawing, x - 55, 318, 110, 38, titles[key], fill=fill, stroke=stroke)
        line = Line(x, 318, x, 8, strokeColor=LINE, strokeWidth=1.2)
        line.strokeDashArray = [3, 3]
        drawing.add(line)
    messages = [
        ("android", "backend", "1. POST /api/auth/login  {username, password}"),
        ("backend", "db", "2. ieško naudotojo pagal username"),
        ("db", "backend", "3. grąžina password_hash ($2a$12$...)"),
        ("backend", "backend", "4. BCrypt.checkpw – ar slaptažodis tinka?"),
        ("backend", "backend", "5. SessionTokens.create → atsitiktinis UUID"),
        ("backend", "android", "6. 200 OK  {token, user}"),
        ("android", "backend", "7. GET /api/reservations   Authorization: <token>"),
        ("backend", "db", "8. įkelia naudotoją pagal id (ar neužblokuotas?)"),
        ("backend", "android", "9. 200 OK – tik šio naudotojo rezervacijos"),
    ]
    y = 296
    for source, target, text in messages:
        x1 = columns[source]
        x2 = columns[target]
        if source == target:
            drawing.add(Rect(x1 - 4, y - 12, 8, 20, fillColor=TERRA, strokeColor=TERRA))
            label(drawing, x1 + 12, y - 4, text, 8.2, INK, "start", "UI")
        else:
            arrow(drawing, x1, y - 6, x2 + (-6 if x2 > x1 else 6), y - 6, color=TEAL if x2 < x1 else TERRA, width=1.3)
            label(drawing, (x1 + x2) / 2, y + 1, text, 8.2, INK, "middle", "UI")
        y -= 33
        if text.startswith("6."):
            drawing.add(Line(8, y + 12, FRAME_W - 8, y + 12, strokeColor=TERRA, strokeWidth=0.6, strokeDashArray=[2, 2]))
            label(drawing, FRAME_W - 8, y + 16, "toliau – kiekviena užklausa", 7.6, TERRA, "end", "UI")
    return drawing


def status_diagram():
    drawing = Drawing(FRAME_W, 190)
    width = 104
    top = 118
    names = [("PENDING", "Laukia patvirtinimo"), ("CONFIRMED", "Patvirtinta"), ("IN_PROGRESS", "Vykdoma"), ("COMPLETED", "Įvykdyta")]
    gap = (FRAME_W - width * 4) / 3
    for index, (code_name, title) in enumerate(names):
        x = index * (width + gap)
        fill = GREEN_LIGHT if code_name == "COMPLETED" else TEAL_LIGHT
        box(drawing, x, top, width, 48, [title, code_name], fill=fill)
        if index < 3:
            arrow(drawing, x + width + 1, top + 24, x + width + gap - 1, top + 24)
    label(drawing, width + gap / 2, top + 54, "teikėjas", 7.6, TERRA)
    label(drawing, 2 * width + 1.5 * gap, top + 54, "„Pradėti“", 7.6, TERRA)
    label(drawing, 3 * width + 2.5 * gap, top + 54, "„Baigti“", 7.6, TERRA)
    box(drawing, 0, 14, width, 44, ["Atmesta", "REJECTED"], fill=TERRA_LIGHT, stroke=TERRA, title_color=TERRA)
    box(drawing, width + gap + 50, 14, width + 20, 44, ["Atšaukta", "CANCELLED"], fill=TERRA_LIGHT, stroke=TERRA, title_color=TERRA)
    arrow(drawing, width / 2, top, width / 2, 58)
    label(drawing, width / 2 + 6, 88, "teikėjas", 7.6, TERRA, "start")
    cancel_x = width + gap + 50 + (width + 20) / 2
    arrow(drawing, width - 10, top, cancel_x - 20, 58)
    arrow(drawing, width + gap + width / 2, top, cancel_x + 6, 58)
    label(drawing, cancel_x + 34, 88, "savininkas arba teikėjas", 7.6, TERRA, "start")
    return drawing


def slot_timeline():
    drawing = Drawing(FRAME_W, 168)
    left = 40
    right = FRAME_W - 10
    bar = 120
    step = (right - left) / 8

    def x_of(hour):
        return left + (hour - 9) * step

    drawing.add(Rect(left, bar, right - left, 22, fillColor=GREEN_LIGHT, strokeColor=TEAL, strokeWidth=1))
    drawing.add(Rect(x_of(12), bar, step, 22, fillColor=colors.HexColor("#d7d7d7"), strokeColor=TEAL, strokeWidth=1))
    label(drawing, x_of(12.5), bar + 8, "pertrauka", 7.8, INK, font="UI")
    drawing.add(Rect(x_of(10), bar, step, 22, fillColor=YELLOW_LIGHT, strokeColor=TERRA, strokeWidth=1))
    label(drawing, x_of(10.5), bar + 8, "2 rezerv.", 7.8, TERRA)
    for hour in range(9, 18):
        label(drawing, x_of(hour), bar + 28, "%d:00" % hour, 7.6, GREY, font="UI")
    label(drawing, 4, bar + 8, "Darbas", 7.8, TEAL_DARK, "start")
    label(drawing, 4, bar - 18, "Kandidatai (paslauga 60 min.):", 7.8, TEAL_DARK, "start")
    candidates = [(9.0, "laisva"), (9.5, "užimta (2 iš 2 vietų)"), (11.0, "laisva"), (11.5, "kerta pertrauką"), (13.0, "laisva")]
    y = bar - 38
    for begin, verdict in candidates:
        color = TEAL if verdict == "laisva" else TERRA
        drawing.add(Rect(x_of(begin), y, step, 12, fillColor=colors.white, strokeColor=color, strokeWidth=1.2))
        label(drawing, x_of(begin) + step + 5, y + 3, "%s–%s %s" % (fmt(begin), fmt(begin + 1), verdict), 7.4, color, "start", "UI")
        y -= 17
    return drawing


def fmt(hour):
    whole = int(hour)
    minutes = int(round((hour - whole) * 60))
    return "%d:%02d" % (whole, minutes)


#---------- page decoration ----------

def on_page(canvas, doc):
    canvas.saveState()
    canvas.setFillColor(TEAL)
    canvas.rect(0, PAGE_H - 6, PAGE_W, 6, fill=1, stroke=0)
    canvas.setFont("UI", 8)
    canvas.setFillColor(GREY)
    canvas.drawString(MARGIN, PAGE_H - 14 * mm, "Gyvūnų priežiūros sistema – gynimo atmintinė")
    canvas.drawRightString(PAGE_W - MARGIN, 11 * mm, "%d psl." % doc.page)
    canvas.setStrokeColor(LINE)
    canvas.line(MARGIN, PAGE_H - 15.5 * mm, PAGE_W - MARGIN, PAGE_H - 15.5 * mm)
    canvas.restoreState()


def on_cover(canvas, doc):
    canvas.saveState()
    canvas.setFillColor(TEAL)
    canvas.rect(0, PAGE_H * 0.45, PAGE_W, PAGE_H * 0.55, fill=1, stroke=0)
    #paw
    canvas.setFillColor(colors.HexColor("#f2c4a8"))
    cx = PAGE_W / 2
    cy = PAGE_H * 0.8
    canvas.ellipse(cx - 34, cy - 40, cx + 34, cy + 10, fill=1, stroke=0)
    for dx, dy in ((-44, 22), (-18, 46), (18, 46), (44, 22)):
        canvas.circle(cx + dx, cy + dy, 13, fill=1, stroke=0)
    canvas.setFillColor(colors.white)
    canvas.setFont("UIB", 30)
    canvas.drawCentredString(cx, PAGE_H * 0.62, "Gyvūnų priežiūros sistema")
    canvas.setFont("UIL", 16)
    canvas.drawCentredString(cx, PAGE_H * 0.58, "Gynimo atmintinė")
    canvas.setFont("UI", 11)
    canvas.setFillColor(colors.HexColor("#d8ebe8"))
    canvas.drawCentredString(cx, PAGE_H * 0.515, "Matas Kaminskas · PRIf-24/3 · Java kursinis darbas")
    canvas.restoreState()


#---------- content ----------

#chapter titles are searched in the finished pdf to fill the page numbers
CHAPTERS = [
    ("0", "Prisijungimo duomenys", "Visi demo prisijungimai, slaptažodžiai ir DB paskyros"),
    ("1", "Didysis paveikslas", "Iš kokių programų susideda sistema"),
    ("2", "Kaip programos jungiasi prie duomenų bazės", "DB → programa ir Android → backend ryšys (be konteinerių)"),
    ("3", "Slaptažodžiai ir prisijungimo žetonas", "BCrypt ir žetonas (bearer principas)"),
    ("4", "Vertinimo punktai", "Visi 13 punktų: kas reikalaujama, kaip veikia, kur kode, kaip parodyti"),
    ("5", "Demonstracijos scenarijus", "Gynimo eiga žingsnis po žingsnio"),
    ("6", "Paleidimas prieš gynimą", "Paleidimas ir ką daryti, jei kas neveikia"),
    ("7", "Dažni klausimai", "Klausimai ir trumpi atsakymai"),
]
PAGES = {}


def cover_story():
    story = [Spacer(1, PAGE_H * 0.55 - 12 * mm + 10)]
    story.append(p("<b>Kas šioje atmintinėje</b>", ParagraphStyle("c", parent=H2, spaceBefore=0)))
    rows = [["Skyrius", "Apie ką", "Psl."]]
    for number, title, about in CHAPTERS:
        rows.append([number, about, str(PAGES.get(title, "–"))])
    story.append(grid(rows, [1.5, 10, 1]))
    story.append(NextPageTemplate("normal"))
    story.append(PageBreak())
    return story


def chapter_logins():
    story = h1("0", "Prisijungimo duomenys")
    story.append(callout("Visų demo naudotojų slaptažodis",
                         "<font size='16'><b>Demo12345!</b></font>&nbsp;&nbsp;&nbsp;(didžioji D, gale šauktukas)", TERRA, TERRA_LIGHT))
    story.append(h2("Darbalaukio programa (JavaFX)"))
    story.append(grid([
        ["Prisijungimo vardas", "Vardas, pavardė", "Rolė", "Įmonė"],
        ["<b>demo_admin</b>", "Lina Kazlauskaitė", "Administratorius", "– (mato viską)"],
        ["<b>demo_vadovas1</b>", "Andrius Vaitkus", "Įmonės vadovas", "Laiminga letena (kirpimas, auklės)"],
        ["<b>demo_vadovas2</b>", "Rūta Stankevičienė", "Įmonės vadovas", "Sveikas snukutis (veterinarija)"],
        ["<b>demo_vadovas3</b>", "Darius Paulauskas", "Įmonės vadovas", "Letenų akademija (dresūra, vedžiojimas)"],
        ["<b>demo_vadovas4</b>", "Vytautas Mockus", "Įmonės vadovas", "Auklė Rūta (vedžiojimas, priežiūra)"],
    ], [2.6, 3, 2.4, 4]))
    story.append(h2("Android programėlė"))
    story.append(grid([
        ["Prisijungimo vardas", "Vardas, pavardė", "Rolė", "Kas ypatinga"],
        ["<b>demo_jonas</b>", "Jonas Petrauskas", "Savininkas", "Vilnius; gyvūnai Rikis (šuo) ir Murka (katė); turi rezervacijų"],
        ["<b>demo_ieva</b>", "Ieva Jankauskaitė", "Savininkė", "Kaunas; Bimas (šuo) ir Pūkis (triušis)"],
        ["<b>demo_petras</b>", "Petras Kazlauskas", "Savininkas", "Klaipėda; Reksas (didelis šuo)"],
        ["<b>demo_egle</b>", "Eglė Vasiliauskaitė", "Savininkė", "Vilnius; Kakadu (papūgėlė)"],
        ["<b>demo_rasa</b>", "Rasa Jonaitienė", "Prižiūrėtoja", "Laiminga letena, kirpėja; Jono rezervacijos – jai"],
        ["<b>demo_tomas</b>", "Tomas Kairys", "Prižiūrėtojas", "Laiminga letena, auklė"],
        ["<b>demo_greta</b>", "Greta Urbonaitė", "Prižiūrėtoja", "Sveikas snukutis, veterinarė"],
        ["<b>demo_mantas</b>", "Mantas Žukauskas", "Prižiūrėtojas", "Letenų akademija, dresuotojas"],
        ["<b>demo_ruta</b>", "Rūta Mockutė", "Prižiūrėtoja", "Auklė Rūta, vedžiojimas"],
        ["<b>demo_blokuotas</b>", "Karolis Blokuotas", "Savininkas", "<b>užblokuotas</b> – prisijungti negali (3 punktui)"],
    ], [2.6, 3, 2, 5]))
    story.append(callout("Kur kas jungiasi",
                         "Darbalaukis įleidžia tik administratorių ir vadovus. Android – tik savininkus ir prižiūrėtojus. "
                         "Kitiems parodomas aiškus pranešimas, kur jungtis – tai irgi galima parodyti per gynimą.", TEAL, TEAL_LIGHT))
    story.append(h2("Duomenų bazė ir įrankiai"))
    story.append(grid([
        ["Kas", "Prisijungimas", "Slaptažodis"],
        ["phpMyAdmin / XAMPP (administratorius)", "<b>root</b> (http://localhost/phpmyadmin, XAMPP turi veikti ir Apache)", "XAMPP pagal nutylėjimą – tuščias"],
        ["Programos DB naudotojas", "<b>kursinis_app</b>, bazė <b>kursinis_mkam</b>", "tas, kurį įrašei į database.properties"],
        ["Testinė DB (nebūtina)", "<b>kursinis_mkam_test</b>, tas pats naudotojas", "tas pats"],
        ["Backend adresas", "http://localhost:8080/api/ (Android: 10.0.2.2:8080)", "–"],
    ], [3.2, 4.4, 4]))
    story.append(p("Pastaba: DB slaptažodžio čia nerašau, nes jis sugalvojamas kiekviename kompiuteryje atskirai ir neturi "
                   "patekti į git. Jį rasi faile <i>database.properties</i> šalia <i>pom.xml</i>.", SMALL))
    story.append(PageBreak())
    return story


def chapter_overview():
    story = h1("1", "Didysis paveikslas")
    story.append(p("Sistema – tai <b>keturios atskiros programos</b>, kurios veikia tame pačiame kompiuteryje kaip "
                   "paprasti Windows procesai. Nėra Docker ar kitų konteinerių – kiekvieną programą paleidžiu pats. "
                   "Programos susikalba per <b>tinklo prievadus</b> (angl. <i>port</i>): tai tarsi buto numeriai tame "
                   "pačiame name (kompiuteryje). Kas „gyvena“ 3306 bute – duomenų bazė, 8080 bute – backend."))
    story.append(architecture_diagram())
    story.append(Spacer(1, 6))
    story.append(grid([
        ["Programa", "Kas ji", "Kur klauso / kur jungiasi", "Kas naudoja"],
        ["<b>MariaDB</b> (XAMPP)", "duomenų bazės serveris, saugo visus duomenis", "klauso prievado <b>3306</b>", "desktop ir backend"],
        ["<b>Backend</b> (Spring Boot)", "REST API – tiltas tarp Android ir DB", "klauso <b>8080</b>, jungiasi prie 3306", "Android programėlė"],
        ["<b>Desktop</b> (JavaFX)", "langų programa", "jungiasi <b>tiesiai</b> prie 3306", "administratorius, įmonės vadovas"],
        ["<b>Android</b> (emuliatorius)", "telefono programėlė", "jungiasi prie <b>10.0.2.2:8080</b>", "savininkas, prižiūrėtojas"],
    ], [2.2, 3, 3, 2.6]))
    story.append(callout("Svarbiausia mintis",
                         "Desktop ir backend <b>nesikalba tarpusavyje</b>. Abu turi tą patį <b>core</b> modulį (bendros "
                         "taisyklės ir Hibernate esybės) ir abu jungiasi prie <b>tos pačios</b> duomenų bazės. Todėl tai, "
                         "ką vadovas pakeičia darbalaukyje, Android programėlė iškart mato – nes abu skaito tą pačią lentelę."))
    story.append(h2("Kodėl Android nesijungia prie DB tiesiogiai?"))
    story.append(bullets([
        "Tada DB slaptažodį reikėtų laikyti telefone – kas turi programėlę, tas galėtų jį ištraukti ir daryti su DB ką nori.",
        "Telefonas dažnai būna kitame tinkle, o DB prievadas 3306 neturi būti atviras visam pasauliui.",
        "Taisyklės (kas ką gali matyti) turi būti tikrinamos serveryje, kurio naudotojas negali pakeisti.",
        "Todėl Android kalba tik su backend per HTTP, o backend jau dirba su DB – lygiai kaip LAB3 darbe.",
    ]))
    story.append(h2("Projekto aplankai"))
    story.append(grid([
        ["Aplankas", "Kas jame"],
        ["<b>core/</b>", "esybės (<i>model</i>), DB ryšys (<i>db</i>: Database, Transactions), visos taisyklės (<i>service</i>)"],
        ["<b>desktop/</b>", "JavaFX langai ir skirtukai; naudoja core tiesiogiai"],
        ["<b>backend/</b>", "Spring Boot valdikliai (<i>...Controller</i>) ir JSON klasės (<i>dto</i>); naudoja core"],
        ["<b>android/</b>", "atskiras Android Studio projektas (Gradle), kalba su backend per HTTP"],
        ["<b>sql/</b>", "01 – DB ir naudotojas, 02 – lentelės, 03 – demo duomenys"],
        ["<b>requests/</b>", "kursinis.http – API užklausų pavyzdžiai su patikrinimais"],
    ], [1.6, 8]))
    story.append(PageBreak())
    return story


def chapter_database():
    story = h1("2", "Kaip programos jungiasi prie duomenų bazės")
    story.append(h2("2.1 Kas iš tikrųjų yra „XAMPP MySQL“"))
    story.append(p("XAMPP Control Panel paspaudus <b>Start</b> prie MySQL paleidžiama programa <b>mysqld.exe</b> (tai MariaDB "
                   "serveris). Ji veikia fone ir „klausosi“ prievado <b>3306</b>. Duomenys laikomi diske, aplanke "
                   "<i>xampp\\mysql\\data</i>. Tai ne konteineris ir ne virtuali mašina – paprasta programa. "
                   "Paspaudus <b>Stop</b> (arba išjungus kompiuterį) DB tampa nepasiekiama, bet duomenys lieka diske."))
    story.append(callout("Palyginimas su konteineriu",
                         "Su Docker DB veiktų „dėžutėje“, kurią paleidžia viena komanda. Čia tą patį darbą atlieka XAMPP: "
                         "jis yra tiesiog įdiegtas kompiuteryje. Mūsų Java programoms skirtumo nėra – jos vis tiek jungiasi "
                         "adresu <b>localhost:3306</b>.", TEAL, TEAL_LIGHT))
    story.append(h2("2.2 Duomenų bazės paruošimas (vieną kartą)"))
    story.append(grid([
        ["Failas", "Ką daro", "Kodėl taip"],
        ["<b>01_database.sql</b>", "sukuria bazę <b>kursinis_mkam</b> ir naudotoją <b>kursinis_app</b>",
         "naudotojas gauna tik SELECT, INSERT, UPDATE, DELETE – programa negali ištrinti lentelių ar pakeisti schemos"],
        ["<b>02_schema.sql</b>", "sukuria visas lenteles", "su vardiniais apribojimais: <i>fk_</i> (ryšiai), <i>uk_</i> (unikalumas), <i>ck_</i> (patikros)"],
        ["<b>03_demo.sql</b>", "įrašo demo duomenis", "naudotojai su BCrypt hash, įmonės, paslaugos, rezervacijos; antrą kartą nieko nepakeičia"],
    ], [2.2, 3.5, 4.6]))
    story.append(p("Slaptažodį naudotojui <i>kursinis_app</i> sugalvoju pats: nukopijuoju <i>01_database.sql</i> į "
                   "<i>01_database.local.sql</i>, pakeičiu <b>CHANGE_ME</b> ir importuoju per phpMyAdmin. Kopija nekeliama į git."))
    story.append(h2("2.3 Kaip Java programa prisijungia – žingsnis po žingsnio"))
    story.append(steps([
        "<b>database.properties</b> (šalia pom.xml) – čia surašyti ryšio duomenys. Šio failo nėra kode ir jis "
        "nekeliamas į git, nes jame tikras slaptažodis. Šablonas – <i>database.properties.example</i>.",
        "<b>Database.connect()</b> (core, paketas <i>db</i>) perskaito failą (arba kitą, jei nurodyta "
        "<i>-Dkursinis.config=kelias</i>) ir sudaro JDBC adresą: <b>jdbc:mariadb://localhost:3306/kursinis_mkam</b>.",
        "<b>Persistence.createEntityManagerFactory(\"kursinisPU\", ...)</b> – Hibernate perskaito <i>persistence.xml</i>, "
        "kur išvardintos visos 18 esybių klasių. Nustatymas <b>hbm2ddl.auto=validate</b> reiškia: Hibernate lentelių "
        "nekuria, tik patikrina, ar jos atitinka klases. Jei ko nors trūksta – programa iškart praneša klaidą.",
        "Iškart įvykdoma <b>SELECT 1</b> – patikrina, ar ryšys tikrai veikia (ar MySQL paleistas, ar teisingas slaptažodis).",
        "Toliau kiekvienas veiksmas eina per <b>Transactions</b>: <i>read</i> – tik skaitymas, <i>call/run</i> – pakeitimai "
        "vienoje transakcijoje. Įvykus klaidai daromas <b>rollback</b> – niekas neįrašoma per pusę.",
    ]))
    story.append(Spacer(1, 6))
    story.append(code("""
db.host=localhost
db.port=3306
db.name=kursinis_mkam
db.user=kursinis_app
db.password=CHANGE_ME          <- čia tikras slaptažodis (tik tavo kompiuteryje)
"""))
    story.append(code("""
//Transactions.call - vienas pakeitimas = viena transakcija
try (EntityManager em = Database.getEntityManager()) {
    transaction.begin();
    T result = operation.apply(em);     //pvz. em.persist(rezervacija)
    transaction.commit();               //tik dabar įrašoma į DB
    return result;
} catch (RuntimeException e) {
    transaction.rollback();             //klaida - viskas atšaukiama
    throw e;
}
"""))
    story.append(h2("2.4 Kada prisijungia kiekviena programa"))
    story.append(grid([
        ["Programa", "Kada kviečia Database.connect()", "Kur kode"],
        ["Desktop", "paspaudus „Prisijungti“ pirmą kartą", "<i>LoginController.login()</i>: if (!Database.isConnected()) Database.connect()"],
        ["Backend", "paleidimo metu, dar prieš paleidžiant Spring", "<i>ApiApplication.main()</i>"],
    ], [1.5, 3.6, 5]))
    story.append(callout("Kodėl Spring Boot neprisijungia pats?",
                         "Spring Boot paprastai pats sukuria DB ryšį (DataSource) ir JPA. Aš tai išjungiau: "
                         "<b>@SpringBootApplication(exclude = {DataSourceAutoConfiguration.class, HibernateJpaAutoConfiguration.class})</b>. "
                         "Ryšį jau sukuria core modulis, todėl backend ir desktop naudoja <b>tą patį</b> kodą – kaip LAB3. "
                         "Spring čia atlieka tik vieną darbą: priima HTTP užklausas ir grąžina JSON."))
    story.append(h2("2.5 Android → backend"))
    story.append(p("Emuliatorius – tai virtualus telefonas su <b>savo</b> tinklu. Jam žodis „localhost“ reiškia patį telefoną, "
                   "ne kompiuterį. Todėl Android emuliatorius turi specialų adresą <b>10.0.2.2</b> – tai kompiuteris, kuriame "
                   "jis veikia. Programėlėje: <i>Utils.HOME_URL = \"http://10.0.2.2:8080/api/\"</i>."))
    story.append(bullets([
        "<b>HttpURLConnection</b> siunčia užklausą, <b>Gson</b> paverčia Java objektą į JSON ir atgal.",
        "Užklausa vykdoma <b>fono gijoje</b> (Executor), nes Android neleidžia tinklo darbų pagrindinėje gijoje – ekranas užšaltų.",
        "Atsakymas perduodamas atgal į <b>pagrindinę giją</b> (Handler), nes ekraną keisti galima tik iš jos.",
        "Kad emuliatorius galėtų naudoti paprastą <i>http</i> (ne https), manifeste įjungta <i>usesCleartextTraffic</i> ir INTERNET leidimas.",
    ]))
    story.append(h2("2.6 Vienos užklausos kelionė: savininkas spaudžia „Rezervuoti“"))
    story.append(request_trip_diagram())
    story.append(steps([
        "Android siunčia <b>POST http://10.0.2.2:8080/api/reservations</b> su JSON {petId, serviceId, start} ir antrašte "
        "<b>Authorization</b> (žetonas, žr. 3 skyrių).",
        "<b>ReservationController.create</b> pagal žetoną suranda naudotoją: <i>tokens.currentUser(token)</i>.",
        "<b>ReservationService.create</b> (core) patikrina: ar savininkas, ar neužblokuotas, ar gyvūnas jo, ar paslauga tinka "
        "gyvūno rūšiai ir dydžiui, ar laikas laisvas.",
        "<b>Transactions.call</b> → Hibernate sugeneruoja <b>INSERT INTO reservations</b> → MariaDB įrašo eilutę.",
        "Grąžinama <b>201 Created</b> ir rezervacijos JSON. Android parodo pranešimą ir naują rezervaciją sąraše.",
    ]))
    story.append(h2("2.7 Paleidimo tvarka – ir kas nutinka, jei ką nors pamiršai"))
    story.append(grid([
        ["Eilė", "Ką paleisti", "Jei nepaleista"],
        ["1", "XAMPP → MySQL <b>Start</b>", "desktop: „Nepavyko pasiekti DB...“; backend iškart sustoja su klaida"],
        ["2", "Backend: <i>java -jar backend\\target\\backend-1.0-SNAPSHOT.jar</i>", "Android: „Nepavyko prisijungti prie serverio“"],
        ["3", "Desktop: <i>.\\mvnw.cmd -pl desktop javafx:run</i>", "– (nepriklauso nuo backend)"],
        ["4", "Android Studio → įrenginys → žalias „Run“ trikampis", "–"],
    ], [0.7, 5, 5]))
    story.append(PageBreak())
    return story


def chapter_security():
    story = h1("3", "Slaptažodžiai ir prisijungimo žetonas")
    story.append(h2("3.1 BCrypt – kaip saugomas slaptažodis"))
    story.append(p("Duomenų bazėje slaptažodžio <b>nėra</b>. Yra tik jo <b>hash</b> – rezultatas vienpusės funkcijos, iš kurio "
                   "atgal slaptažodžio gauti neįmanoma. Prisijungiant įvestas slaptažodis vėl „sumaišomas“ ir palyginamas su hash."))
    story.append(grid([
        ["Sąvoka", "Paprastai"],
        ["<b>Hash</b>", "„pirštų atspaudas“ – iš slaptažodžio lengva gauti, iš hash slaptažodžio atgauti negalima"],
        ["<b>Druska (salt)</b>", "atsitiktiniai simboliai, pridedami prieš maišant. Du vienodi slaptažodžiai turi <b>skirtingus</b> hash, "
                                 "todėl negalima naudoti iš anksto paruoštų lentelių"],
        ["<b>Kaina (cost) 12</b>", "maišoma 2<super>12</super> = 4096 kartų. Specialiai lėta (~0,2 s), kad slaptažodžių spėliojimas užtruktų metus"],
    ], [2, 8]))
    story.append(p("Taip atrodo demo naudotojo hash stulpelyje <b>app_users.password_hash</b>:"))
    story.append(code("""
$2a$12$V5vmUYu3iU....................................
 |   |  |-- 22 simboliai druska + 31 simbolis hash (viso 60 simbolių)
 |   |----- kaina 12
 |--------- BCrypt versija
"""))
    story.append(code("""
//Passwords.java (core)
public static String hash(String password) {
    return BCrypt.hashpw(password, BCrypt.gensalt(12));   //nauja druska kaskart
}
public static boolean matches(String password, String hash) {
    if (password == null || hash == null || !hash.startsWith("$2")) return false;
    return BCrypt.checkpw(password, hash);                //druska paimama iš hash
}
"""))
    story.append(h3("Kur hash sukuriamas"))
    story.append(p("Naudotojas turi laikiną lauką <b>newPassword</b> su <b>@Transient</b> – Hibernate jo į DB nerašo. "
                   "Kai administratorius sukuria naudotoją ar pakeičia slaptažodį (darbalaukyje), arba savininkas "
                   "užsiregistruoja (Android), <b>DataStore.save</b> prieš įrašant iškviečia <b>Passwords.hash</b>, į "
                   "<i>passwordHash</i> įrašo hash, o <i>newPassword</i> išvalo. Taip atviras slaptažodis niekada nepasiekia DB."))
    story.append(h2("3.2 Prisijungimo patikra – AuthService.login"))
    story.append(steps([
        "Patikrina, ar įvesti abu laukai.",
        "Suranda naudotoją pagal <b>username</b> (JPQL užklausa).",
        "<b>Passwords.matches</b> palygina slaptažodį su hash.",
        "Jei nerastas naudotojas <b>arba</b> netinka slaptažodis – ta pati žinutė „Neteisingas prisijungimo vardas arba "
        "slaptažodis“. Taip neatskleidžiama, ar toks vardas egzistuoja.",
        "Jei <b>blocked = true</b> – „Paskyra užblokuota“, prisijungti neleidžiama.",
        "Desktop dar patikrina rolę: įleidžia tik <b>Admin</b> ir <b>Manager</b>. Android API: tik <b>Client</b> ir <b>Employee</b>.",
    ]))
    story.append(h2("3.3 Žetonas (bearer principas) – kaip Android „lieka prisijungęs“"))
    story.append(p("HTTP <b>neturi atminties</b>: kiekviena užklausa serveriui yra nauja ir atskira. Kad nereikėtų kiekvieną "
                   "kartą siųsti slaptažodžio, po sėkmingo prisijungimo serveris duoda <b>žetoną</b> – atsitiktinį UUID, "
                   "pvz. <i>3f2a9c1e-8b7d-4e0a-9c55-...</i>. Toliau Android kiekvienoje užklausoje siunčia šį žetoną. "
                   "<b>Kas turi žetoną, tas laikomas prisijungusiu</b> – tai ir yra „bearer“ (angl. <i>turėtojas</i>) principas."))
    story.append(login_sequence_diagram())
    story.append(Spacer(1, 6))
    story.append(grid([
        ["Dalis", "Kur", "Ką daro"],
        ["Žetono sukūrimas", "<i>SessionTokens.create</i>", "UUID.randomUUID() ir įrašas į Map: žetonas → naudotojo id"],
        ["Saugojimas serveryje", "<i>SessionTokens</i>", "<b>ConcurrentHashMap</b> serverio atmintyje (saugus kelioms gijoms vienu metu)"],
        ["Saugojimas telefone", "<i>SessionManager</i>", "laikomas programėlės atmintyje kartu su naudotojo duomenimis"],
        ["Siuntimas", "<i>Utils.open</i>", "connection.setRequestProperty(\"Authorization\", token)"],
        ["Patikra", "<i>SessionTokens.currentUser</i>", "suranda id; naudotoją <b>kaskart iš naujo įkelia iš DB</b>; jei užblokuotas – 403 ir žetonas ištrinamas"],
        ["Atsijungimas", "<i>POST /api/auth/logout</i>", "tokens.remove(token) – žetonas nebegalioja"],
        ["Pasibaigęs žetonas", "<i>Utils.showError</i>", "gavus 401, programėlė grąžina į prisijungimo langą"],
    ], [2.3, 2.7, 5.4]))
    story.append(callout("Jei paklaus „ar tai Bearer token?“",
                         "Principas tas pats: žetonas siunčiamas antraštėje <b>Authorization</b>, ir kas jį turi – tas prisijungęs. "
                         "Standartinis užrašas būtų <b>Authorization: Bearer &lt;žetonas&gt;</b>, mano projekte siunčiama tik pati "
                         "reikšmė be žodžio „Bearer“. Serveris ją tiesiog ieško savo Map'e."))
    story.append(h3("Kodėl ne JWT?"))
    story.append(bullets([
        "JWT – pasirašytas žetonas, kuriame įrašyti duomenys; reikia slapto rakto, galiojimo laiko, bibliotekos. Kursiniam darbui to nereikia.",
        "Mano žetonas – tik atsitiktinis numeris. Paprasta paaiškinti, o atsijungus jis iškart nebegalioja.",
        "Trūkumas: žetonai laikomi atmintyje, todėl <b>perkrovus backend visi turi prisijungti iš naujo</b>. Vienam serveriui tai tinka.",
        "Naudotojas kaskart įkeliamas iš DB, todėl administratoriui užblokavus paskyrą, kita užklausa jau atmetama.",
    ]))
    story.append(h3("O desktop?"))
    story.append(p("Darbalaukyje žetono nereikia: programa pati jungiasi prie DB, o prisijungęs naudotojas laikomas "
                   "programos atmintyje (<i>Session.setUser(user)</i>). Tos pačios taisyklės (AccessRules) tikrinamos core servisuose."))
    story.append(KeepTogether([Paragraph("3.4 Ką reiškia API atsakymų kodai", H2), grid([
        ["Kodas", "Kada", "Klaidos klasė (ApiErrors)"],
        ["<b>200 / 201</b>", "viskas gerai / sukurta nauja", "–"],
        ["<b>204</b>", "gerai, atsakymo turinio nėra (pvz. atsijungimas)", "–"],
        ["<b>400</b>", "blogi duomenys: tuščias laukas, užimtas laikas, per didelė nuotrauka", "IllegalArgumentException"],
        ["<b>401</b>", "neprisijungęs, neteisingas slaptažodis, pasenęs žetonas", "UnauthorizedException, InvalidLoginException"],
        ["<b>403</b>", "prisijungęs, bet negalima: ne tavo rezervacija, užblokuota paskyra", "AccessDeniedException"],
        ["<b>404</b>", "įrašas nerastas", "RecordNotFoundException"],
        ["<b>409</b>", "konfliktas: atsiliepimas jau parašytas, komentaras turi atsakymų", "RecordConflictException"],
        ["<b>500</b>", "netikėta klaida (įrašoma į žurnalą)", "Exception"],
    ], [1.2, 5.5, 3.6])]))
    story.append(PageBreak())
    return story


def requirement(number, title, points, need, how, where, show, questions):
    story = []
    header = Table([[Paragraph("<b>%d. %s</b>" % (number, title), ParagraphStyle("rh", parent=H2, spaceBefore=0, spaceAfter=0,
                                                                                      textColor=TEAL_DARK)),
                     Paragraph("<b>%s t.</b>" % points, ParagraphStyle("rp", parent=H2, spaceBefore=0, spaceAfter=0,
                                                                        textColor=colors.white, alignment=TA_CENTER))]],
                   colWidths=[FRAME_W - 64, 64])
    header.setStyle(TableStyle([
        ("BACKGROUND", (0, 0), (0, 0), TEAL_LIGHT),
        ("BACKGROUND", (1, 0), (1, 0), TERRA),
        ("VALIGN", (0, 0), (-1, -1), "MIDDLE"),
        ("LEFTPADDING", (0, 0), (-1, -1), 10),
        ("TOPPADDING", (0, 0), (-1, -1), 6),
        ("BOTTOMPADDING", (0, 0), (-1, -1), 8),
    ]))
    story.append(CondPageBreak(150))
    story.append(header)
    story.append(Spacer(1, 6))
    story.extend(labelled("KO REIKIA", need))
    story.append(section_label("KAIP VEIKIA"))
    for item in how:
        story.append(item if not isinstance(item, str) else p(item))
    story.append(section_label("KUR KODE"))
    story.append(where if not isinstance(where, str) else code(where))
    story.append(section_label("KAIP PARODYTI"))
    story.append(show if not isinstance(show, str) else p(show))
    rows = []
    for question, answer in questions:
        rows.append(Paragraph("<b>K:</b> %s<br/><b>A:</b> %s" % (question, answer), ParagraphStyle("qa", parent=BODY, spaceAfter=3)))
    story.append(callout("Galimas klausimas", rows_to_flow(rows), TEAL, CREAM))
    story.append(Spacer(1, 4))
    return story


def rows_to_flow(rows):
    table = Table([[row] for row in rows], colWidths=[FRAME_W - 24])
    table.setStyle(TableStyle([("LEFTPADDING", (0, 0), (-1, -1), 0), ("TOPPADDING", (0, 0), (-1, -1), 0),
                               ("BOTTOMPADDING", (0, 0), (-1, -1), 2)]))
    return table


def chapter_requirements():
    story = h1("4", "Vertinimo punktai")
    story.append(p("Reikalavimų faile yra 13 punktų, iš viso <b>8,25 taško</b>. Lentelėje – greita apžvalga, toliau – "
                   "kiekvienas punktas išsamiai."))
    story.append(callout("Kaip skaityti",
                         "Kiekviename punkte yra tas pats šablonas: <b>Ko reikia</b> (reikalavimas savais žodžiais) → "
                         "<b>Kaip veikia</b> → <b>Kur kode</b> → <b>Kaip parodyti</b> → <b>Galimas klausimas</b>. "
                         "Klasių pavadinimai parašyti taip, kaip projekte, kad galėtum juos iškart atsidaryti IntelliJ "
                         "(dukart Shift ir įvesti pavadinimą).", TEAL, TEAL_LIGHT))
    story.append(grid([
        ["#", "Reikalavimas", "Taškai", "Kur parodyti"],
        ["1", "Keturios sistemos dalys + Hibernate", "0,5", "visos programos veikia kartu"],
        ["2", "Prisijungimas, BCrypt", "0,25", "phpMyAdmin app_users + neteisingas slaptažodis"],
        ["3", "Kiekvienas mato tik savo duomenis", "0,25", "demo_blokuotas, dviejų savininkų sąrašai"],
        ["4", "Keturi vartotojų tipai", "0,5", "desktop vs Android prisijungimas"],
        ["5", "Administratoriaus CRUD", "0,5", "desktop „Visi duomenys“"],
        ["6", "Paieška: 10 filtrų, 4 rikiavimai", "1", "Android „Paslaugų paieška“"],
        ["7", "Vadovas valdo paslaugas", "1", "desktop „Paslaugos“"],
        ["8", "Kalendorius ir darbo grafikas", "1", "desktop „Kalendorius“, Android „Darbo grafikas“"],
        ["9", "Rezervacijos būsenos", "0,25", "Android rezervacijos mygtukai"],
        ["10", "Susirašinėjimas, neperskaitytos paryškintos", "1", "pokalbis Android + desktop"],
        ["11", "Vykdymo žurnalas", "0,5", "Android prižiūrėtojo ataskaita"],
        ["12", "Atsiliepimai 1–5", "0,5", "Android po užbaigtos rezervacijos"],
        ["13", "Rekursiniai komentarai", "1", "įmonės profilis Android + desktop „Komentarai“"],
        ["", "<b>Iš viso</b>", "<b>8,25</b>", ""],
    ], [0.6, 5, 1.1, 5]))
    story.append(PageBreak())

    story += requirement(
        1, "Sistemos dalys", "0,5",
        "Turi būti desktop programa (administratoriui ir vadovui), web backend su REST API, Android programėlė "
        "(savininkui ir prižiūrėtojui) ir viena bendra reliacinė DB. Desktop ir backend prie DB jungiasi per Hibernate/JPA.",
        [bullets([
            "Maven daugiamodulinis projektas: <b>core</b>, <b>desktop</b>, <b>backend</b> (šakninis <i>pom.xml</i>). Android – atskiras Gradle projektas.",
            "<b>core</b> turi JPA esybes ir <b>Database</b> klasę. Desktop ir backend priklauso nuo core, todėl abu jungiasi per <b>tą patį Hibernate</b> kodą.",
            "Viena MariaDB bazė <b>kursinis_mkam</b>; Android jos nemato – tik per backend REST API.",
            "Visa schema iš SQL skriptų; Hibernate tik patikrina (<i>validate</i>).",
        ])],
        """
pom.xml                      <modules> core, desktop, backend
core/.../db/Database.java    Persistence.createEntityManagerFactory("kursinisPU")
core/.../META-INF/persistence.xml   18 esybių, MariaDB, validate
backend/.../ApiApplication.java     Database.connect() + Spring be DataSource
android/.../Utils.java       HOME_URL = http://10.0.2.2:8080/api/
""",
        "Paleisti viską. Vadovas (<i>demo_vadovas1</i>) desktop'e pakeičia paslaugos kainą → savininkas (<i>demo_jonas</i>) "
        "Android paieškoje iškart mato naują kainą. Tai įrodo, kad abi programos dirba su ta pačia DB.",
        [("Kodėl backend ir desktop nesikalba tarpusavyje?",
          "Nereikia – abu naudoja tą pačią DB ir tas pačias core taisykles. Backend reikalingas tik Android'ui."),
         ("Kas yra Hibernate/JPA?",
          "JPA – Java standartas, kaip objektus saugoti DB; Hibernate – jo įgyvendinimas. Rašau klases su @Entity, "
          "o Hibernate pats sugeneruoja SQL (INSERT, SELECT...).")])

    story += requirement(
        2, "Autentifikacija ir BCrypt", "0,25",
        "Prisijungimas vardu ir slaptažodžiu. DB saugomas tik slaptažodžio hash (pvz. BCrypt).",
        [p("Išsamiai – <b>3 skyriuje</b>. Trumpai: <b>Passwords.hash</b> su <i>gensalt(12)</i> kuriant naudotoją, "
           "<b>Passwords.matches</b> (BCrypt.checkpw) prisijungiant. Atviras slaptažodis laikomas tik @Transient lauke "
           "<i>newPassword</i> ir niekada neįrašomas.")],
        """
core/.../service/Passwords.java     hash(), matches()
core/.../service/AuthService.java   login(): rasti -> palyginti -> ar neužblokuotas
core/.../service/DataStore.java     save() -> hashPassword(user)
sql/02_schema.sql                   app_users.password_hash VARCHAR(100)
""",
        "phpMyAdmin → <i>app_users</i> → stulpelis <i>password_hash</i> rodo <b>$2a$12$...</b>. Desktop'e įvesti blogą "
        "slaptažodį → „Neteisingas prisijungimo vardas arba slaptažodis“.",
        [("Kodėl ne MD5 ar SHA-256?",
          "Jie greiti – per sekundę galima patikrinti milijardus spėjimų. BCrypt specialiai lėtas ir turi druską."),
         ("Ar galima iš hash sužinoti slaptažodį?", "Ne, funkcija vienpusė. Galima tik patikrinti, ar įvestas slaptažodis tinka.")])

    story += requirement(
        3, "Kiekvienas mato tik tai, kas jam reikia", "0,25",
        "Savininkas nemato kitų rezervacijų ir asmeninės informacijos. Teikėjas mato tik savo arba savo įmonės rezervacijas. "
        "Užblokuotas negali prisijungti arba kurti rezervacijų.",
        [bullets([
            "<b>ReservationService.listFor</b> prideda JPQL sąlygą pagal rolę: savininkas – <i>r.client.id = mano id</i>, "
            "prižiūrėtojas – <i>r.employee.id = mano id</i>, vadovas – <i>r.service.company.id = mano įmonė</i>, administratorius – viskas.",
            "Atidarant vieną rezervaciją: <b>AccessRules.requireReservation</b> – jei ne dalyvis, metama AccessDeniedException (API grąžina 403).",
            "Vadovas gali keisti tik savo įmonę: <b>AccessRules.requireCompany</b>.",
            "Užblokuotas: <b>AuthService.login</b> neįleidžia; <b>SessionTokens.currentUser</b> kiekvienoje užklausoje "
            "patikrina iš naujo; <b>ReservationService.create</b> dar kartą kviečia <i>requireNotBlocked</i>.",
        ])],
        """
core/.../service/AccessRules.java   isParticipant, managesCompany, requireReservation,
                                    requireCompany, requireNotBlocked
core/.../service/ReservationService.java   listFor(user, status)
backend/.../SessionTokens.java      currentUser(token)
""",
        "Android prisijungti kaip <b>demo_blokuotas</b> → atsisakoma. <i>demo_jonas</i> ir <i>demo_ieva</i> mato skirtingus "
        "rezervacijų sąrašus. Desktop'e <i>demo_vadovas1</i> mato tik „Laiminga letena“ duomenis.",
        [("O jei kas nors per API paprašys svetimos rezervacijos id?",
          "Serveris patikrina AccessRules ir grąžina 403 – programėlėje paslėpti mygtukai nėra vienintelė apsauga."),
         ("Ką daro administratorius užblokavęs prisijungusį naudotoją?",
          "Kitą kartą, kai jo telefonas kreipsis į API, currentUser įkels naudotoją iš DB, pamatys blocked = true, "
          "ištrins žetoną ir grąžins 403.")])

    story += requirement(
        4, "Keturi vartotojų tipai", "0,5",
        "Gyvūno savininkas, prižiūrėtojas, įmonės vadovas ir administratorius.",
        [bullets([
            "Bazinė klasė <b>User</b> (bendri laukai: vardas, el. paštas, telefonas, password_hash, blocked) su "
            "<b>@Inheritance(strategy = JOINED)</b>.",
            "Paveldėtojai: <b>Client</b> (savininkas, adresas su koordinatėmis), <b>Employee</b> (prižiūrėtojas, priklauso įmonei), "
            "<b>Manager</b> (vadovauja įmonei), <b>Admin</b>.",
            "DB: lentelė <i>app_users</i> + po vieną lentelę kiekvienam tipui (<i>clients, employees, managers, admins</i>), sujungtos per id.",
            "Rolė nustatoma pagal klasę (<i>instanceof</i>), todėl negali būti „savininko su įmone“.",
        ])],
        """
core/.../model/User.java, Client.java, Employee.java, Manager.java, Admin.java
desktop/.../LoginController.java    tik Admin ir Manager
backend/.../AuthController.java     tik Client ir Employee
android/.../MainActivity.java       meniu pagal rolę (isOwner / isCaretaker)
""",
        "Prisijungti keturiais demo naudotojais: savininkas ir prižiūrėtojas Android mato skirtingus meniu; vadovas ir "
        "administratorius desktop'e – skirtingus skirtukus (tik administratorius turi „Visi duomenys“).",
        [("Kodėl JOINED, o ne viena didelė lentelė?",
          "Bendri laukai vienoje lentelėje, o kiekvieno tipo laukai – atskiroje. Nėra daug tuščių (NULL) stulpelių, "
          "o ryšiai (pvz. employee → company) aiškūs.")])

    story += requirement(
        5, "Administratoriaus CRUD", "0,5",
        "Administratorius mato visus duomenis ir gali juos kurti, redaguoti, trinti.",
        [bullets([
            "Desktop skirtukas <b>„Visi duomenys“</b> (<i>DataTab</i>) – tik administratoriui. Kairėje 17 skyrių: savininkai, "
            "prižiūrėtojai, vadovai, administratoriai, įmonės, adresai, gyvūnai, paslaugos, darbo laikas, atostogos, "
            "rezervacijos, žinutės, ataskaitos, nuotraukos, incidentai, atsiliepimai, komentarai.",
            "Bendras <b>DataStore</b>: <i>list / find / save / delete</i> veikia su bet kuria esybės klase – todėl nereikia "
            "17 kartų rašyti to paties.",
            "Kiekvienam tipui – sava forma (UserEditor, CompanyEditor, PetEditor, ServiceEditor, ReservationEditor, ReviewEditor...).",
            "Trinant tikrinami ryšiai: paslauga su rezervacijomis tik pažymima neaktyvia, komentaro su atsakymais trinti neleidžiama.",
        ])],
        """
desktop/.../DataTab.java      enum Section (17 skyrių), Nauja / Redaguoti / Ištrinti
core/.../service/DataStore.java   list(), find(), save(), delete()
""",
        "Desktop prisijungti <b>demo_admin</b> → „Visi duomenys“ → pasirinkti „Gyvūnai“ → sukurti, redaguoti, ištrinti. "
        "Pabandyti ištrinti paslaugą su rezervacijomis → pranešimas, kad pažymėta neaktyvia.",
        [("Kodėl paslaugos negalima ištrinti?",
          "Rezervacijos į ją rodo (fk_), o istorija turi likti. Todėl DataStore.delete nustato active = false.")])

    story += requirement(
        6, "Paslaugų paieška ir filtravimas", "1",
        "Savininkas ieško pagal 10 požymių ir rikiuoja pagal kainą, atstumą, įvertinimą arba populiarumą.",
        [p("Android ekrane „Paslaugų paieška“ visi filtrai siunčiami kaip URL parametrai į <b>GET /api/services/search</b>. "
           "<b>ServiceSearch.search</b> dirba dviem žingsniais: paprasti laukai – <b>JPQL</b> užklausoje (filtruoja pati DB), "
           "skaičiuojami dalykai – paprastame <b>Java cikle</b>."),
         grid([
             ["Požymis", "Parametras", "Kur tikrinama"],
             ["Paslaugos tipas", "type", "JPQL: s.type = :type"],
             ["Kainos intervalas", "minPrice, maxPrice", "JPQL: s.price >= / <="],
             ["Miestas <b>arba</b> atstumas", "city / maxDistanceKm", "JPQL: įmonės miestas / Java: haversine formulė"],
             ["Data ir laikas", "date, time", "Java: ar tą dieną nuo to laiko yra laisvas laikas (AvailabilityService)"],
             ["Gyvūno rūšis", "species", "JPQL: :species member of s.allowedSpecies"],
             ["Gyvūno dydis", "size", "JPQL: :size member of s.allowedSizes"],
             ["Paslaugos trukmė", "maxDuration", "JPQL: s.durationMinutes <= :duration"],
             ["Teikėjo įvertinimas", "minRating", "Java: įmonės vidurkis iš RatingService"],
             ["Teikimo vieta", "location", "JPQL: teikėjo vietoje / kliento namuose / lauke"],
             ["Prieinamumas", "availableOnly", "JPQL: s.temporarilyUnavailable = false"],
         ], [2.6, 2.4, 5.4]),
         p("Visada rodomos tik aktyvios paslaugos (<i>s.active = true</i>). <b>Atstumas</b> skaičiuojamas nuo savininko adreso "
           "koordinačių iki įmonės koordinačių <b>haversine</b> formule – tai atstumas tiesia linija Žemės paviršiumi "
           "(spindulys 6371 km). <b>Populiarumas</b> = užbaigtų rezervacijų skaičius. Rikiavimas – <i>SortOption</i>: "
           "PRICE, DISTANCE, RATING, POPULARITY; paslaugos be atstumo eina į galą.")],
        """
android/.../SearchActivity.java     visi filtrai -> URL parametrai
backend/.../ServiceController.java  GET /api/services/search -> ServiceFilter
core/.../service/ServiceSearch.java search(): JPQL + Java filtrai, distanceKm(), comparator()
core/.../service/RatingService.java companyRatings(), popularity()
""",
        "Android <b>demo_jonas</b> → „Paslaugų paieška“: pasirinkti rūšį Katė, rikiuoti pagal kainą; tada „iki 20 km“ "
        "ir rikiuoti pagal atstumą; tada įvertinimas nuo 4,5. Parodyti, kad sąrašas keičiasi.",
        [("Kodėl dalis filtrų ne SQL?",
          "Įvertinimas, atstumas ir laisvas laikas yra apskaičiuojami dydžiai. Java cikle juos lengviau parašyti ir paaiškinti; "
          "o JPQL jau atfiltruoja didžiąją dalį, todėl ciklas trumpas."),
         ("Kas yra haversine?",
          "Formulė, kuri iš dviejų taškų platumos ir ilgumos apskaičiuoja atstumą rutulio paviršiumi.")])

    story += requirement(
        7, "Įmonės vadovo galimybės", "1",
        "Vadovas kuria ir redaguoja paslaugas, keičia kainą, nustato tinkamus gyvūnus, priskiria prižiūrėtojus, nustato "
        "darbo laiką, žymi „laikinai neteikiama“, mato rezervacijų istoriją. Paslaugos su rezervacijomis negalima ištrinti – "
        "ji tik pažymima neaktyvia.",
        [grid([
            ["Galimybė", "Kur desktop'e", "Kas kode"],
            ["Sukurti, redaguoti, keisti kainą", "„Paslaugos“ → Nauja / Redaguoti", "ServiceEditor → CompanyService.saveService"],
            ["Kokiems gyvūnams", "ServiceEditor: rūšių ir dydžių varnelės", "Service.allowedSpecies, allowedSizes (@ElementCollection)"],
            ["Priskirti prižiūrėtojus", "ServiceEditor: prižiūrėtojų sąrašas", "Service.caretakers (@ManyToMany)"],
            ["Darbo laikas", "„Prižiūrėtojai“ → Darbo grafikas", "ScheduleWindow → ScheduleService"],
            ["Laikinai neteikiama", "„Laikinai neteikiama / teikiama“", "CompanyService.setUnavailable → temporarilyUnavailable"],
            ["Rezervacijų istorija", "„Rezervacijų istorija“", "ReservationService.historyForService"],
            ["Trinti → neaktyvi", "„Ištrinti“", "DataStore.delete: yra rezervacijų → active = false"],
        ], [3, 3.3, 4.2]),
         p("Vadovas mato ir keičia tik savo įmonę: <b>CompanyService.saveService</b> neleidžia „perkelti“ paslaugos į kitą įmonę "
           "(<i>AccessRules.requireCompany</i>). Prižiūrėtojų skirtuke (<i>StaffTab</i>) vadovas kuria ir redaguoja savo darbuotojus.")],
        """
desktop/.../ServicesTab.java, ServiceEditor.java, StaffTab.java, ScheduleWindow.java
core/.../service/CompanyService.java   saveService, deleteService, setUnavailable
core/.../service/DataStore.java        delete(): service -> setActive(false)
""",
        "Desktop <b>demo_vadovas1</b> → „Paslaugos“: nauja paslauga su kaina, katėms ir šunims, priskirti prižiūrėtoją. "
        "Pažymėti „laikinai neteikiama“ → Android paieškoje ji dingsta. Paspausti „Ištrinti“ paslaugai su rezervacijomis → "
        "„pažymėta neaktyvia“. „Rezervacijų istorija“.",
        [("Kuo skiriasi „laikinai neteikiama“ ir „neaktyvi“?",
          "„Laikinai neteikiama“ – vadovas sąmoningai sustabdo ir vėliau įjungia (temporarilyUnavailable). „Neaktyvi“ – "
          "taip pažymima vietoje trynimo, kai paslauga turi rezervacijų (active = false).")])

    story += requirement(
        8, "Kalendorius ir darbo grafikas", "1",
        "Kalendorius rodo laisvus laikus. Prižiūrėtojas arba vadovas nustato darbo dienas, valandas, pertraukas, atostogas, "
        "laiką, kai paslaugos neteikiamos, ir kiek gyvūnų vienu metu galima prižiūrėti.",
        [grid([
            ["Reikalavimas", "Kur saugoma"],
            ["Darbo dienos", "WorkingHours.dayOfWeek – diena, kuriai yra įrašas, yra darbo diena"],
            ["Darbo valandos", "WorkingHours.startTime, endTime"],
            ["Pertraukos", "WorkingHours.breakStart, breakEnd"],
            ["Atostogos", "TimeOff su tipu VACATION („Atostogos“)"],
            ["Kai paslaugos neteikiamos", "TimeOff su tipu UNAVAILABLE („Paslaugos neteikiamos“)"],
            ["Didžiausias gyvūnų skaičius", "WorkingHours.maxPets"],
        ], [3, 7.4]),
         p("<b>Kas gali keisti:</b> pats prižiūrėtojas (Android „Darbo grafikas“) arba jo įmonės vadovas / administratorius "
           "(desktop „Darbo grafikas“). Patikra – <i>AccessRules.requireEmployee</i> ScheduleService viduje."),
         p("<b>Kaip skaičiuojami laisvi laikai – AvailabilityService.freeSlots:</b>"),
         steps([
             "Kiekvienam paslaugai priskirtam prižiūrėtojui įkeliama tos dienos <b>darbo laikas</b>, <b>atostogos / nedarbo laikas</b> "
             "ir <b>aktyvios rezervacijos</b> (laukia, patvirtinta, vykdoma) – trys užklausos.",
             "Nuo darbo pradžios einama <b>kas 30 min.</b>; kiekvienas kandidatas trunka tiek, kiek paslauga.",
             "Kandidatas netinka, jei išeina už darbo laiko, kerta pertrauką arba atostogas / nedarbo laiką.",
             "Kitaip skaičiuojama: <b>laisvų vietų = maxPets − persidengiančių rezervacijų</b>. Jei daugiau nei 0 ir laikas ateityje – laikas laisvas.",
         ]),
         p("Pavyzdys: darbas 9–17, pertrauka 12–13, paslauga 60 min., <i>maxPets</i> = 2, 10:00–11:00 jau dvi rezervacijos."),
         slot_timeline(),
         p("Rezervuojant laikas tikrinamas <b>dar kartą</b>: <i>ReservationService.chooseCaretaker</i> užrakina prižiūrėtojo eilutę "
           "(PESSIMISTIC_WRITE) ir kviečia <i>isFree</i>. Taip du žmonės vienu metu negali užimti paskutinės vietos.")],
        """
core/.../model/WorkingHours.java, TimeOff.java, TimeOffType.java
core/.../service/AvailabilityService.java   freeSlots, slotsForDay, freePlaces, isFree
core/.../service/ScheduleService.java       saveHours, saveTimeOff (+ AccessRules)
desktop/.../CalendarTab.java, ScheduleWindow.java   android/.../ScheduleActivity.java
""",
        "Desktop „Kalendorius“ – savaitės tinklelis: žali langeliai laisvi, pilki – nedirba; užvedus pelę – prižiūrėtojų vardai. "
        "Android <b>demo_rasa</b> → „Darbo grafikas“: pakeisti valandas arba pridėti atostogas → paslaugos ekrane laisvi laikai pasikeičia.",
        [("Kodėl žingsnis 30 min., jei paslauga 90 min.?",
          "Kad klientas galėtų pradėti ne tik „apvaliu“ laiku. Kandidatas vis tiek turi visas 90 min. tilpti į darbo laiką."),
         ("Ką reiškia maxPets?",
          "Kiek gyvūnų prižiūrėtojas gali prižiūrėti vienu metu, pvz. vedžiotojas – 3 šunis. Tiek persidengiančių rezervacijų leidžiama.")])

    story += requirement(
        9, "Rezervacijų būsenos", "0,25",
        "Rezervacija turi būsenas, ir jos keičiasi.",
        [status_diagram(),
         bullets([
             "Leidžiami perėjimai surašyti <b>viename</b> metode – <i>ReservationStatus.canChangeTo</i> (switch). Kitokio pakeitimo servisas neleidžia.",
             "<i>ReservationService.checkStatusRights</i>: savininkas gali tik <b>atšaukti</b>; patvirtinti, atmesti – teikėjas.",
             "„Pradėti“ ir „Baigti“ (ataskaitos ekrane) – <i>ReportService.start / finish</i>: CONFIRMED → IN_PROGRESS → COMPLETED "
             "ir užrašo tikrą pradžios / pabaigos laiką.",
             "DB apsauga: <i>ck_reservation_status</i> leidžia tik šias 6 reikšmes.",
         ])],
        """
core/.../model/ReservationStatus.java       canChangeTo(next)
core/.../service/ReservationService.java    changeStatus, checkStatusRights
core/.../service/ReportService.java         start, finish
""",
        "Android <b>demo_jonas</b> rezervuoja → „Laukia patvirtinimo“. <b>demo_rasa</b>: „Patvirtinti“ → „Pradėti“ → „Baigti“. "
        "Mygtukai rodomi tik tie, kurie leidžiami šioje būsenoje.",
        [("Ar galima iš „Įvykdyta“ grįžti į „Vykdoma“?", "Ne – canChangeTo grąžina false, servisas meta klaidą (API 400).")])

    story += requirement(
        10, "Susirašinėjimas prie rezervacijos", "1",
        "Prie rezervacijos rašo savininkas, priskirtas prižiūrėtojas ir įmonės vadovas. Žinutė turi siuntėją, gavėją arba "
        "rezervaciją, tekstą, išsiuntimo ir perskaitymo laiką, redagavimo būseną. Neperskaitytos išskirtos vizualiai.",
        [grid([
            ["Reikalavimo laukas", "Message laukas"],
            ["Siuntėjas", "sender (User)"],
            ["Gavėjas arba rezervacija", "reservation (visada) + recipient (nebūtinas; jei tuščias – žinutė visiems dalyviams)"],
            ["Tekstas", "text"],
            ["Išsiuntimo laikas", "sentAt"],
            ["Perskaitymo laikas", "readAt (tuščias = neperskaityta)"],
            ["Redagavimo būsena", "edited + editedAt"],
        ], [3, 7.4]),
         bullets([
             "Kas gali rašyti – <b>AccessRules.isParticipant</b>: rezervacijos savininkas, jos prižiūrėtojas, tos įmonės vadovas.",
             "<b>MessageService.openChat</b> grąžina žinutes ir <b>tik tada</b> nustato <i>readAt</i> man skirtoms žinutėms. "
             "Grąžintas sąrašas dar turi seną būseną, todėl ekranas spėja paryškinti naujas.",
             "<b>unreadCounts</b> – viena užklausa: kiek neperskaitytų kiekvienoje rezervacijoje. Desktop'e tokia eilutė paryškinta, "
             "Android – geltona kortelė ir skaičius pagrindiniame meniu.",
             "Redaguoti galima tik savo žinutę (<i>MessageService.edit</i>), tada rodoma „redaguota“.",
         ])],
        """
core/.../model/Message.java
core/.../service/MessageService.java   openChat, isUnreadFor, unreadCounts, send, edit
desktop/.../ChatWindow.java            burbulai, savos žinutės dešinėje
android/.../ChatActivity.java          ilgas paspaudimas -> redaguoti
""",
        "<b>demo_jonas</b> parašo žinutę rezervacijoje → <b>demo_rasa</b> mato paryškintą rezervaciją ir geltoną burbulą; "
        "atidarius – žinutė tampa perskaityta. Desktop'e vadovas atidaro tą pačią rezervaciją → „Pokalbis“.",
        [("Kaip žinoma, kad žinutė neperskaityta?",
          "readAt tuščias, siuntėjas ne aš, o gavėjas – aš arba niekas konkretus (tada visiems dalyviams).")])

    story += requirement(
        11, "Prižiūrėtojo vykdymo žurnalas", "0,5",
        "Prižiūrėtojas pažymi pradžią ir pabaigą, aprašo veiksmus, prideda nuotraukų, įrašo nueitą atstumą (vedžiojant), "
        "pažymi, ar pamaitino, ir registruoja incidentą.",
        [grid([
            ["Reikalavimas", "Kur"],
            ["Pradžios ir pabaigos laikas", "ServiceReport.actualStart / actualEnd – nustato „Pradėti“ / „Baigti“"],
            ["Atliktų veiksmų aprašymas", "ServiceReport.description"],
            ["Gyvūno nuotraukos", "ReportPhoto.data – baitai DB (iki 700 KB)"],
            ["Nueitas atstumas", "ServiceReport.walkedKm – išsaugomas tik vedžiojimo (WALKING) paslaugai"],
            ["Pamaitintas", "ServiceReport.fed (taip / ne)"],
            ["Incidentas ar problema", "Incident: aprašymas + būsena „Vykdomas“ / „Išspręstas“"],
        ], [3.2, 7.2]),
         bullets([
             "Ataskaita viena rezervacijai (<i>uk_report_reservation</i>), sukuriama pirmą kartą ją atidarius.",
             "Pildyti gali tik tos rezervacijos prižiūrėtojas, vadovas arba administratorius (<i>ReportService.loadEditable</i>); "
             "savininkas ataskaitą mato tik skaitymui.",
             "Android nuotrauką sumažina iki 1024 px, suspaudžia JPEG 80 %, paverčia base64 ir siunčia "
             "<i>POST /api/reservations/{id}/photos</i>. Desktop – per FileChooser.",
         ])],
        """
core/.../model/ServiceReport.java, ReportPhoto.java, Incident.java
core/.../service/ReportService.java   start, finish, save, addPhoto, addIncident
android/.../ReportActivity.java       nuotraukos pasirinkimas, incidentai
desktop/.../ReportWindow.java         FileChooser
""",
        "Android <b>demo_rasa</b> → patvirtinta rezervacija → „Pradėti“ → aprašymas, km, „pamaitintas“, nuotrauka iš galerijos, "
        "incidentas → „Išsaugoti“ → „Baigti“. Savininkas <b>demo_jonas</b> tą pačią ataskaitą mato be redagavimo.",
        [("Kodėl nuotraukos DB, o ne aplanke?",
          "Jas turi matyti ir backend (Android), ir desktop. DB yra vienintelė vieta, kurią abu pasiekia; nereikia bendro aplanko."),
         ("Kodėl 700 KB riba?", "Kad DB ir užklausos neišsipūstų; Android prieš siųsdamas nuotrauką sumažina.")])

    story += requirement(
        12, "Atsiliepimai po užbaigtos rezervacijos", "0,5",
        "Klientas vertina prižiūrėtoją arba įmonę; prižiūrėtojas vertina klientą ir gyvūno elgesį; 1–5; galima komentaras; "
        "vienas dalyvis – vienas atsiliepimas rezervacijai; tik dalyvavus įvykdytoje. Vidurkis – iš visų aktyvių.",
        [grid([
            ["Taisyklė", "Kaip užtikrinta"],
            ["Tik dalyvis", "ReviewService.create: savininkas arba prižiūrėtojas, kitaip 403"],
            ["Tik įvykdyta", "status turi būti COMPLETED, kitaip 400"],
            ["Vienas atsiliepimas", "patikra servise (409) + DB <i>uk_review_author</i> (reservation_id, author_id)"],
            ["Įvertinimas 1–5", "validacija + DB <i>ck_review_rating</i>"],
            ["Gyvūno elgesys", "petBehaviourRating išsaugomas tik prižiūrėtojo atsiliepime"],
            ["Vidurkis tik iš aktyvių", "RatingService: <i>where r.active = true</i>; administratorius gali paslėpti (setActive)"],
        ], [3, 7.4]),
         p("<b>RatingService</b> skaičiuoja tris vidurkius: <b>įmonės</b> ir <b>prižiūrėtojo</b> – iš savininkų atsiliepimų, "
           "<b>kliento</b> – iš prižiūrėtojų atsiliepimų (pagal tai, kas autorius)."),
         callout("Silpnesnė vieta – žinok atsakymą",
                 "Reikalavime parašyta „klientas gali įvertinti prižiūrėtoją <b>arba</b> įmonę“. Mano sistemoje vienas savininko "
                 "atsiliepimas skaičiuojamas <b>abiem</b>: ir prižiūrėtojo, ir įmonės vidurkiui, nes rezervacija turi abu. "
                 "Paklausus: „Rezervacijoje visada yra ir konkretus prižiūrėtojas, ir įmonė, todėl vienas įvertinimas tinka abiem, "
                 "o klientui nereikia rašyti dviejų atsiliepimų.“")],
        """
core/.../model/Review.java              rating, petBehaviourRating, comment, active
core/.../service/ReviewService.java     create, setActive
core/.../service/RatingService.java     companyRatings, caretakerRatings, clientRatings
android/.../ReviewActivity.java   desktop/.../ReviewsTab.java
""",
        "Po užbaigtos rezervacijos: <b>demo_jonas</b> įvertina 5 žvaigždutėmis su komentaru; bando antrą kartą → „jau pateikėte“. "
        "<b>demo_rasa</b> įvertina klientą ir gyvūno elgesį. Desktop administratorius paslepia atsiliepimą → vidurkis pasikeičia.",
        [("Kodėl dviguba apsauga (servisas ir DB)?",
          "Servisas duoda aiškią žinutę, o DB apribojimas apsaugo, net jei dvi užklausos ateitų vienu metu.")])

    story += requirement(
        13, "Rekursiniai komentarai teikėjo profilyje", "1",
        "Viešas klausimas ar komentaras profilyje; atsakyti gali teikėjas ir kiti; atsakymai turi atsakymus; gylis neribojamas; "
        "rekursija per nuorodą į tėvinį komentarą; savininkas redaguoja savo; administratorius pašalina netinkamus.",
        [bullets([
            "<b>Comment</b>: company, author, text, dateCreated, edited, removed ir <b>parent</b> – nuoroda į tą pačią lentelę "
            "(<i>fk_comments_parent</i>). Pagrindinis komentaras turi parent = null.",
            "<b>CommentService.tree</b>: viena užklausa paima visus įmonės komentarus; vieną kartą sugrupuoja į "
            "<b>Map&lt;tėvo id, vaikai&gt;</b>; rekursinis <b>buildNode</b> kiekvienam komentarui surenka atsakymus. "
            "Gylis neribojamas, ir nėra papildomų užklausų kiekvienam lygiui.",
            "Redaguoti – tik autorius (<i>CommentService.edit</i>), tada pažymima „redaguota“.",
            "Administratorius – <i>CommentService.remove</i>: komentaras pažymimas pašalintu (tekstas nerodomas), bet "
            "<b>atsakymai lieka</b> medyje, kad pokalbis nesugriūtų.",
            "Desktop – <b>TreeView</b> (rekursinis <i>toItem</i>), Android – atitrauktos kortelės (kuo gilesnis, tuo labiau į dešinę).",
        ]),
         code("""
private CommentNode buildNode(Comment comment, Map<Long, List<Comment>> children) {
    List<CommentNode> replies = new ArrayList<>();
    for (Comment child : children.getOrDefault(comment.getId(), List.of())) {
        replies.add(buildNode(child, children));      //rekursija - tas pats metodas vaikui
    }
    return new CommentNode(comment, replies);
}
""")],
        """
core/.../model/Comment.java            parent (self reference)
core/.../service/CommentService.java   tree, buildNode, add, edit, remove
desktop/.../CommentsTab.java   android/.../CompanyActivity.java
""",
        "Android <b>demo_jonas</b> → įmonės profilis → naujas klausimas; <b>demo_ieva</b> atsako į jį; dar kartą atsakoma į "
        "atsakymą (3 lygiai). Autorius redaguoja savo komentarą. Desktop <b>demo_admin</b> → „Komentarai“ → pašalina.",
        [("Kur čia rekursija?",
          "Duomenyse – parent rodo į tą pačią lentelę. Kode – buildNode kviečia pats save kiekvienam atsakymui; baigiasi, kai vaikų nebėra."),
         ("Kodėl ne užklausa kiekvienam lygiui?",
          "Būtų tiek užklausų, kiek komentarų. Su Map viskas padaroma per vieną užklausą.")])
    story.append(PageBreak())
    return story


def chapter_demo():
    story = h1("5", "Demonstracijos scenarijus")
    story.append(p("Tvarka parinkta taip, kad viena rezervacija „nueitų“ visą kelią ir parodytų daugumą punktų. "
                   "Visų demo naudotojų slaptažodis: <b>Demo12345!</b>"))
    story.append(grid([
        ["#", "Kas", "Ką darau", "Punktai"],
        ["1", "Android <b>demo_blokuotas</b>", "bando prisijungti – atsisakoma", "2, 3"],
        ["2", "Android <b>demo_jonas</b>", "„Mano gyvūnai“ – pridedu gyvūną", "4"],
        ["3", "<b>demo_jonas</b>", "„Paslaugų paieška“: rūšis, kaina, atstumas, įvertinimas, rikiavimas", "6"],
        ["4", "<b>demo_jonas</b>", "paslauga → laisvi laikai (vietų sk.) → rezervuoju → „Laukia patvirtinimo“", "8, 9"],
        ["5", "<b>demo_jonas</b>", "rezervacijoje parašau žinutę prižiūrėtojui", "10"],
        ["6", "Android <b>demo_rasa</b>", "rezervacija paryškinta, geltona žinutė; atsakau", "10"],
        ["7", "<b>demo_rasa</b>", "„Patvirtinti“ → „Pradėti“ → ataskaita: aprašymas, km, pamaitintas, nuotrauka, incidentas → „Baigti“", "9, 11"],
        ["8", "<b>demo_rasa</b>", "įvertina klientą ir gyvūno elgesį", "12"],
        ["9", "<b>demo_jonas</b>", "įvertina 1–5 su komentaru; antras bandymas – atsisakoma; ataskaita tik skaitymui", "12, 11"],
        ["10", "<b>demo_jonas</b>", "įmonės profilis → klausimas; <b>demo_ieva</b> atsako; atsakymas į atsakymą", "13"],
        ["11", "<b>demo_rasa</b>", "„Darbo grafikas“: pakeičia valandas, prideda atostogas", "8"],
        ["12", "Desktop <b>demo_vadovas1</b>", "„Paslaugos“: nauja, kaina, gyvūnai, prižiūrėtojai, laikinai neteikiama, istorija", "7"],
        ["13", "<b>demo_vadovas1</b>", "„Kalendorius“ – savaitės tinklelis; „Rezervacijos“ – pokalbis", "8, 10"],
        ["14", "Desktop <b>demo_admin</b>", "„Visi duomenys“: CRUD; paslaugos trynimas → neaktyvi", "5, 7"],
        ["15", "<b>demo_admin</b>", "„Komentarai“ – pašalina; „Atsiliepimai“ – paslepia; užblokuoja naudotoją", "13, 12, 3"],
        ["16", "phpMyAdmin", "app_users.password_hash – $2a$12$...", "2"],
    ], [0.5, 2.6, 6.6, 1.2]))
    story.append(callout("Patarimas",
                         "Prieš gynimą vieną kartą pereik visą scenarijų. Jei duomenys jau „sujaukti“, išvalyk bazę ir iš naujo "
                         "importuok <i>02_schema.sql</i> ir <i>03_demo.sql</i> – demo duomenys vėl bus švarūs.", TEAL, TEAL_LIGHT))
    story.append(PageBreak())
    return story


def chapter_run():
    story = h1("6", "Paleidimas prieš gynimą")
    story.append(steps([
        "<b>XAMPP Control Panel</b> → <b>Start</b> prie MySQL (žalia spalva = veikia).",
        "Terminale projekto aplanke: <i>java -jar backend\\target\\backend-1.0-SNAPSHOT.jar</i>. Jei jar nėra – pirma "
        "<i>.\\mvnw.cmd clean install</i>. Laukti eilutės „Started ApiApplication“.",
        "Naujame terminale: <i>.\\mvnw.cmd -pl desktop javafx:run</i> – atsidaro darbalaukio prisijungimas.",
        "<b>Android Studio</b> → viršuje įrenginių sąrašas → pasirinkti emuliatorių → žalias <b>„Run“</b> trikampis.",
        "Greitas patikrinimas naršyklėje: <i>http://localhost:8080/api/me</i> turi grąžinti 401 – reiškia, backend veikia.",
    ]))
    story.append(Spacer(1, 6))
    story.append(h2("Jei kas nors neveikia"))
    story.append(grid([
        ["Problema", "Priežastis", "Ką daryti"],
        ["Desktop: „Nepavyko pasiekti DB“", "MySQL nepaleistas", "XAMPP → Start prie MySQL"],
        ["„Neteisingas DB naudotojas arba slaptažodis“", "database.properties nesutampa su SQL", "patikrinti db.password"],
        ["„Schema validation“ klaida", "trūksta lentelių", "importuoti sql/02_schema.sql"],
        ["Android: „Nepavyko prisijungti prie serverio“", "backend nepaleistas", "paleisti backend, patikrinti :8080"],
        ["Android: „Prisijunkite iš naujo“", "backend buvo perkrautas – žetonai dingo", "tiesiog prisijungti"],
        ["Java versijos klaida", "JAVA_HOME rodo ne į JDK 21", ".\\mvnw.cmd -version turi rodyti 21"],
        ["mvnw clean nepavyksta (jar užrakintas)", "backend vis dar veikia", "sustabdyti backend (Ctrl+C)"],
        ["Emuliatoriaus langas neatsidaro", "sugadintas emuliatoriaus diegimas", "SDK Manager: Android Emulator išdiegti ir įdiegti iš naujo"],
    ], [3.6, 3.4, 3.6]))
    story.append(PageBreak())
    return story


def chapter_questions():
    story = h1("7", "Dažni klausimai")
    pairs = [
        ("Kodėl Maven daugiamodulinis projektas?",
         "Bendros taisyklės ir esybės (core) naudojamos ir desktop, ir backend. Vienas modulis – viena atsakomybė, o ta pati taisyklė niekur neparašyta du kartus."),
        ("Kodėl hbm2ddl.auto=validate, o ne update?",
         "Lenteles kuria mano SQL skriptai su vardiniais apribojimais. Hibernate tik patikrina, ar klasės atitinka schemą – niekas netikėtai nepakeičia DB."),
        ("Kas yra transakcija?",
         "Keli DB veiksmai, kurie įvyksta visi kartu arba nė vienas. Transactions.call daro commit tik pabaigoje, o klaidos atveju rollback."),
        ("Kaip apsaugota nuo dviejų rezervacijų į paskutinę vietą?",
         "Rezervuojant prižiūrėtojo eilutė užrakinama (PESSIMISTIC_WRITE), laikas patikrinamas dar kartą ir tik tada įrašoma."),
        ("Kodėl naudotojas DB turi tik SELECT/INSERT/UPDATE/DELETE?",
         "Mažiausių teisių principas: programa negali ištrinti lentelių ar pakeisti schemos, net jei kode būtų klaida."),
        ("Kaip veikia Android užklausa?",
         "Utils.request: Executor fono gijoje atidaro HttpURLConnection, Gson paverčia JSON, Handler grąžina rezultatą į pagrindinę giją ekranui atnaujinti."),
        ("Kodėl 10.0.2.2?",
         "Emuliatoriuje „localhost“ – pats telefonas. 10.0.2.2 – specialus adresas, rodantis į kompiuterį, kuriame veikia backend."),
        ("Kaip veiktų tikrame telefone?",
         "Reikėtų HOME_URL pakeisti į kompiuterio IP vietiniame tinkle (pvz. 192.168.1.10:8080), o telefonas turėtų būti tame pačiame Wi-Fi."),
        ("Kas yra DTO (Request/Response klasės)?",
         "Atskiros klasės JSON'ui. Request.applyTo perkelia duomenis į esybę, Response.from – iš esybės. Taip į telefoną nepatenka, pvz., password_hash."),
        ("Kodėl atsiliepimą administratorius slepia, o ne trina?",
         "Kad būtų istorija; paslėptas (active = false) neskaičiuojamas į vidurkį."),
        ("Kaip rodomas neperskaitytų skaičius?",
         "MessageService.unreadCounts viena užklausa suskaičiuoja neperskaitytas žinutes kiekvienai rezervacijai."),
        ("Kas būtų, jei du vadovai vienu metu redaguotų?",
         "Kiekvienas išsaugojimas – atskira transakcija; laimi paskutinis. Kursiniam darbui to užtenka."),
        ("Kokie testai yra?",
         "RulesTest – taisyklių testai be DB. DatabaseIT ir GuiSmokeIT – su atskira testine DB, paleidžiami tik nurodžius -Dkursinis.integration=true."),
    ]
    for question, answer in pairs:
        story.append(KeepTogether([
            Paragraph("<font color='#d9734e'><b>K:</b></font> <b>%s</b>" % question, ParagraphStyle("q", parent=BODY, spaceAfter=1)),
            Paragraph("<font color='#2f6f6a'><b>A:</b></font> %s" % answer, ParagraphStyle("a", parent=BODY, spaceAfter=8, leftIndent=14)),
        ]))
    return story


def build():
    document = BaseDocTemplate(OUTPUT, pagesize=A4, leftMargin=MARGIN, rightMargin=MARGIN, topMargin=22 * mm,
                               bottomMargin=18 * mm, title="Gyvūnų priežiūros sistema – gynimo atmintinė",
                               author="Matas Kaminskas")
    frame = Frame(MARGIN, 18 * mm, FRAME_W, PAGE_H - 40 * mm, id="body", leftPadding=0, rightPadding=0,
                  topPadding=0, bottomPadding=0)
    cover_frame = Frame(MARGIN, 18 * mm, FRAME_W, PAGE_H - 30 * mm, id="cover", leftPadding=0, rightPadding=0,
                        topPadding=0, bottomPadding=0)
    document.addPageTemplates([PageTemplate(id="cover", frames=[cover_frame], onPage=on_cover),
                               PageTemplate(id="normal", frames=[frame], onPage=on_page)])
    story = cover_story()
    story += chapter_logins()
    story += chapter_overview()
    story += chapter_database()
    story += chapter_security()
    story += chapter_requirements()
    story += chapter_demo()
    story += chapter_run()
    story += chapter_questions()
    document.build(story)


def find_pages():
    from pypdf import PdfReader
    reader = PdfReader(OUTPUT)
    for index, page in enumerate(reader.pages):
        if index == 0:
            continue
        content = page.extract_text() or ""
        for number, title, about in CHAPTERS:
            if title not in PAGES and (number + " " + title) in " ".join(content.split()):
                PAGES[title] = index + 1


def main():
    sys.stdout.reconfigure(encoding="utf-8")
    #first pass finds the pages, second pass writes them into the contents
    build()
    find_pages()
    build()
    print("pdf:", OUTPUT, "| chapters found:", PAGES)


if __name__ == "__main__":
    main()
