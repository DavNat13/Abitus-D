// Inline styles for mail clients. Colors come from the design tokens (05b-UI-TOKENS.md).
import type { CSSProperties } from 'react';

const INK = '#0f1633';
const BLUE = '#0135A8';
const NAVY = '#001763';
const SOFT = '#f5f3fd';
const MUTED = '#5d6379';
const WHITE = '#ffffff';
const FONT = 'Roboto, -apple-system, "Segoe UI", Helvetica, Arial, sans-serif';

const text = (size: number, color: string = INK): CSSProperties => ({
  color,
  fontSize: `${String(size)}px`,
  lineHeight: '1.6',
  margin: 0,
});

const box = (background: string, bar: string): CSSProperties => ({
  backgroundColor: background,
  borderLeft: `4px solid ${bar}`,
  padding: '13px 16px',
});

export const styles = {
  body: { backgroundColor: SOFT, margin: 0, padding: '24px 0', fontFamily: FONT },
  container: { maxWidth: '600px', backgroundColor: WHITE, borderRadius: '18px', overflow: 'hidden' },
  banner: { display: 'block', width: '100%', height: 'auto', backgroundColor: NAVY },
  hero: { backgroundColor: NAVY, padding: '6px 32px 30px' },
  tag: { ...text(13, '#8fb0ff'), fontWeight: 700 },
  tagWarn: { ...text(13, '#ffb547'), fontWeight: 700 },
  title: { color: WHITE, fontSize: '29px', lineHeight: '1.2', fontWeight: 700, margin: '4px 0 10px' },
  lead: text(16, '#c5cdf0'),
  bar: { backgroundColor: BLUE, height: '5px', lineHeight: '5px', fontSize: '1px' },
  barWarn: { backgroundColor: '#e8920c', height: '5px', lineHeight: '5px', fontSize: '1px' },
  content: { padding: '28px 32px' },
  heading: { color: NAVY, fontSize: '18px', fontWeight: 700, margin: '6px 0 16px' },
  paragraph: { ...text(15), margin: '0 0 14px' },
  codeBox: {
    backgroundColor: SOFT,
    borderBottom: `3px solid ${BLUE}`,
    borderRadius: '14px',
    margin: '0 0 14px',
    padding: '18px 8px',
    textAlign: 'center',
  },
  code: { ...text(34, NAVY), fontWeight: 700, letterSpacing: '10px', lineHeight: '1.3' },
  table: { backgroundColor: SOFT, borderRadius: '14px', margin: '4px 0 20px', padding: '4px 18px' },
  cell: { padding: '11px 0', borderBottom: '1px solid #e3e0f2', verticalAlign: 'top' },
  cellName: text(14, MUTED),
  cellValue: { ...text(14), fontWeight: 700, textAlign: 'right' },
  badgeCell: { width: '44px', verticalAlign: 'top', paddingBottom: '16px' },
  badge: {
    width: '30px',
    height: '30px',
    lineHeight: '30px',
    borderRadius: '15px',
    backgroundColor: BLUE,
    color: WHITE,
    fontSize: '14px',
    fontWeight: 700,
    textAlign: 'center',
  },
  stepCell: { paddingBottom: '16px', verticalAlign: 'top' },
  stepTitle: { ...text(15), fontWeight: 700 },
  stepText: text(14, MUTED),
  stepWhere: text(13, BLUE),
  buttonBox: { textAlign: 'center', margin: '4px 0 24px' },
  button: {
    backgroundColor: BLUE,
    color: WHITE,
    borderRadius: '12px',
    fontSize: '16px',
    fontWeight: 700,
    padding: '15px 34px',
    textDecoration: 'none',
  },
  note: box(SOFT, BLUE),
  noteWarn: box('#fff6e5', '#b45f06'),
  noteText: text(14),
  footerBox: { backgroundColor: NAVY, padding: '22px 32px' },
  footerLogo: { display: 'block', margin: '0 0 10px' },
  footer: text(13, '#c5cdf0'),
} satisfies Record<string, CSSProperties>;
