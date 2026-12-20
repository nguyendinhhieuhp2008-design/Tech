import sys
from PIL import Image
def sheet(imgs, names, out, cols=8, scale=8, bg=(34,38,52,255)):
    n=len(imgs); rows=(n+cols-1)//cols; cell=32*scale+8
    sh=Image.new('RGBA',(cols*cell,rows*cell),bg)
    for i,im in enumerate(imgs):
        big=im.resize((32*scale,32*scale),Image.NEAREST)
        sh.paste(big,((i%cols)*cell+4,(i//cols)*cell+4),big)
    sh.save(out)
