import urllib.request, xml.etree.ElementTree as ET, pathlib, re, json, sys
NS={'m':'http://maven.apache.org/POM/4.0.0'}
REPOS=['https://dl.google.com/dl/android/maven2/','https://repo1.maven.org/maven2/']
cache=pathlib.Path.home()/'workspace/tools/buildenv/deps'; cache.mkdir(parents=True,exist_ok=True)
def fetch(path):
    for r in REPOS:
        try:
            with urllib.request.urlopen(r+path,timeout=30) as resp: return resp.read(),r
        except Exception: pass
    return None,None
def pom(g,a,v):
    p=f"{g.replace('.','/')}/{a}/{v}/{a}-{v}.pom"
    f=cache/f"{g}-{a}-{v}.pom"
    if f.exists(): data=f.read_bytes()
    else:
        data,_=fetch(p)
        if data is None: return None
        f.write_bytes(data)
    return ET.fromstring(data)
def txt(e,path):
    x=e.find(path,NS); return x.text.strip() if x is not None and x.text else None
managed={}
# BOM
bom=pom('androidx.compose','compose-bom','2026.12.00')
for d in bom.findall('.//m:dependencyManagement/m:dependencies/m:dependency',NS):
    managed[(txt(d,'m:groupId'),txt(d,'m:artifactId'))]=txt(d,'m:version')
roots=[('androidx.activity','activity-compose','1.13.0'),
('androidx.compose.ui','ui',managed[('androidx.compose.ui','ui')]),
('androidx.compose.material3','material3',managed[('androidx.compose.material3','material3')]),
('androidx.compose.material','material-icons-extended',managed[('androidx.compose.material','material-icons-extended')])]
for m in ['miuix-ui-android','miuix-icons-symbol-android','miuix-preference-android','miuix-blur-android','miuix-glass-android']:
    roots.append(('top.yukonga.miuix.kmp',m,'0.9.5-rc06'))
resolved={}
queue=list(roots)
def verkey(v):
    return [int(x) if x.isdigit() else x for x in re.split(r'[.\-]',v)]
while queue:
    g,a,v=queue.pop(0)
    if v is None: v=managed.get((g,a))
    if v is None: print('NO VERSION',g,a); continue
    v=v.strip('[]()').split(',')[0]
    if (g,a) in resolved:
        if verkey(v)<=verkey(resolved[(g,a)]): continue
    resolved[(g,a)]=v
    root=pom(g,a,v)
    if root is None: print('NO POM',g,a,v); continue
    props={}
    pe=root.find('m:properties',NS)
    if pe is not None:
        for c in pe: props[c.tag.split('}')[1]]=c.text
    props.update({'project.version':v,'pom.version':v,'project.groupId':g})
    # dependencyManagement local
    local=dict(managed)
    for d in root.findall('.//m:dependencyManagement/m:dependencies/m:dependency',NS):
        local[(txt(d,'m:groupId'),txt(d,'m:artifactId'))]=txt(d,'m:version')
    deps=root.find('m:dependencies',NS)
    if deps is None: continue
    for d in deps.findall('m:dependency',NS):
        scope=txt(d,'m:scope') or 'compile'
        if scope in ('test','provided'): continue
        if txt(d,'m:optional')=='true': continue
        dg,da,dv=txt(d,'m:groupId'),txt(d,'m:artifactId'),txt(d,'m:version')
        if dv and dv.startswith('${'):
            dv=props.get(dv[2:-1])
        if not dv: dv=local.get((dg,da))
        if dg and da and dv: queue.append((dg,da,dv))
        elif dg and da: print('skip nover',dg,da,'from',g,a)
print(len(resolved),'artifacts')
# download
for (g,a),v in sorted(resolved.items()):
    root=pom(g,a,v)
    packaging=txt(root,'m:packaging') or 'jar'
    if packaging=='pom': continue
    ext='aar' if packaging=='aar' else 'jar'
    f=cache/f"{a}-{v}.{ext}"
    if not f.exists():
        data,_=fetch(f"{g.replace('.','/')}/{a}/{v}/{a}-{v}.{ext}")
        if data is None: print('DL FAIL',g,a,v); continue
        f.write_bytes(data)
    print(g,a,v,ext,f.stat().st_size)
pathlib.Path('/tmp/deps.json').write_text(json.dumps({f"{g}:{a}":v for (g,a),v in resolved.items()},indent=1))
