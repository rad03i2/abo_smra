// أدوات رسم مشتركة لمكتبة أيقونات «أبو سمرة».
// كل الإحداثيات على شبكة 24×24 (والرسومات التوضيحية على 120×120).

export const f = (n) => {
  const r = Math.round(n * 100) / 100;
  return (Object.is(r, -0) ? 0 : r).toString();
};

export const circle = (cx, cy, r) =>
  `M${f(cx - r)} ${f(cy)}a${f(r)} ${f(r)} 0 1 0 ${f(2 * r)} 0a${f(r)} ${f(r)} 0 1 0 ${f(-2 * r)} 0Z`;

export const ellipse = (cx, cy, rx, ry) =>
  `M${f(cx - rx)} ${f(cy)}a${f(rx)} ${f(ry)} 0 1 0 ${f(2 * rx)} 0a${f(rx)} ${f(ry)} 0 1 0 ${f(-2 * rx)} 0Z`;

export const rrect = (x, y, w, h, r) => {
  r = Math.min(r, w / 2, h / 2);
  return `M${f(x + r)} ${f(y)}H${f(x + w - r)}A${f(r)} ${f(r)} 0 0 1 ${f(x + w)} ${f(y + r)}` +
    `V${f(y + h - r)}A${f(r)} ${f(r)} 0 0 1 ${f(x + w - r)} ${f(y + h)}H${f(x + r)}` +
    `A${f(r)} ${f(r)} 0 0 1 ${f(x)} ${f(y + h - r)}V${f(y + r)}A${f(r)} ${f(r)} 0 0 1 ${f(x + r)} ${f(y)}Z`;
};

export const line = (...pts) => {
  let s = '';
  for (let i = 0; i < pts.length; i += 2) s += `${i === 0 ? 'M' : 'L'}${f(pts[i])} ${f(pts[i + 1])}`;
  return s;
};

export const poly = (...pts) => line(...pts) + 'Z';

/** جسم الاسطوانة: أكتاف مستديرة في الأعلى وزوايا أصغر في الأسفل */
export const cylBody = (x, y, w, h, rt, rb) =>
  `M${f(x + rt)} ${f(y)}H${f(x + w - rt)}A${f(rt)} ${f(rt)} 0 0 1 ${f(x + w)} ${f(y + rt)}` +
  `V${f(y + h - rb)}A${f(rb)} ${f(rb)} 0 0 1 ${f(x + w - rb)} ${f(y + h)}H${f(x + rb)}` +
  `A${f(rb)} ${f(rb)} 0 0 1 ${f(x)} ${f(y + h - rb)}V${f(y + rt)}A${f(rt)} ${f(rt)} 0 0 1 ${f(x + rt)} ${f(y)}Z`;

/** طوق الاسطوانة (المقبض فوق الصمام): قوس مفتوح من الأسفل */
export const collar = (cx, top, w, bodyTop, r = 1.6) => {
  const x0 = cx - w / 2, x1 = cx + w / 2;
  return `M${f(x0)} ${f(bodyTop)}V${f(top + r)}A${f(r)} ${f(r)} 0 0 1 ${f(x0 + r)} ${f(top)}` +
    `H${f(x1 - r)}A${f(r)} ${f(r)} 0 0 1 ${f(x1)} ${f(top + r)}V${f(bodyTop)}`;
};

/**
 * اسطوانة غاز كاملة داخل صندوق (إحداثيات مراكز الخطوط):
 * حلقة حماية علوية + صمام داخلها + جسم بكتفين مقبّبين + حلقة قاعدة منفصلة.
 * هذه التفاصيل الثلاثة تميّزها عن شكل القفل.
 */
export const gas = (x, top, w, h, opts = {}) => {
  const stroke = opts.stroke ?? 1.8;
  const hasFoot = opts.foot !== false;
  const footGap = hasFoot ? (opts.footGap ?? stroke + Math.max(0.8, h * 0.05)) : 0;
  const collarH = opts.collarH ?? h * 0.19;
  const bodyTop = top + collarH;
  const bodyBottom = top + h - footGap;
  const bodyH = bodyBottom - bodyTop;
  const rt = opts.rt ?? w * 0.4;
  const rb = opts.rb ?? w * 0.16;
  const cw = opts.collarW ?? w * 0.6;
  const cx = x + w / 2;
  // أرجل حلقة الحماية تنزل حتى تلامس القبة
  const legX = cx - cw / 2, arcCx = x + rt;
  let legY = bodyTop;
  if (legX < arcCx) {
    const dx = arcCx - legX;
    legY = bodyTop + rt - Math.sqrt(Math.max(0, rt * rt - dx * dx));
  }
  const cr = Math.min(opts.collarR ?? 1.4 * stroke / 1.8, cw / 3, collarH / 2);
  const valveW = opts.valveW ?? w * 0.17;
  const valveTop = top + collarH * 0.45;
  const footInset = w * (opts.footInset ?? 0.2);
  const seamY = bodyTop + bodyH * (opts.seam ?? 0.5);
  return {
    body: cylBody(x, bodyTop, w, bodyH, rt, rb),
    collar: collar(cx, top, cw, legY + stroke * 0.3, cr),
    valve: rrect(cx - valveW / 2, valveTop, valveW, bodyTop + stroke * 0.3 - valveTop, valveW * 0.35),
    foot: hasFoot ? line(x + footInset, top + h, x + w - footInset, top + h) : '',
    seam: line(x, seamY, x + w, seamY),
    x, w, cx, bodyTop, bodyBottom, bodyH, seamY,
    midY: bodyTop + bodyH * 0.56,
  };
};

/** لهب متمركز داخل جسم اسطوانة من gas() */
export const flameIn = (g, k, dy = 0) => flame(g.cx, g.midY - 6.95 * k + dy, k);

/** لهب قياسي: عرض 10 وارتفاع 14 عند k=1، قمته عند (cx, top) */
export const flame = (cx, top, k = 1) => {
  const p = (x, y) => `${f(cx + x * k)} ${f(top + y * k)}`;
  const r = (v) => f(v * k);
  return `M${p(0, 0)}C${p(2.3, 2.7)} ${p(5, 5.2)} ${p(5, 8.9)}A${r(5)} ${r(5)} 0 1 1 ${p(-5, 8.9)}` +
    `C${p(-5, 6.9)} ${p(-4.2, 5.4)} ${p(-3.1, 4.3)}C${p(-2.95, 5.75)} ${p(-2.25, 6.65)} ${p(-1.15, 7.05)}` +
    `C${p(-0.95, 4.55)} ${p(-1.45, 2.4)} ${p(0, 0)}Z`;
};

/** لهب داخلي صغير (لسان) يُستعمل فوق لهب أكبر */
export const innerFlame = (cx, top, k = 1) => {
  const p = (x, y) => `${f(cx + x * k)} ${f(top + y * k)}`;
  const r = (v) => f(v * k);
  return `M${p(0, 0)}C${p(1.2, 1.4)} ${p(2.6, 2.6)} ${p(2.6, 4.5)}A${r(2.6)} ${r(2.6)} 0 1 1 ${p(-2.6, 4.5)}` +
    `C${p(-2.6, 3.1)} ${p(-1.6, 2)} ${p(-0.9, 1.3)}C${p(-0.8, 2.1)} ${p(-0.4, 2.6)} ${p(0.2, 2.8)}` +
    `C${p(0.25, 1.9)} ${p(-0.2, 1)} ${p(0, 0)}Z`;
};

const pol = (cx, cy, r, deg) => {
  const a = (deg - 90) * Math.PI / 180;
  return [cx + r * Math.cos(a), cy + r * Math.sin(a)];
};

/** ترس بأسنان مستديرة الحواف */
export const gear = (cx, cy, rOut, rIn, teeth, halfOut, halfIn) => {
  let d = '';
  const step = 360 / teeth;
  for (let i = 0; i < teeth; i++) {
    const c = i * step;
    const [x1, y1] = pol(cx, cy, rIn, c - halfIn);
    const [x2, y2] = pol(cx, cy, rOut, c - halfOut);
    const [x3, y3] = pol(cx, cy, rOut, c + halfOut);
    const [x4, y4] = pol(cx, cy, rIn, c + halfIn);
    const [x5, y5] = pol(cx, cy, rIn, c + step - halfIn);
    d += i === 0 ? `M${f(x1)} ${f(y1)}` : '';
    d += `L${f(x2)} ${f(y2)}A${f(rOut)} ${f(rOut)} 0 0 1 ${f(x3)} ${f(y3)}L${f(x4)} ${f(y4)}`;
    d += `A${f(rIn)} ${f(rIn)} 0 0 1 ${f(x5)} ${f(y5)}`;
  }
  return d + 'Z';
};

/** نجمة مستديرة الرؤوس */
export const star = (cx, cy, rOut, rIn, points = 5) => {
  const pts = [];
  for (let i = 0; i < points * 2; i++) {
    const r = i % 2 === 0 ? rOut : rIn;
    pts.push(...pol(cx, cy, r, i * 180 / points));
  }
  return poly(...pts);
};

/** بريق رباعي */
export const sparkle = (cx, cy, r) => {
  const k = r * 0.22;
  return `M${f(cx)} ${f(cy - r)}C${f(cx + k)} ${f(cy - k)} ${f(cx + k)} ${f(cy - k)} ${f(cx + r)} ${f(cy)}` +
    `C${f(cx + k)} ${f(cy + k)} ${f(cx + k)} ${f(cy + k)} ${f(cx)} ${f(cy + r)}` +
    `C${f(cx - k)} ${f(cy + k)} ${f(cx - k)} ${f(cy + k)} ${f(cx - r)} ${f(cy)}` +
    `C${f(cx - k)} ${f(cy - k)} ${f(cx - k)} ${f(cy - k)} ${f(cx)} ${f(cy - r)}Z`;
};

/** يحوّل مسارًا بإحداثيات مطلقة فقط (M L H V C S Q T A Z): إزاحة + تكبير */
export const tf = (d, dx, dy, k = 1) => {
  const toks = d.match(/[MLHVCSQTAZ]|-?\d*\.?\d+(?:e-?\d+)?/gi);
  let out = '', cmd = '', args = [];
  const flush = () => {
    if (!cmd) return;
    const up = cmd.toUpperCase();
    if (cmd !== up && up !== 'Z') throw new Error('relative command in tf(): ' + cmd);
    const a = args.map(Number), o = [];
    const n = { M: 2, L: 2, H: 1, V: 1, C: 6, S: 4, Q: 4, T: 2, A: 7, Z: 0 }[up];
    for (let i = 0; i < a.length || (n === 0 && i === 0); i += Math.max(n, 1)) {
      if (n === 0) break;
      const g = a.slice(i, i + n);
      if (up === 'H') o.push(f(dx + g[0] * k));
      else if (up === 'V') o.push(f(dy + g[0] * k));
      else if (up === 'A') o.push(f(g[0] * k), f(g[1] * k), f(g[2]), g[3], g[4], f(dx + g[5] * k), f(dy + g[6] * k));
      else for (let j = 0; j < g.length; j += 2) o.push(f(dx + g[j] * k), f(dy + g[j + 1] * k));
    }
    out += up + o.join(' ');
    cmd = ''; args = [];
  };
  for (const t of toks) {
    if (/^[A-Za-z]$/.test(t)) { flush(); cmd = t; } else args.push(t);
  }
  flush();
  return out;
};

/** سماعة هاتف (تصميم أصلي) على شبكة 24 */
export const HANDSET =
  'M7.4 3.6L9.1 7.4C9.4 8.1 9.2 8.9 8.6 9.4L7.8 10.1C9.1 12.6 11.4 14.9 13.9 16.2L14.6 15.4' +
  'C15.1 14.8 15.9 14.6 16.6 14.9L20.4 16.6C21 16.9 21.2 17.5 21 18.1L20.2 19.9' +
  'C19.8 20.7 18.9 21.1 18.1 20.9C10.6 19.4 4.6 13.4 3.1 5.9C2.9 5.1 3.3 4.2 4.1 3.8L5.9 3' +
  'C6.5 2.8 7.1 3 7.4 3.6Z';
