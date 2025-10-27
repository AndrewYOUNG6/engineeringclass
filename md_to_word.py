import docx
from docx.shared import Pt, RGBColor
from docx.enum.text import WD_ALIGN_PARAGRAPH
import re

def parse_markdown(md_content):
    """解析Markdown内容"""
    lines = md_content.split('\n')
    parsed_content = []
    
    i = 0
    while i < len(lines):
        line = lines[i]
        
        # 标题处理
        if line.startswith('# '):
            parsed_content.append(('heading1', line[2:].strip()))
        elif line.startswith('## '):
            parsed_content.append(('heading2', line[3:].strip()))
        elif line.startswith('### '):
            parsed_content.append(('heading3', line[4:].strip()))
        elif line.startswith('#### '):
            parsed_content.append(('heading4', line[5:].strip()))
        # 列表处理
        elif line.startswith('- '):
            parsed_content.append(('list_item', line[2:].strip()))
        # 代码块处理
        elif line.startswith('```'):
            code_lines = []
            i += 1
            while i < len(lines) and not lines[i].startswith('```'):
                code_lines.append(lines[i])
                i += 1
            parsed_content.append(('code_block', '\n'.join(code_lines)))
        # 表格处理
        elif '|' in line and i+1 < len(lines) and re.match(r'^\|[-\s|]*\|$', lines[i+1]):
            # 表格标题行
            headers = [cell.strip() for cell in line.split('|') if cell.strip()]
            # 跳过分隔行
            i += 2
            # 表格数据行
            rows = []
            while i < len(lines) and '|' in lines[i]:
                row = [cell.strip() for cell in lines[i].split('|') if cell.strip()]
                rows.append(row)
                i += 1
            parsed_content.append(('table', {'headers': headers, 'rows': rows}))
            continue
        # 普通段落
        elif line.strip():
            parsed_content.append(('paragraph', line.strip()))
        # 空行
        else:
            parsed_content.append(('empty', ''))
            
        i += 1
    
    return parsed_content

def add_heading(doc, text, level):
    """添加标题"""
    heading = doc.add_heading(level=level)
    run = heading.add_run(text)
    if level == 1:
        run.font.size = Pt(24)
        run.bold = True
    elif level == 2:
        run.font.size = Pt(20)
        run.bold = True
    elif level == 3:
        run.font.size = Pt(16)
        run.bold = True
    else:
        run.font.size = Pt(14)
        run.bold = True

def add_paragraph(doc, text):
    """添加段落"""
    para = doc.add_paragraph()
    run = para.add_run(text)
    run.font.size = Pt(12)

def add_list_item(doc, text):
    """添加列表项"""
    para = doc.add_paragraph(style='List Bullet')
    run = para.add_run(text)
    run.font.size = Pt(12)

def add_code_block(doc, code):
    """添加代码块"""
    para = doc.add_paragraph()
    run = para.add_run(code)
    run.font.size = Pt(10)
    run.font.name = 'Courier New'
    # 设置段落背景色（浅灰色）
    para.style = doc.styles['Normal']

def add_table(doc, table_data):
    """添加表格"""
    headers = table_data['headers']
    rows = table_data['rows']
    
    # 创建表格
    if not rows:
        return
        
    table = doc.add_table(rows=len(rows)+1, cols=len(headers))
    table.style = 'Table Grid'
    
    # 填充表头
    hdr_cells = table.rows[0].cells
    for i, header in enumerate(headers):
        hdr_cells[i].text = header
        # 设置表头样式
        for paragraph in hdr_cells[i].paragraphs:
            for run in paragraph.runs:
                run.font.bold = True
                run.font.size = Pt(12)
    
    # 填充数据行
    for i, row in enumerate(rows):
        cells = table.rows[i+1].cells
        for j, cell_text in enumerate(row):
            cells[j].text = cell_text
            # 设置单元格样式
            for paragraph in cells[j].paragraphs:
                for run in paragraph.runs:
                    run.font.size = Pt(11)

def convert_md_to_word(md_file_path, word_file_path):
    """将Markdown文件转换为Word文档"""
    # 读取Markdown文件
    with open(md_file_path, 'r', encoding='utf-8') as f:
        md_content = f.read()
    
    # 解析Markdown内容
    parsed_content = parse_markdown(md_content)
    
    # 创建Word文档
    doc = docx.Document()
    
    # 设置默认字体
    style = doc.styles['Normal']
    font = style.font
    font.name = '宋体'
    font.size = Pt(12)
    
    # 添加内容到Word文档
    for content_type, content in parsed_content:
        if content_type == 'heading1':
            add_heading(doc, content, 1)
        elif content_type == 'heading2':
            add_heading(doc, content, 2)
        elif content_type == 'heading3':
            add_heading(doc, content, 3)
        elif content_type == 'heading4':
            add_heading(doc, content, 4)
        elif content_type == 'paragraph':
            add_paragraph(doc, content)
        elif content_type == 'list_item':
            add_list_item(doc, content)
        elif content_type == 'code_block':
            add_code_block(doc, content)
        elif content_type == 'table':
            add_table(doc, content)
        elif content_type == 'empty':
            doc.add_paragraph('')
    
    # 保存Word文档
    doc.save(word_file_path)

if __name__ == '__main__':
    # 转换API设计文档
    md_file = '完整API设计文档.md'
    word_file = '完整API设计文档.docx'
    convert_md_to_word(md_file, word_file)
    print(f"已成功将 {md_file} 转换为 {word_file}")