#!/usr/bin/env python
# -*- coding: utf-8 -*-
"""
生成系统功能模块说明三线表（表3.1）
"""

from pathlib import Path
from docx import Document
from docx.oxml.ns import qn
from docx.shared import Pt
from docx.oxml import OxmlElement

BASE_DIR = Path(__file__).resolve().parent


def build_document(target_path: Path) -> None:
    doc = Document()
    normal_style = doc.styles["Normal"]
    normal_style.font.name = "宋体"
    normal_style._element.rPr.rFonts.set(qn("w:eastAsia"), "宋体")
    normal_style.font.size = Pt(10.5)  # 五号字体

    title = doc.add_paragraph()
    title.alignment = 1  # 居中
    run = title.add_run("表3.1 系统功能模块说明")
    run.font.bold = True

    table = doc.add_table(rows=1, cols=2)
    # 移除默认样式，使用三线表
    table.style = None
    header_cells = table.rows[0].cells
    header_cells[0].text = "功能模块"
    header_cells[1].text = "详细功能说明"
    
    # 设置三线表边框：只保留顶部、表头下方和底部横线
    def set_cell_border(cell, top=None, bottom=None):
        """设置单元格边框，移除左右边框"""
        tc = cell._tc
        tcPr = tc.get_or_add_tcPr()
        
        # 检查是否已有边框设置
        existing_borders = tcPr.find(qn('w:tcBorders'))
        if existing_borders is not None:
            tcPr.remove(existing_borders)
        
        tcBorders = OxmlElement('w:tcBorders')
        
        # 设置顶部边框
        if top:
            top_elem = OxmlElement('w:top')
            top_elem.set(qn('w:val'), 'single')
            top_elem.set(qn('w:sz'), '4')
            top_elem.set(qn('w:space'), '0')
            top_elem.set(qn('w:color'), 'auto')
            tcBorders.append(top_elem)
        else:
            top_elem = OxmlElement('w:top')
            top_elem.set(qn('w:val'), 'nil')
            tcBorders.append(top_elem)
        
        # 设置底部边框
        if bottom:
            bottom_elem = OxmlElement('w:bottom')
            bottom_elem.set(qn('w:val'), 'single')
            bottom_elem.set(qn('w:sz'), '4')
            bottom_elem.set(qn('w:space'), '0')
            bottom_elem.set(qn('w:color'), 'auto')
            tcBorders.append(bottom_elem)
        else:
            bottom_elem = OxmlElement('w:bottom')
            bottom_elem.set(qn('w:val'), 'nil')
            tcBorders.append(bottom_elem)
        
        # 移除左右边框
        left_elem = OxmlElement('w:left')
        left_elem.set(qn('w:val'), 'nil')
        tcBorders.append(left_elem)
        
        right_elem = OxmlElement('w:right')
        right_elem.set(qn('w:val'), 'nil')
        tcBorders.append(right_elem)
        
        tcPr.append(tcBorders)
    
    # 设置表头单元格：顶部和底部边框（表头下方横线）
    set_cell_border(header_cells[0], top=True, bottom=True)
    set_cell_border(header_cells[1], top=True, bottom=True)

    modules = [
        {
            "name": "系统管理模块",
            "details": [
                "可进行用户信息的增加、删除、修改、查询操作，支持批量导入导出。",
                "可进行角色权限的分配和管理，基于RBAC模型实现细粒度权限控制。",
                "可进行部门信息的维护和管理，支持部门树形结构展示。",
                "可进行人力职位信息的配置，包括职位等级和职责描述。",
                "可查看系统操作日志和审计记录，支持按时间、用户、操作类型筛选。",
            ],
        },
        {
            "name": "资产核心管理模块",
            "details": [
                "可进行资产分类的创建、编辑和删除，支持多级分类树形结构。",
                "可录入资产档案信息，包括资产名称、规格、型号、价格、采购日期等。",
                "可提交资产申购申请并跟踪申购流程，支持多级审批。",
                "可进行资产领用申请和管理，记录领用人员、时间、归还状态。",
                "可提交资产报修申请并跟踪维修状态，支持维修进度实时更新。",
                "可提交资产报废申请并执行报废流程，确保资产全生命周期管理。",
            ],
        },
        {
            "name": "预约与调度模块",
            "details": [
                "可管理园区内可预约的资源信息，包括会议室、设备、场地等。",
                "可进行资源预约申请和预约管理，支持预约冲突检测。",
                "可查看预约日历视图，了解资源占用情况和可用时段。",
                "可查看和管理个人预约记录，支持预约取消和修改操作。",
                "通过Redis分布式锁机制解决并发预约冲突，保证数据一致性。",
            ],
        },
        {
            "name": "审批流程模块",
            "details": [
                "可查看待审批任务列表，按审批类型和优先级排序展示。",
                "可对申购单进行审批操作，支持通过、驳回、转交等操作。",
                "可对领用单进行审批操作，记录审批意见和审批时间。",
                "可对维修单进行审批操作，支持批量审批功能。",
                "可对报废单进行审批操作，确保重要资产报废流程规范。",
                "可查看审批历史记录，支持审批流程追溯和统计分析。",
            ],
        },
        {
            "name": "维修管理模块",
            "details": [
                "维修人员可接收维修工单，支持工单推送和消息通知。",
                "可查看和分配维修任务，支持任务优先级和紧急程度标识。",
                "可更新维修进度和结果，包括维修状态、费用、完成时间等。",
                "可进行维修结果反馈和确认，支持用户评价和满意度调查。",
                "可跟踪维修工单的完整流程，从申请到完成全程可视化。",
            ],
        },
        {
            "name": "业务管理模块",
            "details": [
                "可提交投诉信息并跟踪处理状态，支持投诉分类和优先级设置。",
                "可进行晋升申请和投票管理，支持多级审批和民主投票机制。",
                "可进行巡检任务的管理和记录，包括巡检路线、检查项、异常处理。",
                "可查看投诉处理结果，支持投诉统计分析和服务质量评估。",
                "可查看晋升申请进度，支持申请材料上传和审核流程跟踪。",
            ],
        },
        {
            "name": "数据统计与仪表盘模块",
            "details": [
                "可查看系统数据仪表盘，了解整体概况和关键指标。",
                "可进行资产统计分析，包括资产数量、价值、使用率等维度。",
                "可进行费用分析统计，包括采购费用、维修费用、报废损失等。",
                "可进行预约分析统计，包括预约频率、资源利用率、冲突率等。",
                "可进行维修统计分析，包括维修次数、平均周期、费用趋势等。",
                "可查看待办任务中心，集中展示各类待处理任务和提醒事项。",
            ],
        },
        {
            "name": "查询功能模块",
            "details": [
                "可查询个人档案信息，包括基本信息、职位、部门、资产使用记录等。",
                "可查询资产台账信息，支持按资产类型、状态、位置等条件筛选。",
                "可查询资产档案详细信息，包括资产全生命周期记录和变更历史。",
                "可按部门查询资产信息，支持部门资产统计和对比分析。",
                "支持多条件组合查询和模糊查询，提供高级搜索和快速检索功能。",
            ],
        },
    ]

    for module in modules:
        start_row_index = len(table.rows)
        for idx, detail in enumerate(module["details"]):
            row_cells = table.add_row().cells
            row_cells[0].text = module["name"] if idx == 0 else ""
            row_cells[1].text = detail
            # 数据行：不设置边框（中间行无边框）

        if len(module["details"]) > 1:
            first_cell = table.rows[start_row_index].cells[0]
            last_cell = table.rows[start_row_index + len(module["details"]) - 1].cells[0]
            first_cell.merge(last_cell)
    
    # 最后一行设置底部边框（三线表的最后一条线）
    last_row = table.rows[-1]
    set_cell_border(last_row.cells[0], bottom=True)
    set_cell_border(last_row.cells[1], bottom=True)

    target_path.parent.mkdir(parents=True, exist_ok=True)
    try:
        doc.save(str(target_path))
        print(f"Word 文档已生成：{target_path}")
    except PermissionError:
        fallback = target_path.with_name(f"{target_path.stem}_new{target_path.suffix}")
        doc.save(str(fallback))
        print(f"原文件被占用，已另存为：{fallback}")


if __name__ == "__main__":
    output_file = BASE_DIR / "表3.1系统功能模块说明.docx"
    build_document(output_file)
