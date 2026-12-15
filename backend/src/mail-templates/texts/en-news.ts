import type { MailTexts } from './mail-texts.js';

export const enNews: Pick<MailTexts['templates'], 'welcome' | 'update_available'> = {
  welcome: {
    subject: 'Welcome to Abitus-D',
    preheader: 'Your account is active. Here are the first steps.',
    tag: 'Your account is active',
    title: 'Every set counts here.',
    lead: 'Strength, calisthenics or running: log your training and watch yourself improve.',
    stepsTitle: 'Start in four steps',
    steps: [
      {
        title: 'Fill in your athlete profile',
        text: 'Your plans come from it.',
        where: 'Profile > Your athlete profile',
      },
      {
        title: 'Set up your routine',
        text: 'A template, a plan for your equipment or your own.',
        where: 'Train > Routines',
      },
      {
        title: 'Log your first session',
        text: 'Note each set; the rest is timed for you.',
        where: 'Train > Start',
      },
      {
        title: 'See your progress',
        text: 'Records, evolution per exercise and goals.',
        where: 'Progress',
      },
    ],
    paragraphs: [
      'The app works offline and syncs when the signal returns. With encryption on (see Profile), your heart rate, measurements and injuries are encrypted on your phone before being sent. You can export your data or delete your account at any time.',
    ],
    note: 'Next step: open Abitus-D on your phone and start with your profile.',
  },
  update_available: {
    subject: 'Abitus-D {version} is available',
    preheader: 'Install the new version so you do not miss the new features.',
    tag: 'Update {version}',
    title: 'New features are waiting for you',
    lead: 'Install the new version so you do not miss them. We also improved the design and the features.',
    button: 'Download the new version',
    rowsTitle: 'What is new',
    stepsTitle: 'How to install it',
    steps: [
      {
        title: 'Download the file',
        text: 'Open it from your Android phone.',
      },
      {
        title: 'Install over it',
        text: 'Do not uninstall the old app: your data stays.',
      },
      {
        title: 'Open it',
        text: 'If Android asks for permission to install, allow it only for this file.',
      },
    ],
    note: 'Download it only from the button in this email or from the notice in the app.',
    paragraphs: [],
  },
};
