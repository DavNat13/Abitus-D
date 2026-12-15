// Renders a template in a language to subject, HTML, plain text and its inline images.
import { render } from '@react-email/render';
import { createElement } from 'react';
import type { MailLocale, MailPayloads, MailTemplate } from '../modules/mail/mail-catalog.js';
import { BRAND_IMAGES } from './components/brand-images.js';
import { StandardMail } from './standard-mail.js';
import { en } from './texts/en.js';
import { es } from './texts/es.js';
import { fillPlaceholders, type MailTexts, type TemplateTexts } from './texts/mail-texts.js';

const TEXTS: Record<MailLocale, MailTexts> = { es, en };

export interface RenderedMail {
  readonly subject: string;
  readonly html: string;
  readonly text: string;
  readonly images: typeof BRAND_IMAGES;
}

interface OptionalPayload {
  readonly code?: string;
  readonly downloadUrl?: string;
  readonly features?: readonly string[];
}

function fill(t: TemplateTexts, values: Record<string, string>): TemplateTexts {
  const f = (text: string) => fillPlaceholders(text, values);
  return {
    ...t,
    subject: f(t.subject),
    tag: f(t.tag),
    title: f(t.title),
    paragraphs: t.paragraphs.map(f),
    ...(t.rows === undefined ? {} : { rows: t.rows.map(([a, b]) => [f(a), f(b)] as const) }),
  };
}

export async function renderMail<T extends MailTemplate>(
  template: T,
  locale: MailLocale,
  payload: MailPayloads[T],
): Promise<RenderedMail> {
  const texts = TEXTS[locale];
  const { code, downloadUrl, features = [] } = payload as OptionalPayload;
  const values = Object.fromEntries(
    Object.entries(payload).filter((e): e is [string, string] => typeof e[1] === 'string'),
  );
  const filled = fill(texts.templates[template], values);
  // What is new in a version comes with its release, one line each.
  const t =
    features.length === 0 ? filled : { ...filled, rows: features.map((line) => [line, ''] as const) };
  const news = template === 'update_available';
  const element = createElement(StandardMail, {
    lang: locale,
    appName: texts.appName,
    texts: t,
    code,
    button: t.button && downloadUrl ? { label: t.button, href: downloadUrl } : undefined,
    footerLines: [texts.footerSupport, texts.footerPrivacy, ...(news ? [texts.footerStopNews] : [])],
  });
  const [html, text] = await Promise.all([render(element), render(element, { plainText: true })]);
  return { subject: t.subject, html, text, images: BRAND_IMAGES };
}
