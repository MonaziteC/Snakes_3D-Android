from pathlib import Path
import runpy,sys,struct
helper=runpy.run_path(sys.argv[1]); a=helper['ARM'](Path(sys.argv[2]).read_bytes()[156:])
g=a.alloc(0xd000)
for state in (5,14,10,6,15,13):
 for key in (0x35,0x37,0xa4,0xa5,0xa7,0xb4):
  for pressed in (0,1):
   a.u.mem_write(g,bytes(0xd000));a.w(g+0xec,state);a.w(g+0x23c,1);a.w(g+0x238,20)
   calls=[]
   a.hooks[0x24afc]=lambda:(calls.append('pause'),a.noop())
   a.run(0x307cc,reg={4:g,5:pressed,6:key},stop=0x30a74)
   assert a.read(g+0xec)==state and a.read(g+0x238)==20
   flags=a.read(g+0xc09c,1)
   assert a.read(g+8,1)==0
   if state==13:
    assert a.read(g+0x23c)==(2 if pressed and key!=0xb4 else 1) and not flags and not calls
   else:
    assert a.read(g+0x23c)==1
    assert bool(flags)==bool(pressed and key in (0x35,0xa4,0xa7)), (state,key,pressed,flags,calls,list(map(hex,a.trace)))
    assert bool(calls)==bool(pressed and key==0xa5)
 print('SIS native key branch state',state,'phase '+('1→2 for briefing keys' if state==13 else 'unchanged; pause available'),'PASS')
