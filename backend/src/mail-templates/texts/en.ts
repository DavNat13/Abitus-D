import { enAccount } from './en-account.js';
import { enNews } from './en-news.js';
import type { MailTexts } from './mail-texts.js';

export const en: MailTexts = {
  appName: 'Abitus-D',
  footerSupport: 'Support: app.abitus.d@gmail.com',
  footerPrivacy: 'The privacy policy is available inside the app.',
  footerStopNews: 'If you do not want version notices, write to support.',
  templates: { ...enAccount, ...enNews },
};
