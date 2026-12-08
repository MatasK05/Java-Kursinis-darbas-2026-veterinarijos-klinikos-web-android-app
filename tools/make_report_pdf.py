#builds the course report pdf from tools/report_assets
#usage: python -I tools/make_report_pdf.py tools/report_assets Kursinio_darbo_ataskaita_Matas_Kaminskas_PRIf-24-3.pdf
import os
import sys
from xml.sax.saxutils import escape

from PIL import Image as PilImage
from reportlab.graphics.shapes import Circle, Drawing, Line, Polygon, Rect, String, PolyLine
from reportlab.lib import colors
from reportlab.lib.enums import TA_CENTER, TA_JUSTIFY, TA_LEFT
from reportlab.lib.pagesizes import A4
from reportlab.lib.styles import ParagraphStyle
from reportlab.lib.units import mm
from reportlab.pdfbase import pdfmetrics
from reportlab.pdfbase.ttfonts import TTFont
from reportlab.platypus import (BaseDocTemplate, CondPageBreak, Frame, Image, KeepTogether, NextPageTemplate,
                                PageBreak, PageTemplate, Paragraph, Spacer, Table, TableStyle)
from reportlab.platypus.tableofcontents import TableOfContents

ASSETS = sys.argv[1]
OUTPUT = sys.argv[2]
FONTS = r"C:\Windows\Fonts"

pdfmetrics.registerFont(TTFont("Times", os.path.join(FONTS, "times.ttf")))
pdfmetrics.registerFont(TTFont("TimesB", os.path.join(FONTS, "timesbd.ttf")))
pdfmetrics.registerFont(TTFont("TimesI", os.path.join(FONTS, "timesi.ttf")))
pdfmetrics.registerFont(TTFont("TimesBI", os.path.join(FONTS, "timesbi.ttf")))
pdfmetrics.registerFontFamily("Times", normal="Times", bold="TimesB", italic="TimesI", boldItalic="TimesBI")
pdfmetrics.registerFont(TTFont("Arial", os.path.join(FONTS, "arial.ttf")))
pdfmetrics.registerFont(TTFont("ArialB", os.path.join(FONTS, "arialbd.ttf")))
pdfmetrics.registerFont(TTFont("ArialI", os.path.join(FONTS, "ariali.ttf")))
pdfmetrics.registerFont(TTFont("Mono", os.path.join(FONTS, "consola.ttf")))

PAGE_W, PAGE_H = A4
LEFT = 30 * mm
RIGHT = 15 * mm
TOP = 20 * mm
BOTTOM = 20 * mm
FW = PAGE_W - LEFT - RIGHT

INK = colors.HexColor("#1e1e1e")
LINE = colors.HexColor("#3a3a3a")
SOFT = colors.HexColor("#f3f6f5")
HEAD = colors.HexColor("#dbe7e5")
ACCENT = colors.HexColor("#2f6f6a")
WARM = colors.HexColor("#f7e8e1")
WARM_LINE = colors.HexColor("#b5603f")
GREY = colors.HexColor("#666666")
GRID = colors.HexColor("#9a9a9a")
GREEN = colors.HexColor("#dcefd9")
YELLOW = colors.HexColor("#fff2c6")

BODY = ParagraphStyle("body", fontName="Times", fontSize=12, leading=18, alignment=TA_JUSTIFY,
                      firstLineIndent=10 * mm, spaceAfter=4, textColor=INK)
PLAIN = ParagraphStyle("plain", parent=BODY, firstLineIndent=0)
BULLET = ParagraphStyle("bullet", parent=BODY, firstLineIndent=0, leftIndent=10 * mm, bulletIndent=4 * mm, spaceAfter=2)
H1 = ParagraphStyle("H1", fontName="TimesB", fontSize=14, leading=20, spaceAfter=12, textColor=INK, keepWithNext=1)
H2 = ParagraphStyle("H2", fontName="TimesB", fontSize=12, leading=18, spaceBefore=10, spaceAfter=6, textColor=INK,
                    keepWithNext=1)
H3 = ParagraphStyle("H3", fontName="TimesBI", fontSize=12, leading=18, spaceBefore=8, spaceAfter=4, textColor=INK,
                    keepWithNext=1)
CAPTION = ParagraphStyle("caption", fontName="Times", fontSize=11, leading=14, alignment=TA_CENTER, spaceBefore=4,
                         spaceAfter=10, textColor=INK)
TABLE_CAPTION = ParagraphStyle("tcaption", parent=CAPTION, alignment=TA_LEFT, spaceBefore=6, spaceAfter=4)
CELL = ParagraphStyle("cell", fontName="Times", fontSize=10.5, leading=13, textColor=INK)
CELL_HEAD = ParagraphStyle("cellhead", parent=CELL, fontName="TimesB")
SUB = ParagraphStyle("sub", fontName="Times", fontSize=10, leading=12, alignment=TA_CENTER, textColor=INK)
CODE = ParagraphStyle("code", fontName="Mono", fontSize=8.6, leading=11, textColor=INK)

figure_number = [0]
table_number = [0]


#---------- text helpers ----------

def p(text, style=BODY):
    return Paragraph(text, style)


def bullets(items):
    return [Paragraph(item, BULLET, bulletText="•") for item in items]


def numbered(items):
    return [Paragraph(item, BULLET, bulletText="%d." % index) for index, item in enumerate(items, 1)]


def h1(text):
    return [PageBreak(), Paragraph(text, H1)]


def h2(text):
    return [CondPageBreak(90), Paragraph(text, H2)]


def h3(text):
    return [CondPageBreak(70), Paragraph(text, H3)]


def next_figure(caption):
    figure_number[0] += 1
    return Paragraph("%d pav. %s" % (figure_number[0], caption), CAPTION)


def figure(content, caption):
    return KeepTogether([Spacer(1, 4), content, next_figure(caption)])


def table(caption, rows, widths, font_size=None):
    table_number[0] += 1
    cell = CELL
    head = CELL_HEAD
    if font_size:
        cell = ParagraphStyle("c%d" % table_number[0], parent=CELL, fontSize=font_size, leading=font_size + 2.5)
        head = ParagraphStyle("h%d" % table_number[0], parent=cell, fontName="TimesB")
    data = []
    for index, row in enumerate(rows):
        style = head if index == 0 else cell
        data.append([Paragraph(str(value), style) for value in row])
    total = sum(widths)
    grid = Table(data, colWidths=[FW * width / total for width in widths], repeatRows=1)
    grid.setStyle(TableStyle([
        ("VALIGN", (0, 0), (-1, -1), "TOP"),
        ("GRID", (0, 0), (-1, -1), 0.5, GRID),
        ("BACKGROUND", (0, 0), (-1, 0), HEAD),
        ("LEFTPADDING", (0, 0), (-1, -1), 4),
        ("RIGHTPADDING", (0, 0), (-1, -1), 4),
        ("TOPPADDING", (0, 0), (-1, -1), 2.5),
        ("BOTTOMPADDING", (0, 0), (-1, -1), 3.5),
    ]))
    caption_paragraph = Paragraph("%d lentelė. %s" % (table_number[0], caption), TABLE_CAPTION)
    if len(rows) <= 14:
        return [KeepTogether([caption_paragraph, grid]), Spacer(1, 8)]
    return [caption_paragraph, grid, Spacer(1, 8)]


def code(text):
    lines = [escape(line).replace(" ", "&nbsp;") for line in text.strip("\n").split("\n")]
    block = Table([[Paragraph("<br/>".join(lines), CODE)]], colWidths=[FW])
    block.setStyle(TableStyle([
        ("BOX", (0, 0), (-1, -1), 0.5, GRID),
        ("BACKGROUND", (0, 0), (-1, -1), SOFT),
        ("LEFTPADDING", (0, 0), (-1, -1), 8),
        ("TOPPADDING", (0, 0), (-1, -1), 5),
        ("BOTTOMPADDING", (0, 0), (-1, -1), 6),
    ]))
    return block


#---------- images ----------

def picture(name, width_mm):
    path = os.path.join(ASSETS, name)
    with PilImage.open(path) as source:
        pixel_w, pixel_h = source.size
    width = width_mm * mm
    return Image(path, width=width, height=width * pixel_h / pixel_w)


def desktop_shot(name, caption, width_mm=None):
    with PilImage.open(os.path.join(ASSETS, name)) as source:
        pixel_w = source.size[0]
    if width_mm is None:
        width_mm = min(FW / mm, pixel_w * 0.15)
    image = picture(name, width_mm)
    framed = Table([[image]], colWidths=[width_mm * mm + 2])
    framed.setStyle(TableStyle([("BOX", (0, 0), (-1, -1), 0.5, GRID), ("LEFTPADDING", (0, 0), (-1, -1), 1),
                                ("RIGHTPADDING", (0, 0), (-1, -1), 1), ("TOPPADDING", (0, 0), (-1, -1), 1),
                                ("BOTTOMPADDING", (0, 0), (-1, -1), 1)]))
    return figure(framed, caption)


def phone_row(items, caption, width_mm=42):
    #items: (file name, sub caption)
    images = []
    labels = []
    for index, (name, sub) in enumerate(items):
        image = picture(name, width_mm)
        framed = Table([[image]], colWidths=[width_mm * mm + 2])
        framed.setStyle(TableStyle([("BOX", (0, 0), (-1, -1), 0.5, GRID), ("LEFTPADDING", (0, 0), (-1, -1), 1),
                                    ("RIGHTPADDING", (0, 0), (-1, -1), 1), ("TOPPADDING", (0, 0), (-1, -1), 1),
                                    ("BOTTOMPADDING", (0, 0), (-1, -1), 1)]))
        images.append(framed)
        label = sub if len(items) == 1 else "%s) %s" % ("abcdef"[index], sub)
        labels.append(Paragraph(label, SUB))
    column = FW / len(items)
    grid = Table([images, labels], colWidths=[column] * len(items))
    grid.setStyle(TableStyle([("ALIGN", (0, 0), (-1, -1), "CENTER"), ("VALIGN", (0, 0), (-1, -1), "TOP"),
                              ("TOPPADDING", (0, 1), (-1, 1), 3)]))
    return figure(grid, caption)


#---------- drawing helpers ----------

def text(drawing, x, y, value, size=7.5, font="Arial", anchor="start", color=INK):
    drawing.add(String(x, y, value, fontName=font, fontSize=size, fillColor=color, textAnchor=anchor))


def box(drawing, x, y, width, height, lines, fill=SOFT, stroke=LINE, radius=4, size=7.6, bold_first=True):
    drawing.add(Rect(x, y, width, height, rx=radius, ry=radius, fillColor=fill, strokeColor=stroke, strokeWidth=0.9))
    line_height = size + 2.6
    top = y + height / 2 + (len(lines) - 1) * line_height / 2 - size * 0.35
    for index, value in enumerate(lines):
        font = "ArialB" if index == 0 and bold_first else "Arial"
        text(drawing, x + width / 2, top - index * line_height, value, size, font, "middle")


def head(drawing, x1, y1, x2, y2, kind="open", color=LINE, size=6.5):
    dx = x2 - x1
    dy = y2 - y1
    length = (dx * dx + dy * dy) ** 0.5
    ux = dx / length
    uy = dy / length
    left = (x2 - ux * size - uy * size * 0.5, y2 - uy * size + ux * size * 0.5)
    right = (x2 - ux * size + uy * size * 0.5, y2 - uy * size - ux * size * 0.5)
    if kind == "open":
        drawing.add(Line(x2, y2, left[0], left[1], strokeColor=color, strokeWidth=0.9))
        drawing.add(Line(x2, y2, right[0], right[1], strokeColor=color, strokeWidth=0.9))
    elif kind == "filled":
        drawing.add(Polygon([x2, y2, left[0], left[1], right[0], right[1]], fillColor=color, strokeColor=color))
    elif kind == "triangle":
        big_left = (x2 - ux * 9 - uy * 5.5, y2 - uy * 9 + ux * 5.5)
        big_right = (x2 - ux * 9 + uy * 5.5, y2 - uy * 9 - ux * 5.5)
        drawing.add(Polygon([x2, y2, big_left[0], big_left[1], big_right[0], big_right[1]], fillColor=colors.white,
                            strokeColor=color, strokeWidth=0.9))


def path(drawing, points, end=None, dashed=False, color=LINE, width=0.9):
    flat = []
    for x, y in points:
        flat.extend([x, y])
    line = PolyLine(flat, strokeColor=color, strokeWidth=width)
    if dashed:
        line.strokeDashArray = [3, 2]
    drawing.add(line)
    if end:
        (x1, y1), (x2, y2) = points[-2], points[-1]
        head(drawing, x1, y1, x2, y2, end, color)


def tag(drawing, x, y, value, size=6.6, anchor="middle", color=INK, background=True, font="ArialI"):
    if background:
        width = pdfmetrics.stringWidth(value, font, size)
        left = x - width / 2 if anchor == "middle" else (x if anchor == "start" else x - width)
        drawing.add(Rect(left - 1.5, y - 2, width + 3, size + 2.5, fillColor=colors.white, strokeColor=None))
    text(drawing, x, y, value, size, font, anchor, color)


#---------- uml class boxes ----------

FIELD_SIZE = 6.7
FIELD_LINE = 8.6
NAME_SIZE = 7.8


class Uml:
    def __init__(self, x, top, width, height):
        self.x = x
        self.top = top
        self.width = width
        self.height = height
        self.bottom = top - height
        self.right = x + width
        self.cx = x + width / 2


def uml(drawing, x, top, width, name, fields=(), methods=(), stereotype=None, abstract=False):
    header = 15 + (8 if stereotype else 0)
    height = header + (len(fields) * FIELD_LINE + 5 if fields else 4) + (len(methods) * FIELD_LINE + 5 if methods else 0)
    drawing.add(Rect(x, top - height, width, height, fillColor=colors.white, strokeColor=LINE, strokeWidth=0.9))
    drawing.add(Rect(x, top - header, width, header, fillColor=HEAD, strokeColor=LINE, strokeWidth=0.9))
    if stereotype:
        text(drawing, x + width / 2, top - 9, "«%s»" % stereotype, 6.4, "Arial", "middle")
    text(drawing, x + width / 2, top - header + 4.5, name, NAME_SIZE, "ArialI" if abstract else "ArialB", "middle")
    y = top - header - FIELD_LINE + 1.5
    for field in fields:
        check_width(field, width, name)
        text(drawing, x + 3.5, y, field, FIELD_SIZE)
        y -= FIELD_LINE
    if methods:
        line_y = top - header - (len(fields) * FIELD_LINE + 5 if fields else 4)
        drawing.add(Line(x, line_y, x + width, line_y, strokeColor=LINE, strokeWidth=0.6))
        y = line_y - FIELD_LINE + 1.5
        for method in methods:
            check_width(method, width, name)
            text(drawing, x + 3.5, y, method, FIELD_SIZE)
            y -= FIELD_LINE
    return Uml(x, top, width, height)


def check_width(value, width, name):
    if pdfmetrics.stringWidth(value, "Arial", FIELD_SIZE) > width - 6:
        print("WARNING: text too wide in", name, ":", value)


#---------- diagrams ----------

def actor(drawing, x, y, name):
    #stick figure, y is the feet
    drawing.add(Circle(x, y + 33, 5.5, fillColor=colors.white, strokeColor=LINE, strokeWidth=0.9))
    drawing.add(Line(x, y + 27.5, x, y + 13, strokeColor=LINE, strokeWidth=0.9))
    drawing.add(Line(x - 9, y + 22, x + 9, y + 22, strokeColor=LINE, strokeWidth=0.9))
    drawing.add(Line(x, y + 13, x - 7, y, strokeColor=LINE, strokeWidth=0.9))
    drawing.add(Line(x, y + 13, x + 7, y, strokeColor=LINE, strokeWidth=0.9))
    text(drawing, x, y - 10, name, 7.4, "ArialB", "middle")


def context_diagram():
    drawing = Drawing(FW, 262)
    drawing.add(Rect(96, 14, 274, 236, rx=8, ry=8, fillColor=colors.HexColor("#fafbfb"), strokeColor=LINE,
                     strokeWidth=0.9, strokeDashArray=[4, 3]))
    text(drawing, 233, 238, "Gyvūnų priežiūros sistema", 8.4, "ArialB", "middle")
    box(drawing, 112, 168, 100, 50, ["Android programėlė", "Java, HttpURLConnection,", "Gson"])
    box(drawing, 112, 72, 100, 54, ["REST API (backend)", "Spring Boot, :8080", "naudoja core"])
    box(drawing, 256, 134, 100, 54, ["Darbalaukio programa", "JavaFX", "naudoja core"])
    box(drawing, 214, 24, 100, 38, ["MariaDB", "kursinis_mkam, :3306"], fill=WARM, stroke=WARM_LINE)
    path(drawing, [(162, 168), (162, 126)], "filled")
    path(drawing, [(162, 126), (162, 168)], "filled")
    tag(drawing, 166, 144, "HTTP + JSON", anchor="start")
    path(drawing, [(212, 84), (240, 62)], "filled")
    tag(drawing, 206, 64, "Hibernate (JDBC)", anchor="end")
    path(drawing, [(306, 134), (290, 62)], "filled")
    tag(drawing, 304, 92, "Hibernate (JDBC)", anchor="start")
    actor(drawing, 38, 182, "Gyvūno savininkas")
    actor(drawing, 38, 88, "Prižiūrėtojas")
    actor(drawing, 428, 182, "Įmonės vadovas")
    actor(drawing, 428, 88, "Administratorius")
    path(drawing, [(50, 204), (112, 196)])
    path(drawing, [(50, 110), (112, 178)])
    path(drawing, [(416, 204), (356, 172)])
    path(drawing, [(416, 110), (356, 150)])
    text(drawing, 233, 2, "Išorinių sistemų nėra: mokėjimai, žemėlapiai ir el. paštas nenaudojami", 7, "ArialI", "middle", GREY)
    return drawing


def domain_diagram():
    drawing = Drawing(FW, 372)
    width = 88
    height = 30
    centers_x = [44, 170, 296, 422]
    centers_y = [352, 282, 206, 128, 46]
    names = {
        (0, 0): ["Adresas", "miestas, koordinatės"],
        (0, 1): ["Paslaugų įmonė"],
        (0, 2): ["Įmonės vadovas"],
        (0, 3): ["Administratorius", "visi duomenys (CRUD)"],
        (1, 0): ["Gyvūno savininkas"],
        (1, 1): ["Komentaras"],
        (1, 2): ["Paslauga"],
        (1, 3): ["Darbo grafikas", "dienos, valandos"],
        (2, 0): ["Gyvūnas", "rūšis, dydis"],
        (2, 1): ["Rezervacija", "laikas, būsena"],
        (2, 2): ["Prižiūrėtojas"],
        (2, 3): ["Nedarbo laikas", "atostogos"],
        (3, 0): ["Atsiliepimas", "įvertinimas 1–5"],
        (3, 1): ["Žinutė"],
        (3, 2): ["Vykdymo žurnalas"],
        (3, 3): ["Incidentas"],
        (4, 2): ["Nuotrauka"],
    }

    def edge(cell, side):
        row, col = cell
        x = centers_x[col]
        y = centers_y[row]
        if side == "top":
            return x, y + height / 2
        if side == "bottom":
            return x, y - height / 2
        if side == "left":
            return x - width / 2, y
        return x + width / 2, y

    links = [
        ((0, 0), "right", (0, 1), "left", "yra", "1", "1"),
        ((0, 1), "right", (0, 2), "left", "vadovauja", "1", "N"),
        ((0, 1), "bottom", (1, 2), "top", "teikia", "1", "N"),
        ((0, 2), "bottom", (1, 2), "top", "valdo", "1", "N"),
        ((0, 1), "bottom", (1, 1), "top", "profilis", "1", "N"),
        ((1, 0), "right", (1, 1), "left", "rašo", "1", "N"),
        ((1, 0), "bottom", (2, 0), "top", "registruoja", "1", "N"),
        ((1, 0), "bottom", (2, 1), "top", "užsako", "1", "N"),
        ((2, 0), "right", (2, 1), "left", "kam", "1", "N"),
        ((1, 2), "bottom", (2, 1), "top", "užsakoma", "1", "N"),
        ((1, 2), "bottom", (2, 2), "top", "priskirti", "N", "N"),
        ((2, 1), "right", (2, 2), "left", "vykdo", "N", "1"),
        ((2, 2), "top", (1, 3), "bottom", "turi", "1", "N"),
        ((2, 2), "right", (2, 3), "left", "turi", "1", "N"),
        ((2, 1), "bottom", (3, 0), "top", "įvertinama", "1", "N"),
        ((2, 1), "bottom", (3, 1), "top", "pokalbis", "1", "N"),
        ((2, 2), "bottom", (3, 2), "top", "pildo", "1", "N"),
        ((2, 1), "bottom", (3, 2), "top", "", "1", "0..1"),
        ((2, 2), "bottom", (3, 3), "top", "registruoja", "1", "N"),
        ((3, 2), "bottom", (4, 2), "top", "turi", "1", "N"),
    ]
    #spread several lines that leave the same side
    offsets = {}
    for source, source_side, target, target_side, *_ in links:
        offsets.setdefault((source, source_side), []).append(target)
        offsets.setdefault((target, target_side), []).append(source)

    def anchor(cell, side, other):
        x, y = edge(cell, side)
        group = offsets[(cell, side)]
        if len(group) > 1 and side in ("top", "bottom"):
            ordered = sorted(group, key=lambda item: centers_x[item[1]])
            index = ordered.index(other)
            x += (index - (len(group) - 1) / 2) * 24
        return x, y

    for cell, lines in names.items():
        row, col = cell
        fill = WARM if cell == (2, 1) else SOFT
        stroke = WARM_LINE if cell == (2, 1) else LINE
        box(drawing, centers_x[col] - width / 2, centers_y[row] - height / 2, width, height, lines, fill=fill,
            stroke=stroke, size=7)
    for source, source_side, target, target_side, name, mult_source, mult_target in links:
        x1, y1 = anchor(source, source_side, target)
        x2, y2 = anchor(target, target_side, source)
        drawing.add(Line(x1, y1, x2, y2, strokeColor=LINE, strokeWidth=0.8))
        if name and y1 == y2:
            tag(drawing, (x1 + x2) / 2, y1 + 3.5, name, background=False)
        elif name:
            tag(drawing, (x1 + x2) / 2, (y1 + y2) / 2 - 2, name)
        place_mult(drawing, x1, y1, x2, y2, mult_source)
        place_mult(drawing, x2, y2, x1, y1, mult_target)
    #comment replies point to the parent comment
    x, y = edge((1, 1), "right")
    path(drawing, [(x, y + 7), (x + 14, y + 7), (x + 14, y - 7), (x, y - 7)])
    tag(drawing, x + 19, y + 10.5, "atsakymas į", background=False)
    return drawing


def place_mult(drawing, x1, y1, x2, y2, value):
    #number next to the line end, on the side away from the line
    dx = x2 - x1
    dy = y2 - y1
    if abs(dy) < 0.01:
        step = 6 if dx > 0 else -6
        text(drawing, x1 + step, y1 - 9, value, 6.6, "ArialB", "start" if dx > 0 else "end", ACCENT)
        return
    y = y1 + 3 if dy > 0 else y1 - 9.5
    if abs(dx) < 0.01 or dx < 0:
        text(drawing, x1 + 3.5, y, value, 6.6, "ArialB", "start", ACCENT)
    else:
        text(drawing, x1 - 3.5, y, value, 6.6, "ArialB", "end", ACCENT)


def class_diagram_people():
    drawing = Drawing(FW, 392)
    top = 388
    user = uml(drawing, 110, top, 150, "User", [
        "- id : Long", "- username : String", "- passwordHash : String", "- name : String", "- surname : String",
        "- email : String", "- phoneNumber : String", "- blocked : boolean", "- dateCreated : LocalDateTime",
        "- dateModified : LocalDateTime"], ["+ getRole() : UserRole"], abstract=True)
    address = uml(drawing, 350, top, 116, "Address", [
        "- id : Long", "- street : String", "- city : String", "- postalCode : String", "- country : String",
        "- latitude : Double", "- longitude : Double"])
    bus = user.bottom - 14
    row2 = bus - 14
    client = uml(drawing, 0, row2, 88, "Client", ["- city : String", "- latitude : Double", "- longitude : Double"])
    admin = uml(drawing, 96, row2, 40, "Admin")
    employee = uml(drawing, 144, row2, 118, "Employee", ["- position : String", "- specialization : String"])
    manager = uml(drawing, 272, row2, 46, "Manager")
    company = uml(drawing, 350, row2, 116, "Company", [
        "- id : Long", "- name : String", "- companyCode : String", "- description : String", "- webSite : String",
        "- phoneNumber : String"])
    row3 = company.bottom - 34
    pet = uml(drawing, 0, row3, 90, "Pet", [
        "- id : Long", "- name : String", "- species : PetSpecies", "- size : PetSize", "- breed : String",
        "- birthday : LocalDate"])
    hours = uml(drawing, 98, row3, 98, "WorkingHours", [
        "- id : Long", "- dayOfWeek : DayOfWeek", "- startTime : LocalTime", "- endTime : LocalTime",
        "- breakStart : LocalTime", "- breakEnd : LocalTime", "- maxPets : int"])
    time_off = uml(drawing, 204, row3, 106, "TimeOff", [
        "- id : Long", "- startTime : LocalDateTime", "- endTime : LocalDateTime", "- type : TimeOffType",
        "- reason : String"])
    service = uml(drawing, 318, row3, 148, "Service", [
        "- id : Long", "- name : String", "- description : String", "- type : ServiceType", "- price : BigDecimal",
        "- durationMinutes : int", "- location : ServiceLocation", "- active : boolean",
        "- temporarilyUnavailable : boolean", "- allowedSpecies : Set<PetSpecies>", "- allowedSizes : Set<PetSize>"],
        ["+ isAvailable() : boolean"])
    #inheritance
    drawing.add(Line(client.cx, bus, manager.cx, bus, strokeColor=LINE, strokeWidth=0.9))
    for child in (client, admin, employee, manager):
        drawing.add(Line(child.cx, child.top, child.cx, bus, strokeColor=LINE, strokeWidth=0.9))
    path(drawing, [(user.cx, bus), (user.cx, user.bottom)], "triangle")
    #associations
    path(drawing, [(address.x + 58, company.top), (address.x + 58, address.bottom)], "open")
    place_text(drawing, address.x + 62, company.top + 4, "*")
    place_text(drawing, address.x + 62, address.bottom - 9, "0..1")
    path(drawing, [(employee.right, row2 - 28), (company.x, row2 - 28)], "open")
    place_text(drawing, employee.right + 3, row2 - 37, "*")
    place_text(drawing, company.x - 8, row2 - 37, "1")
    tag(drawing, (employee.right + company.x) / 2 + 12, row2 - 25, "dirba", background=False)
    path(drawing, [(manager.right, row2 - 9.5), (company.x, row2 - 9.5)], "open")
    place_text(drawing, manager.right + 3, row2 - 18, "*")
    place_text(drawing, company.x - 7, row2 - 18, "1")
    path(drawing, [(pet.cx, pet.top), (pet.cx, client.bottom)], "open")
    place_text(drawing, pet.cx + 4, pet.top + 4, "*")
    place_text(drawing, pet.cx + 4, client.bottom - 9, "1")
    tag(drawing, pet.cx - 4, (pet.top + client.bottom) / 2 - 2, "savininkas", anchor="end", background=False)
    path(drawing, [(175, hours.top), (175, employee.bottom)], "open")
    place_text(drawing, 179, hours.top + 4, "*")
    path(drawing, [(235, time_off.top), (235, employee.bottom)], "open")
    place_text(drawing, 239, time_off.top + 4, "*")
    place_text(drawing, 179, employee.bottom - 9, "1")
    place_text(drawing, 239, employee.bottom - 9, "1")
    middle = row2 - 80
    path(drawing, [(330, service.top), (330, middle), (252, middle), (252, employee.bottom)], "open")
    place_text(drawing, 334, service.top + 4, "*")
    place_text(drawing, 256, employee.bottom - 9, "*")
    tag(drawing, 292, middle + 3, "prižiūrėtojai", background=False)
    path(drawing, [(420, service.top), (420, company.bottom)], "open")
    place_text(drawing, 424, service.top + 4, "*")
    place_text(drawing, 424, company.bottom - 9, "1")
    return drawing


def place_text(drawing, x, y, value):
    text(drawing, x, y, value, 6.6, "ArialB", "start", ACCENT)


def class_diagram_reservation():
    drawing = Drawing(FW, 462)
    status = uml(drawing, 150, 458, 130, "ReservationStatus", [
        "PENDING", "CONFIRMED", "IN_PROGRESS", "COMPLETED", "CANCELLED", "REJECTED"],
        ["+ canChangeTo(next) : boolean"], stereotype="enumeration")
    row2 = status.bottom - 22
    client = uml(drawing, 0, row2, 80, "Client")
    pet = uml(drawing, 0, row2 - 44, 80, "Pet")
    service = uml(drawing, 380, row2, 86, "Service")
    employee = uml(drawing, 380, row2 - 44, 86, "Employee")
    reservation = uml(drawing, 132, row2, 166, "Reservation", [
        "- id : Long", "- startTime : LocalDateTime", "- endTime : LocalDateTime", "- status : ReservationStatus",
        "- notes : String", "- dateCreated : LocalDateTime"], ["+ overlaps(from, to) : boolean"])
    path(drawing, [(reservation.cx, reservation.top), (status.cx, status.bottom)], "open", dashed=True)
    for other, y_offset in ((client, 9.5), (pet, 53.5)):
        path(drawing, [(reservation.x, row2 - y_offset), (other.right, row2 - y_offset)], "open")
        place_text(drawing, reservation.x - 9, row2 - y_offset + 3, "*")
        place_text(drawing, other.right + 9, row2 - y_offset + 3, "1")
    for other, y_offset in ((service, 9.5), (employee, 53.5)):
        path(drawing, [(reservation.right, row2 - y_offset), (other.x, row2 - y_offset)], "open")
        place_text(drawing, reservation.right + 3, row2 - y_offset + 3, "*")
        place_text(drawing, other.x - 14, row2 - y_offset + 3, "1")
    row3 = reservation.bottom - 36
    message = uml(drawing, 0, row3, 110, "Message", [
        "- id : Long", "- text : String", "- sentAt : LocalDateTime", "- readAt : LocalDateTime", "- edited : boolean",
        "- editedAt : LocalDateTime", "- sender : User", "- recipient : User"])
    report = uml(drawing, 118, row3, 114, "ServiceReport", [
        "- id : Long", "- actualStart : LocalDateTime", "- actualEnd : LocalDateTime", "- description : String",
        "- walkedKm : BigDecimal", "- fed : boolean"])
    incident = uml(drawing, 240, row3, 110, "Incident", [
        "- id : Long", "- description : String", "- status : IncidentStatus", "- dateCreated : LocalDateTime",
        "- reportedBy : User"])
    review = uml(drawing, 358, row3, 108, "Review", [
        "- id : Long", "- rating : int", "- petBehaviourRating : Integer", "- comment : String", "- active : boolean",
        "- dateCreated : LocalDateTime", "- author : User"])
    children = [(message, 150, "*"), (report, 200, "0..1"), (incident, 240, "*"), (review, 285, "*")]
    for child, x_on_reservation, multiplicity in children:
        path(drawing, [(child.cx, child.top), (x_on_reservation, reservation.bottom)], "open")
        place_text(drawing, child.cx + 4, child.top + 4, multiplicity)
        place_text(drawing, x_on_reservation + 7, reservation.bottom - 10, "1")
    row4 = message.bottom - 18
    photo = uml(drawing, 118, row4, 114, "ReportPhoto", [
        "- id : Long", "- fileName : String", "- data : byte[]", "- uploadedAt : LocalDateTime"])
    path(drawing, [(photo.cx, photo.top), (photo.cx, report.bottom)], "open")
    place_text(drawing, photo.cx + 4, photo.top + 4, "*")
    place_text(drawing, photo.cx + 4, report.bottom - 9, "1")
    comment = uml(drawing, 284, row4, 130, "Comment", [
        "- id : Long", "- text : String", "- dateCreated : LocalDateTime", "- edited : boolean", "- removed : boolean",
        "- company : Company", "- author : User"], ["+ getVisibleText() : String"])
    loop_top = comment.top - 22
    loop_bottom = comment.top - 62
    path(drawing, [(comment.right, loop_top), (comment.right + 22, loop_top), (comment.right + 22, loop_bottom),
                   (comment.right, loop_bottom)], "open")
    place_text(drawing, comment.right + 3, loop_top + 3, "*")
    place_text(drawing, comment.right + 3, loop_bottom - 9, "0..1")
    tag(drawing, comment.right + 26, (loop_top + loop_bottom) / 2 - 2, "parent", anchor="start", background=False)
    return drawing


def realization_diagram():
    drawing = Drawing(FW, 262)
    width = 108
    gap = (FW - 4 * width) / 3
    columns = [
        ("android", "Gradle projektas", [
            "LoginActivity, RegisterActivity", "MainActivity – meniu pagal rolę", "SearchActivity, ServiceActivity",
            "ReservationsActivity,", "ReservationActivity", "ChatActivity, ReportActivity", "ReviewActivity,",
            "CompanyActivity", "PetsActivity, PetFormActivity", "ScheduleActivity", "Utils – HTTP užklausos",
            "SessionManager, SessionUser", "model/ – JSON klasės", "res/layout – ekranų XML"]),
        ("backend", "Spring Boot", [
            "ApiApplication", "AuthController", "ServiceController", "ReservationController", "CompanyController",
            "PetController", "ScheduleController", "SessionTokens – žetonai", "ApiErrors – HTTP kodai",
            "dto/ – ...Request.applyTo()", "dto/ – ...Response.from()"]),
        ("core", "bendras modulis", [
            "model/ – 18 esybių, 7 enum", "db/ – Database, Transactions,", "DbErrors, išimčių klasės",
            "service/ – AuthService,", "AccessRules, Validation,", "ServiceSearch, RatingService,",
            "AvailabilityService,", "ReservationService,", "MessageService, ReportService,", "ReviewService,",
            "CommentService, PetService,", "CompanyService,", "ScheduleService, DataStore",
            "META-INF/persistence.xml"]),
        ("desktop", "JavaFX", [
            "Launcher, MainApplication", "LoginController, MainController", "login-view.fxml,",
            "main-view.fxml, style.css", "skirtukai: DataTab, ServicesTab,", "StaffTab, ReservationsTab,",
            "CalendarTab, CommentsTab,", "ReviewsTab", "formos: UserEditor, PetEditor,", "ServiceEditor, ...Editor",
            "langai: ChatWindow,", "ReportWindow, ScheduleWindow", "Session, Tables, Ui, FormDialog"]),
    ]
    top = 258
    box_height = 186
    for index, (name, subtitle, lines) in enumerate(columns):
        x = index * (width + gap)
        fill = HEAD if name == "core" else SOFT
        drawing.add(Rect(x, top - box_height, width, box_height, rx=4, ry=4, fillColor=fill, strokeColor=LINE,
                         strokeWidth=0.9))
        text(drawing, x + width / 2, top - 13, name, 8.6, "ArialB", "middle")
        text(drawing, x + width / 2, top - 23, subtitle, 6.8, "ArialI", "middle", GREY)
        drawing.add(Line(x, top - 28, x + width, top - 28, strokeColor=LINE, strokeWidth=0.6))
        y = top - 39
        for line in lines:
            if pdfmetrics.stringWidth(line, "Arial", 6.6) > width - 8:
                print("WARNING: realization text too wide:", line)
            text(drawing, x + 4, y, line, 6.6)
            y -= 10.4
    middle = top - box_height / 2
    first_gap = width
    path(drawing, [(first_gap, middle), (first_gap + gap, middle)], "filled")
    path(drawing, [(first_gap + gap, middle - 12), (first_gap, middle - 12)], "filled")
    tag(drawing, first_gap + gap / 2, middle + 6, "HTTP", size=6.2, background=False)
    second = 2 * width + gap
    path(drawing, [(second, middle), (second + gap, middle)], "filled")
    third = 3 * width + 2 * gap
    path(drawing, [(third + gap, middle), (third, middle)], "filled")
    core_x = 2 * (width + gap)
    database_top = top - box_height - 26
    path(drawing, [(core_x + width / 2, top - box_height), (core_x + width / 2, database_top)], "filled")
    tag(drawing, core_x + width / 2 + 4, top - box_height - 15, "Hibernate / JDBC", anchor="start", background=False)
    box(drawing, core_x - 30, database_top - 40, width + 60, 40, ["MariaDB „kursinis_mkam“",
                                                                  "21 lentelė (sql/02_schema.sql)"],
        fill=WARM, stroke=WARM_LINE)
    text(drawing, 0, 26, "Rodyklės: android siunčia HTTP užklausas į backend;", 6.8, "ArialI", "start", GREY)
    text(drawing, 0, 16, "backend ir desktop naudoja core klases;", 6.8, "ArialI", "start", GREY)
    text(drawing, 0, 6, "tik core per Hibernate jungiasi prie DB.", 6.8, "ArialI", "start", GREY)
    return drawing


def login_sequence():
    drawing = Drawing(FW, 330)
    columns = {"android": 52, "backend": 232, "db": 412}
    titles = {"android": ["Android", "LoginActivity"], "backend": ["Backend", "AuthController"],
              "db": ["MariaDB", "app_users"]}
    for key, x in columns.items():
        fill = WARM if key == "db" else SOFT
        stroke = WARM_LINE if key == "db" else LINE
        box(drawing, x - 50, 292, 100, 34, titles[key], fill=fill, stroke=stroke)
        line = Line(x, 292, x, 6, strokeColor=GRID, strokeWidth=0.8)
        line.strokeDashArray = [3, 3]
        drawing.add(line)
    messages = [
        ("android", "backend", "1. POST /api/auth/login {username, password}"),
        ("backend", "db", "2. naudotojo paieška pagal username"),
        ("db", "backend", "3. grąžinamas password_hash"),
        ("backend", "backend", "4. BCrypt.checkpw(), ar neužblokuotas"),
        ("backend", "backend", "5. SessionTokens.create() – atsitiktinis UUID"),
        ("backend", "android", "6. 200 OK {token, user}"),
        ("android", "backend", "7. GET /api/reservations, antraštė Authorization"),
        ("backend", "db", "8. naudotojas įkeliamas iš naujo pagal žetoną"),
        ("backend", "android", "9. 200 OK – tik šio naudotojo rezervacijos"),
    ]
    y = 272
    for source, target, value in messages:
        x1 = columns[source]
        x2 = columns[target]
        if source == target:
            drawing.add(Rect(x1 - 3, y - 11, 6, 18, fillColor=HEAD, strokeColor=LINE, strokeWidth=0.6))
            text(drawing, x1 + 9, y - 4, value, 7.2)
        else:
            dashed = x2 < x1
            path(drawing, [(x1, y - 6), (x2 + (-1 if x2 > x1 else 1), y - 6)], "filled" if not dashed else "open",
                 dashed=dashed)
            text(drawing, (x1 + x2) / 2, y - 1.5, value, 7.2, "Arial", "middle")
        y -= 30
    return drawing


def reservation_activity():
    drawing = Drawing(FW, 418)
    cx = 170
    width = 230
    y = 411
    drawing.add(Circle(cx, y, 6, fillColor=INK, strokeColor=INK))
    steps = [
        ("action", ["Savininkas pasirenka paslaugą ir datą"]),
        ("action", ["GET /api/services/{id}/slots", "AvailabilityService.freeSlots grąžina laisvus laikus"]),
        ("action", ["Savininkas pasirenka laiką, gyvūną", "ir spaudžia „Rezervuoti“"]),
        ("action", ["POST /api/reservations → ReservationService.create"]),
        ("decision", ["Savininkas, neužblokuotas,", "gyvūnas priklauso jam?"], ["403 – prieiga draudžiama"]),
        ("decision", ["Paslauga teikiama, tinka rūšiai", "ir dydžiui, laikas ateityje?"], ["400 – aiškus klaidos", "pranešimas"]),
        ("action", ["Prižiūrėtojo eilutė užrakinama (PESSIMISTIC_WRITE)", "ir tikrinama AvailabilityService.isFree"]),
        ("decision", ["Yra laisva vieta", "(maxPets nepasiekta)?"], ["400 – laikas užimtas"]),
        ("action", ["Rezervacija įrašoma su būsena PENDING", "(„Laukia patvirtinimo“), grąžinama 201"]),
    ]
    previous = y - 6
    for kind, lines, *error in steps:
        height = 26 if len(lines) == 1 else 32
        if kind == "decision":
            height = 40
        top = previous - 10
        path(drawing, [(cx, previous), (cx, top)], "filled")
        if kind == "action":
            box(drawing, cx - width / 2, top - height, width, height, lines, radius=10, size=7.4, bold_first=False)
        else:
            half_w = 92
            half_h = height / 2
            middle = top - half_h
            drawing.add(Polygon([cx, top, cx + half_w, middle, cx, top - height, cx - half_w, middle],
                                fillColor=colors.white, strokeColor=LINE, strokeWidth=0.9))
            text(drawing, cx, middle + 1.5, lines[0], 7, "Arial", "middle")
            text(drawing, cx, middle - 7.5, lines[1], 7, "Arial", "middle")
            error_x = 330
            path(drawing, [(cx + half_w, middle), (error_x, middle)], "filled")
            tag(drawing, cx + half_w + 14, middle + 3, "ne", background=False)
            error_lines = error[0]
            error_height = 22 if len(error_lines) == 1 else 30
            box(drawing, error_x, middle - error_height / 2, 112, error_height, error_lines, fill=WARM,
                stroke=WARM_LINE, radius=10, size=7.2, bold_first=False)
            path(drawing, [(error_x + 112, middle), (error_x + 124, middle)], "filled")
            drawing.add(Circle(error_x + 130, middle, 5.5, fillColor=colors.white, strokeColor=INK, strokeWidth=0.9))
            drawing.add(Circle(error_x + 130, middle, 3, fillColor=INK, strokeColor=INK))
            tag(drawing, cx + 6, top - height - 7.5, "taip", anchor="start", background=False)
        previous = top - height
    path(drawing, [(cx, previous), (cx, previous - 10)], "filled")
    drawing.add(Circle(cx, previous - 16, 6, fillColor=colors.white, strokeColor=INK, strokeWidth=0.9))
    drawing.add(Circle(cx, previous - 16, 3.2, fillColor=INK, strokeColor=INK))
    return drawing


def slot_timeline():
    drawing = Drawing(FW, 160)
    left = 46
    right = FW - 8
    bar = 116
    step = (right - left) / 8

    def x_of(hour):
        return left + (hour - 9) * step

    drawing.add(Rect(left, bar, right - left, 20, fillColor=GREEN, strokeColor=LINE, strokeWidth=0.8))
    drawing.add(Rect(x_of(12), bar, step, 20, fillColor=colors.HexColor("#d9d9d9"), strokeColor=LINE, strokeWidth=0.8))
    text(drawing, x_of(12.5), bar + 7, "pertrauka", 7, "Arial", "middle")
    drawing.add(Rect(x_of(10), bar, step, 20, fillColor=YELLOW, strokeColor=WARM_LINE, strokeWidth=0.8))
    text(drawing, x_of(10.5), bar + 7, "2 rezervacijos", 7, "Arial", "middle")
    for hour in range(9, 18):
        text(drawing, x_of(hour), bar + 26, "%d:00" % hour, 7, "Arial", "middle", GREY)
    text(drawing, 0, bar + 7, "Darbo laikas", 7, "ArialB")
    text(drawing, 0, bar - 16, "Kandidatai (paslauga 60 min., kas 30 min., maxPets = 2):", 7, "ArialB")
    candidates = [(9.0, "laisva (2 vietos)"), (9.5, "užimta – 2 iš 2 vietų"), (11.0, "laisva (2 vietos)"),
                  (11.5, "netinka – kerta pertrauką"), (13.0, "laisva (2 vietos)")]
    y = bar - 36
    for begin, verdict in candidates:
        free = verdict.startswith("laisva")
        color = ACCENT if free else WARM_LINE
        drawing.add(Rect(x_of(begin), y, step, 11, fillColor=colors.white, strokeColor=color, strokeWidth=1))
        text(drawing, x_of(begin) + step + 5, y + 2.5, "%s–%s  %s" % (clock(begin), clock(begin + 1), verdict), 7,
             "Arial", "start", color)
        y -= 16
    return drawing


def clock(hour):
    whole = int(hour)
    minutes = int(round((hour - whole) * 60))
    return "%d:%02d" % (whole, minutes)


def status_diagram():
    drawing = Drawing(FW, 176)
    width = 100
    top = 110
    names = [("Laukia patvirtinimo", "PENDING"), ("Patvirtinta", "CONFIRMED"), ("Vykdoma", "IN_PROGRESS"),
             ("Įvykdyta", "COMPLETED")]
    gap = (FW - 22 - width * 4) / 3
    left = 22
    drawing.add(Circle(5, top + 22, 4.5, fillColor=INK, strokeColor=INK))
    path(drawing, [(9.5, top + 22), (left, top + 22)], "filled")
    for index, (title, code_name) in enumerate(names):
        x = left + index * (width + gap)
        fill = GREEN if code_name == "COMPLETED" else SOFT
        box(drawing, x, top, width, 44, [title, code_name], fill=fill, radius=10, size=7.4)
        if index < 3:
            path(drawing, [(x + width, top + 22), (x + width + gap, top + 22)], "filled")
    tag(drawing, left + width + gap / 2, top + 50, "teikėjas patvirtina", background=False)
    tag(drawing, left + 2 * width + 1.5 * gap, top + 50, "„Pradėti paslaugą“", background=False)
    tag(drawing, left + 3 * width + 2.5 * gap, top + 50, "„Užbaigti paslaugą“", background=False)
    box(drawing, left, 10, width, 40, ["Atmesta", "REJECTED"], fill=WARM, stroke=WARM_LINE, radius=10, size=7.4)
    cancel_x = left + width + gap + 40
    box(drawing, cancel_x, 10, width + 20, 40, ["Atšaukta", "CANCELLED"], fill=WARM, stroke=WARM_LINE, radius=10,
        size=7.4)
    path(drawing, [(left + width / 2, top), (left + width / 2, 50)], "filled")
    tag(drawing, left + width / 2 + 5, 78, "teikėjas atmeta", anchor="start", background=False)
    path(drawing, [(left + width - 12, top), (cancel_x + 22, 50)], "filled")
    path(drawing, [(left + width + gap + width / 2, top), (cancel_x + 70, 50)], "filled")
    tag(drawing, cancel_x + 84, 78, "atšaukia savininkas arba teikėjas", anchor="start", background=False)
    return drawing


def comment_tree():
    drawing = Drawing(FW, 128)
    rows = [("id", "parent_id", "tekstas"), ("1", "NULL", "Ar kerpate ir didelius šunis?"),
            ("2", "1", "Taip, kerpame visų dydžių šunis."), ("3", "2", "O kiek kainuotų labradoro kirpimas?"),
            ("4", "3", "Kaina ta pati – 35 €."), ("5", "NULL", "Mūsų bigliui irgi labai patiko.")]
    widths = [22, 40, 150]
    y = 118
    for index, row in enumerate(rows):
        x = 0
        for column, value in enumerate(row):
            fill = HEAD if index == 0 else colors.white
            drawing.add(Rect(x, y - 16, widths[column], 16, fillColor=fill, strokeColor=GRID, strokeWidth=0.6))
            text(drawing, x + 3, y - 11, value, 6.8, "ArialB" if index == 0 else "Arial")
            x += widths[column]
        y -= 16
    text(drawing, 106, 8, "lentelė comments", 6.8, "ArialI", "middle", GREY)
    path(drawing, [(222, 70), (250, 70)], "filled")
    tree = [(0, "1  Ar kerpate ir didelius šunis?"), (1, "2  Taip, kerpame visų dydžių šunis."),
            (2, "3  O kiek kainuotų labradoro kirpimas?"), (3, "4  Kaina ta pati – 35 €."),
            (0, "5  Mūsų bigliui irgi labai patiko.")]
    y = 112
    for depth, value in tree:
        x = 258 + depth * 18
        if depth > 0:
            drawing.add(Line(x - 12, y + 12, x - 12, y + 3, strokeColor=GRID, strokeWidth=0.8))
            drawing.add(Line(x - 12, y + 3, x - 2, y + 3, strokeColor=GRID, strokeWidth=0.8))
        width = pdfmetrics.stringWidth(value, "Arial", 6.8) + 8
        drawing.add(Rect(x - 2, y - 3, width, 13, rx=3, ry=3, fillColor=SOFT, strokeColor=LINE, strokeWidth=0.6))
        text(drawing, x + 2, y + 1, value, 6.8)
        y -= 21
    text(drawing, 350, 8, "medis, kurį sudaro CommentService.tree", 6.8, "ArialI", "middle", GREY)
    return drawing


#---------- pages ----------

class ReportDoc(BaseDocTemplate):
    def afterFlowable(self, flowable):
        if not isinstance(flowable, Paragraph):
            return
        name = flowable.style.name
        if name not in ("H1", "H2", "H3"):
            return
        level = {"H1": 0, "H2": 1, "H3": 2}[name]
        title = flowable.getPlainText()
        key = "h%d" % id(flowable)
        self.canv.bookmarkPage(key)
        self.canv.addOutlineEntry(title, key, level=level, closed=level > 0)
        self.notify("TOCEntry", (level, title, self.page, key))


def on_page(canvas, doc):
    canvas.saveState()
    canvas.setFont("Times", 11)
    canvas.drawRightString(PAGE_W - RIGHT, 12 * mm, str(doc.page))
    canvas.restoreState()


def on_title(canvas, doc):
    canvas.saveState()
    cx = LEFT + FW / 2
    logo = os.path.join(ASSETS, "herbas.png")
    size = 30 * mm
    canvas.drawImage(logo, cx - size / 2, PAGE_H - 22 * mm - size, size, size, mask="auto")
    canvas.setFont("TimesB", 14)
    canvas.drawCentredString(cx, PAGE_H - 64 * mm, "VILNIAUS GEDIMINO TECHNIKOS UNIVERSITETAS")
    canvas.setFont("Times", 13)
    canvas.drawCentredString(cx, PAGE_H - 72 * mm, "Fundamentinių mokslų fakultetas")
    canvas.drawCentredString(cx, PAGE_H - 79 * mm, "Informacinių sistemų katedra")
    canvas.setFont("Times", 14)
    canvas.drawCentredString(cx, PAGE_H - 118 * mm, "Matas Kaminskas")
    canvas.drawCentredString(cx, PAGE_H - 126 * mm, "PRIf-24/3")
    canvas.setFont("TimesB", 20)
    canvas.drawCentredString(cx, PAGE_H - 150 * mm, "GYVŪNŲ PRIEŽIŪROS SISTEMA")
    canvas.setFont("Times", 14)
    canvas.drawCentredString(cx, PAGE_H - 162 * mm, "Kursinis projektas")
    canvas.setFont("Times", 12)
    canvas.drawRightString(PAGE_W - RIGHT, PAGE_H - 205 * mm, "Vertino dr. Jūratė Janutėnaitė-Bogdanienė")
    canvas.setFont("Times", 13)
    canvas.drawCentredString(cx, 25 * mm, "Vilnius, 2026")
    canvas.restoreState()


#---------- content ----------

def contents_page():
    toc = TableOfContents()
    toc.levelStyles = [
        ParagraphStyle("toc0", fontName="TimesB", fontSize=12, leading=17, leftIndent=0, firstLineIndent=0),
        ParagraphStyle("toc1", fontName="Times", fontSize=12, leading=16, leftIndent=8 * mm, firstLineIndent=0),
        ParagraphStyle("toc2", fontName="Times", fontSize=11.5, leading=15, leftIndent=16 * mm, firstLineIndent=0),
    ]
    toc.dotsMinLevel = 0
    return [Paragraph("Turinys", ParagraphStyle("tt", parent=H1, alignment=TA_CENTER, spaceAfter=16)), toc]


def chapter_analysis():
    story = h1("1. Srities analizė")
    story += h2("1.1. Pasirinktos temos, projekto aktualumas")
    story.append(p("Kursiniam darbui pasirinkau dėstytojos siūlomą temą – gyvūnų priežiūros paslaugų sistemą. "
                   "Augintinių savininkai vis dažniau naudojasi kirpyklų, veterinarijos klinikų, gyvūnų auklių, "
                   "vedžiotojų ir dresuotojų paslaugomis. Dažniausiai tokia paslauga užsakoma telefonu arba per "
                   "socialinius tinklus: savininkas nemato, kada teikėjas turi laisvo laiko, sunku palyginti kainas "
                   "ir kitų klientų įvertinimus, o susirašinėjimas apie konkretų vizitą išsibarsto po skirtingas "
                   "programėles."))
    story.append(p("Paslaugų įmonėms taip pat nepatogu: darbuotojų grafikai, atostogos ir rezervacijos vedami "
                   "atskirai, todėl lengva tuo pačiu metu užrašyti daugiau gyvūnų, nei prižiūrėtojas gali "
                   "prižiūrėti. Savininkui dažnai trūksta informacijos, kas vyko paslaugos metu – ar gyvūnas buvo "
                   "pamaitintas, kiek nueita, ar nebuvo problemų."))
    story.append(p("Tema man patiko, nes ji apima visas semestro metu nagrinėtas technologijas: darbalaukio "
                   "programą, REST API, Android programėlę ir bendrą reliacinę duomenų bazę su Hibernate/JPA. Be to, "
                   "sritis turi tikrų verslo taisyklių – laisvų laikų skaičiavimą, rezervacijų būsenas, atsiliepimus "
                   "tik po įvykdytos paslaugos, rekursinius komentarus. Todėl projektas nėra vien duomenų įvedimo "
                   "formos."))
    story += h2("1.2. Projekto tikslas ir paskirtis")
    story.append(p("<b>Tikslas</b> – sukurti sistemą, kuri sujungia gyvūnų savininkus su paslaugų teikėjais ir leidžia "
                   "visą paslaugos kelią – nuo paieškos iki atsiliepimo – atlikti vienoje vietoje. Tikslui pasiekti "
                   "išsikėliau tokius uždavinius:"))
    story += bullets([
        "suprojektuoti bendrą duomenų bazę ir JPA esybes, kurias naudotų ir darbalaukio programa, ir backend;",
        "realizuoti prisijungimą su BCrypt slaptažodžių maiša (hash) ir duomenų matomumą pagal vartotojo rolę;",
        "sukurti paslaugų paiešką pagal dešimt požymių ir rikiavimą pagal kainą, atstumą, įvertinimą ir populiarumą;",
        "realizuoti darbo grafiką ir kalendorių, kuris rodo laisvus laikus ir atsižvelgia į didžiausią gyvūnų skaičių;",
        "realizuoti rezervacijas su būsenomis, susirašinėjimą prie rezervacijos, vykdymo žurnalą, atsiliepimus "
        "ir rekursinius komentarus teikėjo profilyje;",
        "sukurti JavaFX darbalaukio programą administratoriui ir vadovui bei Android programėlę savininkui ir "
        "prižiūrėtojui.",
    ])
    story.append(p("<b>Paskirtis.</b> Gyvūno savininkui sistema padeda rasti tinkamą paslaugą, užsisakyti laisvą laiką "
                   "ir sekti, kaip prižiūrimas jo augintinis. Prižiūrėtojas mato jam priskirtus darbus, tvarko savo "
                   "darbo grafiką ir pildo vykdymo žurnalą. Įmonės vadovas valdo įmonės paslaugas, darbuotojus ir "
                   "rezervacijas, o administratorius prižiūri visus sistemos duomenis."))
    story += h2("1.3. Pasirinkta Java technologija ir jos pagrindimas")
    story.append(p("Kuriu paskirstytą sistemą, kurią sudaro trys programos ir viena duomenų bazė. Darbalaukio "
                   "programa ir backend yra viename Maven daugiamoduliniame projekte (moduliai <i>core</i>, "
                   "<i>desktop</i>, <i>backend</i>), o Android programėlė – atskiras Gradle projektas. Naudojamos "
                   "technologijos ir jų pasirinkimo priežastys pateiktos 1 lentelėje."))
    story += table("Naudojamos technologijos", [
        ["Sistemos dalis", "Technologija", "Kodėl pasirinkau"],
        ["Bendras modulis <i>core</i>", "Java 21, JPA (Hibernate 6.6), MariaDB JDBC tvarkyklė",
         "Esybės, validavimas ir verslo taisyklės parašytos vieną kartą ir naudojamos abiejose Java programose."],
        ["Darbalaukio programa", "JavaFX 21 (FXML, CSS)",
         "Modernesnė už Swing, turi TableView ir TreeView valdiklius, išvaizdą galima keisti CSS failu."],
        ["Web backend", "Spring Boot 3.5 (spring-boot-starter-web)",
         "Paprasti REST valdikliai su anotacijomis, JSON paverčiamas automatiškai, įmontuotas Tomcat serveris."],
        ["Android programėlė", "Java, Android API 30+, HttpURLConnection, Gson, Executor ir Handler",
         "Dėstytojos šablono stilius: užklausa vykdoma fono gijoje, atsakymas rodomas pagrindinėje gijoje."],
        ["Duomenų bazė", "MariaDB (XAMPP)", "Nemokama, lengvai įdiegiama, duomenis patogu peržiūrėti per phpMyAdmin."],
        ["Surinkimas", "Maven Wrapper, Gradle", "Projektą galima sukompiliuoti be atskirai įdiegto Maven."],
    ], [2.2, 3.2, 5])
    story.append(p("Spring Boot pats moka sukurti duomenų bazės ryšį ir JPA konfigūraciją, tačiau tai išjungiau "
                   "(<i>DataSourceAutoConfiguration</i> ir <i>HibernateJpaAutoConfiguration</i> pašalintos). Backend "
                   "naudoja tą pačią <i>core</i> modulio <i>Database</i> klasę kaip ir darbalaukio programa, todėl "
                   "kiekviena taisyklė (pavyzdžiui, kas gali matyti rezervaciją) parašyta tik vienoje vietoje. "
                   "Hibernate nustatymas <i>hbm2ddl.auto=validate</i> reiškia, kad lenteles kuria SQL skriptai, o "
                   "Hibernate paleidimo metu tik patikrina, ar jos atitinka esybių klases."))
    story += h2("1.4. Sistemos vartotojai ir bendradarbiaujančios sistemos")
    story.append(p("Sistemos kontekstas pavaizduotas 1 paveiksle. Sistema turi keturis vartotojų tipus. Gyvūno "
                   "savininkas ir prižiūrėtojas naudoja Android programėlę, įmonės vadovas ir administratorius – "
                   "darbalaukio programą. Jei vartotojas bando prisijungti ne prie savo programos, jis gauna aiškų "
                   "pranešimą, kur turi jungtis."))
    story.append(figure(context_diagram(), "Sistemos kontekstas: vartotojai ir sistemos dalys"))
    story += table("Sistemos vartotojai", [
        ["Vartotojas", "Programa", "Pagrindinės galimybės"],
        ["Gyvūno savininkas", "Android", "registruojasi, tvarko savo gyvūnus, ieško ir rezervuoja paslaugas, "
                                         "rašo žinutes, palieka atsiliepimus ir komentarus"],
        ["Prižiūrėtojas", "Android", "mato jam priskirtas rezervacijas, keičia jų būseną, pildo vykdymo žurnalą, "
                                     "tvarko savo darbo grafiką, vertina klientą ir gyvūno elgesį"],
        ["Įmonės vadovas", "darbalaukis", "valdo savo įmonės paslaugas, prižiūrėtojus, jų darbo laiką, "
                                          "rezervacijas, atsako į komentarus"],
        ["Administratorius", "darbalaukis", "mato ir valdo visus sistemos duomenis (CRUD), blokuoja vartotojus, "
                                            "šalina netinkamus komentarus, slepia atsiliepimus"],
    ], [2.2, 1.6, 6.6])
    story.append(p("Užblokuotas vartotojas prisijungti negali, o jei jis jau buvo prisijungęs, kita jo užklausa "
                   "atmetama ir naujos rezervacijos sukurti nepavyksta."))
    story.append(p("<b>Bendradarbiaujančios sistemos.</b> Su išorinėmis sistemomis projektas nesijungia – nėra "
                   "mokėjimų, žemėlapių ar el. pašto paslaugų. Atstumui apskaičiuoti naudojamos adresų "
                   "koordinatės (platuma ir ilguma), kurias įveda vadovas arba administratorius, o atstumas "
                   "skaičiuojamas haversine formule. Sistemos dalys bendrauja taip: Android su backend – per HTTP ir "
                   "JSON (emuliatoriuje kompiuterio adresas yra 10.0.2.2:8080), backend ir darbalaukio programa su "
                   "MariaDB – per Hibernate ir JDBC. Darbalaukio programa ir backend tarpusavyje nesikalba, jie "
                   "dalijasi ta pačia duomenų baze, todėl vadovo darbalaukyje atliktas pakeitimas iš karto matomas "
                   "Android programėlėje."))
    story += h2("1.5. Darbinės srities apibendrinimas")
    story.append(p("Darbinę sritį apibendrina 2 paveiksle pateikta esybių ryšių diagrama. Joje pavaizduota ne tik "
                   "tai, kas saugoma duomenų bazėje, bet ir kaip srities dalyviai susiję tarpusavyje. Centrinė "
                   "esybė yra <b>rezervacija</b>: ji sujungia savininką, jo gyvūną, paslaugą ir konkretų "
                   "prižiūrėtoją. Prie rezervacijos kaupiama visa paslaugos istorija – žinutės, vykdymo žurnalas su "
                   "nuotraukomis ir atsiliepimai."))
    story.append(figure(domain_diagram(), "Darbinės srities esybių ryšių (ER) diagrama"))
    story.append(p("Įmonė teikia paslaugas, o vadovas jas valdo: nustato kainą, trukmę, kokioms gyvūnų rūšims ir "
                   "dydžiams paslauga tinka, ir priskiria prižiūrėtojus. Kiekvienas prižiūrėtojas turi darbo "
                   "grafiką (darbo dienos, valandos, pertraukos, didžiausias vienu metu prižiūrimų gyvūnų skaičius) "
                   "ir nedarbo laikotarpius. Iš šių duomenų ir jau esamų rezervacijų apskaičiuojami laisvi laikai. "
                   "Įmonės profilyje vartotojai rašo viešus klausimus ir komentarus; atsakymas visada nurodo savo "
                   "tėvinį komentarą, todėl susidaro neriboto gylio medis."))
    return story


def chapter_architecture():
    story = h1("2. Sistemos architektūra")
    story += h2("2.1. Naudojamos duomenų struktūros")
    story.append(p("Duomenų struktūrą aprašo <i>core</i> modulio paketas <i>model</i>: 18 JPA esybių ir 7 išvardijimo "
                   "(enum) tipai. Klasių diagrama dėl dydžio padalyta į dvi dalis. 3 paveiksle pavaizduoti "
                   "vartotojai, įmonės, gyvūnai, paslaugos ir darbo grafikas, 4 paveiksle – rezervacija ir su ja "
                   "susijusios klasės. Get/set metodai ir konstruktoriai diagramose nerodomi."))
    story.append(figure(class_diagram_people(), "Klasių diagrama: vartotojai, įmonės, paslaugos ir darbo grafikas"))
    story.append(p("Keturi vartotojų tipai realizuoti paveldėjimu. Bendri laukai yra abstrakčioje klasėje "
                   "<i>User</i>, o <i>Client</i>, <i>Employee</i>, <i>Manager</i> ir <i>Admin</i> prideda tik savo "
                   "laukus. Naudojau strategiją <i>@Inheritance(strategy = JOINED)</i>: bendri laukai saugomi lentelėje "
                   "<i>app_users</i>, o kiekvienas tipas turi savo lentelę, susietą tuo pačiu <i>id</i>. Taip nėra "
                   "daug tuščių stulpelių, o rolė nustatoma pagal klasę, todėl savininkas negali netyčia turėti įmonės. "
                   "Slaptažodis klasėje <i>User</i> saugomas tik kaip <i>passwordHash</i>; atviras slaptažodis laikomas "
                   "tik laikiname <i>@Transient</i> lauke ir į duomenų bazę nepatenka."))
    story.append(p("Paslaugos klasėje gyvūnų rūšys ir dydžiai yra <i>@ElementCollection</i> aibės (lentelės "
                   "<i>service_species</i> ir <i>service_sizes</i>), o prižiūrėtojai priskiriami ryšiu "
                   "<i>@ManyToMany</i> (lentelė <i>service_caretakers</i>)."))
    story.append(figure(class_diagram_reservation(), "Klasių diagrama: rezervacija, žinutės, vykdymo žurnalas, "
                                                    "atsiliepimai ir komentarai"))
    story.append(p("Rezervacijos būsenų perėjimai aprašyti pačiame išvardijime <i>ReservationStatus</i> metodu "
                   "<i>canChangeTo</i>. Žinutė visada priklauso rezervacijai, o gavėjas nebūtinas – jei jis tuščias, "
                   "žinutė skirta visiems rezervacijos dalyviams. Komentaras turi nuorodą <i>parent</i> į tos pačios "
                   "klasės objektą – taip realizuotas rekursinis ryšys. 3 lentelėje parodyta, kokią duomenų bazės "
                   "lentelę atitinka kiekviena klasė."))
    story += table("Klasių ir duomenų bazės lentelių atitikmenys", [
        ["Klasė", "Lentelė", "Klasė", "Lentelė"],
        ["User (abstrakti)", "app_users", "Service", "services, service_species, service_sizes, service_caretakers"],
        ["Client", "clients", "WorkingHours", "working_hours"],
        ["Employee", "employees", "TimeOff", "time_off"],
        ["Manager", "managers", "Reservation", "reservations"],
        ["Admin", "admins", "Message", "messages"],
        ["Company", "companies", "ServiceReport", "service_reports"],
        ["Address", "addresses", "ReportPhoto", "report_photos"],
        ["Pet", "pets", "Incident", "incidents"],
        ["Review", "reviews", "Comment", "comments"],
    ], [2, 2, 2, 4.4])
    story.append(p("Iš viso duomenų bazėje yra 21 lentelė. Jas kuria skriptas <i>sql/02_schema.sql</i>. Visi "
                   "apribojimai turi vardus: <i>fk_</i> – išoriniai raktai, <i>uk_</i> – unikalumas (pavyzdžiui, "
                   "<i>uk_review_author</i> neleidžia tam pačiam dalyviui parašyti dviejų atsiliepimų tai pačiai "
                   "rezervacijai), <i>ck_</i> – reikšmių patikros (pavyzdžiui, <i>ck_review_rating</i> leidžia tik "
                   "įvertinimą nuo 1 iki 5). Taip taisyklės saugomos ne tik programoje, bet ir pačioje duomenų bazėje."))
    story += h2("2.2. Papildomai naudojami paketai ir bibliotekos")
    story.append(p("Visos 3 ir 4 paveiksluose pavaizduotos klasės yra mano sukurtos (paketas "
                   "<i>com.mkam.kursinis</i>). Bibliotekos pateikia tik anotacijas, ryšio su duomenų baze ir HTTP "
                   "įrankius. Naudojamos bibliotekos išvardytos 4 lentelėje."))
    story += table("Papildomos bibliotekos", [
        ["Biblioteka, versija", "Modulis", "Kam naudoju"],
        ["Hibernate ORM 6.6 (jakarta.persistence)", "core",
         "JPA anotacijos (@Entity, @ManyToOne ir kt.), EntityManager, JPQL užklausos"],
        ["MariaDB Connector/J 3.5", "core", "JDBC tvarkyklė, per kurią Hibernate jungiasi prie MariaDB"],
        ["jBCrypt 0.4 (org.mindrot)", "core", "slaptažodžių maiša su druska: BCrypt.hashpw, BCrypt.checkpw (klasė Passwords)"],
        ["JavaFX 21 (controls, fxml)", "desktop", "langai, lentelės, medžio valdiklis, FXML maketai ir CSS stilius"],
        ["Spring Boot 3.5 starter-web", "backend", "@RestController, Tomcat serveris, JSON per Jackson"],
        ["Gson 2.13", "android", "JSON pavertimas Java objektais ir atgal"],
        ["AndroidX AppCompat, Material, ConstraintLayout", "android", "ekranų valdikliai ir maketai"],
        ["JUnit 5", "core, desktop", "taisyklių testai (RulesTest), integraciniai testai su DB ir langais"],
    ], [3.4, 1.5, 5.5])
    story.append(p("Lombok, MapStruct, Retrofit, JWT ar Spring Data nenaudojau. Norėjau, kad kodas būtų paprastas ir "
                   "kad kiekvieną klasę galėčiau paaiškinti: duomenų bazei naudoju tiesiog <i>EntityManager</i> ir "
                   "JPQL, o Android programėlėje – dėstytojos šablone naudotą <i>HttpURLConnection</i>."))
    story += h2("2.3. Supaprastinta sistemos realizavimo schema")
    story.append(p("Sistemos realizavimo schema pateikta 5 paveiksle. Modulis <i>core</i> yra sistemos šerdis: jame "
                   "esybės (<i>model</i>), ryšys su duomenų baze (<i>db</i>) ir visos verslo taisyklės "
                   "(<i>service</i>). Darbalaukio programa ir backend nuo jo priklauso ir patys taisyklių nekartoja."))
    story.append(figure(realization_diagram(), "Supaprastinta sistemos realizavimo schema"))
    story += table("Svarbiausių realizacijos dalių paskirtis", [
        ["Dalis", "Paskirtis"],
        ["Database, Transactions", "Database perskaito failą database.properties ir sukuria EntityManagerFactory. "
                                   "Transactions vykdo veiksmą vienoje transakcijoje, o klaidos atveju daro rollback."],
        ["AccessRules, Validation", "Teisių patikros (ar vartotojas yra rezervacijos dalyvis, ar valdo įmonę, ar "
                                    "neužblokuotas) ir laukų patikros su lietuviškais klaidų pranešimais."],
        ["...Service klasės", "Viena klasė – viena sritis: rezervacijos, laisvi laikai, paieška, žinutės, vykdymo "
                              "žurnalas, atsiliepimai, komentarai. DataStore – bendras CRUD administratoriui."],
        ["...Controller klasės", "REST valdikliai: pagal žetoną suranda vartotoją, iškviečia core servisą ir grąžina "
                                 "JSON. ApiErrors išimtis paverčia HTTP kodais (400, 401, 403, 404, 409)."],
        ["dto paketas", "Užklausų ir atsakymų įrašai (record): Request.applyTo perkelia duomenis į esybę, "
                        "Response.from sudaro atsakymą, kad JSON nepatektų slaptažodžio maiša."],
        ["MainController, skirtukai", "Pagal rolę sukuria skirtukus; kiekvienas skirtukas – atskira klasė su "
                                      "lentele ir mygtukais, formos – ...Editor klasės."],
        ["Utils, SessionManager", "Android: HTTP užklausa fono gijoje, žetono siuntimas antraštėje Authorization, "
                                  "klaidų rodymas; SessionManager saugo prisijungusį vartotoją."],
    ], [2.6, 7.8])
    story += table("Pagrindiniai REST API adresai", [
        ["Adresas", "Paskirtis"],
        ["POST /api/auth/login, /logout, /register", "prisijungimas, atsijungimas, savininko registracija"],
        ["GET /api/services/search", "paslaugų paieška pagal filtrus ir rikiavimas"],
        ["GET /api/services/{id}, /{id}/slots", "paslaugos informacija ir laisvi laikai pasirinktą dieną"],
        ["GET, POST /api/reservations; PUT /{id}/status", "rezervacijų sąrašas, nauja rezervacija, būsenos keitimas"],
        ["GET, POST /api/reservations/{id}/messages", "pokalbis prie rezervacijos"],
        ["/api/reservations/{id}/report, /photos, /incidents", "vykdymo žurnalas, nuotraukos ir incidentai"],
        ["GET, POST /api/reservations/{id}/reviews", "atsiliepimai po įvykdytos rezervacijos"],
        ["GET, POST /api/companies/{id}/comments", "teikėjo profilio komentarų medis ir naujas komentaras"],
        ["GET, POST, PUT, DELETE /api/pets", "savininko gyvūnai"],
        ["GET /api/schedule; POST /hours, /time-off", "prižiūrėtojo darbo grafikas ir nedarbo laikas"],
    ], [4.2, 6.2])
    story += h2("2.4. Pagrindinės sistemos funkcijos")
    story.append(p("Šiame skyriuje aprašau penkias svarbiausias sistemos funkcijas: prisijungimą, laisvų laikų "
                   "skaičiavimą ir rezervavimą, rezervacijos būsenas, paslaugų paiešką ir rekursinius komentarus."))
    story += h3("2.4.1. Prisijungimas ir duomenų matomumas")
    story.append(p("Prisijungimą tikrina <i>AuthService.login</i>: suranda vartotoją pagal prisijungimo vardą ir "
                   "palygina įvestą slaptažodį su BCrypt maiša (kaina 12, kiekvienam slaptažodžiui atsitiktinė "
                   "druska). Jei vartotojas nerastas arba slaptažodis netinka, rodomas tas pats pranešimas, kad nebūtų "
                   "atskleista, ar toks vardas egzistuoja. Užblokuotas vartotojas neįleidžiamas."))
    story.append(p("Darbalaukio programa prisijungusį vartotoją laiko atmintyje. HTTP užklausos viena kitos "
                   "neprisimena, todėl backend po sėkmingo prisijungimo sukuria atsitiktinį žetoną (UUID) ir jį grąžina. "
                   "Android programėlė siunčia žetoną kiekvienoje užklausoje antraštėje <i>Authorization</i>. Pagal "
                   "žetoną vartotojas kaskart iš naujo įkeliamas iš duomenų bazės, todėl administratoriui užblokavus "
                   "paskyrą kita užklausa jau atmetama (6 pav.)."))
    story.append(figure(login_sequence(), "Prisijungimo ir tolesnės užklausos sekų diagrama"))
    story.append(p("Matomumą užtikrina <i>ReservationService.listFor</i>: pagal rolę į JPQL užklausą įdedama sąlyga – "
                   "savininkas mato tik savo rezervacijas, prižiūrėtojas – jam priskirtas, vadovas – savo įmonės, "
                   "administratorius – visas. Atidarant vieną rezervaciją <i>AccessRules.requireReservation</i> "
                   "patikrina, ar vartotojas yra jos dalyvis; jei ne, API grąžina 403. Paslėpti mygtukai programėlėje "
                   "nėra vienintelė apsauga – patikra visada vyksta serveryje."))
    story += h3("2.4.2. Laisvų laikų skaičiavimas ir rezervavimas")
    story.append(p("Laisvus laikus skaičiuoja <i>AvailabilityService.freeSlots</i>. Kiekvienam paslaugai priskirtam "
                   "prižiūrėtojui įkeliamas tos dienos darbo laikas, nedarbo laikotarpiai ir aktyvios rezervacijos. "
                   "Nuo darbo pradžios kas 30 minučių tikrinamas kandidatas, trunkantis tiek, kiek paslauga. "
                   "Kandidatas netinka, jei išeina už darbo laiko, kerta pertrauką arba nedarbo laiką. Kitu atveju "
                   "skaičiuojamos laisvos vietos: didžiausias gyvūnų skaičius <i>maxPets</i> minus persidengiančios "
                   "rezervacijos. Pavyzdys pateiktas 7 paveiksle."))
    story.append(figure(slot_timeline(), "Laisvų laikų skaičiavimo pavyzdys: darbas 9–17 val., pertrauka 12–13 val."))
    story.append(p("Rezervuojant laikas tikrinamas dar kartą (8 pav.). <i>ReservationService.create</i> patikrina, ar "
                   "vartotojas yra neužblokuotas savininkas ir ar gyvūnas jam priklauso, ar paslauga tinka gyvūno "
                   "rūšiai ir dydžiui. Tada prižiūrėtojo eilutė užrakinama (<i>PESSIMISTIC_WRITE</i>) ir dar kartą "
                   "kviečiamas <i>isFree</i>. Taip du savininkai tuo pačiu metu negali užimti paskutinės laisvos vietos."))
    story.append(figure(reservation_activity(), "Rezervacijos sukūrimo veiklos diagrama"))
    story += h3("2.4.3. Rezervacijos būsenos")
    story.append(p("Rezervacija turi šešias būsenas (9 pav.). Leidžiami perėjimai surašyti vienoje vietoje – metode "
                   "<i>ReservationStatus.canChangeTo</i>. Savininkas gali tik atšaukti rezervaciją, o patvirtinti ir "
                   "atmesti gali tik teikėjas. Pradėdamas ir užbaigdamas paslaugą prižiūrėtojas kartu užrašo tikrą "
                   "pradžios ir pabaigos laiką vykdymo žurnale. Iš galutinių būsenų (Įvykdyta, Atmesta, Atšaukta) "
                   "keisti negalima, o duomenų bazės apribojimas <i>ck_reservation_status</i> leidžia tik šias šešias "
                   "reikšmes."))
    story.append(figure(status_diagram(), "Rezervacijos būsenų diagrama"))
    story.append(p("Prie rezervacijos rašomos žinutės. Rašyti gali tik rezervacijos dalyviai: savininkas, priskirtas "
                   "prižiūrėtojas ir įmonės vadovas. Žinutė turi siuntėją, rezervaciją ir nebūtiną gavėją, tekstą, "
                   "išsiuntimo ir perskaitymo laiką bei redagavimo žymę. Kol žinutė neperskaityta, jos laukas "
                   "<i>readAt</i> tuščias; atidarius pokalbį <i>MessageService.openChat</i> ją pažymi perskaityta. "
                   "Rezervacijos su neperskaitytomis žinutėmis paryškinamos geltonai."))
    story += h3("2.4.4. Paslaugų paieška ir filtravimas")
    story.append(p("<i>ServiceSearch.search</i> veikia dviem žingsniais. Paprasti laukai filtruojami JPQL užklausoje, "
                   "todėl didžiąją dalį darbo atlieka pati duomenų bazė. Apskaičiuojami dydžiai – atstumas, "
                   "įvertinimas ir laisvas laikas – tikrinami paprastame Java cikle. Visada rodomos tik aktyvios "
                   "paslaugos. Filtrai pateikti 7 lentelėje."))
    story += table("Paieškos požymiai", [
        ["Požymis", "Kaip tikrinama"],
        ["Paslaugos tipas", "JPQL: s.type = :type"],
        ["Kainos intervalas", "JPQL: s.price tarp mažiausios ir didžiausios kainos"],
        ["Miestas arba atstumas", "JPQL: įmonės miestas; Java: haversine atstumas nuo savininko adreso"],
        ["Data ir laikas", "Java: ar tą dieną nuo nurodyto laiko yra laisvas laikas (AvailabilityService)"],
        ["Gyvūno rūšis ir dydis", "JPQL: :species member of s.allowedSpecies, :size member of s.allowedSizes"],
        ["Paslaugos trukmė", "JPQL: s.durationMinutes &lt;= :duration"],
        ["Teikėjo įvertinimas", "Java: įmonės vidurkis iš aktyvių atsiliepimų (RatingService)"],
        ["Teikimo vieta", "JPQL: teikėjo vietoje, kliento namuose arba lauke"],
        ["Prieinamumas", "JPQL: paslauga nepažymėta kaip laikinai neteikiama"],
    ], [3, 7.4])
    story.append(p("Rezultatus galima rikiuoti pagal kainą, atstumą, įvertinimą arba populiarumą (užbaigtų "
                   "rezervacijų skaičių). Paslaugos, kurioms atstumo apskaičiuoti negalima, rikiuojant pagal atstumą "
                   "nukeliamos į sąrašo galą."))
    story += h3("2.4.5. Rekursiniai komentarai")
    story.append(p("Komentaras turi nuorodą į tėvinį komentarą (<i>parent_id</i>, apribojimas "
                   "<i>fk_comments_parent</i>). Pagrindinio komentaro tėvas tuščias. <i>CommentService.tree</i> viena "
                   "užklausa paima visus įmonės komentarus, vieną kartą sugrupuoja juos į žemėlapį „tėvo id → "
                   "atsakymai“, o rekursinis metodas <i>buildNode</i> kiekvienam komentarui surenka jo atsakymus "
                   "(10 pav.). Gylis neribojamas, o papildomų užklausų kiekvienam lygiui nereikia."))
    story.append(figure(comment_tree(), "Komentarų saugojimas lentelėje ir iš jų sudarytas medis"))
    story.append(KeepTogether([code("""
private CommentNode buildNode(Comment comment, Map<Long, List<Comment>> children) {
    List<CommentNode> replies = new ArrayList<>();
    for (Comment child : children.getOrDefault(comment.getId(), List.of())) {
        replies.add(buildNode(child, children));
    }
    return new CommentNode(comment, replies);
}
"""), Spacer(1, 8)]))
    story.append(p("Komentarą redaguoti gali tik jo autorius – tada jis pažymimas „redaguota“. Administratorius "
                   "netinkamą komentarą pašalina: jis pažymimas kaip pašalintas, tekstas nerodomas, bet atsakymai "
                   "lieka medyje, kad pokalbis nesugriūtų."))
    return story


def chapter_system():
    story = h1("3. Sukurta sistema ir jos funkcionalumas")
    story.append(p("Šiame skyriuje parodau, kaip sistema atrodo ir kaip ja naudotis. Ekrano vaizdai padaryti su "
                   "demonstraciniais duomenimis (<i>sql/03_demo.sql</i>), visų demonstracinių vartotojų slaptažodis "
                   "yra <i>Demo12345!</i>."))
    story += h2("3.1. Darbalaukio programa")
    story.append(p("Darbalaukio programa skirta administratoriui ir įmonės vadovui. Paleidus atsidaro prisijungimo "
                   "langas. Jei bando prisijungti prižiūrėtojas ar savininkas, programa jo neįleidžia ir paaiškina, "
                   "kad jis turi naudoti Android programėlę (11 pav.)."))
    story.append(desktop_shot("d_00.png", "Prisijungimo langas: prižiūrėtojas nukreipiamas į Android programėlę", 110))
    story.append(p("Prisijungus viršuje rodomas programos pavadinimas, rolė, įmonė ir vartotojo vardas. Darbas "
                   "suskirstytas į skirtukus. Administratorius mato septynis skirtukus: „Visi duomenys“, „Paslaugos“, "
                   "„Prižiūrėtojai“, „Rezervacijos“, „Kalendorius“, „Komentarai“ ir „Atsiliepimai“. Vadovas mato tuos "
                   "pačius be „Visi duomenys“, o juose – tik savo įmonės duomenis."))
    story.append(p("Skirtuke „Visi duomenys“ administratorius kairėje pasirenka vieną iš 17 skyrių (savininkai, "
                   "prižiūrėtojai, vadovai, įmonės, gyvūnai, paslaugos, rezervacijos, žinutės ir t. t.). Įrašus galima "
                   "filtruoti, sukurti, peržiūrėti, redaguoti ir ištrinti (12 pav.). Trinant tikrinami ryšiai: "
                   "paslauga, turinti rezervacijų, neištrinama, o tik pažymima neaktyvia."))
    story.append(desktop_shot("d_01.png", "Administratoriaus skirtukas „Visi duomenys“"))
    story.append(p("Skirtuke „Paslaugos“ vadovas mato savo įmonės paslaugas su kaina, trukme, vieta, tinkamais "
                   "gyvūnais ir būsena (13 pav.). Mygtukais galima sukurti naują paslaugą, ją redaguoti, pažymėti "
                   "kaip laikinai neteikiamą, ištrinti ir peržiūrėti paslaugos rezervacijų istoriją."))
    story.append(desktop_shot("d_02.png", "Įmonės vadovo skirtukas „Paslaugos“"))
    story.append(p("Paslaugos formoje (14 pav.) nustatomas pavadinimas, aprašymas, tipas, kaina, trukmė, teikimo vieta, "
                   "gyvūnų rūšys ir dydžiai, kuriems paslauga teikiama, ir priskiriami prižiūrėtojai. Laukai "
                   "tikrinami prieš išsaugant, o klaidos rodomos lietuviškai."))
    story.append(desktop_shot("d_03.png", "Paslaugos redagavimo forma", 95))
    story.append(p("Skirtuke „Prižiūrėtojai“ vadovas kuria ir redaguoja savo darbuotojus, o mygtuku „Darbo grafikas“ "
                   "atveria prižiūrėtojo grafiko langą (15 pav.). Jame nustatomos darbo dienos, valandos, pertraukos, "
                   "didžiausias vienu metu prižiūrimų gyvūnų skaičius, atostogos ir laikotarpiai, kai paslaugos "
                   "neteikiamos."))
    story.append(desktop_shot("d_04.png", "Prižiūrėtojo darbo grafiko langas", 125))
    story.append(p("Skirtuke „Kalendorius“ pasirinkus paslaugą rodomas savaitės tinklelis (16 pav.). Žali langeliai – "
                   "laisvi laikai su laisvų vietų skaičiumi, pilki – užimta, pertrauka, atostogos arba nedirbama. "
                   "Mygtukais galima pereiti į ankstesnę ar kitą savaitę."))
    story.append(desktop_shot("d_05.png", "Laisvų laikų kalendorius"))
    story.append(p("Skirtuke „Rezervacijos“ matomos rezervacijos su būsenomis (17 pav.). Rezervacijos su "
                   "neperskaitytomis žinutėmis paryškintos geltonai. Pasirinkus rezervaciją galima keisti jos būseną, "
                   "atidaryti pokalbį, vykdymo ataskaitą ir atsiliepimus."))
    story.append(desktop_shot("d_06.png", "Įmonės rezervacijų sąrašas"))
    story.append(p("Pokalbio lange (18 pav.) žinutės rodomos kaip burbulai: matomas siuntėjas, gavėjas, išsiuntimo ir "
                   "perskaitymo laikas, žymė „redaguota“. Naujos, dar neperskaitytos žinutės paryškintos. Savo žinutę "
                   "galima pataisyti mygtuku „Redaguoti mano žinutę“. Vykdymo ataskaitos lange (19 pav.) matomas "
                   "tikras pradžios ir pabaigos laikas, nueitas atstumas, ar gyvūnas pamaitintas, atliktų veiksmų "
                   "aprašymas, nuotraukos ir incidentai."))
    story.append(desktop_shot("d_07.png", "Pokalbis prie rezervacijos", 92))
    story.append(desktop_shot("d_08.png", "Rezervacijos vykdymo ataskaita", 92))
    story.append(p("Skirtuke „Komentarai“ teikėjo profilio komentarai rodomi medžiu (20 pav.). Vadovas gali parašyti "
                   "naują komentarą, atsakyti į bet kurį komentarą ir redaguoti savo, o administratorius – pašalinti "
                   "netinkamą. Skirtuke „Atsiliepimai“ matomi įmonės atsiliepimai ir bendras įvertinimas; "
                   "administratorius gali atsiliepimą paslėpti, tada jis neįskaičiuojamas į vidurkį (21 pav.)."))
    story.append(desktop_shot("d_09.png", "Teikėjo profilio komentarų medis"))
    story.append(desktop_shot("d_10.png", "Įmonės atsiliepimai ir bendras įvertinimas"))
    story += h2("3.2. Android programėlė gyvūno savininkui")
    story.append(p("Android programėlę naudoja gyvūno savininkas ir prižiūrėtojas. Savininkas gali užsiregistruoti "
                   "pats, o prižiūrėtojus sukuria įmonės vadovas. Po prisijungimo rodomas meniu pagal rolę "
                   "(22 pav.). Savininko meniu kortelė „Mano rezervacijos“ parodo, kiek yra neperskaitytų žinučių."))
    story.append(phone_row([("a_01_login.png", "Prisijungimas"), ("a_03_home_owner.png", "Savininko meniu"),
                            ("a_20_home_caretaker.png", "Prižiūrėtojo meniu")], "Prisijungimas ir meniu pagal rolę"))
    story.append(p("Ekrane „Paslaugų paieška“ savininkas nustato filtrus: paslaugos tipą, gyvūno rūšį ir dydį, miestą, "
                   "kainos intervalą, atstumą, mažiausią įvertinimą, datą ir laiką, trukmę, teikimo vietą ir ar "
                   "rodyti tik šiuo metu teikiamas paslaugas. Rezultatų kortelėse matoma kaina, įmonė, miestas, "
                   "atstumas, įvertinimas ir užsakymų skaičius. Paslaugos ekrane pasirinkus gyvūną ir datą rodomi "
                   "laisvi laikai su prižiūrėtoju ir laisvų vietų skaičiumi (23 pav.)."))
    story.append(phone_row([("a_04_search_filters.png", "Paieškos filtrai"),
                            ("a_05_search_results.png", "Paieškos rezultatai"),
                            ("a_08_slots.png", "Laisvi laikai")], "Paslaugų paieška ir laisvų laikų pasirinkimas"))
    story.append(p("Pasirinkus laiką ir paspaudus „Rezervuoti“ sukuriama rezervacija su būsena „Laukia patvirtinimo“. "
                   "Sąraše „Mano rezervacijos“ rezervacijas galima filtruoti pagal būseną, o geltonos kortelės turi "
                   "neperskaitytų žinučių. Pokalbyje naujos žinutės pažymėtos žyme „nauja“ (24 pav.)."))
    story.append(phone_row([("a_10_reservation_created.png", "Nauja rezervacija"),
                            ("a_11_reservations_unread.png", "Rezervacijų sąrašas"),
                            ("a_13_chat_unread.png", "Pokalbis")], "Rezervacija, rezervacijų sąrašas ir pokalbis"))
    story.append(p("Teikėjo profilyje matomas įmonės įvertinimas, kontaktai, paslaugos, savininkų atsiliepimai ir "
                   "klausimai bei komentarai. Atsakymai atitraukti į dešinę pagal gylį, todėl matoma, į kurį "
                   "komentarą atsakyta (25 pav.)."))
    story.append(phone_row([("a_16_company.png", "Teikėjo profilis"),
                            ("a_31_comments_indent.png", "Komentarų medis")], "Teikėjo profilis ir komentarai"))
    story += h2("3.3. Android programėlė prižiūrėtojui")
    story.append(p("Prižiūrėtojas ekrane „Mano darbai“ mato tik jam priskirtas rezervacijas. Atidaręs rezervaciją jis "
                   "mato tik tuos mygtukus, kurie leidžiami esamoje būsenoje: laukiančią rezervaciją galima "
                   "patvirtinti arba atmesti, patvirtintą – pradėti, vykdomą – užbaigti. Vykdymo žurnale jis aprašo "
                   "atliktus veiksmus, pažymi, ar gyvūnas pamaitintas, vedžiojimo atveju įrašo nueitą atstumą, prideda "
                   "nuotraukų iš galerijos ir registruoja incidentus. Po įvykdytos rezervacijos jis įvertina klientą "
                   "ir gyvūno elgesį nuo 1 iki 5 (26 pav.); savininkas tokiu pat būdu įvertina prižiūrėtoją ir įmonę."))
    story.append(phone_row([("a_22_caretaker_reservation.png", "Rezervacijos valdymas"),
                            ("a_24_report_saved.png", "Vykdymo žurnalas"),
                            ("a_25_review_form.png", "Atsiliepimas")], "Prižiūrėtojo rezervacija, vykdymo žurnalas "
                                                                       "ir atsiliepimas"))
    story.append(p("Sąraše „Mano darbai“ rodomos tik prižiūrėtojui priskirtos rezervacijos, o geltonai pažymimos tos, kuriose "
                   "yra neperskaitytų žinučių. Ekrane "
                   "„Darbo grafikas“ prižiūrėtojas pats tvarko savo darbo dienas, valandas, pertraukas ir didžiausią "
                   "gyvūnų skaičių, taip pat prideda atostogas ar laiką, kai paslaugos neteikiamos (27 pav.). "
                   "Pakeitimai iš karto keičia laisvus laikus, kuriuos mato savininkai."))
    story.append(phone_row([("a_21_caretaker_jobs.png", "Mano darbai"), ("a_29_schedule.png", "Darbo dienos"),
                            ("a_30_schedule_timeoff.png", "Nedarbo laikas")],
                           "Prižiūrėtojo darbų sąrašas ir darbo grafikas"))
    return story


def chapter_summary():
    story = h1("4. Projekto apibendrinimas")
    story.append(p("Pavyko įgyvendinti visus užduotyje nurodytus reikalavimus. Sistemą sudaro JavaFX darbalaukio "
                   "programa, Spring Boot REST API, Android programėlė ir bendra MariaDB duomenų bazė, prie kurios "
                   "Java programos jungiasi per Hibernate/JPA. Realizuoti keturi vartotojų tipai su BCrypt "
                   "slaptažodžiais ir duomenų matomumu pagal rolę, administratoriaus CRUD visoms lentelėms, paieška "
                   "pagal dešimt požymių su keturiais rikiavimo būdais, paslaugų valdymas, darbo grafikas su laisvų "
                   "laikų kalendoriumi, rezervacijų būsenos, susirašinėjimas su neperskaitytų žinučių išskyrimu, "
                   "vykdymo žurnalas su nuotraukomis ir incidentais, atsiliepimai ir rekursiniai komentarai."))
    story.append(p("Didžiausias sunkumas buvo laisvų laikų skaičiavimas. Reikėjo vienu metu atsižvelgti į darbo "
                   "valandas, pertraukas, atostogas, jau esamas rezervacijas ir didžiausią gyvūnų skaičių, o "
                   "rezervuojant dar apsisaugoti nuo situacijos, kai du savininkai tuo pačiu metu užima paskutinę "
                   "vietą. Tai išsprendžiau prižiūrėtojo eilutės užrakinimu ir pakartotine patikra transakcijos "
                   "viduje. Taip pat teko pagalvoti, kaip tas pačias taisykles naudoti ir darbalaukyje, ir backend – "
                   "todėl visa logika iškelta į bendrą <i>core</i> modulį. Kadangi Hibernate tik tikrina schemą, "
                   "kiekvieną esybės pakeitimą reikėjo atlikti ir SQL skripte, o Android emuliatoriuje buvo svarbu "
                   "suprasti, kad kompiuteris pasiekiamas adresu 10.0.2.2, o ne localhost."))
    story.append(p("Taisyklės patikrintos testais: <i>RulesTest</i> be duomenų bazės tikrina būsenų perėjimus, slaptažodžio "
                   "maišą, paslaugos ir pertraukos validavimą bei atstumo skaičiavimą, o integraciniai testai <i>DatabaseIT</i> ir <i>GuiSmokeIT</i> paleidžiami su atskira testine "
                   "duomenų baze, kad nesugadintų tikrų duomenų."))
    story.append(p("<b>Tobulinimo planai:</b>"))
    story += bullets([
        "žetonus saugoti duomenų bazėje arba naudoti JWT su galiojimo laiku, kad perkrovus backend nereikėtų "
        "prisijungti iš naujo;",
        "pridėti pranešimus telefone (push) apie naujas žinutes ir rezervacijos būsenos pasikeitimą;",
        "adresų koordinates gauti automatiškai iš žemėlapių paslaugos ir paslaugas rodyti žemėlapyje;",
        "pridėti apmokėjimą už rezervaciją ir priminimus el. paštu prieš vizitą;",
        "nuotraukas laikyti failų saugykloje, o duomenų bazėje saugoti tik nuorodą.",
    ])
    story.append(p("Šiame projekte sąmoningai rinkausi paprastus sprendimus – <i>EntityManager</i> ir JPQL vietoje "
                   "Spring Data, <i>HttpURLConnection</i> vietoje Retrofit, atsitiktinį žetoną vietoje JWT. Taip "
                   "kiekviena sistemos dalis lieka aiški ir ją galiu paaiškinti."))
    return story


def build():
    doc = ReportDoc(OUTPUT, pagesize=A4, leftMargin=LEFT, rightMargin=RIGHT, topMargin=TOP, bottomMargin=BOTTOM,
                    title="Gyvūnų priežiūros sistema – kursinio projekto ataskaita", author="Matas Kaminskas",
                    subject="Programavimo technologijos, kursinis projektas", creator="Matas Kaminskas",
                    producer="Matas Kaminskas")
    frame = Frame(LEFT, BOTTOM, FW, PAGE_H - TOP - BOTTOM, id="main", leftPadding=0, rightPadding=0, topPadding=0,
                  bottomPadding=0)
    doc.addPageTemplates([PageTemplate(id="title", frames=[frame], onPage=on_title),
                          PageTemplate(id="body", frames=[frame], onPage=on_page)])
    figure_number[0] = 0
    table_number[0] = 0
    story = [NextPageTemplate("body"), PageBreak()]
    story += contents_page()
    story += chapter_analysis()
    story += chapter_architecture()
    story += chapter_system()
    story += chapter_summary()
    doc.multiBuild(story)
    print("figures:", figure_number[0], "tables:", table_number[0])


if __name__ == "__main__":
    build()
