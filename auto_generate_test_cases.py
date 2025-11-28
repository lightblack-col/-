#!/usr/bin/env python
# -*- coding: utf-8 -*-
"""
自动遍历当前项目目录，提炼功能点并生成测试用例 Excel、三线表 Word 文件。

增强功能：
1. 从 Java Controller 提取 REST API 端点
2. 从 Vue/TypeScript 路由提取前端页面
3. 从代码注释提取功能描述
4. 支持配置文件自定义
5. 保持对 Markdown 文档的兼容

输出文件：
1. auto_test_cases_{timestamp}.xlsx
2. auto_test_cases_{timestamp}.docx  （三线表）
3. auto_test_cases_{timestamp}.csv
"""

from __future__ import annotations

import csv
import json
import re
import sys
import unicodedata
from collections import defaultdict
from datetime import datetime
from pathlib import Path
from typing import Dict, Iterable, List, Optional, Set, Tuple
from xml.etree.ElementTree import Element, SubElement, tostring
import os
import requests
from concurrent.futures import ThreadPoolExecutor, as_completed
import time


ROOT = Path(__file__).resolve().parent
TEXT_SUFFIXES = {".md", ".txt", ".json", ".yml", ".yaml", ".vue", ".java", ".ts", ".tsx", ".js"}
ICON_PATTERN = re.compile(
    r"[\u2190-\u21FF\u2300-\u23FF\u2460-\u24FF\u2500-\u257F"
    r"\u2580-\u259F\u25A0-\u25FF\u2600-\u27BF\u2800-\u28FF"
    r"\u2B00-\u2BFF\U0001F000-\U0001FAFF\U0001F1E6-\U0001F1FF"
    r"\u200D\uFE0F]"
)
ALLOWED_SYMBOLS = set("/\\-_.,:：;，。!?！？()（）[]{}<>“”\"' ")

HEADERS = [
    "测试用例编号",
    "模块名称",
    "测试项目",
    "重要级别",
    "预置条件",
    "输入",
    "执行步骤",
    "预期输出",
]

# 匹配 Markdown 二级标题
SECTION_PATTERN = re.compile(r"^#{2,3}\s+(.+)$", re.MULTILINE)

# Java Controller 相关正则
JAVA_CONTROLLER_PATTERN = re.compile(r'@RestController\s+.*?@RequestMapping\([^)]*"([^"]+)"', re.DOTALL)
JAVA_MAPPING_PATTERN = re.compile(
    r'@(?:RequestMapping|GetMapping|PostMapping|PutMapping|DeleteMapping|PatchMapping)'
    r'\([^)]*value\s*=\s*"([^"]+)"[^)]*(?:method\s*=\s*RequestMethod\.(\w+))?',
    re.MULTILINE
)
JAVA_COMMENT_PATTERN = re.compile(r'(?://|/\*\*|/\*)\s*(.+?)(?:\*/|$)', re.MULTILINE)

# Vue/TypeScript 路由相关正则
VUE_ROUTE_PATTERN = re.compile(r'path:\s*["\']([^"\']+)["\'],\s*name:\s*["\']([^"\']+)["\']', re.MULTILINE)
VUE_ROUTE_COMPONENT_PATTERN = re.compile(r'component:\s*(?:\(\)\s*=>\s*)?import\([^)]*[/"]([\w/-]+)["\']', re.MULTILINE)

# 扩展的行动词列表
ACTION_WORDS = (
    "管理", "配置", "维护", "查看", "查询", "统计", "分析", "审批", "申请", "提交",
    "导入", "导出", "打印", "监控", "预警", "告警", "处理", "调度", "派单", "接单",
    "预约", "审核", "分配", "同步", "记录", "提醒", "发布", "投票", "签到",
    "登录", "注册", "退出", "修改", "删除", "创建", "更新", "编辑", "保存", "取消",
    "重置", "搜索", "筛选", "排序", "上传", "下载", "预览", "收藏", "点赞", "评论",
    "推荐", "匹配", "投递", "面试", "通过", "拒绝", "安排", "完成", "评价",
)

# HTTP 方法到中文的映射
HTTP_METHOD_MAP = {
    "GET": "查询",
    "POST": "创建/提交",
    "PUT": "更新",
    "DELETE": "删除",
    "PATCH": "部分更新",
    "REQUEST": "请求",
}

# 路径到功能名的映射规则
PATH_TO_FEATURE_MAP = {
    r'/list': '列表查询',
    r'/detail': '详情查看',
    r'/create': '创建',
    r'/update': '更新',
    r'/delete': '删除',
    r'/upload': '上传',
    r'/download': '下载',
    r'/login': '登录',
    r'/register': '注册',
    r'/logout': '退出',
    r'/search': '搜索',
    r'/approve': '审批通过',
    r'/reject': '审批拒绝',
    r'/schedule': '安排',
    r'/complete': '完成',
    r'/recommend': '推荐',
}

# 关键接口路径（必须测试）
CRITICAL_API_PATTERNS = [
    r'/login', r'/register', r'/logout',  # 认证相关
    r'/auth/',  # 认证模块
    r'/approve', r'/reject',  # 审批相关
    r'/refund', r'/payment', r'/pay',  # 支付相关
    r'/create', r'/update', r'/delete',  # 核心操作
    r'/upload', r'/download',  # 文件操作
    r'/status',  # 状态变更
]

# 非关键接口路径（可以合并或简化）
LOW_PRIORITY_PATTERNS = [
    r'/list', r'/all', r'/get',  # 简单查询
    r'/search',  # 搜索（通常有多个）
]

# 接口优先级判断
def is_critical_api(path: str, method: str) -> bool:
    """判断是否为关键接口（必须测试）"""
    path_lower = path.lower()
    method_upper = method.upper()
    
    # POST/PUT/DELETE 通常是关键操作
    if method_upper in ['POST', 'PUT', 'DELETE', 'PATCH']:
        return True
    
    # 检查关键路径模式
    for pattern in CRITICAL_API_PATTERNS:
        if re.search(pattern, path_lower):
            return True
    
    # 认证相关接口
    if '/auth' in path_lower or 'login' in path_lower or 'register' in path_lower:
        return True
    
    return False

def is_low_priority_api(path: str, method: str) -> bool:
    """判断是否为低优先级接口（可以合并）"""
    path_lower = path.lower()
    method_upper = method.upper()
    
    # GET 请求且匹配低优先级模式
    if method_upper == 'GET':
        for pattern in LOW_PRIORITY_PATTERNS:
            if re.search(pattern, path_lower):
                return True
    
    return False

DEFAULT_AI_MODEL = "deepseek-chat"
DEFAULT_AI_BASE = "https://api.deepseek.com/v1"


def iter_text_files(base: Path, exclude_dirs: Optional[Set[str]] = None) -> Iterable[Path]:
    """遍历目录下的主要文本文件，排除指定目录。"""
    if exclude_dirs is None:
        exclude_dirs = {"node_modules", ".git", "target", "build", "dist", "__pycache__", ".idea", ".vscode"}
    
    for path in base.rglob("*"):
        if path.is_file() and path.suffix.lower() in TEXT_SUFFIXES:
            # 检查是否在排除目录中
            if any(exclude_dir in path.parts for exclude_dir in exclude_dirs):
                continue
            yield path


def extract_java_api_features(file_path: Path, text: str) -> Dict[str, List[str]]:
    """从 Java Controller 文件中提取 API 端点功能（优先提取关键接口）。"""
    features: Dict[str, List[str]] = defaultdict(list)
    low_priority_apis: Dict[str, List[str]] = defaultdict(list)  # 低优先级接口，后续合并
    
    # 提取 Controller 的 base path
    controller_match = JAVA_CONTROLLER_PATTERN.search(text)
    if not controller_match:
        return features
    
    base_path = controller_match.group(1)
    controller_name = file_path.stem.replace("Controller", "")
    module_name = get_module_name_from_path(base_path, controller_name)
    
    # 提取所有映射方法
    for match in JAVA_MAPPING_PATTERN.finditer(text):
        path = match.group(1)
        method = match.group(2) if match.group(2) else "GET"
        method_cn = HTTP_METHOD_MAP.get(method.upper(), method)
        
        # 构造完整路径
        full_path = f"{base_path}{path}" if not path.startswith("/") else base_path + path
        
        # 提取功能描述
        feature_desc = extract_feature_from_path(path)
        if not feature_desc:
            feature_desc = f"{method_cn} {controller_name} 数据"
        
        # 尝试从注释中提取描述
        match_start = match.start()
        prev_lines = text[max(0, match_start-500):match_start]
        comment_match = JAVA_COMMENT_PATTERN.search(prev_lines[::-1])
        if comment_match:
            comment = comment_match.group(1).strip()
            if comment and len(comment) > 3 and len(comment) < 50:
                feature_desc = comment
        
        api_info = f"{feature_desc} ({method} {full_path})"
        
        # 根据优先级分类
        if is_critical_api(full_path, method):
            # 关键接口：直接添加
            features[module_name].append(api_info)
        elif is_low_priority_api(full_path, method):
            # 低优先级接口：收集起来，后续合并
            low_priority_apis[module_name].append(api_info)
        else:
            # 普通接口：也添加，但标记为普通优先级
            features[module_name].append(api_info)
    
    # 合并低优先级接口（每个模块最多生成1-2个合并用例）
    for module, apis in low_priority_apis.items():
        if len(apis) > 0:
            # 如果低优先级接口较多，合并为一个"查询列表"用例
            if len(apis) >= 3:
                features[module].append(f"查询{module}列表（合并 {len(apis)} 个查询接口）")
            else:
                # 少于3个，还是单独列出
                features[module].extend(apis)
    
    return features


def extract_feature_from_path(path: str) -> str:
    """从路径中提取功能描述。"""
    path_lower = path.lower()
    for pattern, feature in PATH_TO_FEATURE_MAP.items():
        if re.search(pattern, path_lower):
            return feature
    
    # 尝试从路径本身提取
    path_parts = [p for p in path.split("/") if p and p not in {"api"}]
    if path_parts:
        last_part = path_parts[-1]
        # 转换 camelCase 或 kebab-case 到中文
        last_part = re.sub(r'([a-z])([A-Z])', r'\1 \2', last_part)
        last_part = last_part.replace("-", " ").replace("_", " ")
        return last_part
    
    return ""


def get_module_name_from_path(base_path: str, controller_name: str) -> str:
    """从路径和控制器名提取模块名。"""
    # 移除路径前缀
    module_path = base_path.strip("/")
    if module_path:
        parts = module_path.split("/")
        if parts:
            # 将路径转换为中文模块名
            module_map = {
                "user": "用户管理",
                "thing": "岗位管理",
                "post": "投递管理",
                "resume": "简历管理",
                "company": "公司管理",
                "career": "AI推荐",
                "order": "订单管理",
                "address": "地址管理",
                "comment": "评论管理",
                "classification": "分类管理",
                "tag": "标签管理",
                "ad": "广告管理",
                "banner": "横幅管理",
                "notice": "公告管理",
                "overview": "统计分析",
                "errorLog": "错误日志",
                "opLog": "操作日志",
                "thingCollect": "收藏管理",
                "thingWish": "心愿单管理",
            }
            first_part = parts[0]
            return module_map.get(first_part, first_part.capitalize() + "模块")
    
    # 从控制器名提取
    controller_map = {
        "User": "用户管理",
        "Thing": "岗位管理",
        "Post": "投递管理",
        "Resume": "简历管理",
        "Company": "公司管理",
        "Career": "AI推荐",
        "Order": "订单管理",
        "Address": "地址管理",
        "Comment": "评论管理",
    }
    return controller_map.get(controller_name, controller_name + "模块")


def extract_vue_route_features(file_path: Path, text: str) -> Dict[str, List[str]]:
    """从 Vue/TypeScript 路由文件中提取前端页面功能。"""
    features: Dict[str, List[str]] = defaultdict(list)
    
    # 提取路由定义
    routes = []
    for match in VUE_ROUTE_PATTERN.finditer(text):
        path = match.group(1)
        name = match.group(2)
        routes.append((path, name))
    
    # 提取组件路径
    for match in VUE_ROUTE_COMPONENT_PATTERN.finditer(text):
        component_path = match.group(1)
        routes.append((component_path, ""))
    
    # 生成功能描述
    route_map = {
        "portal": "首页",
        "login": "登录",
        "register": "注册",
        "detail": "详情页",
        "search": "搜索",
        "usercenter": "用户中心",
        "resumeEditView": "简历编辑",
        "careerRecommendView": "AI职业推荐",
        "companyTalentRecommendView": "AI人才推荐",
        "myPostView": "我的投递",
        "companyPostView": "投递管理",
        "myThingView": "岗位管理",
        "userInfoEditView": "个人信息编辑",
        "admin": "后台管理",
        "overview": "统计分析",
        "thing": "岗位管理",
        "resume": "简历管理",
        "user": "用户管理",
    }
    
    for path, name in routes:
        module_name = "前端页面"
        feature_name = route_map.get(name or path.split("/")[-1], path)
        
        # 判断是否为管理后台
        if "/admin" in path or name in ["admin", "overview", "thing", "resume", "user"]:
            module_name = "后台管理"
        elif "/index" in path or "usercenter" in path:
            module_name = "前台页面"
        
        features[module_name].append(f"访问 {feature_name} 页面 ({path})")
    
    return features


def extract_features_from_text(text: str, file_path: Path) -> Dict[str, List[str]]:
    """
    根据文件类型提取功能描述。
    优先级：Java Controller > Vue路由 > Markdown文档
    - Java: 从 Controller 提取 API（优先）
    - Vue/TS: 从路由提取页面
    - Markdown: 从标题和条目提取（最后）
    """
    features: Dict[str, List[str]] = defaultdict(list)
    
    # Java Controller 文件（最高优先级）
    if file_path.suffix == ".java" and "Controller" in file_path.name:
        api_features = extract_java_api_features(file_path, text)
        if api_features:  # 如果从 Controller 提取到接口，优先使用
            features.update(api_features)
            return features
    
    # Vue/TypeScript 路由文件
    if file_path.suffix in {".ts", ".tsx", ".js"} and "router" in file_path.name.lower():
        features.update(extract_vue_route_features(file_path, text))
        return features
    
    # Markdown 文件 - 原有逻辑
    sections = list(SECTION_PATTERN.finditer(text))
    for idx, match in enumerate(sections):
        title = match.group(1).strip()
        start = match.end()
        end = sections[idx + 1].start() if idx + 1 < len(sections) else len(text)
        body = text[start:end]

        candidates: List[str] = []
        for raw_line in body.splitlines():
            line = raw_line.strip()
            clean = line.strip(" -*•\t\r\n0123456789.")
            if len(clean) < 6:
                continue

            prefix = line[:2]
            has_action = any(word in clean for word in ACTION_WORDS)
            looks_like_list = prefix in {"-", "*", "+", "•"} or line.lstrip().startswith(tuple(str(i) + "." for i in range(1, 10)))
            has_colon = "：" in clean or ":" in clean

            if has_action or looks_like_list or has_colon:
                candidates.append(clean)

        if not candidates:
            sentences = re.split(r"[。！？；;]", body)
            for sentence in sentences:
                clean = sentence.strip()
                if 6 <= len(clean) <= 40:
                    candidates.append(clean)
                if len(candidates) >= 5:
                    break

        if candidates:
            seen = set()
            for item in candidates:
                if item not in seen:
                    seen.add(item)
                    features[title].append(item)
    
    return features


def normalize_text(value: Optional[str]) -> str:
    """去除 emoji/icon 并压缩空白。"""
    if not value:
        return ""
    cleaned = ICON_PATTERN.sub("", value)
    filtered_chars: List[str] = []
    for ch in cleaned:
        cat = unicodedata.category(ch)
        if cat in {"So", "Sk"} and ch not in ALLOWED_SYMBOLS:
            continue
        filtered_chars.append(ch)
    cleaned = "".join(filtered_chars)
    cleaned = re.sub(r"\s+", " ", cleaned).strip()
    return cleaned


def trim_text(value: str, limit: int = 20) -> str:
    if len(value) <= limit:
        return value
    return value[: limit - 1] + "…"


def load_ai_config(root: Path) -> Optional[Dict[str, str]]:
    config_path = root / "ai_config.json"
    config: Dict[str, str] = {}
    if config_path.exists():
        try:
            config = json.loads(config_path.read_text(encoding="utf-8"))
            print(f"[INFO] ✓ 已加载 AI 配置文件: {config_path.name}")
        except Exception as exc:
            print(f"[ERROR] ✗ 读取 ai_config.json 失败: {exc}")
            config = {}
    api_key = config.get("api_key") or os.getenv("DEEPSEEK_API_KEY")
    if not api_key:
        print("[ERROR] ✗ 未找到 DeepSeek API Key（请设置 ai_config.json 或环境变量 DEEPSEEK_API_KEY）")
        return None
    config.setdefault("api_base", os.getenv("DEEPSEEK_API_BASE", DEFAULT_AI_BASE))
    config.setdefault("model", os.getenv("DEEPSEEK_MODEL", DEFAULT_AI_MODEL))
    config.setdefault("per_module_limit", 5)
    config["api_key"] = api_key
    print(f"[INFO] ✓ DeepSeek AI 配置就绪 (模型: {config['model']}, 每模块限制: {config.get('per_module_limit', 5)})")
    return config


def test_deepseek_connection(ai_cfg: Dict[str, str]) -> bool:
    """测试 DeepSeek API 连接是否正常"""
    test_payload = {
        "model": ai_cfg["model"],
        "messages": [
            {"role": "user", "content": "请回复：测试成功"},
        ],
        "max_tokens": 10,
    }
    try:
        resp = requests.post(
            f"{ai_cfg['api_base'].rstrip('/')}/chat/completions",
            headers={
                "Authorization": f"Bearer {ai_cfg['api_key']}",
                "Content-Type": "application/json",
            },
            json=test_payload,
            timeout=10,
        )
        if resp.status_code == 200:
            return True
        else:
            error_text = resp.text[:300]
            print(f"[AI] ✗ API 连接测试失败: HTTP {resp.status_code}")
            print(f"[AI]   错误信息: {error_text}")
            return False
    except Exception as e:
        print(f"[AI] ✗ API 连接测试失败: {type(e).__name__}: {str(e)[:200]}")
        return False


def collect_controller_files(base: Path) -> Dict[str, str]:
    """收集所有Controller文件内容"""
    controllers = {}
    controller_dir = base / "src" / "main" / "java" / "com" / "example" / "museummanagementsystem" / "controller"
    
    if not controller_dir.exists():
        # 尝试其他可能的路径
        for path in base.rglob("*Controller.java"):
            if "controller" in str(path).lower():
                try:
                    content = path.read_text(encoding="utf-8")
                    controller_name = path.stem
                    controllers[controller_name] = content
                except:
                    pass
    else:
        for file in controller_dir.glob("*Controller.java"):
            try:
                content = file.read_text(encoding="utf-8")
                controller_name = file.stem
                controllers[controller_name] = content
            except:
                pass
    
    return controllers

def collect_frontend_routes(base: Path) -> Optional[str]:
    """收集前端路由文件内容"""
    # 尝试多个可能的路径
    possible_paths = [
        base / "frontend" / "src" / "router" / "index.js",
        base / "frontend" / "src" / "router" / "index.ts",
        base / "frontend" / "router" / "index.js",
        base / "frontend" / "router" / "index.ts",
    ]
    
    # 也尝试搜索
    for path in base.rglob("router/index.js"):
        if "frontend" in str(path) or "src" in str(path):
            try:
                return path.read_text(encoding="utf-8")
            except:
                continue
    
    for path in base.rglob("router/index.ts"):
        if "frontend" in str(path) or "src" in str(path):
            try:
                return path.read_text(encoding="utf-8")
            except:
                continue
    
    # 尝试固定路径
    for path in possible_paths:
        if path.exists():
            try:
                return path.read_text(encoding="utf-8")
            except:
                continue
    
    return None

def build_ai_analysis_prompt(controllers: Dict[str, str], frontend_routes: Optional[str] = None) -> str:
    """构建AI分析项目接口的prompt"""
    controller_texts = []
    for name, content in controllers.items():
        # 提取更完整的接口信息
        lines = content.split('\n')
        key_lines = []
        in_method = False
        method_context = []
        
        for i, line in enumerate(lines):
            # 检测RequestMapping注解（类级别）
            if '@RequestMapping' in line and 'class' not in lines[max(0, i-5):i]:
                key_lines.append(f"@BasePath: {line.strip()}")
            
            # 检测方法级别的映射注解
            if any(keyword in line for keyword in ['@GetMapping', '@PostMapping', 
                                                   '@PutMapping', '@DeleteMapping', '@PatchMapping',
                                                   '@RequestMapping']):
                in_method = True
                method_context = [line.strip()]
                # 包含前后5行上下文
                start = max(0, i-3)
                end = min(len(lines), i+8)
                for j in range(start, end):
                    if j != i:
                        method_context.append(lines[j].rstrip())
                key_lines.extend(method_context)
                key_lines.append("---")
                in_method = False
        
        if key_lines:
            controller_texts.append(f"## {name}\n{chr(10).join(key_lines)}")
    
    # 构建前端路由部分
    frontend_section = ""
    if frontend_routes:
        # 提取路由关键信息
        routes_lines = frontend_routes.split('\n')
        key_routes = []
        for i, line in enumerate(routes_lines):
            if any(keyword in line for keyword in ['path:', 'name:', 'component:', 'requiresAuth', 'requiresAdmin', 'meta:']):
                start = max(0, i-1)
                end = min(len(routes_lines), i+5)
                key_routes.extend(routes_lines[start:end])
                key_routes.append("---")
        if key_routes:
            frontend_section = f"\n\n前端路由配置：\n{chr(10).join(key_routes[:200])}"
    
    prompt = f"""请分析以下Spring Boot项目的Controller接口和前端路由，识别核心功能并生成测试用例。

项目Controller代码：
{chr(10).join(controller_texts)}{frontend_section}

分析要求：
1. **识别核心功能模块**（如：用户认证、预约管理、支付、评论、展品浏览等）
2. **识别每个核心功能的关键接口**（每个功能选择2-3个最重要的接口）
3. **识别前端核心页面**（登录、注册、首页、预约、支付等）
4. **分析业务流程**（如：注册→登录→浏览展品→创建预约→支付→评论）

测试用例生成策略（聚焦核心功能）：

**核心功能识别（重要！）：**
请识别以下核心功能模块，每个模块选择2-3个关键接口进行测试：
1. **用户认证模块**：登录、注册（必须测试）
2. **预约管理模块**：创建预约、查看预约、取消预约（必须测试）
3. **支付模块**：支付、退款（必须测试）
4. **展品浏览模块**：查看展品列表、查看展品详情（必须测试）
5. **评论模块**：发表评论、评论审核（必须测试）
6. **管理员功能**：用户管理、预约管理、评论审核（必须测试）
7. **其他重要功能**：根据项目实际情况识别

**测试用例生成要求（聚焦核心，精简实用）：**
- **每个核心功能生成3-5条关键测试用例**（使用2-3种测试方法）
- **登录功能**：至少3条（成功登录、密码错误、用户不存在）
- **注册功能**：至少2条（成功注册、邮箱已存在）
- **创建预约**：至少3条（正常创建、时间冲突、参数错误）
- **支付功能**：至少3条（成功支付、支付失败、退款）
- **评论功能**：至少2条（发表评论、评论审核）
- **权限验证**：至少2条（有权限访问、无权限访问）
- **前端核心页面**：每个页面1-2条（正常访问、权限验证）

**使用的测试方法（选择2-3种即可）：**
1. **等价类划分**：有效数据、无效数据
2. **边界值分析**：参数边界值
3. **场景测试**：正常场景、异常场景
4. **错误推测**：常见错误情况

**总体要求：**
- **聚焦核心功能，不要为所有接口生成测试用例**
- **每个核心功能生成3-5条关键测试用例即可**
- **测试用例总数控制在50-80条左右**（覆盖核心功能即可）
- **确保测试用例简洁实用，便于执行**

返回JSON格式：
{{
  "coreFunctions": [
    {{
      "name": "核心功能名称（如：用户登录、创建预约、支付等）",
      "description": "功能描述",
      "apis": [
        {{
          "method": "HTTP方法",
          "path": "完整路径",
          "description": "接口描述"
        }}
      ]
    }}
  ],
  "testCases": [
    {{
      "title": "测试用例标题(<=20字，如：用户登录-成功登录)",
      "module": "功能模块名（如：用户认证、预约管理）",
      "priority": "高/中/低",
      "precondition": "预置条件（简洁描述）",
      "input": "输入数据（简洁描述）",
      "steps": ["步骤1", "步骤2", "步骤3"],
      "expected": "预期输出（简洁描述）"
    }}
  ]
}}

重要提示：
- **聚焦核心功能**：只为核心功能生成测试用例，不要为所有接口生成
- **精简实用**：每个核心功能3-5条测试用例即可，确保简洁实用
- **覆盖关键场景**：正常流程、异常流程、边界情况
- **使用2-3种测试方法**：等价类划分、边界值分析、场景测试、错误推测
- **测试用例总数控制在50-80条**：覆盖核心功能即可，不要过多
- **在测试用例的title中标注功能模块**（如："用户登录-成功登录"、"创建预约-正常流程"）
- 所有字段使用中文，保持简洁"""
    
    return prompt

def build_ai_prompt(module: str, items: List[str], limit: int) -> str:
    limited_items = items[: limit * 3]  # more context for AI
    bullet_lines = "\n".join(f"- {text}" for text in limited_items)
    instructions = (
        "请基于下列功能点提炼不超过 {limit} 条关键测试用例。"
        "返回 JSON 数组，每条包含字段："
        "title(<=20字), priority(高/中/低), precondition, input, steps(数组), expected。"
        "语言保持简洁中文。"
    ).format(limit=limit)
    return f"{instructions}\n模块：{module or '未命名模块'}\n功能点：\n{bullet_lines}"


def call_deepseek_analyze_project(controllers: Dict[str, str], ai_cfg: Dict[str, str], frontend_routes: Optional[str] = None) -> Optional[Dict]:
    """让AI直接分析项目Controller和前端路由并生成测试用例"""
    prompt = build_ai_analysis_prompt(controllers, frontend_routes)
    payload = {
        "model": ai_cfg["model"],
        "messages": [
            {"role": "system", "content": "你是资深测试工程师，擅长分析API接口并生成测试用例。请返回有效的JSON格式。"},
            {"role": "user", "content": prompt},
        ],
        "temperature": 0.2,
        "max_tokens": 8192,  # DeepSeek API最大限制，支持生成更多测试用例（68个接口×多种测试方法）
    }
    try:
        print("[AI] 正在分析项目接口并生成测试用例...")
        resp = requests.post(
            f"{ai_cfg['api_base'].rstrip('/')}/chat/completions",
            headers={
                "Authorization": f"Bearer {ai_cfg['api_key']}",
                "Content-Type": "application/json",
            },
            json=payload,
            timeout=60,
        )
        
        if resp.status_code != 200:
            error_text = resp.text[:500]
            print(f"[AI] ✗ 分析失败: HTTP {resp.status_code} - {error_text}")
            return None
        
        try:
            resp_data = resp.json()
            content = resp_data["choices"][0]["message"]["content"]
        except:
            print(f"[AI] ✗ 响应解析失败")
            return None
        
        # 清理内容
        content_clean = content.strip()
        if content_clean.startswith("```json"):
            content_clean = content_clean[7:]
        elif content_clean.startswith("```"):
            content_clean = content_clean[3:]
        if content_clean.endswith("```"):
            content_clean = content_clean[:-3]
        content_clean = content_clean.strip()
        
        # 提取JSON
        json_match = re.search(r'\{.*\}', content_clean, re.DOTALL)
        if json_match:
            content_clean = json_match.group(0)
        
        try:
            result = json.loads(content_clean)
            apis = result.get('apis', [])
            test_cases = result.get('testCases', [])
            
            print(f"[AI] ✓ 成功分析项目")
            print(f"[AI]   识别到 {len(apis)} 个接口")
            print(f"[AI]   生成 {len(test_cases)} 条测试用例")
            
            # 显示识别的接口列表
            if apis:
                print("\n[AI] 识别的接口列表：")
                for api in apis[:20]:  # 显示前20个
                    method = api.get('method', 'GET')
                    path = api.get('path', '')
                    desc = api.get('description', '')
                    auth = "需认证" if api.get('requiresAuth') else "公开"
                    print(f"  - {method:6} {path:40} {desc[:30]:30} [{auth}]")
                if len(apis) > 20:
                    print(f"  ... 还有 {len(apis) - 20} 个接口")
            
            # 检查测试用例数量（聚焦核心功能，50-80条即可）
            if len(test_cases) < 30:
                print(f"\n[WARN] 测试用例数量({len(test_cases)})可能不足")
                print(f"[WARN] 建议至少30-50条测试用例覆盖核心功能")
            elif len(test_cases) > 100:
                print(f"\n[INFO] 测试用例数量({len(test_cases)})较多，已覆盖核心功能")
            else:
                print(f"\n[INFO] 测试用例数量({len(test_cases)})适中，已覆盖核心功能")
            
            return result
        except json.JSONDecodeError as e:
            print(f"[AI] ✗ JSON解析失败: {str(e)[:100]}")
            print(f"[AI]   内容预览: {content_clean[:300]}...")
            return None
            
    except Exception as exc:
        print(f"[AI] ✗ 分析失败: {type(exc).__name__}: {str(exc)[:200]}")
        return None

def call_deepseek(module: str, items: List[str], ai_cfg: Dict[str, str], silent: bool = False) -> Optional[List[Dict[str, str]]]:
    prompt = build_ai_prompt(module, items, int(ai_cfg.get("per_module_limit", 5)))
    payload = {
        "model": ai_cfg["model"],
        "messages": [
            {"role": "system", "content": "你是资深测试工程师，擅长梳理关键测试用例。请返回有效的 JSON 数组格式。"},
            {"role": "user", "content": prompt},
        ],
        "temperature": 0.2,
    }
    try:
        resp = requests.post(
            f"{ai_cfg['api_base'].rstrip('/')}/chat/completions",
            headers={
                "Authorization": f"Bearer {ai_cfg['api_key']}",
                "Content-Type": "application/json",
            },
            json=payload,
            timeout=30,
        )
        
        # 检查 HTTP 状态码
        if resp.status_code != 200:
            if not silent:
                error_text = resp.text[:500]  # 只取前500字符
                print(f"[AI] ✗ 模块「{module}」: HTTP {resp.status_code} - {error_text}")
            return None
        
        # 尝试解析 JSON 响应
        try:
            resp_data = resp.json()
        except json.JSONDecodeError as e:
            if not silent:
                error_text = resp.text[:500]
                print(f"[AI] ✗ 模块「{module}」: API 返回非 JSON 格式 - {error_text}")
            return None
        
        # 检查响应结构
        if "choices" not in resp_data or not resp_data["choices"]:
            if not silent:
                print(f"[AI] ✗ 模块「{module}」: API 响应缺少 choices 字段")
            return None
        
        # 提取 AI 返回的内容
        content = resp_data["choices"][0]["message"]["content"]
        if not content or not content.strip():
            if not silent:
                print(f"[AI] ✗ 模块「{module}」: AI 返回内容为空")
            return None
        
        # 尝试解析 AI 返回的 JSON（可能包含 markdown 代码块）
        content_clean = content.strip()
        # 移除可能的 markdown 代码块标记
        if content_clean.startswith("```json"):
            content_clean = content_clean[7:]
        elif content_clean.startswith("```"):
            content_clean = content_clean[3:]
        if content_clean.endswith("```"):
            content_clean = content_clean[:-3]
        content_clean = content_clean.strip()
        
        try:
            parsed = json.loads(content_clean)
        except json.JSONDecodeError as e:
            # 如果解析失败，尝试提取 JSON 部分
            json_match = re.search(r'\[.*\]', content_clean, re.DOTALL)
            if json_match:
                try:
                    parsed = json.loads(json_match.group(0))
                except:
                    if not silent:
                        print(f"[AI] ✗ 模块「{module}」: JSON 解析失败 - {str(e)[:100]}")
                        print(f"[AI]   返回内容预览: {content_clean[:200]}...")
                    return None
            else:
                if not silent:
                    print(f"[AI] ✗ 模块「{module}」: JSON 解析失败 - {str(e)[:100]}")
                    print(f"[AI]   返回内容预览: {content_clean[:200]}...")
                return None
        
        # 处理不同的返回格式
        if isinstance(parsed, dict) and "cases" in parsed:
            parsed = parsed["cases"]
        elif isinstance(parsed, dict):
            # 如果返回的是单个对象，转换为列表
            parsed = [parsed]
        
        if not isinstance(parsed, list):
            if not silent:
                print(f"[AI] ✗ 模块「{module}」: AI 返回格式不是列表或对象")
            return None
        
        # 规范化用例数据
        normalized: List[Dict[str, str]] = []
        for case in parsed:
            if not isinstance(case, dict):
                continue
            normalized.append(case)
        
        # 不在并发模式下单独打印，由主函数统一显示进度
        return normalized or None
        
    except requests.exceptions.Timeout:
        if not silent:
            print(f"[AI] ✗ 模块「{module}」: 请求超时（30秒）")
        return None
    except requests.exceptions.ConnectionError as e:
        if not silent:
            print(f"[AI] ✗ 模块「{module}」: 网络连接失败 - {str(e)[:100]}")
        return None
    except Exception as exc:
        if not silent:
            print(f"[AI] ✗ 模块「{module}」: DeepSeek 生成失败 - {type(exc).__name__}: {str(exc)[:200]}")
        return None


def summarize_item(module: str, item: str) -> str:
    """基于简单规则对测试项做“智能”概括。"""
    api_match = re.search(r"\b(GET|POST|PUT|DELETE|PATCH)\b\s+([^\s，,]+)", item, re.IGNORECASE)
    if api_match:
        method = api_match.group(1).upper()
        path = api_match.group(2).strip('"\'')
        segments = [seg for seg in path.split("/") if seg and seg not in {"api"}]
        target = segments[-1] if segments else path
        target = target.replace("-", " ").replace("_", " ")
        action = HTTP_METHOD_MAP.get(method, "操作")
        summary = f"{action}{target}"
    else:
        # 取第一个动作词作为开头
        action = next((word for word in ACTION_WORDS if word in item), "")
        if action:
            summary = f"{action}{item.split(action, 1)[1][:10]}"
        else:
            summary = item
    if not summary:
        summary = module or "用例"
    return trim_text(summary.strip(), limit=20)




def aggregate_features(base: Path, exclude_dirs: Optional[Set[str]] = None) -> Dict[str, List[str]]:
    """汇总所有文本文件的功能描述（优先处理 Controller 接口）。"""
    aggregated: Dict[str, List[str]] = defaultdict(list)
    processed_count = 0
    
    # 分两轮处理：第一轮优先处理 Controller 文件
    controller_files = []
    other_files = []
    
    for file in iter_text_files(base, exclude_dirs):
        if file.suffix == ".java" and "Controller" in file.name:
            controller_files.append(file)
        else:
            other_files.append(file)
    
    # 第一轮：处理 Controller 文件（优先）
    print(f"[INFO] 优先处理 {len(controller_files)} 个 Controller 文件...")
    for file in controller_files:
        try:
            text = file.read_text(encoding="utf-8")
        except UnicodeDecodeError:
            try:
                text = file.read_text(encoding="gbk")
            except Exception:
                continue
        except Exception as e:
            print(f"[WARN] 跳过文件 {file}: {e}")
            continue
        
        feature_map = extract_features_from_text(text, file)
        for module, items in feature_map.items():
            clean_module = normalize_text(module) or "未命名模块"
            for raw in items:
                clean_item = normalize_text(raw)
                if clean_item:
                    aggregated[clean_module].append(clean_item)
        processed_count += 1
    
    # 第二轮：处理其他文件（补充）
    print(f"[INFO] 处理 {len(other_files)} 个其他文件（补充功能点）...")
    for file in other_files:
        try:
            text = file.read_text(encoding="utf-8")
        except UnicodeDecodeError:
            try:
                text = file.read_text(encoding="gbk")
            except Exception:
                continue
        except Exception as e:
            print(f"[WARN] 跳过文件 {file}: {e}")
            continue
        
        feature_map = extract_features_from_text(text, file)
        for module, items in feature_map.items():
            clean_module = normalize_text(module) or "未命名模块"
            # 如果该模块已有 Controller 提取的接口，跳过重复的简单功能点
            if clean_module in aggregated and len(aggregated[clean_module]) > 0:
                # 只添加关键功能点，避免重复
                for raw in items:
                    clean_item = normalize_text(raw)
                    if clean_item:
                        # 检查是否为关键功能（包含关键词）
                        if any(keyword in clean_item for keyword in ["登录", "注册", "支付", "审批", "创建", "更新", "删除"]):
                            aggregated[clean_module].append(clean_item)
            else:
                # 模块没有 Controller 接口，添加所有功能点
                for raw in items:
                    clean_item = normalize_text(raw)
                    if clean_item:
                        aggregated[clean_module].append(clean_item)
        processed_count += 1
    
    # 去重和排序
    for module in aggregated:
        # 去重
        unique_items = []
        seen = set()
        for item in aggregated[module]:
            item_key = item.lower().strip()
            if item_key not in seen:
                seen.add(item_key)
                unique_items.append(item)
        
        # 按优先级排序：关键接口在前
        def get_priority(item: str) -> int:
            item_lower = item.lower()
            if any(kw in item_lower for kw in ["login", "登录", "register", "注册", "auth", "认证"]):
                return 0  # 最高优先级
            elif any(kw in item_lower for kw in ["post", "put", "delete", "创建", "更新", "删除", "支付", "审批"]):
                return 1  # 高优先级
            elif any(kw in item_lower for kw in ["get", "查询", "列表"]):
                return 2  # 普通优先级
            return 3  # 低优先级
        
        unique_items.sort(key=get_priority)
        aggregated[module] = unique_items
    
    print(f"[INFO] 已处理 {processed_count} 个文件")
    print(f"[INFO] 从 Controller 提取接口优先，其他文件作为补充")
    return aggregated


def generate_test_cases_from_ai_analysis(ai_result: Dict, base_path: Path) -> Tuple[List[List[str]], Dict[str, int]]:
    """从AI分析结果生成测试用例"""
    rows: List[List[str]] = []
    case_idx = 1
    stats = {"ai_generated": 0, "rule_generated": 0, "ai_modules": 0, "rule_modules": 0}
    
    # 显示分析结果
    core_functions = ai_result.get("coreFunctions", [])
    test_cases = ai_result.get("testCases", [])
    
    # 兼容旧格式
    if not core_functions:
        apis = ai_result.get("apis", [])
        if apis:
            core_functions = [{"name": "接口列表", "apis": apis}]
    
    if not test_cases:
        print("[WARN] AI未生成测试用例")
        if core_functions:
            print(f"[INFO] 但识别到 {len(core_functions)} 个核心功能模块，建议检查AI返回结果")
        return rows, stats
    
    print(f"\n[INFO] 开始生成核心功能测试用例，共 {len(test_cases)} 条...")
    
    for case in test_cases:
        title = trim_text(case.get("title", "") or "未命名用例", limit=20)  # 简洁标题
        module = case.get("module", "未命名模块")
        priority = case.get("priority", "中")
        precondition = case.get("precondition", "系统服务可用")
        input_data = case.get("input", title)
        steps_field = case.get("steps", [])
        if isinstance(steps_field, list):
            steps = "\n".join(f"{idx+1}. {text}" for idx, text in enumerate(steps_field))
        else:
            steps = case.get("steps", f"1. 执行 {title}")
        expected = case.get("expected", f"系统完成「{title}」且无异常")
        
        rows.append([
            f"TC-AUTO-{case_idx:03d}",
            module,
            title,
            priority,
            precondition,
            input_data,
            steps,
            expected,
        ])
        case_idx += 1
        stats["ai_generated"] += 1
    
    stats["ai_modules"] = len(set(case.get("module", "") for case in test_cases))
    return rows, stats

def process_module_with_ai(module: str, items: List[str], ai_cfg: Dict[str, str]) -> Tuple[str, Optional[List[Dict[str, str]]]]:
    """处理单个模块的 AI 调用（用于并发）"""
    ai_cases = call_deepseek(module, items, ai_cfg, silent=True)  # 并发模式下静默
    return (module, ai_cases)

def generate_test_cases(features: Dict[str, List[str]], ai_cfg: Optional[Dict[str, str]] = None, max_workers: int = 10) -> Tuple[List[List[str]], Dict[str, int]]:
    """依据功能点生成基础测试用例，输出通用模板列。返回 (用例列表, 统计信息)"""
    rows: List[List[str]] = []
    case_idx = 1
    stats = {"ai_generated": 0, "rule_generated": 0, "ai_modules": 0, "rule_modules": 0}
    
    # 如果启用 AI，使用并发处理
    if ai_cfg:
        sorted_modules = sorted(features.items())
        total_modules = len(sorted_modules)
        ai_results: Dict[str, Optional[List[Dict[str, str]]]] = {}
        
        print(f"[AI] 开始并发处理 {total_modules} 个模块（并发数: {max_workers}）...")
        start_time = time.time()
        
        # 使用线程池并发处理
        with ThreadPoolExecutor(max_workers=max_workers) as executor:
            # 提交所有任务
            future_to_module = {
                executor.submit(process_module_with_ai, module, items, ai_cfg): module
                for module, items in sorted_modules
            }
            
            # 收集结果并显示进度
            completed = 0
            for future in as_completed(future_to_module):
                module = future_to_module[future]
                completed += 1
                try:
                    module_name, ai_cases = future.result()
                    ai_results[module_name] = ai_cases
                    if ai_cases:
                        print(f"[AI] [{completed}/{total_modules}] ✓ {module_name}: {len(ai_cases)} 条用例")
                    else:
                        print(f"[AI] [{completed}/{total_modules}] ✗ {module_name}: 回退到规则模式")
                except Exception as e:
                    print(f"[AI] [{completed}/{total_modules}] ✗ {module_name}: 处理异常 - {str(e)[:100]}")
                    ai_results[module] = None
        
        elapsed = time.time() - start_time
        print(f"[AI] 并发处理完成，耗时: {elapsed:.1f}秒，平均: {elapsed/total_modules:.2f}秒/模块\n")
        
        # 根据 AI 结果生成用例
        for module, items in sorted_modules:
            ai_cases = ai_results.get(module)
            if ai_cases:
                stats["ai_modules"] += 1
                for case in ai_cases:
                    title = trim_text(case.get("title", "") or "未命名用例", limit=20)
                    priority = case.get("priority") or "中"
                    precondition = case.get("precondition") or "系统服务可用"
                    input_data = case.get("input") or title
                    steps_field = case.get("steps")
                    if isinstance(steps_field, list):
                        steps = "\n".join(f"{idx+1}. {text}" for idx, text in enumerate(steps_field))
                    else:
                        steps = case.get("steps") or f"1. 执行 {title}"
                    expected = case.get("expected") or f"系统完成「{title}」且无异常"
                    rows.append([
                        f"TC-AUTO-{case_idx:03d}",
                        module,
                        title,
                        priority,
                        precondition,
                        input_data,
                        steps,
                        expected,
                    ])
                    case_idx += 1
                    stats["ai_generated"] += 1
                continue
            
            # AI 失败，使用规则模式
            stats["rule_modules"] += 1
            seen = set()
            for item in items:
                item = normalize_text(item)
                if not item:
                    continue
                item_key = item.lower().strip()
                if item_key in seen or len(item.strip()) < 3:
                    continue
                seen.add(item_key)
                
                case_id = f"TC-AUTO-{case_idx:03d}"
                test_item = summarize_item(module, item)
                # 根据功能类型判断优先级（关键接口必须高优先级）
                priority = "高"
                item_lower = item.lower()
                # 关键接口：登录、注册、权限、支付、审批等
                if any(word in item_lower for word in ["login", "登录", "register", "注册", "auth", "认证", 
                                                          "payment", "支付", "approve", "审批", "refund", "退款"]):
                    priority = "高"
                elif any(word in item for word in ["查询", "查看", "列表", "详情"]):
                    priority = "中"
                elif any(word in item for word in ["日志", "统计"]):
                    priority = "低"
                need_login = any(word in item for word in ["创建", "更新", "删除", "提交", "登录", "注册"])
                precondition = "已登录并具备操作权限" if need_login else "系统服务可用"
                if "API" in item or "http" in item.lower() or "/" in item:
                    input_data = "按接口定义准备请求数据"
                else:
                    input_data = test_item
                if "API" in item or "http" in item.lower():
                    steps = "\n".join([
                        "1. 构造并发送对应 API 请求",
                        "2. 查看响应数据/状态"
                    ])
                else:
                    steps = "\n".join([
                        f"1. 进入 {module} 模块",
                        f"2. 执行「{test_item}」操作"
                    ])
                expected = f"系统完成「{test_item}」，结果与设计一致且无错误"
                rows.append([
                    case_id,
                    module,
                    test_item,
                    priority,
                    precondition,
                    input_data,
                    steps,
                    expected,
                ])
                case_idx += 1
                stats["rule_generated"] += 1
    else:
        # 规则模式（不使用 AI）
        for module, items in sorted(features.items()):
            stats["rule_modules"] += 1
            seen = set()
            for item in items:
                item = normalize_text(item)
                if not item:
                    continue
                item_key = item.lower().strip()
                if item_key in seen or len(item.strip()) < 3:
                    continue
                seen.add(item_key)
                
                case_id = f"TC-AUTO-{case_idx:03d}"
                test_item = summarize_item(module, item)
                # 根据功能类型判断优先级（关键接口必须高优先级）
                priority = "高"
                item_lower = item.lower()
                # 关键接口：登录、注册、权限、支付、审批等
                if any(word in item_lower for word in ["login", "登录", "register", "注册", "auth", "认证", 
                                                          "payment", "支付", "approve", "审批", "refund", "退款"]):
                    priority = "高"
                elif any(word in item for word in ["查询", "查看", "列表", "详情"]):
                    priority = "中"
                elif any(word in item for word in ["日志", "统计"]):
                    priority = "低"
                need_login = any(word in item for word in ["创建", "更新", "删除", "提交", "登录", "注册"])
                precondition = "已登录并具备操作权限" if need_login else "系统服务可用"
                if "API" in item or "http" in item.lower() or "/" in item:
                    input_data = "按接口定义准备请求数据"
                else:
                    input_data = test_item
                if "API" in item or "http" in item.lower():
                    steps = "\n".join([
                        "1. 构造并发送对应 API 请求",
                        "2. 查看响应数据/状态"
                    ])
                else:
                    steps = "\n".join([
                        f"1. 进入 {module} 模块",
                        f"2. 执行「{test_item}」操作"
                    ])
                expected = f"系统完成「{test_item}」，结果与设计一致且无错误"
                rows.append([
                    case_id,
                    module,
                    test_item,
                    priority,
                    precondition,
                    input_data,
                    steps,
                    expected,
                ])
                case_idx += 1
                stats["rule_generated"] += 1
    
    return rows, stats


def write_excel(rows: List[List[str]], path: Path) -> None:
    """
    通过纯标准库构造最小化 XLSX（sheet1 + sharedStrings）。
    """
    data = [HEADERS] + rows

    shared_strings: Dict[str, int] = {}
    strings: List[str] = []

    def get_shared_index(value: str) -> int:
        if value not in shared_strings:
            shared_strings[value] = len(strings)
            strings.append(value)
        return shared_strings[value]

    sheet = Element("{http://schemas.openxmlformats.org/spreadsheetml/2006/main}worksheet")
    sheet_data = SubElement(sheet, "{http://schemas.openxmlformats.org/spreadsheetml/2006/main}sheetData")

    for r_idx, row in enumerate(data, start=1):
        row_el = SubElement(sheet_data, "{http://schemas.openxmlformats.org/spreadsheetml/2006/main}row", r=str(r_idx))
        for c_idx, value in enumerate(row):
            col_letter = chr(ord("A") + c_idx)
            cell_ref = f"{col_letter}{r_idx}"
            c_el = SubElement(
                row_el,
                "{http://schemas.openxmlformats.org/spreadsheetml/2006/main}c",
                r=cell_ref,
                t="s",
            )
            v_el = SubElement(c_el, "{http://schemas.openxmlformats.org/spreadsheetml/2006/main}v")
            v_el.text = str(get_shared_index(str(value) or ""))

    shared = Element("{http://schemas.openxmlformats.org/spreadsheetml/2006/main}sst", uniqueCount=str(len(strings)))
    for text in strings:
        si = SubElement(shared, "{http://schemas.openxmlformats.org/spreadsheetml/2006/main}si")
        t_el = SubElement(si, "{http://schemas.openxmlformats.org/spreadsheetml/2006/main}t")
        t_el.text = text

    import zipfile

    with zipfile.ZipFile(path, "w", zipfile.ZIP_DEFLATED) as zf:
        zf.writestr(
            "[Content_Types].xml",
            """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types">
  <Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/>
  <Default Extension="xml" ContentType="application/xml"/>
  <Override PartName="/xl/workbook.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml"/>
  <Override PartName="/xl/worksheets/sheet1.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml"/>
  <Override PartName="/xl/sharedStrings.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.sharedStrings+xml"/>
  <Override PartName="/xl/styles.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.styles+xml"/>
  <Override PartName="/docProps/core.xml" ContentType="application/vnd.openxmlformats-package.core-properties+xml"/>
  <Override PartName="/docProps/app.xml" ContentType="application/vnd.openxmlformats-officedocument.extended-properties+xml"/>
</Types>
""",
        )
        zf.writestr(
            "_rels/.rels",
            """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="xl/workbook.xml"/>
  <Relationship Id="rId2" Type="http://schemas.openxmlformats.org/package/2006/relationships/metadata/core-properties" Target="docProps/core.xml"/>
  <Relationship Id="rId3" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/extended-properties" Target="docProps/app.xml"/>
</Relationships>
""",
        )
        now = datetime.utcnow().strftime("%Y-%m-%dT%H:%M:%SZ")
        zf.writestr(
            "docProps/core.xml",
            f"""<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<cp:coreProperties xmlns:cp="http://schemas.openxmlformats.org/package/2006/metadata/core-properties"
    xmlns:dc="http://purl.org/dc/elements/1.1/"
    xmlns:dcterms="http://purl.org/dc/terms/"
    xmlns:dcmitype="http://purl.org/dc/dcmitype/"
    xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance">
  <dc:title>自动测试用例清单</dc:title>
  <dc:creator>Auto Generator Enhanced</dc:creator>
  <cp:lastModifiedBy>Auto Generator Enhanced</cp:lastModifiedBy>
  <dcterms:created xsi:type="dcterms:W3CDTF">{now}</dcterms:created>
  <dcterms:modified xsi:type="dcterms:W3CDTF">{now}</dcterms:modified>
</cp:coreProperties>
""",
        )
        zf.writestr(
            "docProps/app.xml",
            """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Properties xmlns="http://schemas.openxmlformats.org/officeDocument/2006/extended-properties"
            xmlns:vt="http://schemas.openxmlformats.org/officeDocument/2006/docPropsVTypes">
  <Application>Auto Generator Enhanced</Application>
</Properties>
""",
        )
        zf.writestr(
            "xl/_rels/workbook.xml.rels",
            """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet" Target="worksheets/sheet1.xml"/>
  <Relationship Id="rId2" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/styles" Target="styles.xml"/>
  <Relationship Id="rId3" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/sharedStrings" Target="sharedStrings.xml"/>
</Relationships>
""",
        )
        zf.writestr(
            "xl/workbook.xml",
            """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<workbook xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main"
          xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships">
  <sheets>
    <sheet name="测试用例" sheetId="1" r:id="rId1"/>
  </sheets>
</workbook>
""",
        )
        zf.writestr(
            "xl/styles.xml",
            """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<styleSheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main">
  <fonts count="1">
    <font>
      <name val="宋体"/>
      <family val="2"/>
      <sz val="11"/>
    </font>
  </fonts>
  <fills count="1">
    <fill><patternFill patternType="none"/></fill>
  </fills>
  <borders count="1">
    <border/>
  </borders>
  <cellStyleXfs count="1">
    <xf fontId="0" fillId="0" borderId="0"/>
  </cellStyleXfs>
  <cellXfs count="1">
    <xf xfId="0" fontId="0" fillId="0" borderId="0" applyFont="1"/>
  </cellXfs>
  <cellStyles count="1">
    <cellStyle name="Normal" xfId="0" builtinId="0"/>
  </cellStyles>
</styleSheet>
""",
        )
        zf.writestr("xl/sharedStrings.xml", tostring(shared, encoding="utf-8", xml_declaration=True))
        zf.writestr("xl/worksheets/sheet1.xml", tostring(sheet, encoding="utf-8", xml_declaration=True))


def write_docx(rows: List[List[str]], path: Path) -> None:
    """
    纯标准库构建三线表风格 DOCX。
    """
    data = [HEADERS] + rows

    W_NS = "http://schemas.openxmlformats.org/wordprocessingml/2006/main"

    def w(tag: str) -> str:
        return f"{{{W_NS}}}{tag}"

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
    text.text = "自动提炼测试用例（三线表）"

    table = SubElement(body, w("tbl"))
    tbl_pr = SubElement(table, w("tblPr"))
    borders = SubElement(tbl_pr, w("tblBorders"))
    SubElement(borders, w("top"), {"w:val": "single", "w:sz": "12", "w:color": "000000"})
    SubElement(borders, w("bottom"), {"w:val": "single", "w:sz": "12", "w:color": "000000"})
    SubElement(borders, w("left"), {"w:val": "nil"})
    SubElement(borders, w("right"), {"w:val": "nil"})
    SubElement(borders, w("insideH"), {"w:val": "nil"})
    SubElement(borders, w("insideV"), {"w:val": "nil"})

    def add_cell(row_el, value: str, top=False, bottom=False):
        cell = SubElement(row_el, w("tc"))
        tc_pr = SubElement(cell, w("tcPr"))
        tc_borders = SubElement(tc_pr, w("tcBorders"))
        if top:
            SubElement(tc_borders, w("top"), {"w:val": "single", "w:sz": "12", "w:color": "000000"})
        if bottom:
            SubElement(tc_borders, w("bottom"), {"w:val": "single", "w:sz": "12", "w:color": "000000"})
        para = SubElement(cell, w("p"))
        run = SubElement(para, w("r"))
        SubElement(run, w("t")).text = str(value)

    for r_idx, row in enumerate(data):
        tr = SubElement(table, w("tr"))
        for value in row:
            add_cell(tr, value, top=(r_idx == 0), bottom=(r_idx == 0 or r_idx == len(data) - 1))

    SubElement(body, w("sectPr"))

    import zipfile

    with zipfile.ZipFile(path, "w", zipfile.ZIP_DEFLATED) as docx:
        docx.writestr("[Content_Types].xml", """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types">
  <Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/>
  <Default Extension="xml" ContentType="application/xml"/>
  <Override PartName="/word/document.xml" ContentType="application/vnd.openxmlformats-officedocument.wordprocessingml.document.main+xml"/>
  <Override PartName="/docProps/core.xml" ContentType="application/vnd.openxmlformats-package.core-properties+xml"/>
  <Override PartName="/docProps/app.xml" ContentType="application/vnd.openxmlformats-officedocument.extended-properties+xml"/>
</Types>
""")
        docx.writestr("_rels/.rels", """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="word/document.xml"/>
  <Relationship Id="rId2" Type="http://schemas.openxmlformats.org/package/2006/relationships/metadata/core-properties" Target="docProps/core.xml"/>
  <Relationship Id="rId3" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/extended-properties" Target="docProps/app.xml"/>
</Relationships>
""")
        now = datetime.utcnow().strftime("%Y-%m-%dT%H:%M:%SZ")
        docx.writestr("docProps/core.xml", f"""<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<cp:coreProperties xmlns:cp="http://schemas.openxmlformats.org/package/2006/metadata/core-properties"
    xmlns:dc="http://purl.org/dc/elements/1.1/"
    xmlns:dcterms="http://purl.org/dc/terms/"
    xmlns:dcmitype="http://purl.org/dc/dcmitype/"
    xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance">
  <dc:title>三线表测试用例</dc:title>
  <dc:creator>Auto Generator Enhanced</dc:creator>
  <cp:lastModifiedBy>Auto Generator Enhanced</cp:lastModifiedBy>
  <dcterms:created xsi:type="dcterms:W3CDTF">{now}</dcterms:created>
  <dcterms:modified xsi:type="dcterms:W3CDTF">{now}</dcterms:modified>
</cp:coreProperties>
""")
        docx.writestr("docProps/app.xml", """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Properties xmlns="http://schemas.openxmlformats.org/officeDocument/2006/extended-properties"
            xmlns:vt="http://schemas.openxmlformats.org/officeDocument/2006/docPropsVTypes">
  <Application>Auto Generator Enhanced</Application>
</Properties>
""")
        docx.writestr("word/document.xml", tostring(document, encoding="utf-8", xml_declaration=True))


def export_backup_copy(rows: List[List[str]], path: Path) -> None:
    """用于快速校验的 CSV 备份。"""
    with path.open("w", encoding="utf-8", newline="") as f:
        writer = csv.writer(f)
        writer.writerow(HEADERS)
        writer.writerows(rows)


def main():
    import argparse
    
    parser = argparse.ArgumentParser(description="自动生成测试用例")
    parser.add_argument("--dir", type=str, default=None, help="要扫描的目录（默认：脚本所在目录）")
    parser.add_argument("--exclude", type=str, nargs="+", default=None, help="要排除的目录")
    parser.add_argument("--use-ai", action="store_true", help="启用 DeepSeek AI 概括测试用例")
    parser.add_argument("--workers", type=int, default=10, help="AI 并发处理线程数（默认：10，建议 5-20）")
    args = parser.parse_args()
    
    scan_dir = Path(args.dir) if args.dir else ROOT
    exclude_dirs = set(args.exclude) if args.exclude else None
    ai_cfg = None
    if args.use_ai:
        print("\n[AI] 正在加载 DeepSeek AI 配置...")
        ai_cfg = load_ai_config(ROOT)
        if not ai_cfg:
            print("\n" + "="*60)
            print("[WARN] ⚠️  DeepSeek AI 配置加载失败")
            print("[WARN] 将自动退回规则模式生成测试用例")
            print("[提示] 请检查：")
            print("  1. 是否存在 ai_config.json 文件")
            print("  2. 是否设置了环境变量 DEEPSEEK_API_KEY")
            print("  3. API Key 是否有效")
            print("="*60 + "\n")
    
    print(f"[INFO] 扫描目录：{scan_dir}")
    print(f"[INFO] 增强模式：支持Java API、Vue路由、Markdown文档提取")
    
    if ai_cfg:
        max_workers = args.workers
        print("\n" + "="*60)
        print("[AI] 🤖 DeepSeek AI 模式已启用（并发加速）")
        print(f"[AI] 模型: {ai_cfg.get('model', 'deepseek-chat')}")
        print(f"[AI] API地址: {ai_cfg.get('api_base', DEFAULT_AI_BASE)}")
        print(f"[AI] 每模块限制: {ai_cfg.get('per_module_limit', 5)} 条用例")
        print(f"[AI] 并发线程数: {max_workers}（使用 --workers 参数可调整）")
        print("[AI] 正在测试 API 连接...")
        if test_deepseek_connection(ai_cfg):
            print("[AI] ✓ API 连接测试成功")
        else:
            print("[AI] ⚠️  API 连接测试失败，将继续尝试（可能影响部分模块）")
        print("="*60 + "\n")
    else:
        print("\n" + "="*60)
        print("[INFO] 📝 规则模式：使用规则生成测试用例")
        print("[提示] 使用 --use-ai 参数可启用 DeepSeek AI 智能概括")
        print("="*60 + "\n")
    
    # 如果启用AI，优先使用AI直接分析Controller
    features = None  # 初始化变量
    if ai_cfg:
        print("\n[AI] 正在收集Controller文件...")
        controllers = collect_controller_files(scan_dir)
        print("\n[AI] 正在收集前端路由文件...")
        frontend_routes = collect_frontend_routes(scan_dir)
        
        if controllers:
            print(f"[AI] 找到 {len(controllers)} 个Controller文件")
            if frontend_routes:
                print(f"[AI] 找到前端路由文件")
            else:
                print(f"[AI] 未找到前端路由文件（将仅分析后端接口）")
            
            ai_result = call_deepseek_analyze_project(controllers, ai_cfg, frontend_routes)
            if ai_result and ai_result.get("testCases"):
                print("\n[INFO] 使用AI分析结果生成测试用例...")
                rows, stats = generate_test_cases_from_ai_analysis(ai_result, scan_dir)
                # AI成功时，features设为None，后续使用stats中的模块数
            else:
                print("[WARN] AI分析失败，回退到传统模式...")
                features = aggregate_features(scan_dir, exclude_dirs)
                print(f"[INFO] 识别模块：{len(features)} 个")
                max_workers = args.workers
                rows, stats = generate_test_cases(features, ai_cfg, max_workers=max_workers)
        else:
            print("[WARN] 未找到Controller文件，使用传统模式...")
            features = aggregate_features(scan_dir, exclude_dirs)
            print(f"[INFO] 识别模块：{len(features)} 个")
            max_workers = args.workers
            rows, stats = generate_test_cases(features, ai_cfg, max_workers=max_workers)
    else:
        # 规则模式
        features = aggregate_features(scan_dir, exclude_dirs)
        print(f"[INFO] 识别模块：{len(features)} 个")
        for module, items in sorted(features.items()):
            print(f"  - {module}: {len(items)} 个功能点")
        print("\n[INFO] 开始生成测试用例...")
        rows, stats = generate_test_cases(features, None, max_workers=1)
    if not rows:
        raise SystemExit("未识别到可用功能点，请确认文档内容或代码结构。")
    
    print("\n" + "="*60)
    print("[INFO] 测试用例生成完成！")
    if ai_cfg:
        print(f"[AI] AI生成: {stats['ai_generated']} 条用例 ({stats['ai_modules']} 个模块)")
        print(f"[规则] 规则生成: {stats['rule_generated']} 条用例 ({stats['rule_modules']} 个模块)")
        if stats['ai_generated'] > 0:
            print(f"[AI] ✓ AI 成功参与生成，占比: {stats['ai_generated']*100//len(rows)}%")
    else:
        print(f"[规则] 规则生成: {len(rows)} 条用例")
    print("="*60 + "\n")

    timestamp = datetime.now().strftime("%Y%m%d_%H%M%S")
    excel_path = scan_dir / f"auto_test_cases_{timestamp}.xlsx"
    docx_path = scan_dir / f"auto_test_cases_{timestamp}.docx"
    csv_path = scan_dir / f"auto_test_cases_{timestamp}.csv"

    print(f"[INFO] 生成 Excel 文件：{excel_path.name}")
    write_excel(rows, excel_path)
    
    print(f"[INFO] 生成 Word 文件：{docx_path.name}")
    write_docx(rows, docx_path)
    
    print(f"[INFO] 生成 CSV 文件：{csv_path.name}")
    export_backup_copy(rows, csv_path)

    # 计算模块数：如果features存在则使用，否则使用stats中的模块数
    module_count = len(features) if features else (stats.get("ai_modules", 0) + stats.get("rule_modules", 0))
    summary = {
        "modules": module_count,
        "cases": len(rows),
        "excel": excel_path.name,
        "docx": docx_path.name,
        "csv": csv_path.name,
    }
    if ai_cfg:
        summary["ai_enabled"] = True
        summary["ai_cases"] = stats["ai_generated"]
        summary["rule_cases"] = stats["rule_generated"]
        summary["ai_modules"] = stats["ai_modules"]
        summary["rule_modules"] = stats["rule_modules"]
    else:
        summary["ai_enabled"] = False
    
    print("\n" + "="*60)
    print("📊 生成结果汇总")
    print("="*60)
    print(json.dumps(summary, ensure_ascii=False, indent=2))
    if ai_cfg and stats['ai_generated'] > 0:
        print("\n✅ AI 功能已成功使用！")
    elif ai_cfg and stats['ai_generated'] == 0:
        print("\n⚠️  AI 功能已启用，但未生成用例（可能所有模块都回退到规则模式）")
    print("="*60)


if __name__ == "__main__":
    try:
        main()
    except KeyboardInterrupt:  # pragma: no cover
        sys.exit("已取消")
