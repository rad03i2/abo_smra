// أيقونة التطبيق، أيقونة شاشة البداية، أيقونة الإشعار، وأيقونات الاختصارات.
// كل رسمة تُكتب مرة واحدة كقائمة عناصر ثم تُصدَّر إلى VectorDrawable (للتطبيق) و SVG (للمعاينة).
import { gas, flameIn, innerFlame, f } from './shapes.mjs';
import { icons } from './icons.mjs';

// ---------------------------------------------------------------- ألوان الهوية
export const BRAND = {
  navy: '#0A2A5E',
  blue: '#1F5FC9',
  flameTop: '#FFA53D',
  flameBottom: '#EC560C',
  tongue: '#FFE2A6',
  white: '#FFFFFF',
  shortcutBg: '#EAF1FC',
  flame: '#FF7A1A',
};

// ---------------------------------------------------------------- هندسة الشعار على شبكة 108 (أيقونة متكيّفة)
// المنطقة الآمنة: دائرة قطرها 66 في المركز؛ الرسم كله داخل نصف قطر ~31.
const cyl = gas(36, 26, 36, 56, { stroke: 5, collarH: 12, collarW: 20.5, rt: 14.4, rb: 5.8, footGap: 8 });
const FLAME_K = 1.5;
const FLAME_TOP = cyl.midY - 6.95 * FLAME_K;
const flameD = flameIn(cyl, FLAME_K);
const tongueD = innerFlame(54, FLAME_TOP + 8.6, 1.42);
const collarD = cyl.collar;

const linear = (x1, y1, x2, y2, stops) => ({ type: 'linear', x1, y1, x2, y2, stops });
const radial = (cx, cy, r, stops) => ({ type: 'radial', cx, cy, r, stops });

export const scenes = {
  ic_launcher_background: {
    size: 108, vb: 108,
    items: [
      { d: 'M0 0H108V108H0Z', fill: linear(0, 0, 108, 108, [[0, BRAND.blue], [1, BRAND.navy]]) },
      { d: 'M8 56A46 46 0 1 0 100 56A46 46 0 1 0 8 56Z', fill: radial(54, 52, 46, [[0, '#2EFFFFFF'], [1, '#00FFFFFF']]) },
    ],
  },
  ic_launcher_foreground: {
    size: 108, vb: 108,
    items: [
      { d: cyl.body, fill: BRAND.white },
      { d: collarD, stroke: BRAND.white, w: 5 },
      { d: cyl.valve, fill: BRAND.white },
      { d: cyl.foot, stroke: BRAND.white, w: 5 },
      { d: flameD, fill: linear(0, FLAME_TOP, 0, FLAME_TOP + 14 * FLAME_K, [[0, BRAND.flameTop], [1, BRAND.flameBottom]]) },
      { d: tongueD, fill: BRAND.tongue },
    ],
  },
  ic_launcher_monochrome: {
    size: 108, vb: 108,
    items: [
      { d: cyl.body + flameD, fill: '#000000', eo: true },
      { d: collarD, stroke: '#000000', w: 5 },
      { d: cyl.valve, fill: '#000000' },
      { d: cyl.foot, stroke: '#000000', w: 5 },
      { d: tongueD, fill: '#000000' },
    ],
  },
  // شاشة البداية: نفس الشعار أصغر قليلًا ليتنفس داخل الدائرة
  ic_splash: {
    size: 108, vb: 108, group: { scale: 0.86, pivot: 54 },
    items: [
      { d: cyl.body, fill: BRAND.white },
      { d: collarD, stroke: BRAND.white, w: 5 },
      { d: cyl.valve, fill: BRAND.white },
      { d: cyl.foot, stroke: BRAND.white, w: 5 },
      { d: flameD, fill: linear(0, FLAME_TOP, 0, FLAME_TOP + 14 * FLAME_K, [[0, BRAND.flameTop], [1, BRAND.flameBottom]]) },
      { d: tongueD, fill: BRAND.tongue },
    ],
  },
};

// أيقونة شريط الإشعارات: صورة ظلّية بيضاء على شبكة 24
{
  const c = gas(6.5, 2.6, 11, 18.8);
  scenes.ic_stat_notify = {
    size: 24, vb: 24,
    items: [
      { d: c.body + flameIn(c, 0.56), fill: '#FFFFFF', eo: true },
      { d: c.collar, stroke: '#FFFFFF', w: 1.8 },
      { d: c.valve, fill: '#FFFFFF' },
      { d: c.foot, stroke: '#FFFFFF', w: 1.8 },
    ],
  };
}

// أيقونات الاختصارات (اضغط مطولًا على أيقونة التطبيق): خلفية فاتحة + أيقونة من المكتبة
export const SHORTCUTS = ['sale', 'payment', 'customer_add', 'refill'];
for (const name of SHORTCUTS) {
  const icon = icons.find((i) => i.name === name);
  if (!icon) throw new Error('missing shortcut icon ' + name);
  const k = 1.9, t = (108 - 24 * k) / 2;
  const items = icon.layers.map((l) => {
    const w = l.w ?? icon.stroke ?? 1.8;
    switch (l.r) {
      case 's': return { d: l.d, stroke: BRAND.navy, w };
      case 'a': return { d: l.d, stroke: BRAND.flame, w };
      case 'f': return { d: l.d, fill: BRAND.navy, eo: l.eo };
      case 'af': return { d: l.d, fill: BRAND.flame, eo: l.eo };
      case 'sf': return { d: l.d, fill: BRAND.navy, alpha: 0.16, eo: l.eo };
      case 'saf': return { d: l.d, fill: BRAND.flame, alpha: 0.22, eo: l.eo };
      // القصّ على خلفية ثابتة = الرسم بلون الخلفية
      case 'x': return { d: l.d, stroke: BRAND.shortcutBg, w };
      case 'xf': case 'w': return { d: l.d, fill: BRAND.shortcutBg, eo: l.eo };
      default: throw new Error(l.r);
    }
  });
  scenes[`ic_shortcut_${name}_fg`] = { size: 108, vb: 108, group: { scale: k, tx: t, ty: t }, items };
}

// ---------------------------------------------------------------- مُصدِّرات
const argb = (hex, alpha = 1) => {
  let h = hex.replace('#', '');
  let a = 'FF';
  if (h.length === 8) { a = h.slice(0, 2); h = h.slice(2); }
  if (alpha !== 1) a = Math.round(parseInt(a, 16) * alpha).toString(16).padStart(2, '0');
  return `#${a}${h}`.toUpperCase();
};

const groupAttrs = (g) => {
  if (!g) return null;
  if (g.pivot !== undefined) {
    return `android:pivotX="${g.pivot}" android:pivotY="${g.pivot}" android:scaleX="${g.scale}" android:scaleY="${g.scale}"`;
  }
  return `android:scaleX="${g.scale}" android:scaleY="${g.scale}" android:translateX="${f(g.tx)}" android:translateY="${f(g.ty)}"`;
};

export function toVectorDrawable(scene) {
  const ind = scene.group ? '        ' : '    ';
  const paths = scene.items.map((it) => {
    const attrs = [`android:pathData="${it.d}"`];
    let inner = '';
    if (it.eo) attrs.push('android:fillType="evenOdd"');
    if (it.stroke) {
      attrs.push(`android:strokeColor="${argb(it.stroke)}"`, `android:strokeWidth="${it.w}"`,
        'android:strokeLineCap="round"', 'android:strokeLineJoin="round"');
    }
    if (typeof it.fill === 'string') {
      attrs.push(`android:fillColor="${argb(it.fill)}"`);
      if (it.alpha !== undefined) attrs.push(`android:fillAlpha="${it.alpha}"`);
    } else if (it.fill) {
      const g = it.fill;
      const geo = g.type === 'linear'
        ? `android:type="linear" android:startX="${f(g.x1)}" android:startY="${f(g.y1)}" android:endX="${f(g.x2)}" android:endY="${f(g.y2)}"`
        : `android:type="radial" android:centerX="${f(g.cx)}" android:centerY="${f(g.cy)}" android:gradientRadius="${f(g.r)}"`;
      inner = `\n${ind}    <aapt:attr name="android:fillColor">\n${ind}        <gradient ${geo}>\n` +
        g.stops.map(([o, c]) => `${ind}            <item android:offset="${o}" android:color="${argb(c)}" />`).join('\n') +
        `\n${ind}        </gradient>\n${ind}    </aapt:attr>\n${ind}`;
    }
    return inner
      ? `${ind}<path\n${ind}    ${attrs.join(`\n${ind}    `)}>${inner}</path>`
      : `${ind}<path\n${ind}    ${attrs.join(`\n${ind}    `)} />`;
  }).join('\n');
  const needsAapt = scene.items.some((it) => it.fill && typeof it.fill !== 'string');
  const body = scene.group ? `    <group ${groupAttrs(scene.group)}>\n${paths}\n    </group>` : paths;
  return `<?xml version="1.0" encoding="utf-8"?>\n<!-- ملف مولَّد تلقائيًا من tools/icons/android.mjs — لا تعدّله يدويًا -->\n` +
    `<vector xmlns:android="http://schemas.android.com/apk/res/android"${needsAapt ? '\n    xmlns:aapt="http://schemas.android.com/aapt"' : ''}\n` +
    `    android:width="${scene.size}dp"\n    android:height="${scene.size}dp"\n    android:viewportWidth="${scene.vb}"\n    android:viewportHeight="${scene.vb}">\n${body}\n</vector>\n`;
}

let gid = 0;
export function sceneToSvg(scene, px = scene.size, extra = '') {
  let defs = '';
  const els = scene.items.map((it) => {
    let fill = 'none';
    if (typeof it.fill === 'string') fill = svgColor(it.fill);
    else if (it.fill) {
      const id = `g${gid++}`, g = it.fill;
      const stops = g.stops.map(([o, c]) => `<stop offset="${o}" stop-color="${svgColor(c)}" stop-opacity="${svgAlpha(c)}"/>`).join('');
      defs += g.type === 'linear'
        ? `<linearGradient id="${id}" gradientUnits="userSpaceOnUse" x1="${g.x1}" y1="${g.y1}" x2="${g.x2}" y2="${g.y2}">${stops}</linearGradient>`
        : `<radialGradient id="${id}" gradientUnits="userSpaceOnUse" cx="${g.cx}" cy="${g.cy}" r="${g.r}">${stops}</radialGradient>`;
      fill = `url(#${id})`;
    }
    const st = it.stroke ? ` stroke="${svgColor(it.stroke)}" stroke-width="${it.w}" stroke-linecap="round" stroke-linejoin="round"` : '';
    const fa = it.alpha !== undefined ? ` fill-opacity="${it.alpha}"` : '';
    const eo = it.eo ? ' fill-rule="evenodd"' : '';
    return `<path d="${it.d}" fill="${fill}"${fa}${eo}${st}/>`;
  }).join('');
  let body = els;
  if (scene.group) {
    const g = scene.group;
    body = g.pivot !== undefined
      ? `<g transform="translate(${g.pivot} ${g.pivot}) scale(${g.scale}) translate(${-g.pivot} ${-g.pivot})">${els}</g>`
      : `<g transform="translate(${g.tx} ${g.ty}) scale(${g.scale})">${els}</g>`;
  }
  return `<svg xmlns="http://www.w3.org/2000/svg" width="${px}" height="${px}" viewBox="0 0 ${scene.vb} ${scene.vb}"><defs>${defs}</defs>${extra}${body}</svg>`;
}
const svgColor = (c) => (c.length === 9 ? '#' + c.slice(3) : c);
const svgAlpha = (c) => (c.length === 9 ? (parseInt(c.slice(1, 3), 16) / 255).toFixed(3) : '1');
