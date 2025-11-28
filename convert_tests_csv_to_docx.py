#!/usr/bin/env python
# -*- coding: utf-8 -*-
"""
将测试用例CSV（测试用例清单_20251124_142203.csv）转换成三线表风格的Word文档。
生成 docx 文件，表头/表尾为单线，符合“三线表”效果。
"""

from __future__ import annotations

import csv
import zipfile
from datetime import datetime
from pathlib import Path
from typing import List
from xml.etree.ElementTree import Element, SubElement, tostring

CSV_FILE = Path("测试用例清单_20251124_142203.csv")
OUTPUT_FILE = Path("测试用例清单_20251124_142203.docx")
W_NS = "http://schemas.openxmlformats.org/wordprocessingml/2006/main"


def w(tag: str) -> str:
    return f"{{{W_NS}}}{tag}"


def read_csv(file_path: Path) -> List[List[str]]:
    with file_path.open("r", encoding="utf-8-sig", newline="") as f:
        reader = csv.reader(f)
        rows = [row for row in reader]
    if not rows:
        raise RuntimeError("CSV 文件为空")
    return rows


def add_text_with_breaks(cell, text: str):
    para = SubElement(cell, w("p"))
    run = SubElement(para, w("r"))
    lines = text.splitlines() if text else [""]
    for idx, part in enumerate(lines):
        if idx > 0:
            SubElement(run, w("br"))
        t = SubElement(run, w("t"))
        t.text = part


def build_document(rows: List[List[str]]) -> bytes:
    headers = rows[0]
    data_rows = rows[1:]

    document = Element(
        w("document"),
        {
            "xmlns:w": W_NS,
        },
    )
    body = SubElement(document, w("body"))

    title_para = SubElement(body, w("p"))
    run = SubElement(title_para, w("r"))
    text = SubElement(run, w("t"))
    text.text = "测试用例总表"

    tbl = SubElement(body, w("tbl"))
    tbl_pr = SubElement(tbl, w("tblPr"))
    SubElement(tbl_pr, w("tblW"), {w("type"): "auto", w("w"): "0"})
    borders = SubElement(tbl_pr, w("tblBorders"))
    SubElement(borders, w("top"), {"w:val": "single", "w:sz": "12", "w:color": "000000"})
    SubElement(borders, w("bottom"), {"w:val": "single", "w:sz": "12", "w:color": "000000"})
    SubElement(borders, w("left"), {"w:val": "nil"})
    SubElement(borders, w("right"), {"w:val": "nil"})
    SubElement(borders, w("insideH"), {"w:val": "nil"})
    SubElement(borders, w("insideV"), {"w:val": "nil"})

    tbl_grid = SubElement(tbl, w("tblGrid"))
    for _ in headers:
        SubElement(tbl_grid, w("gridCol"), {w("w"): "2400"})

    # header row
    header_row = SubElement(tbl, w("tr"))
    header_trpr = SubElement(header_row, w("trPr"))
    SubElement(header_trpr, w("tblHeader"))
    for header in headers:
        cell = SubElement(header_row, w("tc"))
        cell_pr = SubElement(cell, w("tcPr"))
        cell_border = SubElement(cell_pr, w("tcBorders"))
        SubElement(cell_border, w("bottom"), {"w:val": "single", "w:sz": "12", "w:color": "000000"})
        add_text_with_breaks(cell, header)

    # data rows
    for row in data_rows:
        table_row = SubElement(tbl, w("tr"))
        for col in row:
            cell = SubElement(table_row, w("tc"))
            add_text_with_breaks(cell, col)

    SubElement(body, w("p"))  # ending paragraph
    sect_pr = SubElement(body, w("sectPr"))
    SubElement(sect_pr, w("pgSz"), {w("w"): "11906", w("h"): "16838"})
    SubElement(
        sect_pr,
        w("pgMar"),
        {w("top"): "720", w("right"): "720", w("bottom"): "720", w("left"): "720", w("header"): "708", w("footer"): "708", w("gutter"): "0"},
    )
    SubElement(sect_pr, w("cols"), {w("space"): "708"})
    SubElement(sect_pr, w("docGrid"), {w("linePitch"): "360"})

    return tostring(document, encoding="utf-8", xml_declaration=True)


def build_styles_xml() -> bytes:
    styles = f"""<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<w:styles xmlns:w="{W_NS}">
  <w:style w:type="paragraph" w:default="1" w:styleId="Normal">
    <w:name w:val="Normal"/>
    <w:qFormat/>
    <w:pPr>
      <w:spacing w:after="120" w:line="360" w:lineRule="auto"/>
    </w:pPr>
    <w:rPr>
      <w:rFonts w:ascii="宋体" w:hAnsi="宋体" w:eastAsia="宋体"/>
      <w:sz w:val="24"/>
    </w:rPr>
  </w:style>
</w:styles>
"""
    return styles.encode("utf-8")


def build_core_xml() -> bytes:
    now = datetime.utcnow().strftime("%Y-%m-%dT%H:%M:%SZ")
    return f"""<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<cp:coreProperties xmlns:cp="http://schemas.openxmlformats.org/package/2006/metadata/core-properties"
    xmlns:dc="http://purl.org/dc/elements/1.1/"
    xmlns:dcterms="http://purl.org/dc/terms/"
    xmlns:dcmitype="http://purl.org/dc/dcmitype/"
    xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance">
  <dc:title>测试用例清单（三线表）</dc:title>
  <dc:creator>SmartPark Converter</dc:creator>
  <cp:lastModifiedBy>SmartPark Converter</cp:lastModifiedBy>
  <dcterms:created xsi:type="dcterms:W3CDTF">{now}</dcterms:created>
  <dcterms:modified xsi:type="dcterms:W3CDTF">{now}</dcterms:modified>
</cp:coreProperties>
""".encode("utf-8")


def build_app_xml() -> bytes:
    return """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Properties xmlns="http://schemas.openxmlformats.org/officeDocument/2006/extended-properties"
            xmlns:vt="http://schemas.openxmlformats.org/officeDocument/2006/docPropsVTypes">
  <Application>SmartPark Converter</Application>
</Properties>
""".encode("utf-8")


def build_rels() -> bytes:
    return """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="word/document.xml"/>
  <Relationship Id="rId2" Type="http://schemas.openxmlformats.org/package/2006/relationships/metadata/core-properties" Target="docProps/core.xml"/>
  <Relationship Id="rId3" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/extended-properties" Target="docProps/app.xml"/>
</Relationships>
""".encode("utf-8")


def build_content_types() -> bytes:
    return """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types">
  <Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/>
  <Default Extension="xml" ContentType="application/xml"/>
  <Override PartName="/word/document.xml" ContentType="application/vnd.openxmlformats-officedocument.wordprocessingml.document.main+xml"/>
  <Override PartName="/word/styles.xml" ContentType="application/vnd.openxmlformats-officedocument.wordprocessingml.styles+xml"/>
  <Override PartName="/docProps/core.xml" ContentType="application/vnd.openxmlformats-package.core-properties+xml"/>
  <Override PartName="/docProps/app.xml" ContentType="application/vnd.openxmlformats-officedocument.extended-properties+xml"/>
</Types>
""".encode("utf-8")


def write_docx(path: Path, document_xml: bytes):
    with zipfile.ZipFile(path, "w", zipfile.ZIP_DEFLATED) as docx:
        docx.writestr("[Content_Types].xml", build_content_types())
        docx.writestr("_rels/.rels", build_rels())
        docx.writestr("docProps/core.xml", build_core_xml())
        docx.writestr("docProps/app.xml", build_app_xml())
        docx.writestr("word/document.xml", document_xml)
        docx.writestr("word/styles.xml", build_styles_xml())


def main():
    if not CSV_FILE.exists():
        raise FileNotFoundError(f"未找到 CSV 文件：{CSV_FILE}")

    rows = read_csv(CSV_FILE)
    document_xml = build_document(rows)

    target = OUTPUT_FILE
    try:
        write_docx(target, document_xml)
        print(f"[完成] 已生成 {target}，共 {len(rows) - 1} 条测试用例。")
    except PermissionError:
        fallback = OUTPUT_FILE.with_name(f"{OUTPUT_FILE.stem}_{datetime.now():%Y%m%d_%H%M%S}.docx")
        write_docx(fallback, document_xml)
        print(f"[提示] 原文件被占用，改为生成 {fallback}。")


if __name__ == "__main__":
    main()

