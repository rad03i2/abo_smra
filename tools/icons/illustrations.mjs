// رسومات توضيحية بنفس روح الأيقونات (شبكة 120×120، خط 3.2)
import { circle, ellipse, rrect, line, poly, gas, flame, flameIn, innerFlame, sparkle, tf, f } from './shapes.mjs';

const L = (r) => (d, o = {}) => ({ r, d, ...o });
const S = L('s'), A = L('a'), F = L('f'), AF = L('af'), SF = L('sf'), SAF = L('saf'), X = L('x'), XF = L('xf'), W = L('w');

const BG = SF(circle(60, 62, 46));
const ground = (y = 96, x0 = 22, x1 = 98) => S(line(x0, y, x1, y), { w: 2.4 });

const cylinder = (x, top, w, h, opts = {}) => {
  const g = gas(x, top, w, h, { stroke: 3.2, ...opts });
  const out = [W(g.body), W(g.collar + 'Z'), S(g.body), S(g.collar), F(g.valve), S(g.foot)];
  return { g, out };
};

const person = (cx, headY, r, bodyW, bottom) => {
  const half = bodyW / 2, shoulderY = headY + r + 6;
  const body = `M${f(cx - half)} ${f(bottom)}V${f(shoulderY + 12)}A${f(half * 0.75)} ${f(half * 0.75)} 0 0 1 ${f(cx - half * 0.25)} ${f(shoulderY)}` +
    `H${f(cx + half * 0.25)}A${f(half * 0.75)} ${f(half * 0.75)} 0 0 1 ${f(cx + half)} ${f(shoulderY + 12)}V${f(bottom)}Z`;
  return [W(body), S(body), W(circle(cx, headY, r)), S(circle(cx, headY, r))];
};

const confetti = [
  AF(rrect(20, 34, 6, 3, 1.5)), F(circle(98, 40, 2.4)), AF(circle(30, 86, 2.2)), F(rrect(92, 84, 3, 6, 1.5)),
  AF(sparkle(96, 22, 6)), F(sparkle(24, 22, 4)), SAF(circle(104, 64, 3)), SF(circle(16, 60, 3.2)),
];

export const illustrations = [
  { name: 'empty_customers', label: 'لا يوجد زبائن', layers: (() => {
    const c = cylinder(72, 40, 24, 53);
    return [BG, ground(), ...c.out, AF(flameIn(c.g, 1.05)), ...person(44, 52, 11, 38, 96),
      AF(sparkle(98, 26, 6)), F(sparkle(26, 30, 4)), SAF(circle(20, 70, 3))];
  })() },
  { name: 'empty_debts', label: 'لا ديون', layers: [
    BG, ...confetti, SAF(circle(60, 60, 34)), AF(circle(60, 60, 25)),
    X(line(48.5, 60.5, 56.5, 68.5, 72, 52.5), { w: 5.2 }),
  ] },
  { name: 'empty_factories', label: 'لا توجد معامل', layers: (() => {
    const FACTORY = 'M3 20V10.5L8 13.5V10.5L13 13.5V9.5H15.5V7H19V20A1 1 0 0 1 18 21H4A1 1 0 0 1 3 20Z';
    const k = 3.6, dx = 60 - 11 * k, dy = 96 - 21 * k;
    const body = tf(FACTORY, dx, dy, k);
    const win = (x) => SF(rrect(dx + x * k, dy + 15.4 * k, 2.4 * k, 2.4 * k, 2.4), { }) ;
    const door = `M${f(dx + 15.6 * k)} ${f(96)}V${f(dy + 16.2 * k)}H${f(dx + 18.2 * k)}`;
    return [BG, ground(), W(body), S(body), win(5.2), win(8.6), win(12), S(rrect(dx + 5.2 * k, dy + 15.4 * k, 2.4 * k, 2.4 * k, 2.4), { w: 2.4 }),
      S(rrect(dx + 8.6 * k, dy + 15.4 * k, 2.4 * k, 2.4 * k, 2.4), { w: 2.4 }), S(rrect(dx + 12 * k, dy + 15.4 * k, 2.4 * k, 2.4 * k, 2.4), { w: 2.4 }),
      AF(flame(dx + 17.25 * k, dy + 1.6 * k, 1.05)), SF(circle(dx + 14 * k, dy + 2.2 * k, 3.2)), SF(circle(dx + 12.4 * k, dy + 0.8 * k, 2.2)),
      F(sparkle(24, 30, 4)), AF(sparkle(30, 44, 3))];
  })() },
  { name: 'empty_operations', label: 'لا توجد عمليات', layers: [
    BG,
    W('M22 40C33 34.5 46 34.5 58 41V93C46 86.5 33 86.5 22 91Z'), S('M22 40C33 34.5 46 34.5 58 41V93C46 86.5 33 86.5 22 91Z'),
    W('M98 40C87 34.5 74 34.5 62 41V93C74 86.5 87 86.5 98 91Z'), S('M98 40C87 34.5 74 34.5 62 41V93C74 86.5 87 86.5 98 91Z'),
    S(line(30, 52, 50, 54.5), { w: 2.6 }), S(line(30, 62, 50, 64.5), { w: 2.6 }), S(line(30, 72, 44, 73.8), { w: 2.6 }),
    A(line(70, 54.5, 90, 52), { w: 2.6 }), A(line(70, 64.5, 84, 62.8), { w: 2.6 }),
    W('M80 28L94 14L102 22L88 36L78 39Z'), S('M80 28L94 14L102 22L88 36L78 39Z'), AF('M94 14L102 22L98.6 25.4L90.6 17.4Z'),
    F(sparkle(28, 26, 4)),
  ] },
  { name: 'empty_sales', label: 'لا مبيعات في هذه الفترة', layers: [
    BG, W(rrect(24, 34, 68, 56, 10)), S(rrect(24, 34, 68, 56, 10)),
    SF(rrect(34, 72, 8, 8, 3)), SF(rrect(48, 70, 8, 10, 3)), SAF(rrect(62, 74, 8, 6, 3)), SF(rrect(76, 71, 8, 9, 3)),
    S(line(32, 80, 84, 80), { w: 2.4 }), A('M34 56C44 50 52 62 62 54S78 50 84 54', { w: 2.6 }),
    W(rrect(78, 18, 28, 26, 7)), S(rrect(78, 18, 28, 26, 7)), S(line(78, 26, 106, 26)), AF(rrect(90, 31, 7, 7, 2)),
    S(line(85, 14, 85, 21)), S(line(99, 14, 99, 21)), F(sparkle(20, 26, 4)),
  ] },
  { name: 'import_failed', label: 'تعذّر الاستيراد', layers: (() => {
    const DOC = 'M13.5 3H6.5A1.5 1.5 0 0 0 5 4.5V19.5A1.5 1.5 0 0 0 6.5 21H18.5V8Z';
    const k = 3.6, dx = 56 - 11.75 * k, dy = 92 - 21 * k;
    return [BG, W(tf(DOC, dx, dy, k)), S(tf(DOC, dx, dy, k)), S(tf('M13.5 3V6.5A1.5 1.5 0 0 0 15 8H18.5', dx, dy, k)),
      S(line(dx + 8 * k, dy + 11 * k, dx + 14 * k, dy + 11 * k), { w: 2.6 }), S(line(dx + 8 * k, dy + 14.5 * k, dx + 12 * k, dy + 14.5 * k), { w: 2.6 }),
      XF(circle(80, 80, 20)), AF(circle(80, 80, 15.5)), XF(rrect(77.6, 69.5, 4.8, 12.5, 2.4)), XF(circle(80, 88.5, 2.7)),
      F(sparkle(98, 30, 4))];
  })() },
  { name: 'welcome', label: 'أهلًا بك', layers: (() => {
    const c = cylinder(35, 16, 50, 79, { collarH: 14 });
    return [BG, SAF(circle(60, 60, 40)), ground(98, 26, 94), ...c.out, AF(flameIn(c.g, 2.1)),
      AF(sparkle(96, 26, 7)), F(sparkle(22, 36, 5)), SAF(circle(98, 74, 4)), SF(circle(18, 80, 4))];
  })() },
  { name: 'prices', label: 'الأسعار', layers: (() => {
    const tag = 'M3.5 5.2V11A2 2 0 0 0 4.1 12.4L12.4 20.7A2 2 0 0 0 15.2 20.7L20.7 15.2A2 2 0 0 0 20.7 12.4' +
      'L12.4 4.1A2 2 0 0 0 11 3.5H5.2A1.7 1.7 0 0 0 3.5 5.2Z';
    const k = 3.4, dx = 18, dy = 14;
    return [BG, W(tf(tag, dx, dy, k)), S(tf(tag, dx, dy, k)), AF(circle(dx + 8.1 * k, dy + 8.1 * k, 5.4)),
      A(line(dx + 11 * k, dy + 15 * k, dx + 15 * k, dy + 11 * k), { w: 3.6 }),
      W(ellipse(86, 86, 18, 7)), S(ellipse(86, 86, 18, 7)),
      W('M68 86V96C68 100 76 103 86 103C96 103 104 100 104 96V86'), S('M68 86V96C68 100 76 103 86 103C96 103 104 100 104 96V86'),
      SAF(ellipse(86, 86, 18, 7)), F(sparkle(100, 30, 5))];
  })() },
  { name: 'stock', label: 'المخزون', layers: (() => {
    const o = { stroke: 3.2 };
    const a = gas(10, 40, 30, 53, o), b = gas(45, 27, 30, 66, o), c = gas(80, 40, 30, 53, o);
    const frame = (g) => [W(g.collar + 'Z'), S(g.collar), F(g.valve), S(g.foot)];
    return [BG, ground(96, 6, 114),
      W(a.body), S(a.body), ...frame(a), AF(rrect(a.x + 6, a.bodyBottom - 16, a.w - 12, 11, 4)),
      W(b.body), F(b.body), ...frame(b), XF(flameIn(b, 1.7, -1.4)), AF(flameIn(b, 1.3)),
      W(c.body), S(c.body), ...frame(c), A(line(c.x + 8, c.bodyBottom - 6, c.x + c.w - 8, c.bodyBottom - 6)),
      F(sparkle(104, 22, 4.5))];
  })() },
  { name: 'lock', label: 'قفل التطبيق', layers: [
    BG, W('M60 18L92 30V58C92 78 78 92 60 100C42 92 28 78 28 58V30Z'), S('M60 18L92 30V58C92 78 78 92 60 100C42 92 28 78 28 58V30Z'),
    SAF('M60 26L84 35V58C84 73 74 84 60 91C46 84 36 73 36 58V35Z'),
    W(rrect(46, 54, 28, 22, 5)), S(rrect(46, 54, 28, 22, 5)), S('M52 54V48A8 8 0 0 1 68 48V54'),
    AF(circle(60, 63.5, 3.2)), A(line(60, 65, 60, 69.5)),
  ] },
  { name: 'day_done', label: 'إقفال اليوم', layers: [
    BG, ...confetti.slice(0, 5),
    W(rrect(28, 30, 64, 60, 10)), S(rrect(28, 30, 64, 60, 10)), SF(rrect(28, 30, 64, 16, 10)), S(line(28, 46, 92, 46)),
    S(line(44, 22, 44, 36)), S(line(76, 22, 76, 36)), A(line(46, 67, 56, 77, 75, 58), { w: 4.4 }),
  ] },
  { name: 'backup', label: 'النسخ الاحتياطي', layers: [
    BG, W(rrect(24, 30, 72, 18, 6)), S(rrect(24, 30, 72, 18, 6)),
    W('M30 48V86A8 8 0 0 0 38 94H82A8 8 0 0 0 90 86V48Z'), S('M30 48V86A8 8 0 0 0 38 94H82A8 8 0 0 0 90 86V48'),
    SF(rrect(24, 30, 72, 18, 6)), A(line(60, 84, 60, 60), { w: 4 }), A(line(50, 70, 60, 60, 70, 70), { w: 4 }),
    AF(sparkle(98, 22, 6)), F(sparkle(20, 26, 4)),
  ] },
];
