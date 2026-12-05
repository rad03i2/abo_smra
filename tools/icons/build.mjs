// يولّد من مصدر الأيقونات: كود Kotlin + ملفات SVG + صفحة معاينة + صورة icon-sheet.png
// التشغيل: node tools/icons/build.mjs [--png]
import { writeFileSync, mkdirSync, rmSync } from 'node:fs';
import { dirname, join } from 'node:path';
import { fileURLToPath } from 'node:url';
import { icons } from './icons.mjs';
import { illustrations } from './illustrations.mjs';
import { scenes, SHORTCUTS, BRAND, toVectorDrawable, sceneToSvg } from './android.mjs';

const here = dirname(fileURLToPath(import.meta.url));
const root = join(here, '..', '..');
const STROKE = 1.8;

const pascal = (s) => s.split('_').map((p) => p[0].toUpperCase() + p.slice(1)).join('');

// ---------------------------------------------------------------- SVG
let maskId = 0;
export function toSvg(item, { main = '#0A2A5E', accent = '#FF7A1A', surface = '#FFFFFF', soft = 0.16, softAccent = 0.22, size = 24, vb = 24, strokeScale = 1 } = {}) {
  let defs = '', content = '';
  for (const l of item.layers) {
    const w = (l.w ?? item.stroke ?? STROKE) * strokeScale;
    const eo = l.eo ? ' fill-rule="evenodd"' : '';
    const strokeAttrs = (c) => `fill="none" stroke="${c}" stroke-width="${w}" stroke-linecap="round" stroke-linejoin="round"`;
    switch (l.r) {
      case 's': content += `<path d="${l.d}" ${strokeAttrs(main)}/>`; break;
      case 'a': content += `<path d="${l.d}" ${strokeAttrs(accent)}/>`; break;
      case 'f': content += `<path d="${l.d}" fill="${main}"${eo}/>`; break;
      case 'af': content += `<path d="${l.d}" fill="${accent}"${eo}/>`; break;
      case 'sf': content += `<path d="${l.d}" fill="${main}" fill-opacity="${soft}"${eo}/>`; break;
      case 'saf': content += `<path d="${l.d}" fill="${accent}" fill-opacity="${softAccent}"${eo}/>`; break;
      case 'w': content += `<path d="${l.d}" fill="${surface}"${eo}/>`; break;
      case 'x':
      case 'xf': {
        const id = `m${maskId++}`;
        const shape = l.r === 'x'
          ? `<path d="${l.d}" fill="none" stroke="#000" stroke-width="${w}" stroke-linecap="round" stroke-linejoin="round"/>`
          : `<path d="${l.d}" fill="#000"${eo}/>`;
        defs += `<mask id="${id}" maskUnits="userSpaceOnUse" x="0" y="0" width="${vb}" height="${vb}"><rect width="${vb}" height="${vb}" fill="#fff"/>${shape}</mask>`;
        content = `<g mask="url(#${id})">${content}</g>`;
        break;
      }
      default: throw new Error(`unknown role ${l.r} in ${item.name}`);
    }
  }
  return `<svg xmlns="http://www.w3.org/2000/svg" width="${size}" height="${size}" viewBox="0 0 ${vb} ${vb}"><defs>${defs}</defs>${content}</svg>`;
}

// ---------------------------------------------------------------- Kotlin
const ROLE = { s: 'Stroke', a: 'AccentStroke', f: 'Fill', af: 'AccentFill', sf: 'Soft', saf: 'AccentSoft', x: 'CutStroke', xf: 'CutFill', w: 'Surface' };

function kotlinItem(item, viewport, stroke) {
  const layers = item.layers.map((l) => {
    const args = [ROLE[l.r], `"${l.d}"`];
    if (l.eo) args.push('evenOdd = true');
    const w = l.w ?? item.stroke;
    if (w !== undefined) args.push(`width = ${w}f`);
    return `            L(${args.join(', ')}),`;
  }).join('\n');
  const mirror = item.mirror ? 'true' : 'false';
  return `    val ${pascal(item.name)} = AboIcon(\n        name = "${item.name}",\n        label = "${item.label}",\n        group = "${item.group ?? ''}",\n        viewport = ${viewport}f,\n        stroke = ${stroke}f,\n        autoMirror = ${mirror},\n        layers = listOf(\n${layers}\n        )\n    )`;
}

function writeKotlin() {
  const header = `// ملف مولَّد تلقائيًا — لا تعدّله يدويًا.\n// المصدر: tools/icons/icons.mjs و tools/icons/illustrations.mjs — التوليد: node tools/icons/build.mjs\n@file:Suppress("unused", "SpellCheckingInspection")\n\npackage com.abosmra.app.ui.icons\n\nimport com.abosmra.app.ui.icons.IconRole.AccentFill\nimport com.abosmra.app.ui.icons.IconRole.AccentSoft\nimport com.abosmra.app.ui.icons.IconRole.AccentStroke\nimport com.abosmra.app.ui.icons.IconRole.CutFill\nimport com.abosmra.app.ui.icons.IconRole.CutStroke\nimport com.abosmra.app.ui.icons.IconRole.Fill\nimport com.abosmra.app.ui.icons.IconRole.Soft\nimport com.abosmra.app.ui.icons.IconRole.Stroke\nimport com.abosmra.app.ui.icons.IconRole.Surface\n\nprivate fun L(role: IconRole, d: String, evenOdd: Boolean = false, width: Float? = null) =\n    IconLayer(role, d, evenOdd, width)\n`;
  const iconsKt = `${header}\n/** مكتبة أيقونات أبو سمرة (24×24، خط ${STROKE}) */\nobject AboIcons {\n${icons.map((i) => kotlinItem(i, 24, STROKE)).join('\n\n')}\n\n    val all: List<AboIcon> = listOf(\n${icons.map((i) => `        ${pascal(i.name)},`).join('\n')}\n    )\n}\n`;
  const illKt = `${header}\n/** رسومات توضيحية للحالات الفارغة والترحيب (120×120) */\nobject AboIllustrations {\n${illustrations.map((i) => kotlinItem(i, 120, i.stroke ?? 3.2)).join('\n\n')}\n\n    val all: List<AboIcon> = listOf(\n${illustrations.map((i) => `        ${pascal(i.name)},`).join('\n')}\n    )\n}\n`;
  const dir = join(root, 'app/src/main/java/com/abosmra/app/ui/icons');
  mkdirSync(dir, { recursive: true });
  writeFileSync(join(dir, 'AboIcons.kt'), iconsKt);
  writeFileSync(join(dir, 'AboIllustrations.kt'), illKt);
}

// ---------------------------------------------------------------- SVG files + preview page
const LIGHT = { main: '#0A2A5E', accent: '#FF7A1A', surface: '#FFFFFF', bg: '#F2F5FA', card: '#FFFFFF', ink: '#0F172A', mid: '#52607A' };
const DARK = { main: '#DCE6F7', accent: '#FF8A3D', surface: '#172238', bg: '#0B1220', card: '#121A2B', ink: '#E8EEF9', mid: '#A5B1C6' };

function writeSvgs() {
  const dir = join(root, 'docs/icons/svg');
  rmSync(dir, { recursive: true, force: true });
  mkdirSync(dir, { recursive: true });
  for (const i of icons) {
    writeFileSync(join(dir, `${i.name}.svg`), toSvg(i, { size: 48 }));
    writeFileSync(join(dir, `${i.name}_mono.svg`), toSvg(i, { size: 48, accent: LIGHT.main }));
  }
  for (const i of illustrations) {
    writeFileSync(join(dir, `ill_${i.name}.svg`), toSvg(i, { size: 240, vb: 120, soft: 1 }));
  }
}

function previewHtml() {
  const groups = [...new Set(icons.map((i) => i.group))];
  const card = (i, t) => {
    const duo = toSvg(i, { size: 40, main: t.main, accent: t.accent, surface: t.card });
    const mono = toSvg(i, { size: 24, main: t.mid, accent: t.mid, surface: t.card });
    const small = toSvg(i, { size: 18, main: t.main, accent: t.accent, surface: t.card });
    const big = toSvg(i, { size: 64, main: t.main, accent: t.accent, surface: t.card });
    return `<div class="card"><div class="big">${big}</div><div class="row">${duo}${mono}${small}</div><div class="lbl">${i.label}</div><div class="nm">${i.name}</div></div>`;
  };
  const section = (t, title) => `<section style="background:${t.bg};color:${t.ink}"><h2>${title}</h2>${groups.map((g) => `<h3>${g}</h3><div class="grid">${icons.filter((i) => i.group === g).map((i) => card(i, t)).join('')}</div>`).join('')}</section>`;
  const ill = (t, title) => `<section style="background:${t.bg};color:${t.ink}"><h2>${title}</h2><div class="grid ill">${illustrations.map((i) => `<div class="card"><div>${toSvg(i, { size: 150, vb: 120, main: t.main, accent: t.accent, surface: t.card, soft: 0.13, softAccent: 0.2 })}</div><div class="lbl">${i.label}</div><div class="nm">${i.name}</div></div>`).join('')}</div></section>`;
  return `<!doctype html><html dir="rtl" lang="ar"><head><meta charset="utf-8"><style>
  body{margin:0;font-family:'Noto Sans Arabic','DejaVu Sans',sans-serif}
  section{padding:28px 32px} h2{margin:0 0 8px;font-size:26px} h3{margin:22px 0 10px;font-size:17px;opacity:.75}
  .grid{display:grid;grid-template-columns:repeat(8,1fr);gap:12px}
  .grid.ill{grid-template-columns:repeat(4,1fr)}
  .card{border-radius:18px;padding:14px 8px 10px;text-align:center;box-shadow:0 2px 8px rgba(10,42,94,.08)}
  section:nth-of-type(1) .card, section:nth-of-type(3) .card{background:${LIGHT.card}}
  section:nth-of-type(2) .card, section:nth-of-type(4) .card{background:${DARK.card}}
  .big{height:70px;display:flex;align-items:center;justify-content:center}
  .row{display:flex;gap:10px;justify-content:center;align-items:center;margin:6px 0}
  .lbl{font-size:13px;font-weight:600;margin-top:4px} .nm{font-size:10px;opacity:.55;direction:ltr}
  </style></head><body>${section(LIGHT, 'أيقونات أبو سمرة — الوضع الفاتح')}${section(DARK, 'الوضع الداكن')}${ill(LIGHT, 'رسومات توضيحية')}${ill(DARK, 'رسومات توضيحية — داكن')}</body></html>`;
}

// ---------------------------------------------------------------- موارد أندرويد: أيقونة التطبيق والبداية والإشعار والاختصارات
function writeAndroidRes() {
  const res = join(root, 'app/src/main/res');
  const drawable = join(res, 'drawable');
  mkdirSync(drawable, { recursive: true });
  for (const [name, scene] of Object.entries(scenes)) writeFileSync(join(drawable, `${name}.xml`), toVectorDrawable(scene));
  const adaptive = (bg, fg, mono) => `<?xml version="1.0" encoding="utf-8"?>\n<!-- ملف مولَّد تلقائيًا من tools/icons/build.mjs -->\n` +
    `<adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">\n    <background android:drawable="${bg}" />\n    <foreground android:drawable="${fg}" />\n` +
    (mono ? `    <monochrome android:drawable="${mono}" />\n` : '') + `</adaptive-icon>\n`;
  const mip = join(res, 'mipmap-anydpi-v26');
  mkdirSync(mip, { recursive: true });
  const launcher = adaptive('@drawable/ic_launcher_background', '@drawable/ic_launcher_foreground', '@drawable/ic_launcher_monochrome');
  writeFileSync(join(mip, 'ic_launcher.xml'), launcher);
  writeFileSync(join(mip, 'ic_launcher_round.xml'), launcher);
  for (const n of SHORTCUTS) writeFileSync(join(drawable, `ic_shortcut_${n}.xml`), adaptive('@color/shortcut_bg', `@drawable/ic_shortcut_${n}_fg`));
}

function appIconHtml() {
  const fg = scenes.ic_launcher_foreground, bg = scenes.ic_launcher_background;
  const layered = (px, clip) => `<div class="ic" style="width:${px}px;height:${px}px;clip-path:${clip}"><div style="position:absolute;inset:-25%">${sceneToSvg(bg, px * 1.5)}</div><div style="position:absolute;inset:-25%">${sceneToSvg(fg, px * 1.5)}</div></div>`;
  const masks = [['دائرة', 'circle(50%)'], ['مربع منحني', 'inset(0 round 30%)'], ['مربع', 'inset(0 round 12%)'], ['قطرة', 'inset(0 round 50% 50% 18% 50%)']];
  const mono = (bgc, fgc) => `<div class="ic" style="width:120px;height:120px;border-radius:50%;background:${bgc};overflow:hidden"><div style="position:absolute;inset:-25%;color:${fgc}">${sceneToSvg(scenes.ic_launcher_monochrome, 180).replaceAll('#000000', fgc)}</div></div>`;
  const shortcut = (n, label) => `<div class="sc"><div class="ic" style="width:72px;height:72px;border-radius:50%;background:${BRAND.shortcutBg};overflow:hidden"><div style="position:absolute;inset:-25%">${sceneToSvg(scenes[`ic_shortcut_${n}_fg`], 108)}</div></div><span>${label}</span></div>`;
  const labels = { sale: 'بيع جديد', payment: 'تسديد', customer_add: 'زبون جديد', refill: 'تعبئة' };
  return `<!doctype html><html dir="rtl" lang="ar"><head><meta charset="utf-8"><style>
  body{margin:0;font-family:'Noto Sans Arabic','DejaVu Sans',sans-serif;background:#EEF2F8;color:#0F172A}
  section{padding:24px 32px} h2{margin:0 0 14px;font-size:22px}
  .row{display:flex;gap:28px;align-items:flex-end;flex-wrap:wrap} .cell{text-align:center;font-size:13px}
  .ic{position:relative;overflow:hidden;display:inline-block;box-shadow:0 6px 18px rgba(10,42,94,.18)}
  .phone{width:260px;height:460px;border-radius:28px;background:${BRAND.navy};display:flex;align-items:center;justify-content:center;box-shadow:0 10px 30px rgba(0,0,0,.25)}
  .bar{width:360px;height:34px;border-radius:10px;background:#111827;display:flex;align-items:center;gap:10px;padding:0 14px;color:#fff;font-size:13px}
  .sc{display:flex;flex-direction:column;align-items:center;gap:8px;font-size:13px}
  .wall{display:flex;gap:26px;padding:22px;border-radius:24px;background:linear-gradient(135deg,#7BA7E8,#F3B27A)}
  </style></head><body>
  <section><h2>أيقونة التطبيق بأشكال الهواتف المختلفة</h2><div class="row">
  ${masks.map(([n, c]) => `<div class="cell">${layered(132, c)}<div>${n}</div></div>`).join('')}
  <div class="cell">${layered(56, 'inset(0 round 30%)')}<div>صغيرة</div></div></div></section>
  <section><h2>على خلفية الشاشة الرئيسية</h2><div class="wall">${masks.slice(0, 2).map(([, c]) => layered(84, c)).join('')}${mono('#D9E4F7', '#1E3A6B')}${mono('#26344E', '#BFD3F5')}</div></section>
  <section><h2>شاشة البداية + الإشعار + الاختصارات</h2><div class="row">
  <div class="phone">${sceneToSvg(scenes.ic_splash, 216)}</div>
  <div style="display:flex;flex-direction:column;gap:18px">
  <div class="bar">${sceneToSvg(scenes.ic_stat_notify, 18)}<span>أبو سمرة · المخزون الممتلئ منخفض</span></div>
  <div class="row" style="gap:20px">${SHORTCUTS.map((n) => shortcut(n, labels[n])).join('')}</div></div></div></section>
  </body></html>`;
}

// صورة مختصرة للمعاينة على الهاتف: أيقونة التطبيق + أهم الأيقونات + رسومات
function overviewHtml() {
  const fg = scenes.ic_launcher_foreground, bg = scenes.ic_launcher_background;
  const app = (px, clip) => `<div class="app" style="width:${px}px;height:${px}px;clip-path:${clip}"><div style="position:absolute;inset:-25%">${sceneToSvg(bg, px * 1.5)}</div><div style="position:absolute;inset:-25%">${sceneToSvg(fg, px * 1.5)}</div></div>`;
  const pick = ['logo', 'cylinder_full', 'cylinder_empty', 'refill', 'exchange', 'truck', 'sale', 'payment', 'customers', 'factory', 'debt', 'paid',
    'wallet', 'chart', 'profit', 'day_close', 'whatsapp', 'call', 'share', 'backup', 'lock', 'fingerprint', 'bell', 'search'];
  const grid = (t) => `<div class="grid" style="background:${t.card};color:${t.ink}">${pick.map((n) => {
    const i = icons.find((x) => x.name === n);
    return `<div class="cell">${toSvg(i, { size: 52, main: t.main, accent: t.accent, surface: t.card })}<span>${i.label}</span></div>`;
  }).join('')}</div>`;
  const ills = ['welcome', 'empty_customers', 'stock', 'empty_debts'].map((n) => illustrations.find((x) => x.name === n));
  const nav = ['home', 'customers', 'factory', 'chart', 'settings'];
  const navBar = (t) => `<div class="nav" style="background:${t.card}">${nav.map((n, k) => {
    const name = k === 0 ? 'home_fill' : n;
    const i = icons.find((x) => x.name === name);
    return `<div class="ni ${k === 0 ? 'on' : ''}">${toSvg(i, { size: 30, main: k === 0 ? t.main : t.mid, accent: k === 0 ? t.accent : t.mid, surface: t.card })}</div>`;
  }).join('')}</div>`;
  return `<!doctype html><html dir="rtl" lang="ar"><head><meta charset="utf-8"><style>
  body{margin:0;font-family:'Noto Sans Arabic','DejaVu Sans',sans-serif;background:${LIGHT.bg};color:${LIGHT.ink};width:540px}
  h2{font-size:22px;margin:22px 22px 12px} .apps{display:flex;gap:18px;justify-content:center;align-items:center;padding:6px 0 4px}
  .app{position:relative;overflow:hidden;box-shadow:0 8px 20px rgba(10,42,94,.25)}
  .grid{margin:0 16px;border-radius:22px;padding:14px 8px;display:grid;grid-template-columns:repeat(4,1fr);gap:14px 4px;box-shadow:0 2px 10px rgba(10,42,94,.08)}
  .cell{display:flex;flex-direction:column;align-items:center;gap:4px;font-size:12px;font-weight:600}
  .ills{display:grid;grid-template-columns:repeat(2,1fr);gap:12px;margin:0 16px}
  .ill{background:#fff;border-radius:22px;display:flex;flex-direction:column;align-items:center;padding:12px 0 10px;font-size:13px;font-weight:600;box-shadow:0 2px 10px rgba(10,42,94,.08)}
  .nav{margin:12px 16px 0;border-radius:22px;display:flex;justify-content:space-around;padding:10px 4px}
  .ni{width:64px;height:40px;border-radius:20px;display:flex;align-items:center;justify-content:center}
  .on{background:rgba(255,122,26,.16)}
  .dark{background:${DARK.bg};color:${DARK.ink};padding:4px 0 22px;margin-top:22px}
  </style></head><body>
  <h2>أيقونة التطبيق</h2><div class="apps">${app(120, 'inset(0 round 30%)')}${app(120, 'circle(50%)')}${app(64, 'circle(50%)')}</div>
  <h2>أيقونات مرسومة خصيصًا للتطبيق</h2>${grid(LIGHT)}${navBar(LIGHT)}
  <h2>رسومات للصفحات الفارغة</h2><div class="ills">${ills.map((i) => `<div class="ill">${toSvg(i, { size: 170, vb: 120, main: LIGHT.main, accent: LIGHT.accent, surface: '#FFFFFF', soft: 0.13, softAccent: 0.2 })}<span>${i.label}</span></div>`).join('')}</div>
  <div class="dark"><h2>الوضع الداكن</h2>${grid(DARK)}${navBar(DARK)}</div>
  </body></html>`;
}

async function renderPng(html, out, width = 1400, scale = 2) {
  const { createRequire } = await import('node:module');
  const { chromium } = createRequire(import.meta.url)('playwright');
  const browser = await chromium.launch();
  const page = await browser.newPage({ viewport: { width, height: 800 }, deviceScaleFactor: scale });
  await page.setContent(html, { waitUntil: 'load' });
  await page.screenshot({ path: out, fullPage: true });
  await browser.close();
}

writeKotlin();
writeSvgs();
writeAndroidRes();
const html = previewHtml();
writeFileSync(join(root, 'docs/icons/preview.html'), html);
const appHtml = appIconHtml();
writeFileSync(join(root, 'docs/icons/app-icon.html'), appHtml);
if (process.argv.includes('--png')) {
  await renderPng(html, join(root, 'docs/icons/icon-sheet.png'), 1400, 1);
  await renderPng(appHtml, join(root, 'docs/icons/app-icon.png'), 1100);
  await renderPng(overviewHtml(), join(root, 'docs/icons/overview.png'), 540);
  console.log('icon-sheet.png + app-icon.png written');
}
console.log(`${icons.length} icons, ${illustrations.length} illustrations`);
