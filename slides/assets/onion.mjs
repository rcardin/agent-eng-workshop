// Generates the onion figure in the colours of unipd.it, for a white slide.
// Usage: node slides/assets/onion.mjs
// Output: onion.svg (all rings tinted), onion-<id>.svg (one ring highlighted) and
// onion-<id>-mini.svg (one ring highlighted, no labels, for small sizes).

import { writeFileSync } from 'node:fs';
import { dirname, join } from 'node:path';
import { fileURLToPath } from 'node:url';

const out = dirname(fileURLToPath(import.meta.url));

const BASE = '#ffffff';
// Text on a highlighted ring.
const CRUST = '#ffffff';

// Outer to inner.
const rings = [
  { id: 'lifecycle', label: 'AI NATIVE LIFECYCLE', r: 340, color: '#2e7d32' },
  { id: 'factory', label: 'SOFTWARE FACTORY', r: 290, color: '#23547a' },
  { id: 'loop', label: 'LOOP', r: 240, color: '#00796b' },
  { id: 'harness', label: 'HARNESS', r: 190, color: '#6b126f' },
  { id: 'context', label: 'CONTEXT', r: 140, color: '#b94c5a' },
  { id: 'prompt', label: 'PROMPT', r: 90, color: '#b5540f' },
  { id: 'llm', label: 'LLM', r: 42, color: '#9b0014' },
];

const hex = (n) => Math.round(n).toString(16).padStart(2, '0');
const rgb = (c) => [1, 3, 5].map((i) => parseInt(c.slice(i, i + 2), 16));
const mix = (a, b, t) => {
  const [x, y] = [rgb(a), rgb(b)];
  return '#' + x.map((v, i) => hex(v + (y[i] - v) * t)).join('');
};

function svg(active, mini = false) {
  const size = 720;
  const c = size / 2;
  const title = active
    ? `Onion model with the ${active} layer highlighted`
    : 'Onion model of agentic software engineering';
  const desc =
    'Concentric layers, from the centre to the outside: LLM, prompt engineering, ' +
    'context engineering, harness engineering, loop engineering, software factory, AI native lifecycle.';
  const parts = rings.map((ring) => {
    const on = active === ring.id;
    const dim = active && !on;
    const fill = on ? ring.color : mix(BASE, ring.color, dim ? 0.06 : 0.22);
    const stroke = dim ? mix(BASE, ring.color, 0.6) : ring.color;
    const ink = on ? CRUST : dim ? mix(BASE, ring.color, 0.85) : ring.color;
    const y = ring.id === 'llm' ? c + 6 : c - ring.r + 31;
    const circle = `  <circle cx="${c}" cy="${c}" r="${ring.r}" fill="${fill}" stroke="${stroke}" stroke-width="${mini ? 4 : 2}"/>`;
    if (mini) return circle;
    return (
      circle + '\n' +
      `  <text x="${c}" y="${y}" text-anchor="middle" fill="${ink}" font-size="${ring.id === 'llm' || on ? 20 : 16}" ` +
      `font-weight="700" letter-spacing="1.5">${ring.label}</text>`
    );
  });
  return (
    `<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 ${size} ${size}" role="img" ` +
    `aria-labelledby="t d" font-family="Inter, Helvetica Neue, Helvetica, Arial, sans-serif">\n` +
    `  <title id="t">${title}</title>\n  <desc id="d">${desc}</desc>\n` +
    parts.join('\n') +
    `\n</svg>\n`
  );
}

writeFileSync(join(out, 'onion.svg'), svg(null));
for (const ring of rings) {
  writeFileSync(join(out, `onion-${ring.id}.svg`), svg(ring.id));
  writeFileSync(join(out, `onion-${ring.id}-mini.svg`), svg(ring.id, true));
}
console.log(`Wrote ${rings.length * 2 + 1} files to ${out}`);
