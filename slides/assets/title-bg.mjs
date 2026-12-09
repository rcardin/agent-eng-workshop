// Generates the background of the title slide: small friendly robots at work, manga style,
// on the red of unipd.it. The centre and the left side stay free for the title.
// Usage: node slides/assets/title-bg.mjs
// Output: title-bg.svg

import { writeFileSync } from 'node:fs';
import { dirname, join } from 'node:path';
import { fileURLToPath } from 'node:url';

const out = dirname(fileURLToPath(import.meta.url));

// The page is Unipd red. The robots use white and the light tints of unipd.it.
const C = {
  crust: '#9b0014', mantle: '#75000f', base: '#9b0014', surface0: '#86000f', surface1: '#75000f',
  surface2: '#b94c5a', overlay1: '#a5a5a4', text: '#ffffff', rosewater: '#f2d5cf', pink: '#ddb3b4',
  mauve: '#d4beec', red: '#ff8f8f', peach: '#ffc96b', yellow: '#e9e995', green: '#aed0b0',
  teal: '#d4e3f9', sky: '#d4e3f9', blue: '#ffffff', lavender: '#f8e8ec',
};

const hex = (n) => Math.round(n).toString(16).padStart(2, '0');
const rgb = (c) => [1, 3, 5].map((i) => parseInt(c.slice(i, i + 2), 16));
const mix = (a, b, t) => {
  const [x, y] = [rgb(a), rgb(b)];
  return '#' + x.map((v, i) => hex(v + (y[i] - v) * t)).join('');
};
const r1 = (n) => Math.round(n * 10) / 10;

// Hand position of an arm. The angle is in degrees from "down", positive away from the body.
const hand = (side, angle, len = 24) => {
  const t = (angle * Math.PI) / 180;
  return { x: r1(side * (22 + len * Math.sin(t))), y: r1(-40 + len * Math.cos(t)) };
};

const EYES = {
  open: (c) =>
    [-12, 12].map((x) => `<ellipse cx="${x}" cy="-78" rx="5" ry="7" fill="${c}"/><circle cx="${x + 1.5}" cy="-81" r="1.8" fill="#fff"/>`).join(''),
  happy: (c) =>
    [-12, 12].map((x) => `<path d="M${x - 6},-75 q6,-9 12,0" fill="none" stroke="${c}" stroke-width="3" stroke-linecap="round"/>`).join(''),
  closed: (c) =>
    [-12, 12].map((x) => `<path d="M${x - 6},-78 q6,6 12,0" fill="none" stroke="${c}" stroke-width="3" stroke-linecap="round"/>`).join(''),
  wow: (c) =>
    [-12, 12].map((x) => `<circle cx="${x}" cy="-79" r="7" fill="${c}"/><circle cx="${x + 2}" cy="-82" r="2.4" fill="#fff"/>`).join(''),
};

const MOUTH = {
  smile: (c) => `<path d="M-5,-68 q5,5 10,0" fill="none" stroke="${c}" stroke-width="2.5" stroke-linecap="round"/>`,
  o: (c) => `<ellipse cx="0" cy="-65" rx="2.5" ry="3" fill="${c}"/>`,
  none: () => '',
};

// A robot. The origin is the point between the feet.
// "back" is drawn behind the body, "front" over it. Both receive the two hand positions.
const robot = ({ x, y, s = 1, rot = 0, color, eyes = 'open', mouth = 'smile', l = 15, r = 15, len = 24, legs = true, back, front }) => {
  const fill = mix(color, C.crust, 0.62);
  const st = `stroke="${color}" stroke-width="3" stroke-linejoin="round"`;
  const [lenL, lenR] = [len].flat().concat(len);
  const hl = hand(-1, l, lenL);
  const hr = hand(1, r, lenR);
  const arm = (side, h) =>
    `<line x1="${side * 22}" y1="-40" x2="${h.x}" y2="${h.y}" stroke="${color}" stroke-width="7" stroke-linecap="round"/>` +
    `<circle cx="${h.x}" cy="${h.y}" r="6" fill="${fill}" ${st}/>`;
  return `<g transform="translate(${x},${y}) scale(${s}) rotate(${rot})">
  <ellipse cx="0" cy="2" rx="34" ry="5" fill="${C.mantle}"/>
  ${back ? back(hl, hr) : ''}
  ${legs ? `<rect x="-19" y="-14" width="14" height="14" rx="6" fill="${fill}" ${st}/><rect x="5" y="-14" width="14" height="14" rx="6" fill="${fill}" ${st}/>` : ''}
  <line x1="0" y1="-100" x2="0" y2="-113" stroke="${color}" stroke-width="3"/>
  <circle cx="0" cy="-118" r="5.5" fill="${C.yellow}" stroke="${color}" stroke-width="2"/>
  <rect x="-40" y="-84" width="10" height="18" rx="4" fill="${fill}" ${st}/>
  <rect x="30" y="-84" width="10" height="18" rx="4" fill="${fill}" ${st}/>
  <rect x="-22" y="-50" width="44" height="40" rx="13" fill="${fill}" ${st}/>
  <circle cx="0" cy="-29" r="4.5" fill="${color}" opacity="0.8"/>
  ${arm(-1, hl)}${arm(1, hr)}
  <rect x="-34" y="-100" width="68" height="50" rx="21" fill="${fill}" ${st}/>
  <rect x="-26" y="-93" width="52" height="35" rx="13" fill="${C.crust}"/>
  ${EYES[eyes](color)}${MOUTH[mouth](color)}
  <circle cx="-21" cy="-67" r="3.5" fill="${C.pink}" opacity="0.75"/><circle cx="21" cy="-67" r="3.5" fill="${C.pink}" opacity="0.75"/>
  ${front ? front(hl, hr) : ''}
</g>`;
};

// A sheet of paper with text lines, centred on (x, y).
const sheet = (x, y, rot = 0, w = 26, h = 34) =>
  `<g transform="translate(${x},${y}) rotate(${rot})"><rect x="${-w / 2}" y="${-h / 2}" width="${w}" height="${h}" rx="3" fill="${mix(C.text, C.crust, 0.35)}" stroke="${C.text}" stroke-width="2"/>` +
  [-9, -3, 3, 9].map((d, i) => `<line x1="${-w / 2 + 5}" y1="${d}" x2="${w / 2 - (i % 2 ? 9 : 5)}" y2="${d}" stroke="${C.surface1}" stroke-width="2" stroke-linecap="round"/>`).join('') +
  `</g>`;

// A four point sparkle.
const sparkle = (x, y, s = 1, c = C.yellow, o = 0.8) =>
  `<path transform="translate(${x},${y}) scale(${s})" d="M0,-10 Q1.5,-1.5 10,0 Q1.5,1.5 0,10 Q-1.5,1.5 -10,0 Q-1.5,-1.5 0,-10Z" fill="${c}" opacity="${o}"/>`;

const sfx = (x, y, text, size, c, rot = 0, o = 0.75) =>
  `<text x="${x}" y="${y}" transform="rotate(${rot} ${x} ${y})" font-family="'Hiragino Maru Gothic ProN','Hiragino Sans','Arial Rounded MT Bold',sans-serif" font-weight="700" font-size="${size}" fill="${c}" opacity="${o}">${text}</text>`;

// ---- Scenes -------------------------------------------------------------------------------

// 1. Reads a file with a magnifier.
const reader = robot({
  x: 150, y: 170, color: C.blue, l: 75, r: 100,
  front: (hl, hr) =>
    sheet(hl.x - 10, hl.y - 6, -8, 30, 38) +
    `<line x1="${hr.x}" y1="${hr.y}" x2="${hr.x + 9}" y2="${hr.y - 14}" stroke="${C.peach}" stroke-width="4" stroke-linecap="round"/>` +
    `<circle cx="${hr.x + 14}" cy="${hr.y - 26}" r="13" fill="${C.sky}" fill-opacity="0.25" stroke="${C.peach}" stroke-width="3.5"/>`,
});

// 2. Types on a keyboard that is too large.
const keys = [0, 1, 2].map((row) =>
  Array.from({ length: 9 - row }, (_, i) =>
    `<rect x="${-58 + row * 6 + i * 13}" y="${-27 + row * 9}" width="10" height="6" rx="2" fill="${mix(C.pink, C.crust, 0.3)}"/>`).join('')).join('');
const typist = robot({
  x: 415, y: 150, color: C.pink, eyes: 'happy', l: 35, r: 35,
  front: () =>
    `<rect x="-66" y="-33" width="132" height="38" rx="9" fill="${mix(C.pink, C.crust, 0.75)}" stroke="${C.pink}" stroke-width="3"/>${keys}` +
    `<rect x="-22" y="-6" width="50" height="6" rx="2" fill="${mix(C.pink, C.crust, 0.3)}"/>`,
}) + sfx(490, 62, 'カタ', 26, C.pink, -12) + sfx(520, 92, 'カタ', 20, C.pink, 8, 0.55);

// 3. Runs after a small bug with a net.
const chaser = robot({
  x: 690, y: 160, rot: 10, color: C.teal, eyes: 'happy', l: -30, r: 125,
  back: (hl, hr) =>
    `<line x1="${hr.x}" y1="${hr.y}" x2="${hr.x + 40}" y2="${hr.y - 34}" stroke="${C.yellow}" stroke-width="4" stroke-linecap="round"/>` +
    `<path d="M${hr.x + 28},${hr.y - 42} a17,17 0 1 1 26,16 q-4,22 -22,14 z" fill="${C.text}" fill-opacity="0.12" stroke="${C.text}" stroke-width="2.5" stroke-dasharray="4 3"/>`,
}) +
  `<g stroke="${C.teal}" stroke-width="3" stroke-linecap="round" opacity="0.6"><line x1="612" y1="92" x2="636" y2="92"/><line x1="604" y1="112" x2="634" y2="112"/><line x1="614" y1="132" x2="636" y2="132"/></g>` +
  `<path d="M790,118 q18,-26 40,-10 t34,-24" fill="none" stroke="${C.red}" stroke-width="2.5" stroke-dasharray="3 6" stroke-linecap="round" opacity="0.7"/>` +
  `<g transform="translate(872,74) rotate(-20)"><g stroke="${C.red}" stroke-width="2" stroke-linecap="round"><line x1="-6" y1="-7" x2="-10" y2="-13"/><line x1="6" y1="-7" x2="10" y2="-13"/><line x1="-9" y1="3" x2="-15" y2="7"/><line x1="9" y1="3" x2="15" y2="7"/><line x1="-10" y1="-2" x2="-16" y2="-3"/><line x1="10" y1="-2" x2="16" y2="-3"/></g><ellipse rx="10" ry="8.5" fill="${mix(C.red, C.crust, 0.4)}" stroke="${C.red}" stroke-width="2.5"/><circle cx="-3.5" cy="-1" r="1.8" fill="${C.crust}"/><circle cx="3.5" cy="-1" r="1.8" fill="${C.crust}"/></g>`;

// 4. Shows a green test, with pride.
const tester = robot({
  x: 1040, y: 205, color: C.green, eyes: 'happy', l: 160, r: 160, len: 76,
  back: () =>
    `<rect x="-56" y="-178" width="112" height="60" rx="10" fill="${mix(C.green, C.crust, 0.75)}" stroke="${C.green}" stroke-width="3"/>` +
    `<path d="M-18,-149 l12,13 l24,-26" fill="none" stroke="${C.green}" stroke-width="8" stroke-linecap="round" stroke-linejoin="round"/>`,
}) + sparkle(1108, 40, 1.3) + sparkle(972, 62, 0.8) + sparkle(1128, 96, 0.6);

// 5. Sleeps until its turn comes.
const sleeper = robot({
  x: 1185, y: 400, rot: -8, color: C.lavender, eyes: 'closed', mouth: 'none', l: 10, r: 10, legs: false,
}) + sfx(1212, 262, 'z', 22, C.lavender, 0, 0.6) + sfx(1228, 240, 'z', 28, C.lavender, 0, 0.7) + sfx(1248, 212, 'Z', 36, C.lavender, 0, 0.8);

// 6. Two robots carry a ticket together.
const ticket =
  `<g transform="translate(234,532) rotate(-2)"><rect x="-112" y="-24" width="224" height="48" rx="9" fill="${mix(C.yellow, C.crust, 0.7)}" stroke="${C.yellow}" stroke-width="3"/>` +
  `<circle cx="-86" cy="0" r="9" fill="none" stroke="${C.yellow}" stroke-width="3"/>` +
  `<line x1="-62" y1="-8" x2="86" y2="-8" stroke="${C.yellow}" stroke-width="4" stroke-linecap="round"/><line x1="-62" y1="8" x2="30" y2="8" stroke="${C.yellow}" stroke-width="4" stroke-linecap="round" opacity="0.6"/></g>`;
const carriers =
  robot({ x: 180, y: 668, s: 0.95, color: C.peach, l: 160, r: 160, len: 76 }) +
  robot({ x: 288, y: 662, s: 0.95, color: C.sky, eyes: 'happy', l: 160, r: 160, len: 76 }) +
  ticket;

// 7. Drops its papers, and a friend helps. Agents make mistakes, and that is fine.
const dropper = robot({
  x: 520, y: 665, color: C.mauve, eyes: 'wow', mouth: 'o', l: 95, r: 95,
  front: () => `<path d="M40,-108 q7,11 0,15 q-7,-4 0,-15z" fill="${C.sky}" opacity="0.85"/>`,
}) + sheet(455, 560, -25) + sheet(578, 548, 18) + sheet(600, 648, 70) + sheet(448, 652, -75);
const helper = robot({
  x: 690, y: 668, color: C.yellow, eyes: 'happy', l: 80, r: 20,
  front: (hl) => sheet(hl.x - 14, hl.y - 4, -12),
});

// 8. Raises its hand to ask the person a question.
const asker = robot({ x: 905, y: 668, color: C.teal, l: 20, r: 150, len: [24, 70] }) +
  `<g transform="translate(962,512)"><path d="M-30,-26 h60 a12,12 0 0 1 12,12 v24 a12,12 0 0 1 -12,12 h-34 l-16,16 l2,-16 h-12 a12,12 0 0 1 -12,-12 v-24 a12,12 0 0 1 12,-12z" fill="${C.mantle}" stroke="${C.text}" stroke-width="2.5" stroke-linejoin="round"/>` +
  `<text x="0" y="10" text-anchor="middle" font-family="'Arial Rounded MT Bold','Helvetica Neue',sans-serif" font-weight="700" font-size="34" fill="${C.teal}">?</text></g>`;

// 9. The person: the lecturer, calm, with a mug, in control.
// Shaved head, black glasses, short grey beard, black T-shirt.
const skin = '#f1c8b9';
const shirt = '#1d1d1d';
const beard = mix(C.overlay1, skin, 0.15);
const person = `<g transform="translate(1130,720)">
  <path d="M-88,6 q0,-92 62,-100 h52 q62,8 62,100z" fill="${shirt}" stroke="${C.overlay1}" stroke-width="3" stroke-linejoin="round"/>
  <path d="M-24,-95 q24,26 48,0z" fill="${skin}" stroke="${C.overlay1}" stroke-width="3" stroke-linejoin="round"/>
  <circle cx="-50" cy="-138" r="9" fill="${skin}" stroke="${C.surface0}" stroke-width="3"/><circle cx="50" cy="-138" r="9" fill="${skin}" stroke="${C.surface0}" stroke-width="3"/>
  <circle cx="0" cy="-142" r="50" fill="${skin}"/>
  <path d="M-47,-126 Q-32,-119 -18,-124 Q0,-130 18,-124 Q32,-119 47,-126 A50,50 0 0 1 -47,-126Z" fill="${beard}"/>
  <circle cx="0" cy="-142" r="50" fill="none" stroke="${C.surface0}" stroke-width="3"/>
  <path d="M-26,-180 q12,-9 28,-9" fill="none" stroke="#fff" stroke-width="4" stroke-linecap="round" opacity="0.35"/>
  <path d="M-33,-158 q11,-6 22,-1" fill="none" stroke="${C.surface1}" stroke-width="3.5" stroke-linecap="round"/><path d="M11,-159 q11,-5 22,1" fill="none" stroke="${C.surface1}" stroke-width="3.5" stroke-linecap="round"/>
  <circle cx="-22" cy="-140" r="3.6" fill="${C.crust}"/><circle cx="22" cy="-140" r="3.6" fill="${C.crust}"/>
  <g fill="#fff" fill-opacity="0.14" stroke="${C.crust}" stroke-width="4.5" stroke-linejoin="round" stroke-linecap="round">
    <rect x="-38" y="-151" width="31" height="21" rx="5"/><rect x="7" y="-151" width="31" height="21" rx="5"/>
    <path d="M-7,-143 q7,-4 14,0" fill="none"/><line x1="-38" y1="-145" x2="-50" y2="-148"/><line x1="38" y1="-145" x2="50" y2="-148"/>
  </g>
  <path d="M-10,-112 q10,8 21,-2" fill="none" stroke="${C.crust}" stroke-width="3" stroke-linecap="round"/>
  <g transform="translate(-62,-52)">
    <path d="M-6,-34 q-8,-10 0,-20 q8,-10 0,-20" fill="none" stroke="${C.text}" stroke-width="2.5" stroke-linecap="round" opacity="0.5"/>
    <path d="M10,-36 q-8,-10 0,-20 q6,-8 2,-14" fill="none" stroke="${C.text}" stroke-width="2.5" stroke-linecap="round" opacity="0.5"/>
    <path d="M20,-18 h10 a9,9 0 0 1 0,22 h-10" fill="none" stroke="${C.peach}" stroke-width="5"/>
    <rect x="-20" y="-26" width="42" height="40" rx="7" fill="${mix(C.peach, C.crust, 0.35)}" stroke="${C.peach}" stroke-width="3"/>
    <circle cx="1" cy="18" r="13" fill="${skin}" stroke="${C.surface0}" stroke-width="3"/>
  </g>
</g>`;

// ---- Background ---------------------------------------------------------------------------

const decor =
  sparkle(300, 52, 0.9, C.yellow, 0.5) + sparkle(578, 196, 0.6, C.pink, 0.5) + sparkle(815, 190, 0.7, C.sky, 0.45) +
  sparkle(1216, 150, 0.8, C.mauve, 0.5) + sparkle(392, 560, 0.7, C.sky, 0.45) + sparkle(800, 560, 0.8, C.yellow, 0.5) +
  sparkle(1040, 470, 0.6, C.pink, 0.5) + sparkle(64, 300, 0.6, C.lavender, 0.35) + sparkle(1100, 300, 0.5, C.yellow, 0.4);

const svg = `<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 1280 720" width="1280" height="720">
<defs>
  <pattern id="tone" width="12" height="12" patternUnits="userSpaceOnUse" patternTransform="rotate(45)"><circle cx="6" cy="6" r="2.4" fill="${C.surface0}"/></pattern>
  <radialGradient id="fadeA" cx="1" cy="0" r="0.75"><stop offset="0" stop-color="#fff"/><stop offset="1" stop-color="#000"/></radialGradient>
  <radialGradient id="fadeB" cx="0" cy="1" r="0.7"><stop offset="0" stop-color="#fff"/><stop offset="1" stop-color="#000"/></radialGradient>
  <mask id="mA"><rect width="1280" height="720" fill="url(#fadeA)"/></mask>
  <mask id="mB"><rect width="1280" height="720" fill="url(#fadeB)"/></mask>
</defs>
<rect width="1280" height="720" fill="${C.crust}"/>
<rect width="1280" height="720" fill="url(#tone)" mask="url(#mA)" opacity="0.8"/>
<rect width="1280" height="720" fill="url(#tone)" mask="url(#mB)" opacity="0.8"/>
${decor}
<g opacity="0.92">
${reader}
${typist}
${chaser}
${tester}
${sleeper}
${carriers}
${dropper}
${helper}
${asker}
${person}
</g>
</svg>
`;

writeFileSync(join(out, 'title-bg.svg'), svg);
console.log('written title-bg.svg');
