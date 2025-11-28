#!/usr/bin/env python
# -*- coding: utf-8 -*-
"""
根据智慧园区资产管理系统的功能模块，生成系统用例图（PlantUML格式）。
运行后会生成 system_use_case_diagram.puml，可用 plantuml.jar 或在线 PlantUML 工具渲染成图片。
"""

from dataclasses import dataclass, field
from pathlib import Path
from typing import Dict, List, Set

OUTPUT_FILE = Path("system_use_case_diagram.puml")


@dataclass
class Actor:
    code: str
    label: str
    use_cases: List[str] = field(default_factory=list)


def build_model() -> Dict[str, Actor]:
    """基于项目角色/权限设计，构建演员与用例映射"""
    actors = {
        "Admin": Actor(
            code="Admin",
            label="系统管理员",
            use_cases=[
                "用户管理",
                "角色权限维护",
                "部门管理",
                "资产全生命周期维护",
                "人力职位维护",
                "查看系统日志",
                "审批中心",
                "投诉与晋升处理",
            ],
        ),
        "Manager": Actor(
            code="Manager",
            label="部门主管",
            use_cases=[
                "审批申购单",
                "审批领用单",
                "审批维修单",
                "审批报废单",
                "查看部门资产与预约",
                "查看待办中心",
                "发起投诉",
                "提交晋升投票",
            ],
        ),
        "Employee": Actor(
            code="Employee",
            label="普通员工",
            use_cases=[
                "资产申购",
                "资产领用",
                "资产报修",
                "资产报废申请",
                "资源预约",
                "查看资产台账",
                "查看个人档案",
                "提交投诉",
                "发起晋升申请",
            ],
        ),
        "Repairer": Actor(
            code="Repairer",
            label="维修人员",
            use_cases=[
                "接单维修",
                "我的维修任务",
                "维修结果反馈",
                "查看资产档案",
            ],
        ),
        "Inspector": Actor(
            code="Inspector",
            label="稽查/投诉处理人员",
            use_cases=[
                "处理投诉",
                "巡检安防资产",
                "查看仪表盘",
            ],
        ),
    }
    return actors


def collect_use_cases(actors: Dict[str, Actor]) -> Set[str]:
    use_cases: Set[str] = set()
    for actor in actors.values():
        use_cases.update(actor.use_cases)
    return use_cases


def write_plantuml(actors: Dict[str, Actor], filename: Path) -> None:
    use_cases = collect_use_cases(actors)

    lines: List[str] = [
        "@startuml",
        "skinparam usecase {\n  BackgroundColor #f9fbff\n  BorderColor #0d3d63\n  ArrowColor #5b5b5b\n}",
        "left to right direction",
        "",
    ]

    # actors
    for actor in actors.values():
        lines.append(f'actor "{actor.label}" as {actor.code}')

    lines.append("")

    # use case nodes
    for idx, use_case in enumerate(sorted(use_cases), start=1):
        code = f"UC{idx}"
        lines.append(f'usecase "{use_case}" as {code}')
    lines.append("")

    # mapping actor -> use case
    use_case_codes: Dict[str, str] = {
        name: f"UC{idx}"
        for idx, name in enumerate(sorted(use_cases), start=1)
    }

    for actor in actors.values():
        for uc in actor.use_cases:
            lines.append(f"{actor.code} --> {use_case_codes[uc]}")
        lines.append("")  # visual spacing

    lines.append("@enduml")
    OUTPUT_FILE.write_text("\n".join(lines), encoding="utf-8")


def main():
    actors = build_model()
    write_plantuml(actors, OUTPUT_FILE)
    print(
        f"[完成] 已生成 {OUTPUT_FILE}。\n"
        "可使用 plantuml.jar 渲染：java -jar plantuml.jar system_use_case_diagram.puml\n"
        "或粘贴内容到 https://plantuml.com/zh/use-case 在线生成图片。"
    )


if __name__ == "__main__":
    main()

