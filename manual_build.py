import pathlib, zipfile, subprocess, os, re, shutil, json, sys
HOME=pathlib.Path.home(); BE=HOME/'workspace/tools/buildenv'; SDK=BE/'android-sdk'
BT=SDK/'build-tools/37.0.0'; PROJ=HOME/'workspace/dashixiong-xiaoshimei'
WORK=pathlib.Path('/tmp/ksu-build'); 
if WORK.exists(): shutil.rmtree(WORK)
(WORK/'libs').mkdir(parents=True); (WORK/'res-compiled').mkdir(); (WORK/'gen').mkdir(); (WORK/'classes').mkdir()
env=dict(os.environ); env['JAVA_HOME']=str(BE/'jdk21'); env['PATH']=str(BE/'jdk21/bin')+':'+env['PATH']
def run(cmd,**kw):
    print('+',' '.join(map(str,cmd))[:200]); r=subprocess.run(cmd,env=env,capture_output=True,text=True,**kw)
    if r.returncode: print(r.stdout[-4000:]); print(r.stderr[-4000:]); sys.exit(r.returncode)
    return r
jars=[]; resdirs=[]; packages=set()
for f in sorted((BE/'deps').glob('*.aar')):
    d=WORK/'libs'/f.stem; d.mkdir()
    with zipfile.ZipFile(f) as z: z.extractall(d)
    if (d/'classes.jar').exists(): jars.append(d/'classes.jar')
    for lj in d.glob('libs/*.jar'): jars.append(lj)
    if (d/'res').exists() and any((d/'res').rglob('*')): resdirs.append(d/'res')
    mf=d/'AndroidManifest.xml'
    if mf.exists():
        m=re.search(r'package="([^"]+)"',mf.read_text(errors='ignore'))
        if m: packages.add(m.group(1))
for f in sorted((BE/'deps').glob('*.jar')):
    if f.name!='r8.jar': jars.append(f)
# dedupe jars by name keep largest? keep all except kotlin-stdlib-common old
jars=[j for j in jars if 'stdlib-common' not in j.name]
# dedupe multiple versions: keep newest per artifact base
def _base(j):
    n=j.parent.name if j.name=='classes.jar' else j.stem
    m=re.match(r'(.+?)-(\d[\d.]*(?:-[a-z0-9]+)?)$',n)
    return (m.group(1),m.group(2)) if m else (n,'0')
_best={}
for j in jars:
    b,v=_base(j)
    if b not in _best or [int(x) if x.isdigit() else x for x in re.split(r'[.\-]',v)]>[int(x) if x.isdigit() else x for x in re.split(r'[.\-]',_best[b][1])]:
        _best[b]=(j,v)
jars=[j for j,v in _best.values()]
print('deduped jars',len(jars))
print(len(jars),'jars',len(resdirs),'resdirs',packages)
# aapt2 compile res
compiled=[]
for i,rd in enumerate([PROJ/'res']+resdirs):
    out=WORK/'res-compiled'/f'{i}.zip'
    run([str(BT/'aapt2'),'compile','--dir',str(rd),'-o',str(out)])
    compiled.append(out)
# link
extra=':'.join(sorted(p for p in packages if p!='com.dashixiong.xiaoshimei'))
cmd=[str(BT/'aapt2'),'link','-o',str(WORK/'base.apk'),'-I',str(SDK/'platforms/android-37.0/android.jar'),
 '--manifest',str(PROJ/'AndroidManifest.xml'),'--java',str(WORK/'gen'),
 '--min-sdk-version','26','--target-sdk-version','34','--version-code','248','--version-name','2.4.8',
 '-A',str(PROJ/'assets'),'--auto-add-overlay']
if extra: cmd+=['--extra-packages',extra]
cmd+=[str(c) for c in compiled]
run(cmd)
print('aapt link ok')
# classpath
cp=':'.join(str(j) for j in jars)+':'+str(SDK/'platforms/android-37.0/android.jar')+':'+str(HOME/'workspace/tools/xposed-stubs.jar')
pathlib.Path('/tmp/cp.txt').write_text(cp)
# kotlin compile
kt=list((PROJ/'app/src/main/java').rglob('*.kt'))
run([str(BE/'kotlinc/bin/kotlinc'),'-jvm-target','17','-classpath',cp,
 '-Xplugin='+str(BE/'kotlinc/lib/compose-compiler-plugin.jar'),
 '-d',str(WORK/'classes')]+[str(k) for k in kt])
print('kotlin ok')
# java compile (app src + generated R)
java=list((PROJ/'src').rglob('*.java'))+list((WORK/'gen').rglob('*.java'))
run([str(BE/'jdk21/bin/javac'),'-source','17','-target','17','-cp',cp+':'+str(WORK/'classes'),'-d',str(WORK/'classes')]+[str(j) for j in java])
print('java ok')

# --- dex with R8 ---
import urllib.request
r8jar=BE/'deps/r8.jar'
if not r8jar.exists():
    urllib.request.urlretrieve('https://dl.google.com/dl/android/maven2/com/android/tools/r8/9.7.0-alpha03/r8-9.7.0-alpha03.jar',r8jar)
# program jars: classes dir as jar
prog=WORK/'program.jar'
with zipfile.ZipFile(prog,'w') as z:
    for p in (WORK/'classes').rglob('*.class'): z.write(p,p.relative_to(WORK/'classes'))
# library jars exclude annotations-only
libjars=[j for j in jars if not any(s in j.name for s in ('annotations-23','jspecify','poko-annotations','annotation-1.10','annotation-jvm'))]
dexdir=WORK/'dex'; dexdir.mkdir(exist_ok=True)
# merge lib jars deduping classes (newest first)
merged=WORK/'libs-merged.jar'; seen=set()
def _vk(j):
    m=re.search(r'-(\d[\d.]*)',j.parent.name if j.name=='classes.jar' else j.stem)
    return [int(x) for x in m.group(1).split('.')] if m else [0]
services={}
with zipfile.ZipFile(merged,'w') as out:
    for j in sorted(libjars,key=_vk,reverse=True):
        with zipfile.ZipFile(j) as z:
            for n in z.namelist():
                if n.startswith('META-INF/services/') and not n.endswith('/'):
                    impls=[l.strip() for l in z.read(n).decode(errors='ignore').splitlines() if l.strip() and not l.strip().startswith('#')]
                    services.setdefault(n,[])
                    for i in impls:
                        if i not in services[n]: services[n].append(i)
                    continue
                if n in seen: continue
                if n.startswith('META-INF/') and not n.endswith('.kotlin_module'): continue
                seen.add(n); out.writestr(n,z.read(n))
    for n,impls in services.items():
        out.writestr(n,'\n'.join(impls)+'\n')
print('services preserved',services)
print('merged classes',len(seen))
# consumer keep rules from AARs/jars + service-loader keeps (manual build must not drop these)
pgtext=(PROJ/'pg-build.pro').read_text().replace('obf-dict.txt',str(PROJ/'obf-dict.txt')).replace('build/mapping.txt',str(PROJ/'build/mapping.txt'))
for f in sorted((BE/'deps').glob('*.aar'))+sorted((BE/'deps').glob('*.jar')):
    if f.name=='r8.jar': continue
    try:
        with zipfile.ZipFile(f) as z:
            for n in z.namelist():
                if n=='proguard.txt' or (n.startswith('META-INF/proguard/') and n.endswith('.pro')) or (n.startswith('META-INF/com.android.tools/proguard/') and n.endswith('.pro')):
                    pgtext+='\n# consumer rules from '+f.name+'\n'+z.read(n).decode(errors='ignore')
    except Exception: pass
for svc,impls in services.items():
    iface=svc.rsplit('/',1)[-1]
    pgtext+=f'\n-keep class {iface} {{ *; }}\n'
    for i in impls: pgtext+=f'-keep class {i} {{ <init>(); }}\n'
pgfile=WORK/'pg-full.pro'; pgfile.write_text(pgtext)
print('pg conf bytes',len(pgtext))
cmd=[str(BE/'jdk21/bin/java'),'-Xmx3g','-cp',str(r8jar),'com.android.tools.r8.R8','--release','--min-api','26',
 '--lib',str(SDK/'platforms/android-37.0/android.jar'),'--pg-conf',str(pgfile),
 '--output',str(dexdir),str(prog),str(merged)]
r=subprocess.run(cmd,cwd=PROJ,env=env,capture_output=True,text=True)
print(r.stdout[-3000:]); print(r.stderr[-3000:])
if r.returncode: sys.exit(r.returncode)
print('r8 ok', list(dexdir.iterdir()))
# package apk: base.apk + dex + native libs from aars
final=WORK/'unsigned.apk'
shutil.copy(WORK/'base.apk',final)
with zipfile.ZipFile(final,'a',zipfile.ZIP_DEFLATED) as z:
    for d in sorted(dexdir.glob('*.dex')): z.write(d,d.name)
    for n,impls in services.items(): z.writestr(n,'\n'.join(impls)+'\n')
    seen=set()
    for libdir in (WORK/'libs').iterdir():
        jni=libdir/'jni'
        if jni.exists():
            for so in jni.rglob('*.so'):
                arc='lib/'+str(so.relative_to(jni))
                if arc not in seen: z.write(so,arc); seen.add(arc)
    print('native libs',seen)
# zipalign + sign (same keystore as before)
run([str(BT/'zipalign'),'-f','4',str(final),str(WORK/'aligned.apk')])
# read signing password from app/build.gradle.kts
bg=(PROJ/'app/build.gradle.kts').read_text()
pw=re.search(r'storePassword\s*=\s*"([^"]+)"',bg).group(1)
alias=re.search(r'keyAlias\s*=\s*"([^"]+)"',bg).group(1)
out=PROJ/'自动回复.apk'
run([str(BT/'apksigner'),'sign','--ks',str(PROJ/'build.keystore'),'--ks-pass','pass:CHANGE_ME'+pw,'--ks-key-alias',alias,'--key-pass','pass:CHANGE_ME'+pw,'--out',str(out),str(WORK/'aligned.apk')])
shutil.copy(out,PROJ/'zidonghuifu.apk')
run([str(BT/'apksigner'),'verify','--print-certs',str(out)])
import hashlib
data=out.read_bytes(); print('APK',len(data),hashlib.sha256(data).hexdigest())
