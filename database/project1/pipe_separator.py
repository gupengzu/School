#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
简化版管道符分隔数据库导出工具
通过PostgreSQL URL连接数据库并导出数据，使用|分隔字段
"""

import psycopg2
from urllib.parse import urlparse

def export_postgres_data():
    """从PostgreSQL导出数据为管道符分隔格式"""
    
    # 默认连接参数
    url = "postgresql://postgres:rootroot@localhost:5432/postgres"
    
    try:
        # 解析URL
        parsed = urlparse(url)
        
        # 连接数据库
        print("🔄 正在连接数据库...")
        conn = psycopg2.connect(
            host=parsed.hostname,
            port=parsed.port or 5432,
            database=parsed.path.lstrip('/'),
            user=parsed.username,
            password=parsed.password
        )
        
        cursor = conn.cursor()
        
        # 查询project1.movies表
        sql_query = "SELECT * FROM project1.movies ORDER BY id"
        print(f"执行查询: {sql_query}")
        cursor.execute(sql_query)
        rows = cursor.fetchall()
        
        # 获取列名
        column_names = [desc[0] for desc in cursor.description]
        
        # 导出到文件
        output_file = "data_pipe.txt"
        with open(output_file, 'w', encoding='utf-8') as f:
            # 写入表头
            f.write('|'.join(column_names) + '\n')
            
            # 写入数据行
            for row in rows:
                # 将所有字段转换为字符串，处理None值
                formatted_fields = [str(field) if field is not None else '' for field in row]
                f.write('|'.join(formatted_fields) + '\n')
        
        conn.close()
        
        print(f"✅ 成功导出 {len(rows)} 条记录到 {output_file}")
        print(f"📋 字段: {', '.join(column_names)}")
        
        # 显示前3行预览
        print(f"\n📄 文件预览:")
        with open(output_file, 'r', encoding='utf-8') as f:
            for i, line in enumerate(f):
                if i >= 4:  # 表头+前3行
                    print("...")
                    break
                print(f"第{i+1}行: {line.strip()}")
        
        return True
        
    except ImportError:
        print("❌ 缺少PostgreSQL驱动!")
        print("请安装: python -m pip install psycopg2-binary")
        return False
        
    except Exception as e:
        print(f"❌ 操作失败: {e}")
        return False

if __name__ == "__main__":
    print("🔧 PostgreSQL数据导出工具")
    print("=" * 40)
    print("从project1.movies表导出数据，使用|分隔字段")
    print()
    
    success = export_postgres_data()
    
    if success:
        print("\n🎉 导出完成!")
    else:
        print("\n❌ 导出失败!")
    
    input("\n按回车键退出...")