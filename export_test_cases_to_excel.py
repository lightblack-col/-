#!/usr/bin/env python
# -*- coding: utf-8 -*-
"""
测试用例文档导出为Excel工具
功能：读取测试用例文档.md，解析测试用例内容，导出为Excel表格
"""

import re
import pandas as pd
from pathlib import Path
from typing import List, Dict


def parse_test_case(markdown_content: str) -> List[Dict]:
    """
    解析Markdown文档中的测试用例
    
    Args:
        markdown_content: Markdown文档内容
        
    Returns:
        测试用例列表，每个用例包含：测试编号、测试目的、前置条件、测试步骤、预期结果
    """
    test_cases = []
    
    # 模块代码映射
    module_map = {
        'AUTH': '认证授权模块',
        'USER': '用户管理模块',
        'ROLE': '角色管理模块',
        'PERM': '权限管理模块',
        'DEPT': '部门管理模块',
        'CATEGORY': '资产分类管理模块',
        'ASSET': '资产管理模块',
        'PURCHASE': '资产申购流程',
        'BORROW': '资产领用流程',
        'REPAIR': '资产维修流程',
        'SCRAP': '资产报废流程',
        'BOOKING': '预约管理模块',
        'DASHBOARD': '仪表盘模块',
        'LOG': '操作日志模块',
        'PERMISSION': '权限验证',
        'PERF': '性能测试',
        'SECURITY': '安全测试',
        'INTEGRATION': '集成测试',
        'EMPLOYEE': '员工管理模块',
        'POSITION': '职位管理模块',
        'PROMOTION': '晋升管理模块',
        'COMPLAINT': '投诉管理模块',
        'APPROVAL': '审批中心模块',
        'TODO': '待办中心模块',
        'LEDGER': '资产台账模块',
        'VALIDATE': '数据验证测试',
        'BOUNDARY': '边界测试',
        'EXCEPTION': '异常场景测试',
        'UNIT': '单元测试',
        'API': '接口测试',
        'FRONTEND-UNIT': '前端单元测试',
        'FRONTEND-INTEGRATION': '前端集成测试',
        'DB': '数据库测试',
        'COMPAT': '兼容性测试',
        'USABILITY': '可用性测试',
        'REGRESSION': '回归测试',
        'AUTO': '自动化测试'
    }
    
    # 逐行解析
    lines = markdown_content.split('\n')
    i = 0
    
    while i < len(lines):
        line = lines[i].strip()
        
        # 检测测试用例开始：### TC-XXX-XXX：标题
        if line.startswith('### TC-'):
            test_case = {
                '测试编号': '',
                '模块': '',
                '测试目的': '',
                '前置条件': '',
                '测试步骤': '',
                '预期结果': '',
                '测试方法': ''
            }
            
            # 提取测试编号和标题
            match = re.match(r'###\s+(TC-[A-Z0-9-]+)：(.+)', line)
            if match:
                test_case['测试编号'] = match.group(1)
                # 提取模块名称（从测试编号中）
                module_match = re.match(r'TC-([A-Z]+(?:-[A-Z]+)?)-\d+', match.group(1))
                if module_match:
                    module_code = module_match.group(1)
                    test_case['模块'] = module_map.get(module_code, module_code)
            
            i += 1
            
            # 解析各个字段
            current_field = None
            field_content = []
            
            while i < len(lines):
                line = lines[i]
                line_stripped = line.strip()
                
                # 检测下一个测试用例或章节
                if line_stripped.startswith('### TC-') or (line_stripped.startswith('##') and not line_stripped.startswith('###')):
                    break
                
                # 检测字段开始
                if '**测试目的**' in line:
                    if current_field and field_content:
                        test_case[current_field] = '\n'.join(field_content).strip()
                    current_field = '测试目的'
                    field_content = []
                    # 提取测试目的内容（可能在同一行）
                    purpose_text = line.split('**测试目的**：', 1)
                    if len(purpose_text) > 1 and purpose_text[1].strip():
                        field_content.append(purpose_text[1].strip())
                
                elif '**测试方法**' in line:
                    if current_field and field_content:
                        test_case[current_field] = '\n'.join(field_content).strip()
                    current_field = '测试方法'
                    field_content = []
                    method_text = line.split('**测试方法**：', 1)
                    if len(method_text) > 1 and method_text[1].strip():
                        field_content.append(method_text[1].strip())
                
                elif '**前置条件**' in line:
                    if current_field and field_content:
                        test_case[current_field] = '\n'.join(field_content).strip()
                    current_field = '前置条件'
                    field_content = []
                
                elif '**测试步骤**' in line:
                    if current_field and field_content:
                        test_case[current_field] = '\n'.join(field_content).strip()
                    current_field = '测试步骤'
                    field_content = []
                
                elif '**预期结果**' in line:
                    if current_field and field_content:
                        test_case[current_field] = '\n'.join(field_content).strip()
                    current_field = '预期结果'
                    field_content = []
                
                elif line_stripped.startswith('---'):
                    # 测试用例结束
                    if current_field and field_content:
                        test_case[current_field] = '\n'.join(field_content).strip()
                    break
                
                else:
                    # 收集字段内容
                    if current_field and line_stripped:
                        # 清理列表标记，但保留编号
                        if re.match(r'^\d+\.', line_stripped):
                            # 保留编号列表格式
                            field_content.append(line_stripped)
                        else:
                            # 清理无序列表标记
                            cleaned_line = re.sub(r'^[-*]\s*', '', line_stripped)
                            if cleaned_line:
                                field_content.append(cleaned_line)
                
                i += 1
            
            # 保存最后一个字段
            if current_field and field_content:
                test_case[current_field] = '\n'.join(field_content).strip()
            
            # 添加到列表
            if test_case['测试编号']:
                test_cases.append(test_case)
        else:
            i += 1
    
    return test_cases


def export_to_excel(test_cases: List[Dict], output_file: str):
    """
    将测试用例导出为Excel文件
    
    Args:
        test_cases: 测试用例列表
        output_file: 输出Excel文件路径
    """
    # 创建DataFrame
    df = pd.DataFrame(test_cases)
    
    # 调整列顺序
    columns_order = ['测试编号', '模块', '测试目的', '前置条件', '测试步骤', '预期结果', '测试方法']
    # 只保留存在的列
    columns_order = [col for col in columns_order if col in df.columns]
    df = df[columns_order]
    
    # 创建Excel写入器
    with pd.ExcelWriter(output_file, engine='openpyxl') as writer:
        df.to_excel(writer, sheet_name='测试用例', index=False)
        
        # 获取工作表
        worksheet = writer.sheets['测试用例']
        
        # 设置列宽
        column_widths = {
            '测试编号': 20,
            '模块': 20,
            '测试目的': 40,
            '前置条件': 50,
            '测试步骤': 60,
            '预期结果': 60,
            '测试方法': 30
        }
        
        # 使用openpyxl的get_column_letter函数
        from openpyxl.utils import get_column_letter
        
        for idx, col in enumerate(df.columns, 1):
            width = column_widths.get(col, 20)
            col_letter = get_column_letter(idx)
            worksheet.column_dimensions[col_letter].width = width
        
        # 设置表头样式
        from openpyxl.styles import Font, PatternFill, Alignment
        
        header_fill = PatternFill(start_color='4472C4', end_color='4472C4', fill_type='solid')
        header_font = Font(bold=True, color='FFFFFF', size=11)
        center_alignment = Alignment(horizontal='center', vertical='center', wrap_text=True)
        wrap_alignment = Alignment(vertical='top', wrap_text=True)
        
        # 设置表头样式
        for cell in worksheet[1]:
            cell.fill = header_fill
            cell.font = header_font
            cell.alignment = center_alignment
        
        # 设置数据行样式
        for row in worksheet.iter_rows(min_row=2, max_row=worksheet.max_row):
            for cell in row:
                cell.alignment = wrap_alignment
        
        # 冻结首行
        worksheet.freeze_panes = 'A2'
    
    print(f"✅ 成功导出 {len(test_cases)} 个测试用例到 {output_file}")


def main():
    """主函数"""
    # 文件路径
    input_file = '测试用例文档.md'
    output_file = '测试用例清单.xlsx'
    
    # 检查输入文件是否存在
    if not Path(input_file).exists():
        print(f"❌ 错误：文件 {input_file} 不存在")
        return
    
    # 读取Markdown文件
    print(f"📖 正在读取文件：{input_file}")
    try:
        with open(input_file, 'r', encoding='utf-8') as f:
            content = f.read()
    except Exception as e:
        print(f"❌ 读取文件失败：{e}")
        return
    
    # 解析测试用例
    print("🔍 正在解析测试用例...")
    test_cases = parse_test_case(content)
    
    if not test_cases:
        print("⚠️  未找到测试用例，请检查文档格式")
        return
    
    print(f"📊 共解析到 {len(test_cases)} 个测试用例")
    
    # 导出为Excel
    print(f"📝 正在导出到Excel：{output_file}")
    try:
        export_to_excel(test_cases, output_file)
        print("✨ 导出完成！")
    except Exception as e:
        print(f"❌ 导出失败：{e}")
        import traceback
        traceback.print_exc()


if __name__ == '__main__':
    main()

