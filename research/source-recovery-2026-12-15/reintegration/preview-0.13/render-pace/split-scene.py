"""Regroup pure Scene recovery's actual blocks, preserving exact side effects."""
from pathlib import Path
from collections import defaultdict
import re,sys
raw=Path(sys.argv[1]).read_text()
shift=int(sys.argv[2])
opt=sys.argv[3] if len(sys.argv)>3 else 'thread'
counts=[]
for name in ('snake','render'):
 group_matches=list(re.finditer(r'^    private int sceneDex'+name+r'\d+\(SceneDexRegs state,int pc2\) \{\n.*?^    \}\n', raw, re.M|re.S))
 assert len(group_matches)==(3 if name=='snake' else 6),len(group_matches)
 blocks={}
 for match in group_matches:
  for block,pc in re.findall(r'(^            case (\d+): \{\n.*?^            \}\n)',match.group(),re.M|re.S):
   assert int(pc) not in blocks
   blocks[int(pc)]=block
 assert len(blocks)>100,(name,len(blocks))
 start,end=group_matches[0].start(),group_matches[-1].end()
 loop_start=raw.rindex('        while(pc2>=0) {\n',0,start)
 dispatch=['        while (pc2 >= 0) {','            switch (pc2 >>> '+str(shift)+') {']
 ranges=defaultdict(list)
 for pc,block in sorted(blocks.items()): ranges[pc>>shift].append((pc,block))
 stem='sceneDex'+name+'_'
 methods=[]; nthread=0
 for hi,rows in sorted(ranges.items()):
  meth=stem+str(hi)
  dispatch.append(f'            case {hi}: pc2 = {meth}(state,pc2); break;')
  cond=f'pc2 >= {hi<<shift} && pc2 < {(hi+1)<<shift}'
  protected=name=='render' and (hi<<shift)<8116 and ((hi+1)<<shift)>7408
  parts=[]
  for idx,(pc,block) in enumerate(rows):
   nx=rows[idx+1][0] if idx+1<len(rows) else -9999
   if opt=='thread' and not protected:
    regex=r'^(                )pc2=(\d+); continue;\n(?=            \}\n\Z)'
    match=re.search(regex,block,re.M)
    if match and int(match[2])==nx:
       block=block[:match.start()]+match[1]+'// Direct fall-through to '+str(nx)+'\n'+block[match.end():]
       nthread+=1
    else:
       regex=r'^(                )pc2=(.*?)\?(\d+):(\d+); continue;\n(?=            \}\n\Z)'
       match=re.search(regex,block,re.M)
       if match and nx in (int(match[3]),int(match[4])) and match[3]!=match[4]:
        taken,other=(('!('+match[2]+')',match[4]) if int(match[3])==nx else (match[2],match[3]))
        block=block[:match.start()]+match[1]+'if ('+taken+') { pc2 = '+other+'; continue; }\n'+block[match.end():]
        nthread+=1
   parts.append(block)
  method=f'''    private int {meth}(SceneDexRegs state,int pc2) {{
        long[] n=state.n; Object[] o=state.o; long retN=state.retN; Object retO=state.retO; Throwable pending=state.pending;
        try {{
        while ({cond}) {{
'''
  if protected: method+='            try {\n'
  method+='            switch(pc2) {\n'+''.join(parts)
  method+='            default: throw new AssertionError("bad accepted Scene PC "+pc2);\n            }\n'
  if protected: method+='''            } catch (Throwable caught) {
                if(pc2>=7408 && pc2<8116) {pending=caught;pc2=8152;continue;}
                throw sceneRethrow(caught);
            }
'''
  method+='''        }
        return pc2;
        } finally {state.retN=retN; state.retO=retO; state.pending=pending;}
    }
'''
  methods.append(method)
 dispatch+=['            default: throw new AssertionError("bad accepted Scene PC "+pc2);','            }','        }','    }','']
 raw=raw[:loop_start]+'\n'.join(dispatch)+''.join(methods)+raw[end:]
 counts.append((name,len(blocks),len(methods),nthread))
print(counts,file=sys.stderr)
print(raw,end='')
