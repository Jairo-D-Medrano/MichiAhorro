# Gatito carey de la familia Michi, abrazando una moneda (ícono de MichiAhorro)
CAT=r'''
<defs>
 <clipPath id="hc"><path d="M118 176 L136 66 Q140 52 152 60 L226 112 Q256 102 286 112 L360 60 Q372 52 376 66 L394 176 Q410 214 398 252 Q372 338 256 340 Q140 338 114 252 Q102 214 118 176Z"/></clipPath>
</defs>
<!-- head base + tortie patches -->
<g clip-path="url(#hc)">
 <rect x="80" y="40" width="352" height="320" fill="#E9893A"/>
 <path d="M256 40 L440 40 L440 360 L262 360 Q246 300 270 250 Q290 200 262 150 Q244 110 256 40Z" fill="#2E2626"/>
 <path d="M80 40 L196 40 Q186 92 150 104 Q112 114 80 100Z" fill="#2E2626"/>
 <ellipse cx="150" cy="300" rx="52" ry="34" fill="#2E2626"/>
 <ellipse cx="350" cy="150" rx="34" ry="22" fill="#E9893A"/>
 <ellipse cx="392" cy="270" rx="26" ry="40" fill="#B4602A"/>
 <ellipse cx="196" cy="160" rx="26" ry="16" fill="#F4B26B"/>
 <path d="M246 112 Q256 170 250 238 L262 238 Q258 170 266 112Z" fill="#F4C58E" opacity=".9"/>
</g>
<!-- inner ears -->
<path d="M146 82 L150 150 L204 118Z" fill="#F7A6B2"/>
<path d="M366 82 L362 150 L308 118Z" fill="#F7A6B2" opacity=".85"/>
<!-- eyes -->
<g>
 <ellipse cx="196" cy="222" rx="31" ry="35" fill="#FFC93C"/>
 <ellipse cx="196" cy="226" rx="21" ry="29" fill="#1E1718"/>
 <circle cx="186" cy="211" r="9" fill="#fff"/><circle cx="206" cy="238" r="4.5" fill="#fff"/>
 <ellipse cx="316" cy="222" rx="31" ry="35" fill="#FFC93C"/>
 <ellipse cx="316" cy="226" rx="21" ry="29" fill="#1E1718"/>
 <circle cx="306" cy="211" r="9" fill="#fff"/><circle cx="326" cy="238" r="4.5" fill="#fff"/>
</g>
<!-- blush -->
<ellipse cx="150" cy="270" rx="24" ry="13" fill="#FF8FA3" opacity=".75"/>
<ellipse cx="362" cy="270" rx="24" ry="13" fill="#FF8FA3" opacity=".75"/>
<!-- muzzle, nose, mouth -->
<ellipse cx="256" cy="276" rx="40" ry="26" fill="#FFF0DE"/>
<path d="M246 262 Q256 256 266 262 Q262 272 256 274 Q250 272 246 262Z" fill="#F0788C"/>
<path d="M236 280 Q246 292 256 280 Q266 292 276 280" fill="none" stroke="#3B2A28" stroke-width="5" stroke-linecap="round" stroke-linejoin="round"/>
<!-- whiskers -->
<g stroke="#3B2A28" stroke-width="4" stroke-linecap="round" opacity=".55"><path d="M106 252 L68 244M106 268 L66 272"/><path d="M406 252 L444 244M406 268 L446 272" stroke="#F4C58E" opacity="1"/></g>
<!-- moneda con huellita -->
<g>
 <circle cx="256" cy="400" r="86" fill="#F4B928"/>
 <circle cx="256" cy="400" r="86" fill="none" stroke="#D98E0B" stroke-width="8"/>
 <circle cx="256" cy="400" r="64" fill="none" stroke="#E09A12" stroke-width="9"/>
 <g fill="#E09A12"><ellipse cx="256" cy="416" rx="22" ry="18"/><circle cx="226" cy="388" r="9.5"/><circle cx="246" cy="375" r="9.5"/><circle cx="266" cy="375" r="9.5"/><circle cx="286" cy="388" r="9.5"/></g>
 <path d="M204 362 Q224 342 250 338" stroke="#FFF3C4" stroke-width="10" stroke-linecap="round" fill="none" opacity=".8"/>
</g>
<!-- patitas abrazando la moneda -->
<ellipse cx="176" cy="342" rx="36" ry="25" fill="#E9893A"/>
<path d="M164 336v12M180 334v14" stroke="#B4602A" stroke-width="4" stroke-linecap="round"/>
<ellipse cx="336" cy="342" rx="36" ry="25" fill="#2E2626"/>
<path d="M324 336v12M340 334v14" stroke="#5a4a48" stroke-width="4" stroke-linecap="round"/>
'''
def svg(size,bg=True,rx=112,scale=1.0,bgc='#FFE3D4'):
    off=256*(1-scale)
    b=f'<rect width="512" height="512" rx="{rx}" fill="{bgc}"/>' if bg else ''
    return f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 512 512" width="{size}" height="{size}">{b}<g transform="translate({off} {off+8*scale}) scale({scale})">{CAT}</g></svg>'
