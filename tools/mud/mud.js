// Generates the pig mud overlays in src/main/resources/assets/babyneeds/textures/entity/pig_mud/.
// Made with the Codixel skill (https://github.com/mankidev/codixel), core/pixel.js.
// Usage: node mud.js <codixel>/core/pixel.js <dir> [<out dir>]
//   <dir>/pig holds assets/minecraft/textures/entity/pig/*.png unzipped from the client jar of the
//   Minecraft version to build for;
//   writes <dir>/mud_preview.png, and the six overlays to <out dir> when given.
//
// One overlay per vanilla texture: each pig model lays out its UV differently. The boxes below
// are copied from PigModel, ColdPigModel and BabyPigModel (26.3), so every texel knows how high
// on the pig it sits: mud gathers on the legs, the belly and the snout, and only splashes the back.
const P = require(process.argv[2]);
const S = process.argv[3];
const out = process.argv[4];
const d = S + "/pig/assets/minecraft/textures/entity/pig/";

// [texU, texV, x, y, z, w, h, d, offX, offY, offZ, rotX, snout]
const ADULT = [
  [0, 0, -4, -4, -8, 8, 8, 8, 0, 12, -6, 0, 0],          // head
  [16, 16, -2, 0, -9, 4, 3, 1, 0, 12, -6, 0, 1],          // snout
  [28, 8, -5, -10, -7, 10, 16, 8, 0, 11, 2, Math.PI / 2, 0], // body
  [0, 16, -2, 0, -2, 4, 6, 4, 3, 18, 7, 0, 0],            // legs share one UV
];
const COLD = [...ADULT, [28, 32, -5, -10, -7, 10, 16, 8, 0, 11, 2, Math.PI / 2, 0]]; // fur shell
const BABY = [
  [0, 0, -3.5, -3, -4.5, 7, 6, 9, 0, 19, 0.5, 0, 0],      // body
  [0, 15, -3.5, -5, -5, 7, 6, 6, 0, 19, -2, 0, 0],        // head
  [6, 27, -1.5, -1.975, -6, 3, 2, 1, 0, 19, -2, 0, 1],    // snout
  [0, 0, -1, 0, -1, 2, 2, 2, 2.5, 22, -3, 0, 0],          // legs, each its own UV
  [23, 0, -1, 0, -1, 2, 2, 2, -2.5, 22, -3, 0, 0],
  [0, 4, -1, 0, -1, 2, 2, 2, 2.5, 22, 4, 0, 0],
  [23, 4, -1, 0, -1, 2, 2, 2, -2.5, 22, 4, 0, 0],
];

/** Per texel: model-space height (y grows down, 24 is the ground), face id, snout flag. */
function geometry(boxes, W, H) {
  const g = new Array(W * H).fill(null);
  boxes.forEach((b, bi) => {
    const [tu, tv, x, y, z, w, h, dd, ox, oy, oz, rx, snout] = b;
    const X0 = x, X1 = x + w, Y0 = y, Y1 = y + h, Z0 = z, Z1 = z + dd;
    const V = (a, b2, c) => [a, b2, c];
    const t0 = V(X0, Y0, Z0), t1 = V(X1, Y0, Z0), t2 = V(X1, Y1, Z0), t3 = V(X0, Y1, Z0);
    const l0 = V(X0, Y0, Z1), l1 = V(X1, Y0, Z1), l2 = V(X1, Y1, Z1), l3 = V(X0, Y1, Z1);
    const u0 = tu, u1 = tu + dd, u2 = tu + dd + w, u22 = tu + dd + w + w, u3 = tu + dd + w + dd, u4 = u3 + w;
    const v0 = tv, v1 = tv + dd, v2 = tv + dd + h;
    // Same faces and UV corners as ModelPart.Cube.
    const faces = [
      [[l1, l0, t0, t1], u1, v0, u2, v1], [[t2, t3, l3, l2], u2, v1, u22, v0],
      [[t0, l0, l3, t3], u0, v1, u1, v2], [[t1, t0, t3, t2], u1, v1, u2, v2],
      [[l1, t1, t2, l2], u2, v1, u3, v2], [[l0, l1, l2, l3], u3, v1, u4, v2],
    ];
    const c = Math.cos(rx), s = Math.sin(rx);
    faces.forEach(([vs, a0, b0, a1, b1], fi) => {
      for (let py = Math.floor(Math.min(b0, b1)); py < Math.max(b0, b1); py++)
        for (let px = Math.floor(Math.min(a0, a1)); px < Math.max(a0, a1); px++) {
          if (px < 0 || py < 0 || px >= W || py >= H) continue;
          const a = (px + 0.5 - a0) / (a1 - a0), bb = (py + 0.5 - b0) / (b1 - b0);
          const lerp = (p, q, t) => p.map((e, i) => e + (q[i] - e) * t);
          // vs[1] sits at (a0,b0), vs[0] at (a1,b0), vs[2] at (a0,b1), vs[3] at (a1,b1).
          const p = lerp(lerp(vs[1], vs[0], a), lerp(vs[2], vs[3], a), bb);
          const wy = oy + p[1] * c - p[2] * s, wz = oz + p[1] * s + p[2] * c;
          g[py * W + px] = { y: wy, z: wz, face: bi * 6 + fi, snout };
        }
    });
  });
  return g;
}

// Wet mud: dark, fairly saturated brown. Step 4 is the wet shine.
const ramp = P.hueRamp(5, { hue: 24, sat: 0.5, shift: 10, light: [0.11, 0.5] });
const COVER = 0.5;
const items = [], mud = {};
// Every pig texture the version ships: pig.png before 1.21.5, one per variant after (named
// temperate_pig.png in 1.21.5, pig_temperate.png later), and one per
// variant for piglets from 26.1. The saddle is not a skin.
const names = require("fs").readdirSync(d).filter(f => /^([a-z]+_)*pig(_[a-z]+)*\.png$/.test(f) && !f.includes("saddle"))
  .map(f => f.slice(0, -4));
for (const n of names) {
  const baby = n.endsWith("_baby"), v = n.includes("cold") ? "cold" : "other";
  const src = P.load(d + n + ".png"), W = src.w, H = src.h;
  const geo = geometry(baby ? BABY : v === "cold" ? COLD : ADULT, W, H);
  const ys = geo.filter(Boolean).map(e => e.y), top = Math.min(...ys), ground = Math.max(...ys);
  const F = W === 64 ? 0.22 : 0.3;
  const score = new Float32Array(W * H).fill(-9);
  const cells = [];
  for (let py = 0; py < H; py++) for (let px = 0; px < W; px++) {
    const i = py * W + px, e = geo[i], col = src.get(px, py);
    if (!e || ((col >>> 24) & 255) < 10) continue;
    const l = ((col & 255) + ((col >> 8) & 255) + ((col >> 16) & 255)) / 3;
    if (l < 35 || l > 235) continue;                        // eyes stay clean
    const low = (e.y - top) / (ground - top);               // 0 top of the back, 1 hooves
    score[i] = 0.95 * P.fbm(px * F, py * F, 3, 7) + 0.75 * low * low + (e.snout ? 0.45 : 0)
      + 0.15 * (P.noise(px * 0.9 + 40, py * 0.9 + 9) - 0.5);
    cells.push(i);
  }
  const sorted = cells.map(i => score[i]).sort((a, b) => b - a);
  const cut = sorted[Math.floor(sorted.length * COVER)], peak = sorted[0];
  const m = new P.Buf(W, H);
  const covered = i => score[i] >= cut;
  for (const i of cells) {
    if (!covered(i)) continue;
    const px = i % W, py = (i / W) | 0, e = geo[i];
    const depth = (score[i] - cut) / (peak - cut);
    let k = depth > 0.5 ? 0 : depth > 0.18 ? 1 : 2;      // thick wet core dark, thin rim lighter
    // Relief, lit from above in the pig's own space: the neighbour on the same face that sits
    // higher on the pig is "up". A blob edge facing up catches light, one facing down is shaded.
    let upI = -1, dnI = -1, upY = e.y, dnY = e.y;
    for (const [dx, dy] of [[1, 0], [-1, 0], [0, 1], [0, -1]]) {
      const qx = px + dx, qy = py + dy;
      if (qx < 0 || qy < 0 || qx >= W || qy >= H) continue;
      const q = geo[qy * W + qx];
      if (!q || q.face !== e.face) continue;
      if (q.y < upY - 0.01) { upY = q.y; upI = qy * W + qx; }
      if (q.y > dnY + 0.01) { dnY = q.y; dnI = qy * W + qx; }
    }
    if (upI >= 0 && !covered(upI)) k = Math.min(k + 1, 3);          // lit lip
    else if (dnI >= 0 && !covered(dnI)) k = 0;                       // shaded underside
    if (upI >= 0 && !covered(upI) && depth > 0.2 && P.noise(px * 2.3, py * 2.3, 3) > 0.55) k = 4; // wet shine
    m.pset(px, py, ramp[k]);
  }
  mud[n] = m;
  const comp = new P.Buf(W, H); comp.sprite(src, 0, 0); comp.sprite(m, 0, 0);
  items.push({ buf: comp, label: n, scale: W === 64 ? 5 : 10 });
}
P.save(P.sheet(items, { cols: 2 }), S + "/mud_preview.png");
if (out) for (const n in mud) P.save(mud[n], out + "/" + n + ".png");
for (const n in mud) console.log(n, P.colorCount(mud[n]).map(e => e.share.toFixed(2)).join(" "));
