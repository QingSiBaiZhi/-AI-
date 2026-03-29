#!/usr/bin/env python3
import re

# 读取备份文件
with open('routes_backup2.ts', 'r', encoding='utf-8') as f:
    content = f.read()

# 定义替换规则：路由名 -> 视图路径
replacements = [
    ('spotManagement', '@/views/admin/spotManagement/index.vue'),
    ('spotRouteManagement', '@/views/admin/spotRouteManagement/index.vue'),
    ('spotFeeManagement', '@/views/admin/spotFeeManagement/index.vue'),
    ('spotOrderManagement', '@/views/admin/spotOrderManagement/index.vue'),
    ('home', '@/views/home/index.vue'),
    ('spot', '@/views/user/spot/index.vue'),
    ('spotRoute', '@/views/user/spotRoute/index.vue'),
    ('notice', '@/views/user/notice/index.vue'),
    ('message', '@/views/user/message/index.vue'),
    ('post', '@/views/user/post/index.vue'),
    ('AiTalk', '@/views/user/AITalk/index.vue'),
    ('rankingList', '@/views/user/rankingList/index.vue'),
]

# 对每个路由进行替换
for route_name, view_path in replacements:
    # 匹配模式：component: () => import("@/layout/index.vue"),\n    name: "{route_name}",...\n    children: [{ path: "", component: () => import("..."), ... }]
    pattern = rf'component: \(\) => import\("@/layout/index\.vue"\),\s*name: "{route_name}",\s*meta: \{{[^}}]+\}},\s*children: \[\s*\{{\s*path: "",\s*component: \(\) => import\("([^"]+)"\),\s*name: "{route_name}",\s*meta: \{{[^}}]+\}}\s*\}}\s*\]'
    
    replacement = f'component: () => import("{view_path}"),\n    name: "{route_name}",\n    meta: {{REDACTED}}'
    
    # 简单替换：移除 children 数组，将 component 改为对应的视图
    content = re.sub(pattern, 
                     f'component: () => import("{view_path}"),\n    name: "{route_name}",\n    meta: {{}}', 
                     content, flags=re.DOTALL)

# 写入新文件
with open('routes.ts', 'w', encoding='utf-8') as f:
    f.write(content)

print("修复完成！")
