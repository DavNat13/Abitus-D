import type { MailTexts } from './mail-texts.js';

export const esNews: Pick<MailTexts['templates'], 'welcome' | 'update_available'> = {
  welcome: {
    subject: 'Te damos la bienvenida a Abitus-D',
    preheader: 'Tu cuenta está activa. Estos son los primeros pasos.',
    tag: 'Tu cuenta está activa',
    title: 'Aquí cada serie cuenta.',
    lead: 'Fuerza, calistenia o running: registra lo que entrenas y mira cómo avanzas.',
    stepsTitle: 'Empieza en cuatro pasos',
    steps: [
      {
        title: 'Completa tu perfil de atleta',
        text: 'Tus planes salen de ahí.',
        where: 'Perfil > Tu perfil de atleta',
      },
      {
        title: 'Prepara tu rutina',
        text: 'Una plantilla, un plan según tu equipo o la tuya.',
        where: 'Entrenar > Rutinas',
      },
      {
        title: 'Registra tu primera sesión',
        text: 'Anota cada serie; el descanso se cuenta solo.',
        where: 'Entrenar > Empezar',
      },
      {
        title: 'Mira cómo avanzas',
        text: 'Récords, evolución por ejercicio y metas.',
        where: 'Progreso',
      },
    ],
    paragraphs: [
      'La app funciona sin conexión y sincroniza cuando vuelve la señal. Con el cifrado activado (lo ves en Perfil), tu pulso, medidas y lesiones se cifran en tu teléfono antes de enviarse. Puedes exportar tus datos o eliminar tu cuenta cuando quieras.',
    ],
    note: 'Siguiente paso: abre Abitus-D en tu teléfono y empieza por tu perfil.',
  },
  update_available: {
    subject: 'Abitus-D {version} ya está disponible',
    preheader: 'Instala la nueva versión para no perderte las funciones nuevas.',
    tag: 'Actualización {version}',
    title: 'Hay funciones nuevas esperándote',
    lead: 'Instala la nueva versión para no perdértelas. También hicimos mejoras de diseño y de funciones.',
    button: 'Descargar la nueva versión',
    rowsTitle: 'Qué trae',
    stepsTitle: 'Cómo instalarla',
    steps: [
      {
        title: 'Descarga el archivo',
        text: 'Ábrelo desde tu teléfono Android.',
      },
      {
        title: 'Instala encima',
        text: 'No desinstales la app anterior: así conservas tus datos.',
      },
      {
        title: 'Ábrela',
        text: 'Si Android pide permiso para instalar, acéptalo solo para este archivo.',
      },
    ],
    note: 'Descárgala solo desde el botón de este correo o desde el aviso de la propia app.',
    paragraphs: [],
  },
};
