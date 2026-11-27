#!/bin/sh
# Regenerates the launcher PNG fallback (API 24-25) and the 512 px Play icon from store-assets/icon.svg.
cd "$(dirname "$0")/../.." || exit 1
T=$(mktemp -d)
for pair in mdpi:48 hdpi:72 xhdpi:96 xxhdpi:144 xxxhdpi:192; do
  d=${pair%%:*}; s=${pair##*:}
  mkdir -p app/src/main/res/mipmap-$d
  for kind in square round; do
    r=22; [ $kind = round ] && r=50
    printf '<body style="margin:0;background:transparent"><div style="width:%spx;height:%spx;border-radius:%s%%;overflow:hidden"><img src="%s/store-assets/icon.svg" width=%s height=%s style="display:block"></div></body>' $s $s $r "$PWD" $s $s > $T/i.html
    out=app/src/main/res/mipmap-$d/ic_launcher.png; [ $kind = round ] && out=app/src/main/res/mipmap-$d/ic_launcher_round.png
    sh tools/store-art/render.sh $T/i.html $out $s $s
  done
done
printf '<body style="margin:0"><img src="%s/store-assets/icon.svg" width=512 height=512 style="display:block"></body>' "$PWD" > $T/p.html
sh tools/store-art/render.sh $T/p.html store-assets/icon-512.png 512 512
