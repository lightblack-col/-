#!/usr/bin/env python
# -*- coding: utf-8 -*-
"""
测试用例文档导出为Excel工具（标准库版本）
功能：读取测试用例文档.md，解析测试用例内容，导出为CSV文件（可用Excel打开）
无需安装任何第三方库
"""

import re
import csv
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
                '测试用例编号': '',
                '模块名称': '',
                '测试项目': '',
                '测试标题': '',
                '重要级别': '',
                '预置条件': '',
                '输入': '',
                '执行步骤': '',
                '预期输出': '',
                '测试目的': '',  # 临时存储
                '前置条件': '',  # 临时存储
                '测试步骤': '',  # 临时存储
                '预期结果': '',  # 临时存储
                '测试方法': ''   # 临时存储
            }
            
            # 提取测试编号和标题
            match = re.match(r'###\s+(TC-[A-Z0-9-]+)：(.+)', line)
            if match:
                test_case['测试用例编号'] = match.group(1)
                test_case['测试标题'] = match.group(2).strip()
                # 提取模块名称（从测试编号中）
                module_match = re.match(r'TC-([A-Z]+(?:-[A-Z]+)?)-\d+', match.group(1))
                if module_match:
                    module_code = module_match.group(1)
                    module_name = module_map.get(module_code, module_code)
                    test_case['模块名称'] = module_name
                    test_case['测试项目'] = module_name  # 测试项目使用模块名称
                    
                    # 根据模块类型确定重要级别
                    if module_code in ['PERF', 'SECURITY', 'INTEGRATION']:
                        test_case['重要级别'] = '高'
                    elif module_code in ['AUTH', 'USER', 'ASSET', 'PURCHASE', 'BORROW', 'REPAIR']:
                        test_case['重要级别'] = '高'
                    elif module_code in ['UNIT', 'API', 'FRONTEND-UNIT', 'FRONTEND-INTEGRATION']:
                        test_case['重要级别'] = '中'
                    elif module_code in ['COMPAT', 'USABILITY', 'VALIDATE', 'BOUNDARY']:
                        test_case['重要级别'] = '中'
                    else:
                        test_case['重要级别'] = '中'
            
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
                    # 检查前置条件是否在同一行
                    condition_text = line.split('**前置条件**', 1)
                    if len(condition_text) > 1:
                        condition_part = condition_text[1].strip()
                        if condition_part.startswith('：'):
                            condition_part = condition_part[1:].strip()
                        if condition_part:
                            field_content.append(condition_part)
                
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
            
            # 映射字段到新格式
            test_case['预置条件'] = test_case.get('前置条件', '')
            test_case['执行步骤'] = test_case.get('测试步骤', '')
            test_case['预期输出'] = test_case.get('预期结果', '')
            
            # 从执行步骤中提取输入信息（如果包含输入相关的步骤）
            steps = test_case.get('执行步骤', '')
            input_lines = []
            if steps:
                step_lines = steps.split('\n')
                for step_line in step_lines:
                    # 提取包含"输入"、"填写"、"选择"等关键词的步骤
                    if any(keyword in step_line for keyword in ['输入', '填写', '选择', '上传', '输入用户名', '输入密码']):
                        # 提取输入内容
                        input_match = re.search(r'[输入填写选择]：(.+)', step_line)
                        if input_match:
                            input_lines.append(input_match.group(1).strip())
                        else:
                            # 如果没有匹配到，尝试提取整个步骤
                            input_lines.append(step_line.strip())
            
            if input_lines:
                test_case['输入'] = '\n'.join(input_lines)
            else:
                # 如果没有明确的输入步骤，可以从测试步骤中提取
                # 或者留空
                test_case['输入'] = ''
            
            # 清理临时字段
            for key in ['测试目的', '前置条件', '测试步骤', '预期结果', '测试方法']:
                if key in test_case:
                    del test_case[key]
            
            # 添加到列表
            if test_case['测试用例编号']:
                test_cases.append(test_case)
        else:
            i += 1
    
    return test_cases


def export_to_csv(test_cases: List[Dict], output_file: str):
    """
    将测试用例导出为CSV文件（可用Excel打开）
    
    Args:
        test_cases: 测试用例列表
        output_file: 输出CSV文件路径
    """
    if not test_cases:
        print("[警告] 没有测试用例可导出")
        return
    
    # 定义列顺序（按照用户要求的格式）
    columns = [
        '测试用例编号',
        '模块名称',
        '测试项目',
        '测试标题',
        '重要级别',
        '预置条件',
        '输入',
        '执行步骤',
        '预期输出'
    ]
    
    # 确保所有测试用例都有这些字段
    for test_case in test_cases:
        for col in columns:
            if col not in test_case:
                test_case[col] = ''
    
    # 写入CSV文件
    try:
        with open(output_file, 'w', encoding='utf-8-sig', newline='') as f:
            writer = csv.DictWriter(f, fieldnames=columns)
            writer.writeheader()
            writer.writerows(test_cases)
    except PermissionError:
        # 文件被占用，尝试使用新文件名
        from datetime import datetime
        timestamp = datetime.now().strftime('%Y%m%d_%H%M%S')
        new_output_file = f'测试用例清单_{timestamp}.csv'
        print(f"[警告] 文件被占用，尝试导出到：{new_output_file}")
        with open(new_output_file, 'w', encoding='utf-8-sig', newline='') as f:
            writer = csv.DictWriter(f, fieldnames=columns)
            writer.writeheader()
            writer.writerows(test_cases)
        output_file = new_output_file
    
    print(f"[成功] 成功导出 {len(test_cases)} 个测试用例到 {output_file}")
    print(f"[提示] CSV文件可以用Excel打开，在Excel中打开后可以另存为.xlsx格式")


def main():
    """主函数"""
    import sys
    import io
    
    # 设置控制台输出编码为UTF-8（Windows兼容）
    if sys.platform == 'win32':
        sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8', errors='replace')
        sys.stderr = io.TextIOWrapper(sys.stderr.buffer, encoding='utf-8', errors='replace')
    
    # 文件路径
    input_file = '测试用例文档.md'
    output_file = '测试用例清单.csv'
    
    # 如果文件被占用，尝试使用新文件名
    if Path(output_file).exists():
        try:
            # 尝试打开文件检查是否被占用
            with open(output_file, 'r', encoding='utf-8') as f:
                pass
        except PermissionError:
            # 文件被占用，使用带时间戳的文件名
            from datetime import datetime
            timestamp = datetime.now().strftime('%Y%m%d_%H%M%S')
            output_file = f'测试用例清单_{timestamp}.csv'
            print(f"[提示] 原文件被占用，将导出到：{output_file}")
    
    # 检查输入文件是否存在
    if not Path(input_file).exists():
        print(f"[错误] 文件 {input_file} 不存在")
        return
    
    # 读取Markdown文件
    print(f"[信息] 正在读取文件：{input_file}")
    try:
        with open(input_file, 'r', encoding='utf-8') as f:
            content = f.read()
    except Exception as e:
        print(f"[错误] 读取文件失败：{e}")
        return
    
    # 解析测试用例
    print("[信息] 正在解析测试用例...")
    test_cases = parse_test_case(content)
    
    if not test_cases:
        print("[警告] 未找到测试用例，请检查文档格式")
        return
    
    print(f"[信息] 共解析到 {len(test_cases)} 个测试用例")
    
    # 导出为CSV
    print(f"[信息] 正在导出到CSV：{output_file}")
    try:
        export_to_csv(test_cases, output_file)
        print("[成功] 导出完成！")
        print("\n使用说明：")
        print("   1. 用Excel打开CSV文件")
        print("   2. 在Excel中可以调整列宽、设置格式等")
        print("   3. 另存为.xlsx格式即可")
    except Exception as e:
        print(f"[错误] 导出失败：{e}")
        import traceback
        traceback.print_exc()


if __name__ == '__main__':
    main()

