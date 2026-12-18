import sys
from PIL import Image
d=sys.argv[1]; ims=[Image.open(f'{d}/{k}.png') for k in 'ab']
ims=[im.resize((640,int(im.height*640/im.width))) for im in ims]
w=Image.new('RGB',(1280,max(i.height for i in ims))); w.paste(ims[0],(0,0)); w.paste(ims[1],(640,0)); w.save(f'{d}/ab.png')
