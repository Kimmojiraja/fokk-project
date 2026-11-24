import sys
import re

def check_file(path):
    with open(path, 'r', encoding='utf-8') as f:
        content = f.read()
    
    braces = 0
    parens = 0
    brackets = 0
    in_string = False
    in_triple_string = False
    in_char = False
    in_line_comment = False
    in_block_comment = False
    i = 0
    line = 1
    col = 1
    n = len(content)
    
    while i < n:
        c = content[i]
        if c == '\n':
            line += 1
            col = 1
            in_line_comment = False
            i += 1
            continue
        col += 1
        
        if in_line_comment:
            i += 1
            continue
            
        if in_block_comment:
            if c == '*' and i + 1 < n and content[i+1] == '/':
                in_block_comment = False
                i += 2
                continue
            i += 1
            continue
            
        if in_triple_string:
            if c == '"' and i + 2 < n and content[i+1] == '"' and content[i+2] == '"':
                in_triple_string = False
                i += 3
                continue
            i += 1
            continue
            
        if in_string:
            if c == '\\':
                i += 2
                continue
            if c == '"':
                in_string = False
            i += 1
            continue
            
        if in_char:
            if c == '\\':
                i += 2
                continue
            if c == "'":
                in_char = False
            i += 1
            continue
            
        if c == '/' and i + 1 < n:
            if content[i+1] == '/':
                in_line_comment = True
                i += 2
                continue
            elif content[i+1] == '*':
                in_block_comment = True
                i += 2
                continue
                
        if c == '"':
            if i + 2 < n and content[i+1] == '"' and content[i+2] == '"':
                in_triple_string = True
                i += 3
                continue
            else:
                in_string = True
                i += 1
                continue
                
        if c == "'":
            in_char = True
            i += 1
            continue
            
        if c == '{':
            braces += 1
        elif c == '}':
            braces -= 1
            if braces < 0:
                print(f"{path}: Unexpected }} at line {line}")
                return False
        elif c == '(':
            parens += 1
        elif c == ')':
            parens -= 1
            if parens < 0:
                print(f"{path}: Unexpected ) at line {line}")
                return False
        elif c == '[':
            brackets += 1
        elif c == ']':
            brackets -= 1
            if brackets < 0:
                print(f"{path}: Unexpected ] at line {line}")
                return False
                
        i += 1
        
    print(f"{path}: braces={braces}, parens={parens}, brackets={brackets}")
    return braces == 0 and parens == 0 and brackets == 0

files = [
    'app/src/main/java/com/adshield/app/ui/MediaHubActivity.kt',
    'app/src/main/java/com/adshield/app/service/FokkMediaPlaybackService.kt',
    'app/src/main/java/com/adshield/app/service/FokkDownloadService.kt',
    'app/src/main/java/com/adshield/app/AdShieldApp.kt'
]
all_pass = True
for f in files:
    res = check_file(f)
    print(f"{f}: {'PASS' if res else 'FAIL'}")
    if not res:
        all_pass = False

if not all_pass:
    sys.exit(1)
print("ALL FILES PASS SYNTAX CHECK!")
