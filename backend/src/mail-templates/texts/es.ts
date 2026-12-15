import { esAccount } from './es-account.js';
import { esNews } from './es-news.js';
import type { MailTexts } from './mail-texts.js';

export const es: MailTexts = {
  appName: 'Abitus-D',
  footerSupport: 'Soporte: app.abitus.d@gmail.com',
  footerPrivacy: 'La política de privacidad está disponible dentro de la app.',
  footerStopNews: 'Si no quieres recibir avisos de versiones, escríbenos a soporte.',
  templates: { ...esAccount, ...esNews },
};
