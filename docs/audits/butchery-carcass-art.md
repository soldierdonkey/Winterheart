# Butchery's cow, pig and sheep carcasses: how they look

What the models and textures of Butchery's three basic farm animal carcasses look like, stage by stage. Written for the [gore art redo](../todo/butchery-articulation-gore-art-redo.md), and as a reference for any later carcass art that should sit beside Butchery's. How carcasses behave is in [carcass-butchering](../features/carcass-butchering.md).

- **Date:** 2026-12-29
- **Source:** the blockstates, models and textures in `mods/butchery-5.3.1-forge-1.20.1.jar`, drawn with a throwaway offline renderer from several angles. **Not looked at in game**, so light, shaders and particles are not covered. No resource pack in `resourcepacks/` was found to override these files.

## Clean room

Butchery is All Rights Reserved, and `winterheart_extra_gore` is [written without its model data](../features/butchery-articulation.md#clean-room). This audit was made by reading that data, so it describes appearance in words and rounded sizes only: no coordinates, texture layouts, colour values or images. Keep it that way when extending it. Use it to match a style or to choose a different one, not to rebuild these models. Whoever makes the new art should work from this page and not open the jar.

## What all three share

### Build

- Plain boxes at vanilla mob scale and resolution (one texel per model pixel), with hard edges and no curved, torn or irregular shapes. Damage and anatomy are painted on or shown by leaving a box out.
- The body is one long block split crosswise into three sections: shoulder, middle and rump. Whole, the joins don't show. The sections are a skin around a hollow rib cage that is always in the model.
- Bones are flat box faces with holes cut in the texture, so the ribs are paper-thin bars and you can see through the cage.
- There are no organs, gut, loose flesh or blood drips in any stage.

### Poses

- **Lying:** flat on its side, back straight, all four legs out to the same side. The lower legs lie on or near the floor and the upper ones slope down onto them. It is longer than a block, and the head and legs overhang its edges.
- **Hanging:** head down, belly to the front. The hind legs rise and lean together so the hooves meet at the hook. The forelegs hang below the chest in front of the body, and the head is at the bottom. There is no rope, hook or wound at the hooves.

| Animal | Lying: length × depth × height, blocks | Hanging height, blocks |
| --- | --- | --- |
| Cow | 1.5 × 1.5 × 0.75 | 2.2 |
| Pig | 1.5 × 1 × 0.6 | 1.8 |
| Sheep | 1.6 × 1.1 × 0.6 | 2 |

### Stages

The `blockstate` numbers are those of the `butchery:drained_<animal>_carcass` blocks. The fresh blocks (`butchery:<animal>_carcass`) have only 0, lying, and 1, hanging.

| Stage | Lying | Hanging | What it looks like |
| --- | --- | --- | --- |
| Whole, fresh | 0 (fresh block) | 1 (fresh block) | The living animal's colours. No wound, no blood |
| Whole, drained | 0 | 1 | Same shape, blood colour washed out of the bare skin. No cut at the throat |
| Head off | 6 | 2 | The head is gone and a small, clean, square stub of neck bone sticks out. The hide runs unbroken across the end of the neck: no red cut face |
| Skinned | 7 | 3 | Same shape, but the hide is swapped for dark red meat with cream fat. Not slimmer than with the hide on |
| Cut 1 | 8 | 4 | Shoulder and both forelegs gone. The front of the rib cage is bare, and a flat, near-black red face closes the remaining meat |
| Cut 2 | 9 | 5 | Middle gone too. Most of the rib cage is bare, with the rump and hind legs still in meat |

A third cut removes the block, so a bare skeleton is never a stage.

### Surfaces

- **Meat:** deep maroon, close to brown-black in places, in blocky mottling of a few near shades. No fibres, muscle outlines, grain or wet highlights.
- **Fat:** cream to tan streaks and branching blotches, several texels wide, with hard edges. They cover a little under a third of the surface and give nearly all the contrast. They read as marbling or camouflage, not as a fat layer following the body.
- **Same painting reused:** the cow's and sheep's meat look nearly identical. The pig's is a slightly brighter, more even red with similar fat shapes.
- **Cut faces and inside:** very dark red, almost black, with faint low-contrast mottling. No bone, fat rim or muscle rings in the cross-section.
- **Bone:** pale, dry and clean, with soft shading. No blood, meat scraps or cartilage, even right after a cut.
- **Hooves:** stay on through every stage until their leg goes.
- **Break particles:** all stages use `minecraft:block/nether_wart_block`, so they are red even for a whole animal.

## Cow

- **Shape:** the largest and bulkiest: a deep, boxy barrel and long, straight legs. The head has two short grey horns and is tipped down. The udder is a thin pink slab with four darker teats, standing out from the belly by the hind legs; it is the only soft part modelled on any of the three. No tail.
- **Hide:** very dark brown with large, irregular light grey patches, a pale blaze down the face, pink inner ears, a white and grey muzzle, open eyes and black hooves with grey soles.
- **Drained:** barely visible. Only the pink parts (udder, ears) turn a dusty pale pink; the hide is unchanged.
- **Skinned:** the strongest change of the three, from dark hide to red and cream. The udder stays, and is back to its fresh bright pink, so it looks stuck on. Hooves stay black.
- **Bone:** warm beige-grey. The ribs are close together, with a solid plate at the neck end and a wide band along the spine.
- **Hanging:** the legs make a tall, narrow A above the body, with the udder in the gap. The forelegs swing out from the chest. In the cut stages the udder hangs below the edge of the remaining meat, in front of bare ribs.

## Pig

- **Shape:** the most compact: a long, low block with short, thick legs and a big square head with a box snout. The tail is only a painted curl on the rump.
- **Hide:** salmon pink, deeper red along the belly with a row of darker teat marks, and paler on the back with faint lengthwise streaks that hint at ribs. The eyes are open, and the feet have dark brown toes.
- **Drained:** the clearest change of the three. The whole skin goes from warm pink to a greyish, dusty mauve-pink, and the red belly dulls. It reads at once as bloodless.
- **Skinned:** redder and more even than the other two, with fat in fewer, larger patches. The toes and the tail curl remain as near-black marks in the meat. No separate hoof colour is left.
- **Bone:** the palest, a light warm grey. The ribs are the boldest: wide, evenly spaced bars with wide gaps, open down the belly, and one narrow spine bar. The shoulder end is a thick, solid plate. Lying, two small stubs show where the forelegs were.
- **Hanging:** the squat hind legs make a short, wide peak, and the forelegs are two blocks in front of the chest. The pig keeps the simplest outline of the three.

## Sheep

- **Shape:** the slimmest body, with legs that look thick and long against it. The head is a plain box without ears or horns in relief. Lying, the legs are at uneven angles with the hooves bunched together, which looks the least stiff of the three. No tail.
- **Hide:** looks shorn. The body is tan skin scattered with single white wool texels. The head and upper legs keep full white wool, the lower legs are bare tan and the hooves dark brown. The face is tan with pink inner ears and nose.
- **Drained:** moderate. The tan skin turns grey-beige; wool, ears and nose are unchanged.
- **Skinned:** the cow's dark maroon and cream, with large fat patches for so small a body. The hooves keep a brown rim around a red sole. A short bright pink bar near the shoulder end of the back looks like a leftover; it goes with cut 1.
- **Bone:** neutral mid grey, clearly darker and colder than the other two, so it looks more like stone than bone. The ribs are thin. The shoulder end is an open frame with holes, a large neck stub and two small foreleg stubs.
- **Hanging:** the hind legs cross near the hooves, and their woolly thighs overhang the narrow body. The forelegs hang straight down, well in front of the chest, so they look detached from it.

## Inconsistencies

- The **cow, lying with its head off** (`blockstate` 6) uses the fresh texture, not the drained one: the udder turns pink again. The hanging one is right.
- The **skinned cow's udder** is fresh pink on a drained animal.
- The three **bone colours** don't match: beige, pale grey, mid grey.
- The **skinned sheep** has the stray pink bar.
- Taking the **head** off shows no wound, though cuts 1 and 2 show a dark face.

## Points for the gore art redo

Observations to help decide; nothing here is decided. "Ours" is `gore.png` in `mod-src/winterheart_extra_gore/`, compared as a flat texture, not on the corpse.

- **Colour:** our flesh is a brighter, more saturated red than Butchery's maroon. Beside a skinned carcass it will look fresher and wetter, which could be right for a corpse and wrong for a drained one.
- **Fat:** ours is a yellow ring on the stump tile only. Butchery's is cream, and spread over all meat.
- **Texture grain:** ours is fine, with many single-texel specks. Butchery's meat is made of larger clusters. Fewer specks and larger shapes would sit closer to it.
- **Bone:** ours is cream with blood flecks, nearest to the cow's in hue but dirtier. It suits a fresh wound better than Butchery's clean bone does.
- **Where Butchery gives no guide:** ragged stumps, organs, gut and an open torso. Its carcasses have none, so those need another reference.
- **Worth keeping from Butchery:** box shapes at vanilla resolution, a strong value step between meat, fat and the near-black inside, and a rib cage that shows as the meat comes off.
- **Worth doing better:** a red cut face at the neck, a cross-section with a fat rim and bone, meat clinging to bone, and fat that follows the body.
