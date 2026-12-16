# Terminal sleeve outline
The common live renderer's odd terminal sleeve submitted its faces and a transverse join, but not its two side ridges. Add only the existing longitudinal ridges when the sleeve actually spans separate rings. The authored taper, audited square sleeve, cross-rib/depth policy, and detached tail are unchanged. SIS 0x3fa1c documents the transverse join; drawing the sides across the separated Android sleeve is a continuity fix, not a claim that SIS adds them at that call.

```sh
mkdir -p /tmp/tail-outline-ab
SNAKES_TAIL_BASE=<unpatched-parent> SNAKES_TAIL_CAPTURE=/tmp/tail-outline-ab python3 verification/tail-outline/check.py
python3 verification/tail-outline/raster.py /tmp/tail-outline-ab
```

On main baseline 75f646a, the Java geometry A/B passes 64 controlled cases across L01, L20, L26 and audited-square L17, with both live and completion materials and both stencil profiles. 24 noncoincident odd sleeves receive only two side strips; existing triangle/rib buffers match after removing the two added strips. Even/overlapping and audited-square controls match exactly. A desktop GLES raster run on the L20 actor restores 43 drawn pixels in each material; a fully occluded control changes zero. The raster uses actor buffers and the project shader; it does not exercise the Android menu, compositor, or handset.
