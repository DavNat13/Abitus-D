import type { MailTexts } from './mail-texts.js';

export const esAccount: Pick<MailTexts['templates'], 'verification_code' | 'reset_code' | 'new_device' | 'password_changed' | 'sessions_revoked' | 'account_deleted'> = {
  verification_code: {
    subject: 'Tu código de verificación',
    preheader: 'Usa este código para confirmar tu correo en Abitus-D.',
    tag: 'Un paso más',
    title: 'Confirma tu correo',
    lead: 'Escribe este código en la app para activar tu cuenta.',
    paragraphs: [
      'Vence en 10 minutos.',
    ],
    note: 'Si no creaste una cuenta, ignora este correo. No compartas el código con nadie.',
  },
  reset_code: {
    subject: 'Código para restablecer tu contraseña',
    preheader: 'Usa este código para elegir una contraseña nueva.',
    tag: 'Recuperar el acceso',
    title: 'Restablece tu contraseña',
    lead: 'Escribe este código en la app para elegir una contraseña nueva.',
    paragraphs: [
      'Vence en 10 minutos.',
    ],
    note: 'Si no lo solicitaste, ignora este correo: tu contraseña no cambió.',
  },
  new_device: {
    subject: 'Nuevo inicio de sesión en tu cuenta',
    preheader: 'Se inició sesión desde un dispositivo nuevo.',
    tag: 'Aviso de seguridad',
    title: 'Entraron desde un dispositivo nuevo',
    lead: 'Si fuiste tú, no tienes que hacer nada.',
    rows: [
      ['Dispositivo', '{deviceName}'],
      ['Fecha y hora (UTC)', '{when}'],
    ],
    paragraphs: [
      'Puedes revisar y cerrar sesiones en Perfil, Ajustes, Dispositivos activos.',
    ],
    note: 'Si no fuiste tú, cambia tu contraseña de inmediato.',
    warn: true,
  },
  password_changed: {
    subject: 'Tu contraseña fue cambiada',
    preheader: 'Confirmamos el cambio de tu contraseña.',
    tag: 'Aviso de seguridad',
    title: 'Tu contraseña se cambió',
    lead: 'Cerramos las sesiones de los demás dispositivos.',
    paragraphs: [
      'A partir de ahora entra con la contraseña nueva.',
    ],
    note: 'Si no fuiste tú, recupera tu cuenta de inmediato y escríbenos a soporte.',
    warn: true,
  },
  sessions_revoked: {
    subject: 'Cerramos la sesión en todos tus dispositivos',
    preheader: 'Todas las sesiones de tu cuenta se cerraron.',
    tag: 'Aviso de seguridad',
    title: 'Sesiones cerradas',
    lead: 'Cerramos tu sesión en todos los dispositivos.',
    paragraphs: [
      'Tendrás que iniciar sesión otra vez.',
    ],
    note: 'Si no lo pediste tú, te recomendamos cambiar tu contraseña.',
    warn: true,
  },
  account_deleted: {
    subject: 'Tu cuenta de Abitus-D fue eliminada',
    preheader: 'Borramos tu cuenta y todos sus datos.',
    tag: 'Confirmación',
    title: 'Tu cuenta se eliminó',
    lead: 'Gracias por haber entrenado con nosotros.',
    paragraphs: [
      'Eliminamos tu cuenta junto con tus entrenamientos, rutinas, medidas, actividades y dispositivos. No queda ninguna copia en nuestro servidor.',
      'Los respaldos o exportaciones que guardaste en tu teléfono siguen siendo tuyos.',
    ],
    note: 'Si no fuiste tú, escríbenos a soporte cuanto antes.',
    warn: true,
  },
};
