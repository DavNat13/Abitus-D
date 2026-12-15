// Shape of the localized mail texts. Placeholders use {name} and are filled as plain text.
import type { MailTemplate } from '../../modules/mail/mail-catalog.js';

export interface MailStep {
  readonly title: string;
  readonly text: string;
  readonly where?: string;
}

export interface TemplateTexts {
  readonly subject: string;
  readonly preheader: string;
  readonly tag: string;
  readonly title: string;
  readonly lead: string;
  readonly paragraphs: readonly string[];
  readonly rowsTitle?: string;
  readonly rows?: readonly (readonly [string, string])[];
  readonly stepsTitle?: string;
  readonly steps?: readonly MailStep[];
  readonly button?: string;
  readonly note?: string;
  /** Security notices wear amber. */
  readonly warn?: boolean;
}

export interface MailTexts {
  readonly appName: string;
  readonly footerSupport: string;
  readonly footerPrivacy: string;
  readonly footerStopNews: string;
  readonly templates: Record<MailTemplate, TemplateTexts>;
}

export function fillPlaceholders(text: string, values: Record<string, string>): string {
  return text.replace(/\{(\w+)\}/g, (match, name: string) => values[name] ?? match);
}
