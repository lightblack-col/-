#!/usr/bin/env python
# -*- coding: utf-8 -*-
"""
从 smart_park_asset.sql 中提取数据表结构，并生成三线表风格的 Word 文档。
无需第三方依赖：通过手动构造 docx（ZIP + XML）完成。
"""

from __future__ import annotations

import re
import zipfile
from datetime import datetime
from pathlib import Path
from xml.etree.ElementTree import Element, SubElement, tostring

SQL_FILE = Path("museum_management.sql")
OUTPUT_DOCX = Path("数据库表结构三线表.docx")

W_NS = "http://schemas.openxmlformats.org/wordprocessingml/2006/main"


def w(tag: str) -> str:
    return f"{{{W_NS}}}{tag}"


def parse_tables(sql_text: str):
    tables = []
    current = None
    pk_map = {}

    lines = sql_text.splitlines()
    for line in lines:
        stripped = line.strip()
        create_match = re.match(r"CREATE TABLE `([^`]+)`", stripped, re.IGNORECASE)
        if create_match:
            table_name = create_match.group(1)
            current = {
                "name": table_name,
                "comment": "",
                "columns": [],
            }
            pk_map[table_name] = []
            tables.append(current)
            continue

        if current is None:
            continue

        if stripped.startswith("`"):
            col_match = re.match(r"`([^`]+)`\s+([^ ,]+(?:\([^)]*\))?)\s*(.*)", stripped)
            if not col_match:
                continue
            col_name = col_match.group(1)
            data_type = col_match.group(2)
            remainder = col_match.group(3)

            comment = ""
            comment_match = re.search(r"COMMENT\s+'([^']*)'", remainder, re.IGNORECASE)
            if comment_match:
                comment = comment_match.group(1)

            key_attrs = []
            if "AUTO_INCREMENT" in remainder.upper():
                key_attrs.append("自增")
            if "NOT NULL" in remainder.upper():
                key_attrs.append("非空")

            current["columns"].append(
                {
                    "name": col_name,
                    "type": data_type,
                    "key": key_attrs,
                    "comment": comment,
                }
            )
            continue

        if stripped.upper().startswith("PRIMARY KEY"):
            cols = re.findall(r"`([^`]+)`", stripped)
            pk_map[current["name"]].extend(cols)
            continue

        if stripped.startswith(")") and "COMMENT" in stripped.upper():
            comment_match = re.search(r"COMMENT\s*=\s*'([^']*)'", stripped, re.IGNORECASE)
            if comment_match:
                current["comment"] = comment_match.group(1)
            current = None

    # 回填主键标记
    for table in tables:
        for col in table["columns"]:
            if col["name"] in pk_map.get(table["name"], []):
                if "主键" not in col["key"]:
                    col["key"].insert(0, "主键")
            col["key_str"] = "，".join(col["key"]) if col["key"] else ""

    return tables


def build_document_xml(tables):
    document = Element(
        w("document"),
        {
            "xmlns:w": W_NS,
        },
    )
    body = SubElement(document, w("body"))

    headers = ["字段名", "数据类型", "键、值", "标注"]

    for idx, table in enumerate(tables, start=1):
        title_para = SubElement(body, w("p"))
        run = SubElement(title_para, w("r"))
        txt = SubElement(run, w("t"))
        comment_part = f"（{table['comment']}）" if table["comment"] else ""
        txt.text = f"表 {idx} {table['name']} 表{comment_part}"

        tbl = SubElement(body, w("tbl"))
        tbl_pr = SubElement(tbl, w("tblPr"))
        # 计算可用宽度：页面宽度(11906) - 左边距(1440) - 右边距(1440) = 9026 twips
        # 设置表格宽度为具体值（单位：twips），占满页面可用宽度
        available_width = 9026
        SubElement(tbl_pr, w("tblW"), {w("type"): "dxa", w("w"): str(available_width)})
        # 设置表格对齐方式为左对齐（表格会从左边距开始，延伸到右边距）
        SubElement(tbl_pr, w("jc"), {w("val"): "left"})

        borders = SubElement(tbl_pr, w("tblBorders"))
        SubElement(borders, w("top"), {"w:val": "single", "w:sz": "12", "w:color": "000000"})
        SubElement(borders, w("bottom"), {"w:val": "single", "w:sz": "12", "w:color": "000000"})
        SubElement(borders, w("left"), {"w:val": "nil"})
        SubElement(borders, w("right"), {"w:val": "nil"})
        SubElement(borders, w("insideH"), {"w:val": "nil"})
        SubElement(borders, w("insideV"), {"w:val": "nil"})

        # 4列平均分配可用宽度
        col_width = str(available_width // len(headers))
        
        tbl_grid = SubElement(tbl, w("tblGrid"))
        for _ in headers:
            SubElement(tbl_grid, w("gridCol"), {w("w"): col_width})

        # Header row
        header_row = SubElement(tbl, w("tr"))
        header_trpr = SubElement(header_row, w("trPr"))
        SubElement(header_trpr, w("tblHeader"))

        for head in headers:
            cell = SubElement(header_row, w("tc"))
            cell_pr = SubElement(cell, w("tcPr"))
            # 设置单元格宽度为自动，跟随表格列宽
            SubElement(cell_pr, w("tcW"), {w("type"): "auto", w("w"): "0"})
            borders_head = SubElement(cell_pr, w("tcBorders"))
            SubElement(borders_head, w("bottom"), {"w:val": "double", "w:sz": "12", "w:color": "000000"})
            para = SubElement(cell, w("p"))
            run = SubElement(para, w("r"))
            text = SubElement(run, w("t"))
            text.text = head

        # data rows
        for column in table["columns"]:
            row = SubElement(tbl, w("tr"))
            values = [column["name"], column["type"], column["key_str"], column["comment"]]
            for value in values:
                cell = SubElement(row, w("tc"))
                cell_pr = SubElement(cell, w("tcPr"))
                # 设置单元格宽度为自动，跟随表格列宽
                SubElement(cell_pr, w("tcW"), {w("type"): "auto", w("w"): "0"})
                para = SubElement(cell, w("p"))
                run = SubElement(para, w("r"))
                text = SubElement(run, w("t"))
                text.text = value

        # add empty paragraph after each table
        SubElement(body, w("p"))

    sect_pr = SubElement(body, w("sectPr"))
    page_sz = SubElement(sect_pr, w("pgSz"), {w("w"): "11906", w("h"): "16838"})
    page_marg = SubElement(
        sect_pr,
        w("pgMar"),
        {w("top"): "1440", w("right"): "1440", w("bottom"): "1440", w("left"): "1440", w("header"): "708", w("footer"): "708", w("gutter"): "0"},
    )
    SubElement(sect_pr, w("cols"), {w("space"): "708"})
    SubElement(sect_pr, w("docGrid"), {w("linePitch"): "360"})

    return tostring(document, encoding="utf-8", xml_declaration=True)


def build_styles_xml():
    styles = f"""<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<w:styles xmlns:w="{W_NS}">
  <w:style w:type="paragraph" w:default="1" w:styleId="Normal">
    <w:name w:val="Normal"/>
    <w:qFormat/>
    <w:pPr>
      <w:spacing w:after="160" w:line="360" w:lineRule="auto"/>
    </w:pPr>
    <w:rPr>
      <w:rFonts w:ascii="宋体" w:hAnsi="宋体" w:eastAsia="宋体"/>
      <w:sz w:val="24"/>
    </w:rPr>
  </w:style>
</w:styles>
"""
    return styles.encode("utf-8")


def build_core_xml():
    now = datetime.utcnow().strftime("%Y-%m-%dT%H:%M:%SZ")
    return f"""<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<cp:coreProperties xmlns:cp="http://schemas.openxmlformats.org/package/2006/metadata/core-properties"
    xmlns:dc="http://purl.org/dc/elements/1.1/"
    xmlns:dcterms="http://purl.org/dc/terms/"
    xmlns:dcmitype="http://purl.org/dc/dcmitype/"
    xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance">
  <dc:title>数据库表结构三线表</dc:title>
  <dc:creator>SmartPark Generator</dc:creator>
  <cp:lastModifiedBy>SmartPark Generator</cp:lastModifiedBy>
  <dcterms:created xsi:type="dcterms:W3CDTF">{now}</dcterms:created>
  <dcterms:modified xsi:type="dcterms:W3CDTF">{now}</dcterms:modified>
</cp:coreProperties>
""".encode("utf-8")


def build_app_xml():
    return """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Properties xmlns="http://schemas.openxmlformats.org/officeDocument/2006/extended-properties"
            xmlns:vt="http://schemas.openxmlformats.org/officeDocument/2006/docPropsVTypes">
  <Application>SmartPark Generator</Application>
</Properties>
""".encode("utf-8")


def build_rels():
    return """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="word/document.xml"/>
  <Relationship Id="rId2" Type="http://schemas.openxmlformats.org/package/2006/relationships/metadata/core-properties" Target="docProps/core.xml"/>
  <Relationship Id="rId3" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/extended-properties" Target="docProps/app.xml"/>
</Relationships>
""".encode("utf-8")


def build_content_types():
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
    if not SQL_FILE.exists():
        raise FileNotFoundError(f"未找到 SQL 文件：{SQL_FILE}")

    sql_text = SQL_FILE.read_text(encoding="utf-8")
    tables = parse_tables(sql_text)
    if not tables:
        raise RuntimeError("未解析到任何表结构，请检查 SQL 文件格式。")

    document_xml = build_document_xml(tables)

    target_path = OUTPUT_DOCX
    try:
        write_docx(target_path, document_xml)
        print(f"[完成] 已生成 {target_path}，共 {len(tables)} 张三线表。")
    except PermissionError:
        fallback = OUTPUT_DOCX.with_name(f"{OUTPUT_DOCX.stem}_{datetime.now():%Y%m%d_%H%M%S}.docx")
        write_docx(fallback, document_xml)
        print(f"[提示] 原文件正被占用，已改为生成 {fallback}。共 {len(tables)} 张三线表。")


if __name__ == "__main__":
    main()

