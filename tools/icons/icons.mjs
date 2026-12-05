// مكتبة أيقونات «أبو سمرة» — المصدر الوحيد لكل الأيقونات.
// الأدوار: s خط أساسي، a خط مميّز (لهب)، f تعبئة أساسية، af تعبئة مميّزة،
//          sf تعبئة ناعمة (شفافة)، saf تعبئة ناعمة مميّزة، x قصّ بخط، xf قصّ بتعبئة، w تعبئة بلون السطح.
import {
  circle, ellipse, rrect, line, poly, gas, flame, flameIn, innerFlame, gear, star, sparkle, tf, HANDSET, f,
} from './shapes.mjs';

const L = (r) => (d, o = {}) => ({ r, d, ...o });
const S = L('s'), A = L('a'), F = L('f'), AF = L('af'), SF = L('sf'), SAF = L('saf'), X = L('x'), XF = L('xf');

// ---------------------------------------------------------------- عناصر مكرّرة
const CYL = gas(6.5, 2.6, 11, 18.8);
// الهيكل المشترك: حلقة الحماية + الصمام + حلقة القاعدة
const cylFrame = (g, role = S) => [role(g.collar), F(g.valve), ...(g.foot ? [role(g.foot)] : [])];
const HOUSE = 'M3.5 10.6L11.1 4.3A1.4 1.4 0 0 1 12.9 4.3L20.5 10.6V19A2 2 0 0 1 18.5 21H5.5A2 2 0 0 1 3.5 19Z';
const DOOR = 'M9.5 21V15.5A1.5 1.5 0 0 1 11 14H13A1.5 1.5 0 0 1 14.5 15.5V21';
const FACTORY = 'M3 20V10.5L8 13.5V10.5L13 13.5V9.5H15.5V7H19V20A1 1 0 0 1 18 21H4A1 1 0 0 1 3 20Z';
const DOC = 'M13.5 3H6.5A1.5 1.5 0 0 0 5 4.5V19.5A1.5 1.5 0 0 0 6.5 21H11.5';
const DOC_FILL = 'M13.5 3H6.5A1.5 1.5 0 0 0 5 4.5V19.5A1.5 1.5 0 0 0 6.5 21H18.5V8Z';
const GEAR = gear(12, 12, 9.4, 7.1, 8, 8.5, 13.5);
const BARS = [rrect(4, 12.5, 4.2, 8, 1.4), rrect(9.9, 8, 4.2, 12.5, 1.4), rrect(15.8, 3.5, 4.2, 17, 1.4)];
const NOTE = rrect(2.5, 9, 19, 12, 2.2);
const TRASH_LID = line(4, 6.5, 20, 6.5);
const TRASH_HANDLE = 'M9 6.5V5A2 2 0 0 1 11 3H13A2 2 0 0 1 15 5V6.5';
const TRASH_CAN = 'M6 6.5L6.9 19.1A2 2 0 0 0 8.9 21H15.1A2 2 0 0 0 17.1 19.1L18 6.5';
const PERSON_HEAD = circle(9.5, 7.8, 3.5);
const PERSON_BODY = 'M3 20.5V19.8A5.5 5.5 0 0 1 8.5 14.3H10.5A5.5 5.5 0 0 1 16 19.8V20.5';
const BUBBLE = 'M12 3A9 9 0 0 1 12 21C10.5 21 9.1 20.6 7.9 20L3.5 21L4.6 16.9C3.6 15.5 3 13.8 3 12A9 9 0 0 1 12 3Z';
const TRAY = 'M4 14.5V18A2.5 2.5 0 0 0 6.5 20.5H17.5A2.5 2.5 0 0 0 20 18V14.5';

const rays = (cx, cy, r1, r2, n) => {
  const out = [];
  for (let i = 0; i < n; i++) {
    const a = (i * 360 / n) * Math.PI / 180;
    out.push(line(cx + r1 * Math.sin(a), cy - r1 * Math.cos(a), cx + r2 * Math.sin(a), cy - r2 * Math.cos(a)));
  }
  return out.join('');
};

// ---------------------------------------------------------------- الأيقونات
export const icons = [
  // ======== الهوية والمخزون
  { name: 'logo', label: 'الشعار', group: 'الهوية والمخزون', layers: [
    SF(CYL.body), S(CYL.body), ...cylFrame(CYL), AF(flameIn(CYL, 0.56)),
  ] },
  { name: 'cylinder', label: 'اسطوانة', group: 'الهوية والمخزون', layers: [
    SF(CYL.body), S(CYL.body), ...cylFrame(CYL), A(CYL.seam),
  ] },
  { name: 'cylinder_full', label: 'اسطوانة ممتلئة', group: 'الهوية والمخزون', layers: [
    F(CYL.body), ...cylFrame(CYL), XF(flameIn(CYL, 0.62, -0.35)), AF(flameIn(CYL, 0.46)),
  ] },
  { name: 'cylinder_empty', label: 'اسطوانة فارغة', group: 'الهوية والمخزون', layers: [
    S(CYL.body), ...cylFrame(CYL), A(line(9.6, CYL.bodyBottom - 2.4, 14.4, CYL.bodyBottom - 2.4)),
  ] },
  { name: 'cylinder_customer', label: 'اسطوانة عند الزبون', group: 'الهوية والمخزون', layers: (() => {
    const g = gas(2.5, 4, 9.4, 17.4);
    return [SF(g.body), S(g.body), ...cylFrame(g),
      A(circle(17.3, 10.4, 2.6)), A('M12.9 20.6V20A4.4 4.4 0 0 1 21.7 20V20.6')];
  })() },
  { name: 'cylinder_warning', label: 'مخزون منخفض', group: 'الهوية والمخزون', layers: (() => {
    const g = gas(3.5, 2.6, 11, 18.8);
    return [SF(g.body), S(g.body), ...cylFrame(g), XF(circle(17.5, 17.5, 6.3)),
      AF(circle(17.5, 17.5, 4.6)), XF(rrect(16.65, 14.5, 1.7, 3.9, 0.85)), XF(circle(17.5, 20.1, 0.95))];
  })() },
  { name: 'flame', label: 'لهب', group: 'الهوية والمخزون', layers: [
    SF(flame(12, 2.3, 1.36)), S(flame(12, 2.3, 1.36)), AF(innerFlame(12, 10.4, 1.15)),
  ] },
  { name: 'valve', label: 'صمام', group: 'الهوية والمخزون', layers: [
    SF('M4 21V18.5A6.5 6.5 0 0 1 10.5 12H13.5A6.5 6.5 0 0 1 20 18.5V21Z'),
    S('M4 21V18.5A6.5 6.5 0 0 1 10.5 12H13.5A6.5 6.5 0 0 1 20 18.5V21'),
    S(rrect(9.4, 7.2, 5.2, 4.8, 1.1)), A(line(14.6, 9.6, 18.2, 9.6)), A(line(18.2, 8, 18.2, 11.2)),
    S(line(12, 7.2, 12, 5.2)), SAF(ellipse(12, 4.1, 4.4, 1.5)), A(ellipse(12, 4.1, 4.4, 1.5)),
  ] },

  // ======== العمليات
  { name: 'sale', label: 'بيع', group: 'العمليات', layers: (() => {
    const tag = 'M3.5 5.2V11A2 2 0 0 0 4.1 12.4L12.4 20.7A2 2 0 0 0 15.2 20.7L20.7 15.2A2 2 0 0 0 20.7 12.4' +
      'L12.4 4.1A2 2 0 0 0 11 3.5H5.2A1.7 1.7 0 0 0 3.5 5.2Z';
    return [SF(tag), S(tag), AF(circle(8.1, 8.1, 1.7)), A(line(11.5, 14.5, 14.5, 11.5))];
  })() },
  { name: 'payment', label: 'تسديد / قبض', group: 'العمليات', layers: [
    SF(NOTE), S(NOTE), S(circle(12, 15, 2.6)), F(circle(6, 15, 0.95)), F(circle(18, 15, 0.95)),
    A(line(12, 2.6, 12, 6.8)), A(line(9.6, 4.6, 12, 7, 14.4, 4.6)),
  ] },
  { name: 'factory_payment', label: 'دفعة للمعمل', group: 'العمليات', layers: [
    SF(NOTE), S(NOTE), S(circle(12, 15, 2.6)), F(circle(6, 15, 0.95)), F(circle(18, 15, 0.95)),
    A(line(12, 7, 12, 2.8)), A(line(9.6, 5, 12, 2.6, 14.4, 5)),
  ] },
  { name: 'refill', label: 'تعبئة', group: 'العمليات', layers: (() => {
    const g = gas(2.6, 2.8, 10, 18.6);
    return [SF(g.body), S(g.body), ...cylFrame(g), AF(flameIn(g, 0.42)),
      A(line(15, 8.8, 20.8, 8.8)), A(line(18.4, 6.4, 20.8, 8.8, 18.4, 11.2)),
      A(line(20.8, 16.2, 15, 16.2)), A(line(17.4, 13.8, 15, 16.2, 17.4, 18.6))];
  })() },
  { name: 'truck', label: 'توصيل', group: 'العمليات', layers: [
    SF(rrect(2, 5.5, 12, 11, 1.6)), S(rrect(2, 5.5, 12, 11, 1.6)),
    S('M14 9H17.6A1.6 1.6 0 0 1 18.9 9.7L21.2 12.9A1.6 1.6 0 0 1 21.5 13.8V16.5H14'),
    XF(circle(6.5, 18.3, 3.3)), XF(circle(17.3, 18.3, 3.3)),
    S(circle(6.5, 18.3, 2.1)), S(circle(17.3, 18.3, 2.1)),
    A(rrect(4.7, 8.4, 2.6, 5.4, 1.2)), A(rrect(8.7, 8.4, 2.6, 5.4, 1.2)),
  ] },
  { name: 'exchange', label: 'تبديل فارغ بممتلئ', group: 'العمليات', layers: (() => {
    const o = { foot: false, collarH: 2.6, valveW: 1.5 };
    const l = gas(3, 7, 7.5, 11.2, o), r = gas(13.5, 7, 7.5, 11.2, o);
    return [S(l.body), S(l.collar), F(l.valve), F(r.body), S(r.collar), F(r.valve),
      A('M6.8 5.4C8.6 2.5 15.4 2.5 17.2 5.4'), A(line(14.9, 5.7, 17.3, 5.6, 17.7, 3.2)),
      A('M17.2 20.2C15.4 23 8.6 23 6.8 20.2'), A(line(9.1, 19.9, 6.7, 20, 6.3, 22.4))];
  })() },
  { name: 'receipt', label: 'إيصال', group: 'العمليات', layers: (() => {
    const p = 'M6 3.5H18V20.5L16 19L14 20.5L12 19L10 20.5L8 19L6 20.5Z';
    return [SF(p), S(p), S(line(9, 8, 15, 8)), S(line(9, 11.5, 15, 11.5)), A(line(9, 15, 12.5, 15))];
  })() },
  { name: 'ledger', label: 'دفتر الحسابات', group: 'العمليات', layers: (() => {
    const cover = 'M5 18.5V5.5A2.5 2.5 0 0 1 7.5 3H19V16H7.5A2.5 2.5 0 0 0 5 18.5Z';
    return [SF(cover), S(cover), S('M5 18.5A2.5 2.5 0 0 0 7.5 21H19V16'),
      S(line(8.5, 7.5, 12, 7.5)), S(line(8.5, 11, 13, 11)), AF(poly(14.5, 3, 17.5, 3, 17.5, 9.5, 16, 8.3, 14.5, 9.5))];
  })() },

  // ======== الأشخاص والأماكن
  { name: 'customer', label: 'زبون', group: 'الأشخاص والأماكن', layers: [
    SF(circle(12, 7.8, 3.6)), S(circle(12, 7.8, 3.6)),
    A('M5 20.5V19.8A5.6 5.6 0 0 1 10.6 14.2H13.4A5.6 5.6 0 0 1 19 19.8V20.5'),
  ] },
  { name: 'customers', label: 'الزبائن', group: 'الأشخاص والأماكن', layers: [
    SF(PERSON_HEAD), S(PERSON_HEAD), S(PERSON_BODY),
    A('M15.3 4.6A3.2 3.2 0 0 1 15.3 11'), A('M18.3 14.4A5 5 0 0 1 21.5 19V20.5'),
  ] },
  { name: 'customer_add', label: 'زبون جديد', group: 'الأشخاص والأماكن', layers: [
    SF(PERSON_HEAD), S(PERSON_HEAD), S(PERSON_BODY), A(line(19, 7.5, 19, 13.5)), A(line(16, 10.5, 22, 10.5)),
  ] },
  { name: 'area', label: 'منطقة / قرية', group: 'الأشخاص والأماكن', layers: (() => {
    const pin = 'M12 21.5C12 21.5 18.5 15.4 18.5 10A6.5 6.5 0 0 0 5.5 10C5.5 15.4 12 21.5 12 21.5Z';
    return [SF(pin), S(pin), AF(circle(12, 10, 2.4))];
  })() },
  { name: 'factory', label: 'معمل', group: 'الأشخاص والأماكن', layers: [
    SF(FACTORY), S(FACTORY), F(rrect(6, 16, 2.2, 2.2, 0.6)), F(rrect(10.4, 16, 2.2, 2.2, 0.6)),
    AF(flame(17.25, 1.3, 0.34)),
  ] },
  { name: 'agent', label: 'وكيل', group: 'الأشخاص والأماكن', layers: (() => {
    const g = gas(15.2, 10.4, 6.3, 10.8, { foot: false, collarH: 2.4 });
    return [SF(circle(9.3, 7.6, 3.4)), S(circle(9.3, 7.6, 3.4)),
      S('M2.8 20.5V19.7A5.4 5.4 0 0 1 8.2 14.3H10.4A5.4 5.4 0 0 1 12.6 14.8'),
      SAF(g.body), A(g.body), A(g.collar), AF(g.valve)];
  })() },

  // ======== المال والتحليل
  { name: 'debt', label: 'دين', group: 'المال والتحليل', layers: [
    SF(DOC_FILL), S(DOC), S('M13.5 3L18.5 8V11.2'), S('M13.5 3V6.5A1.5 1.5 0 0 0 15 8H18.5'),
    S(line(8, 11, 13, 11)), S(line(8, 14.5, 10.8, 14.5)),
    AF(circle(17, 17, 4.6)), X(line(15, 17, 19, 17)),
  ] },
  { name: 'paid', label: 'مسدّد', group: 'المال والتحليل', layers: [
    SF(DOC_FILL), S(DOC), S('M13.5 3L18.5 8V11.2'), S('M13.5 3V6.5A1.5 1.5 0 0 0 15 8H18.5'),
    S(line(8, 11, 13, 11)), S(line(8, 14.5, 10.8, 14.5)),
    AF(circle(17, 17, 4.6)), X(line(15, 17.1, 16.5, 18.6, 19.1, 15.8)),
  ] },
  { name: 'wallet', label: 'محفظة', group: 'المال والتحليل', layers: [
    SF(rrect(3.5, 6.5, 17, 14, 2.5)), S(rrect(3.5, 6.5, 17, 14, 2.5)),
    S('M6.2 6.5L15.4 3.5A1.5 1.5 0 0 1 17.4 4.9V6.5'),
    S('M20.5 10.8H16.8A2.7 2.7 0 0 0 16.8 16.2H20.5'), AF(circle(16.9, 13.5, 1.05)),
  ] },
  { name: 'coins', label: 'مبالغ', group: 'المال والتحليل', layers: [
    SAF(ellipse(12, 6.6, 7, 2.8)), A(ellipse(12, 6.6, 7, 2.8)),
    S('M5 6.6V11.6C5 13.1 8.1 14.4 12 14.4C15.9 14.4 19 13.1 19 11.6V6.6'),
    S('M5 11.6V16.6C5 18.1 8.1 19.4 12 19.4C15.9 19.4 19 18.1 19 16.6V11.6'),
  ] },
  { name: 'percent', label: 'نسبة', group: 'المال والتحليل', layers: [
    S(line(18.5, 5.5, 5.5, 18.5)), SAF(circle(7.2, 7.2, 2.5)), A(circle(7.2, 7.2, 2.5)),
    SAF(circle(16.8, 16.8, 2.5)), A(circle(16.8, 16.8, 2.5)),
  ] },
  { name: 'chart', label: 'تقارير', group: 'المال والتحليل', layers: [
    S(BARS[0]), S(BARS[1]), SAF(BARS[2]), A(BARS[2]),
  ] },
  { name: 'trend_up', label: 'صعود', group: 'المال والتحليل', layers: [
    S(line(3, 17, 9, 11, 13, 15, 20.5, 7.5)), A(line(15, 7, 21, 7, 21, 13)),
  ] },
  { name: 'trend_down', label: 'هبوط', group: 'المال والتحليل', layers: [
    S(line(3, 7, 9, 13, 13, 9, 20.5, 16.5)), A(line(21, 11, 21, 17, 15, 17)),
  ] },
  { name: 'profit', label: 'ربح', group: 'المال والتحليل', layers: [
    SF(circle(12, 12, 8.8)), S(circle(12, 12, 8.8)),
    A(line(12, 16.6, 12, 7.6)), A(line(8.6, 11, 12, 7.6, 15.4, 11)),
  ] },
  { name: 'calendar', label: 'تقويم', group: 'المال والتحليل', layers: [
    SF(rrect(3.5, 5, 17, 15.5, 2.5)), S(rrect(3.5, 5, 17, 15.5, 2.5)), S(line(3.5, 10, 20.5, 10)),
    S(line(8, 3, 8, 7)), S(line(16, 3, 16, 7)), AF(rrect(13.3, 13, 3.7, 3.7, 1)),
  ] },
  { name: 'day_close', label: 'إقفال اليوم', group: 'المال والتحليل', layers: [
    SF(rrect(3.5, 5, 17, 15.5, 2.5)), S(rrect(3.5, 5, 17, 15.5, 2.5)), S(line(3.5, 10, 20.5, 10)),
    S(line(8, 3, 8, 7)), S(line(16, 3, 16, 7)), A(line(8.8, 15.2, 11, 17.4, 15.3, 13.1)),
  ] },
  { name: 'clock', label: 'عمر الدين', group: 'المال والتحليل', layers: [
    SF(circle(12, 12, 8.6)), S(circle(12, 12, 8.6)), A(line(12, 7.4, 12, 12, 15.2, 14)),
  ] },

  // ======== الإجراءات
  { name: 'add', label: 'إضافة', group: 'الإجراءات', layers: [S(line(12, 5, 12, 19)), S(line(5, 12, 19, 12))] },
  { name: 'minus', label: 'إنقاص', group: 'الإجراءات', layers: [S(line(5, 12, 19, 12))] },
  { name: 'search', label: 'بحث', group: 'الإجراءات', layers: [
    SF(circle(10.5, 10.5, 6.5)), S(circle(10.5, 10.5, 6.5)), A(line(15.4, 15.4, 20, 20)),
  ] },
  { name: 'filter', label: 'فلتر', group: 'الإجراءات', layers: (() => {
    const p = 'M4.5 4H19.5L14 11.5V18.5L10 20.5V11.5Z';
    return [SF(p), S(p), A(line(10, 11.5, 14, 11.5))];
  })() },
  { name: 'sort', label: 'ترتيب', group: 'الإجراءات', layers: [
    S(line(8, 20, 8, 4)), S(line(4.5, 7.5, 8, 4, 11.5, 7.5)), A(line(16, 4, 16, 20)), A(line(12.5, 16.5, 16, 20, 19.5, 16.5)),
  ] },
  { name: 'edit', label: 'تعديل', group: 'الإجراءات', layers: (() => {
    const p = 'M15 4.5L19.5 9L9 19.5L4 20L4.5 15Z';
    return [SF(p), S(p), S(line(12.8, 6.7, 17.3, 11.2)), A(line(13.5, 20, 20, 20))];
  })() },
  { name: 'delete', label: 'حذف', group: 'الإجراءات', layers: [
    SF(TRASH_CAN + 'Z'), S(TRASH_LID), S(TRASH_HANDLE), S(TRASH_CAN), A(line(10, 10.5, 10, 17)), A(line(14, 10.5, 14, 17)),
  ] },
  { name: 'restore_trash', label: 'المحذوفات', group: 'الإجراءات', layers: [
    SF(TRASH_CAN + 'Z'), S(TRASH_LID), S(TRASH_HANDLE), S(TRASH_CAN),
    A(line(12, 17.5, 12, 10.5)), A(line(9.6, 12.9, 12, 10.5, 14.4, 12.9)),
  ] },
  { name: 'call', label: 'اتصال', group: 'الإجراءات', layers: [
    SF(HANDSET), S(HANDSET), A('M14.6 3.4A6.3 6.3 0 0 1 20.6 9.4'), A('M14.6 6.9A2.8 2.8 0 0 1 17.1 9.4'),
  ] },
  { name: 'whatsapp', label: 'واتساب', group: 'الإجراءات', layers: [
    SF(BUBBLE), S(BUBBLE), AF(tf(HANDSET, 6.95, 6.95, 0.42)),
  ] },
  { name: 'message', label: 'رسالة', group: 'الإجراءات', layers: (() => {
    const p = 'M12 3.8C16.9 3.8 20.5 7.1 20.5 11.3C20.5 15.5 16.9 18.8 12 18.8C11 18.8 10.1 18.7 9.2 18.4' +
      'L4.5 20.4L5.6 16.3C4.3 14.9 3.5 13.2 3.5 11.3C3.5 7.1 7.1 3.8 12 3.8Z';
    return [SF(p), S(p), AF(circle(8.3, 11.3, 1.15)), AF(circle(12, 11.3, 1.15)), AF(circle(15.7, 11.3, 1.15))];
  })() },
  { name: 'share', label: 'مشاركة', group: 'الإجراءات', layers: [
    S(line(8.7, 10.7, 15.3, 6.8)), S(line(8.7, 13.3, 15.3, 17.2)),
    SAF(circle(17.5, 5.6, 2.6)), A(circle(17.5, 5.6, 2.6)), SAF(circle(6.5, 12, 2.6)), A(circle(6.5, 12, 2.6)),
    SAF(circle(17.5, 18.4, 2.6)), A(circle(17.5, 18.4, 2.6)),
  ] },
  { name: 'export', label: 'تصدير', group: 'الإجراءات', layers: [
    S(TRAY), A(line(12, 15, 12, 3.6)), A(line(7.8, 7.8, 12, 3.6, 16.2, 7.8)),
  ] },
  { name: 'import', label: 'استيراد', group: 'الإجراءات', layers: [
    S(TRAY), A(line(12, 3.6, 12, 15)), A(line(7.8, 10.8, 12, 15, 16.2, 10.8)),
  ] },
  { name: 'backup', label: 'نسخ احتياطي', group: 'الإجراءات', layers: [
    SF(rrect(3, 4, 18, 5, 1.6)), S(rrect(3, 4, 18, 5, 1.6)), S('M4.8 9V18.5A2 2 0 0 0 6.8 20.5H17.2A2 2 0 0 0 19.2 18.5V9'),
    A(line(12, 17.5, 12, 12.2)), A(line(9.7, 14.5, 12, 12.2, 14.3, 14.5)),
  ] },
  { name: 'restore', label: 'استعادة', group: 'الإجراءات', layers: [
    SF(circle(12, 12, 8.2)), S('M5.4 7.2A8.2 8.2 0 1 1 3.8 12'), S(line(5.1, 3.3, 5.4, 7.3, 9.4, 7.1)),
    A(line(12, 8, 12, 12, 14.8, 13.8)),
  ] },
  { name: 'update', label: 'تحديث', group: 'الإجراءات', layers: [
    SF(circle(12, 12, 8)),
    S('M4.5 9.3A8 8 0 0 1 19.5 9.3'), S(line(21.2, 5.7, 19.5, 9.3, 15.9, 7.6)),
    S('M19.5 14.7A8 8 0 0 1 4.5 14.7'), S(line(2.8, 18.3, 4.5, 14.7, 8.1, 16.4)),
    A(line(12, 8.2, 12, 15)), A(line(9.2, 12.6, 12, 15.4, 14.8, 12.6)),
  ] },
  { name: 'lock', label: 'قفل', group: 'الإجراءات', layers: [
    SF(rrect(4.5, 10, 15, 11, 2.6)), S(rrect(4.5, 10, 15, 11, 2.6)), S('M8 10V7.5A4 4 0 0 1 16 7.5V10'),
    AF(circle(12, 14.6, 1.55)), A(line(12, 15.4, 12, 17.6)),
  ] },
  { name: 'fingerprint', label: 'بصمة', group: 'الإجراءات', layers: [
    S('M5.8 7.4A8 8 0 0 1 18.2 7.4'), S('M4.3 13.2A7.8 7.8 0 0 1 4.6 10.4'),
    S('M7.4 20A12.8 12.8 0 0 1 6.6 15.4V14.6A5.4 5.4 0 0 1 17.4 14.6V15.6'),
    S('M10.2 21A10.6 10.6 0 0 1 9.4 17V14.8A2.6 2.6 0 0 1 14.6 14.8V17.2A9 9 0 0 0 15.2 20.4'),
    A('M12 14.9V17.4A7.6 7.6 0 0 0 12.8 20.8'), S('M19.7 12A9 9 0 0 1 19.9 13.6'),
  ] },
  { name: 'settings', label: 'الإعدادات', group: 'التنقل', layers: [
    SF(GEAR), S(GEAR), SAF(circle(12, 12, 3)), A(circle(12, 12, 3)),
  ] },
  { name: 'bell', label: 'تنبيه', group: 'الإجراءات', layers: (() => {
    const p = 'M6 16.5V11A6 6 0 0 1 18 11V16.5L19.5 18.5H4.5Z';
    return [SF(p), S(p), S(line(12, 3, 12, 5)), A('M10 20.6A2 2 0 0 0 14 20.6')];
  })() },
  { name: 'success', label: 'نجاح', group: 'الحالات', layers: [
    SF(circle(12, 12, 9)), S(circle(12, 12, 9)), A(line(8, 12.3, 10.8, 15, 16.2, 9.6)),
  ] },
  { name: 'warning', label: 'تحذير', group: 'الحالات', layers: (() => {
    const p = 'M10.3 4.3A2 2 0 0 1 13.7 4.3L21.2 17.2A2 2 0 0 1 19.5 20.2H4.5A2 2 0 0 1 2.8 17.2Z';
    return [SF(p), S(p), A(line(12, 9.6, 12, 13.6)), AF(circle(12, 16.7, 1.15))];
  })() },
  { name: 'info', label: 'معلومات', group: 'الحالات', layers: [
    SF(circle(12, 12, 9)), S(circle(12, 12, 9)), A(line(12, 11, 12, 16.4)), AF(circle(12, 7.8, 1.15)),
  ] },
  { name: 'undo', label: 'تراجع', group: 'الإجراءات', mirror: true, layers: [
    S('M4 9.5H14.5A5.5 5.5 0 0 1 14.5 20.5H10'), A(line(8.5, 5, 4, 9.5, 8.5, 14)),
  ] },
  { name: 'note', label: 'ملاحظة', group: 'الإجراءات', layers: (() => {
    const p = 'M5 5.5A2 2 0 0 1 7 3.5H17A2 2 0 0 1 19 5.5V14.5L14 20.5H7A2 2 0 0 1 5 18.5Z';
    return [SF(p), S(p), S('M19 14.5H15.5A1.5 1.5 0 0 0 14 16V20.5'), A(line(8.5, 8.5, 15.5, 8.5)), A(line(8.5, 12, 13, 12))];
  })() },
  { name: 'document', label: 'مستند PDF', group: 'الإجراءات', layers: [
    SF(DOC_FILL), S(DOC_FILL), S('M13.5 3V6.5A1.5 1.5 0 0 0 15 8H18.5'),
    A(line(8, 12, 15.5, 12)), A(line(8, 15.5, 15.5, 15.5)), A(line(8, 19, 12, 19)),
  ] },
  { name: 'image', label: 'صورة', group: 'الإجراءات', layers: [
    SF(rrect(3.5, 4.5, 17, 15, 2.5)), S(rrect(3.5, 4.5, 17, 15, 2.5)),
    S(line(4.2, 17.6, 8.6, 13.2, 12.4, 17, 15, 14.4, 19.8, 19)), AF(circle(15.4, 9.3, 1.8)),
  ] },
  { name: 'backspace', label: 'مسح', group: 'الإجراءات', mirror: true, layers: (() => {
    const p = 'M8.6 5H18.5A2 2 0 0 1 20.5 7V17A2 2 0 0 1 18.5 19H8.6A1.5 1.5 0 0 1 7.5 18.5L3 12L7.5 5.5A1.5 1.5 0 0 1 8.6 5Z';
    return [SF(p), S(p), A(line(11.6, 9.6, 16.4, 14.4)), A(line(16.4, 9.6, 11.6, 14.4))];
  })() },
  { name: 'star', label: 'الأفضل', group: 'الإجراءات', layers: [
    SAF(star(12, 12.6, 9, 4.3)), A(star(12, 12.6, 9, 4.3)),
  ] },
  { name: 'sparkle', label: 'جديد', group: 'الإجراءات', layers: [
    AF(sparkle(10.5, 13, 7.2)), F(sparkle(18.2, 5.2, 2.9)),
  ] },
  { name: 'sun', label: 'فاتح', group: 'المظهر', layers: [
    SAF(circle(12, 12, 4.2)), A(circle(12, 12, 4.2)), S(rays(12, 12, 7, 9.2, 8)),
  ] },
  { name: 'moon', label: 'داكن', group: 'المظهر', layers: (() => {
    const p = 'M20 14.6A8.5 8.5 0 1 1 9.4 4A6.8 6.8 0 0 0 20 14.6Z';
    return [SF(p), S(p), AF(sparkle(17.4, 5.4, 2.4))];
  })() },
  { name: 'theme_auto', label: 'حسب النظام', group: 'المظهر', layers: [
    S(circle(12, 12, 8.6)), AF('M12 3.4A8.6 8.6 0 0 1 12 20.6Z'),
  ] },
  { name: 'palette', label: 'معرض التصميم', group: 'المظهر', layers: (() => {
    const p = 'M12 3.5A8.5 8.5 0 0 0 12 20.5C13.4 20.5 14 19.4 13.5 18.3C13 17.2 13.7 16 15 16H17A3.5 3.5 0 0 0 20.5 12.5C20.5 7.5 16.7 3.5 12 3.5Z';
    return [SF(p), S(p), AF(circle(7.9, 11.6, 1.35)), AF(circle(10.4, 7.6, 1.35)), AF(circle(14.9, 7.9, 1.35))];
  })() },

  // ======== أدوات الواجهة
  { name: 'arrow_back', label: 'رجوع', group: 'الواجهة', mirror: true, layers: [
    S(line(19.5, 12, 4.8, 12)), S(line(10.8, 5.8, 4.5, 12, 10.8, 18.2)),
  ] },
  { name: 'chevron_end', label: 'التالي', group: 'الواجهة', mirror: true, layers: [S(line(9.5, 5.5, 16, 12, 9.5, 18.5))] },
  { name: 'chevron_start', label: 'السابق', group: 'الواجهة', mirror: true, layers: [S(line(14.5, 5.5, 8, 12, 14.5, 18.5))] },
  { name: 'chevron_down', label: 'قائمة', group: 'الواجهة', layers: [S(line(6, 9.5, 12, 15.5, 18, 9.5))] },
  { name: 'chevron_up', label: 'طيّ', group: 'الواجهة', layers: [S(line(6, 14.5, 12, 8.5, 18, 14.5))] },
  { name: 'close', label: 'إغلاق', group: 'الواجهة', layers: [S(line(6.5, 6.5, 17.5, 17.5)), S(line(17.5, 6.5, 6.5, 17.5))] },
  { name: 'check', label: 'تم', group: 'الواجهة', layers: [S(line(5, 12.5, 9.8, 17.2, 19, 7.5))] },
  { name: 'more', label: 'المزيد', group: 'الواجهة', layers: [F(circle(12, 5.5, 1.7)), F(circle(12, 12, 1.7)), F(circle(12, 18.5, 1.7))] },
  { name: 'grid', label: 'معرض الأيقونات', group: 'الواجهة', layers: [
    S(rrect(3.5, 3.5, 7, 7, 1.8)), S(rrect(13.5, 3.5, 7, 7, 1.8)), S(rrect(3.5, 13.5, 7, 7, 1.8)),
    SAF(rrect(13.5, 13.5, 7, 7, 1.8)), A(rrect(13.5, 13.5, 7, 7, 1.8)),
  ] },

  // ======== التنقل (مفرّغ + معبّأ)
  { name: 'home', label: 'الرئيسية', group: 'التنقل', layers: [SF(HOUSE), S(HOUSE), A(DOOR)] },
  { name: 'home_fill', label: 'الرئيسية (محدد)', group: 'التنقل', layers: [
    F(HOUSE + DOOR + 'Z', { eo: true }), AF('M10.6 21V16A.9.9 0 0 1 11.5 15.1H12.5A.9.9 0 0 1 13.4 16V21Z'),
  ] },
  { name: 'customers_fill', label: 'الزبائن (محدد)', group: 'التنقل', layers: [
    AF(circle(15.6, 7.9, 3.1)), AF('M14.6 14H17A4.6 4.6 0 0 1 21.6 18.6V20.2A.8.8 0 0 1 20.8 21H15Z'),
    XF(circle(9.5, 7.8, 5)), X(PERSON_BODY, { w: 3.4 }),
    F(PERSON_HEAD), F('M3 20.2V19.8A5.5 5.5 0 0 1 8.5 14.3H10.5A5.5 5.5 0 0 1 16 19.8V20.2A.8.8 0 0 1 15.2 21H3.8A.8.8 0 0 1 3 20.2Z'),
  ] },
  { name: 'factory_fill', label: 'المعامل (محدد)', group: 'التنقل', layers: [
    F(FACTORY + rrect(6, 16, 2.2, 2.2, 0.6) + rrect(10.4, 16, 2.2, 2.2, 0.6), { eo: true }),
    AF(flame(17.25, 1.3, 0.34)),
  ] },
  { name: 'chart_fill', label: 'التقارير (محدد)', group: 'التنقل', layers: [
    F(BARS[0]), F(BARS[1]), AF(BARS[2]),
  ] },
  { name: 'settings_fill', label: 'الإعدادات (محدد)', group: 'التنقل', layers: [
    F(GEAR + circle(12, 12, 3.1), { eo: true }), AF(circle(12, 12, 1.5)),
  ] },
];

export { f };
