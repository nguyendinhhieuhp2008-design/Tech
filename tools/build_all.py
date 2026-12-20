import sys, os, json
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from weapons import WEAPONS
from armor import armor_items, worn_layer, TIERS
from materials import ITEMS
ROOT = sys.argv[1]
RES = os.path.join(ROOT, 'src/main/resources/assets/futuretech')
ti = os.path.join(RES, 'textures/item'); ta = os.path.join(RES, 'textures/models/armor')
os.makedirs(ti, exist_ok=True); os.makedirs(ta, exist_ok=True)
allitems = {}
allitems.update({k: f() for k, f in ITEMS.items()})
allitems.update({k: f() for k, f in WEAPONS.items()})
allitems.update(armor_items())
for k, im in allitems.items():
    im.save(os.path.join(ti, k + '.png'))
for t in TIERS:
    for layer in (1, 2):
        worn_layer(t, layer).save(os.path.join(ta, f'{t}_layer_{layer}.png'))
# multimeter is drawn upright -> flat model
p = os.path.join(RES, 'models/item/multimeter.json')
json.dump({"parent": "minecraft:item/generated", "textures": {"layer0": "futuretech:item/multimeter"}}, open(p, 'w'), indent=2)
print(len(allitems), 'items written')
