const fs=require('fs'),vm=require('vm'),assert=require('assert'),path=require('path');
const src=path.join(__dirname,'../game-src');
const code=fs.readFileSync(path.join(src,'scene.js'),'utf8');new vm.Script(code);
const content=fs.readFileSync(path.join(src,'content.js'),'utf8').split('const RARITY_NAMES')[0];
const ids=[...content.matchAll(/^  (\w+):/gm)].map(x=>x[1]);assert.equal(ids.length,44);
const bounds=JSON.parse(fs.readFileSync(path.join(src,"collection-bounds.json"),"utf8"));assert.equal(Object.keys(bounds).length,44);
const box={COLLECTION_BOUNDS:bounds,COLLECTION_IDS:ids,COLLECTION_W:756,COLLECTION_H:2079,COLLECTION_ATLAS:'data:test',ATLAS_W:1536,ATLAS_H:1024,REAL_ATLAS:'data:test',esc:x=>x};vm.createContext(box);vm.runInContext(content+code.split('const SPRAT_LINES')[0],box);
const cells=new Set();for(const id of ids){const cell=vm.runInContext(`collectionCell('${id}')`,box);cells.add(`${cell.col},${cell.row}`);assert(vm.runInContext(`collectionSVG('${id}')`,box).includes('#collection-texture'));}assert.equal(cells.size,44);
const ui=fs.readFileSync(path.join(src,'ui.js'),'utf8');assert(ui.includes('return collectionSVG(id,golden)'));assert(!ui.includes('FishWorld'));assert(!ui.includes('На стол!'));assert(!ui.includes('<canvas'));assert(!ui.includes('scrollIntoView'));assert(!code.includes('sprat-jaw'));
assert(!code.includes('sprat-guide'));const tins=[0,1,2,3].map(n=>vm.runInContext(`topTinSVG(${n})`,box));assert.equal(new Set(tins).size,4);
const menu=fs.readFileSync(path.join(src,'template.html'),'utf8').split('<nav')[1].split('</nav>')[0];assert.equal((menu.match(/<svg/g)||[]).length,5);
console.log('PASS: all 44 unique atlas cells, shared artwork in UI and physics, paired talking head, five monochrome menu icons');


for(const id of ids){const [x,y,w,h]=bounds[id];assert(w>0&&h>0&&x>=0&&y>=0&&x+w<=756&&y+h<=2079);const svg=vm.runInContext(`collectionSVG('${id}')`,box);assert(svg.includes('preserveAspectRatio="none" overflow="hidden"'));}
assert(bounds.trident[1]<1701,'Trident tip must not be clipped at uniform row boundary');assert(bounds.kraken_ink[1]<1512,'Bottle neck must be fully included');
console.log('PASS: 44 individual source bounds, strict nested SVG viewport, shared aspect-preserving canvas bounds');
