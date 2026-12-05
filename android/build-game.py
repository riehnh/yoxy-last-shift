from pathlib import Path
import base64, struct, json, re
root=Path(__file__).resolve().parent
src=root/'game-src'
s=(src/'template.html').read_text(encoding='utf-8')
constants=[]
for prefix,name in [('REAL','real-atlas-v1.png'),('COLLECTION','collection-v1.png')]:
 data=(src/name).read_bytes()
 w,h=struct.unpack('>II',data[16:24])
 constants.append(f"const {prefix}_ATLAS='data:image/png;base64,{base64.b64encode(data).decode()}';const {prefix}_W={w},{prefix}_H={h};")
constants.append('const ATLAS_W=REAL_W,ATLAS_H=REAL_H;')
ids=re.findall(r'^  (\w+):', (src/'content.js').read_text(encoding='utf-8').split('const RARITY_NAMES')[0],re.M)
constants.append('const COLLECTION_IDS='+json.dumps(ids)+';')
constants.append('const COLLECTION_BOUNDS='+(src/'collection-bounds.json').read_text(encoding='utf-8')+';')
constants.append('installSpriteDefs();')
s=s.replace('/*CONTENT*/','\n'.join(constants)+'\n/*CONTENT*/')
s=s.replace('/*UI*/',(src/'scene.js').read_text(encoding='utf-8')+'\n/*UI*/')
for marker,name in [('CONTENT','content.js'),('ENGINE','engine.js'),('UI','ui.js')]:
 s=s.replace('/*'+marker+'*/',(src/name).read_text(encoding='utf-8'))

import base64
css=(src/'scene.css').read_text(encoding='utf-8')
for key,name in [('TABLE','table-v1.png')]:
 css=css.replace('/*'+key+'*/','data:image/png;base64,'+base64.b64encode((src/name).read_bytes()).decode())
s=s.replace('</style>',css+'\n</style>')
(root/'assets/game').mkdir(parents=True,exist_ok=True)
(root/'assets/game/index.html').write_text(s,encoding='utf-8',newline='\n')
print('Built standalone offline game')
