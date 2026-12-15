import type { MailTexts } from './mail-texts.js';

export const enAccount: Pick<MailTexts['templates'], 'verification_code' | 'reset_code' | 'new_device' | 'password_changed' | 'sessions_revoked' | 'account_deleted'> = {
  verification_code: {
    subject: 'Your verification code',
    preheader: 'Use this code to confirm your email on Abitus-D.',
    tag: 'One more step',
    title: 'Confirm your email',
    lead: 'Enter this code in the app to activate your account.',
    paragraphs: [
      'It expires in 10 minutes.',
    ],
    note: 'If you did not create an account, ignore this email. Do not share the code with anyone.',
  },
  reset_code: {
    subject: 'Code to reset your password',
    preheader: 'Use this code to choose a new password.',
    tag: 'Get back in',
    title: 'Reset your password',
    lead: 'Enter this code in the app to choose a new password.',
    paragraphs: [
      'It expires in 10 minutes.',
    ],
    note: 'If you did not ask for it, ignore this email: your password did not change.',
  },
  new_device: {
    subject: 'New sign-in to your account',
    preheader: 'Someone signed in from a new device.',
    tag: 'Security notice',
    title: 'Sign-in from a new device',
    lead: 'If it was you, there is nothing to do.',
    rows: [
      ['Device', '{deviceName}'],
      ['Date and time (UTC)', '{when}'],
    ],
    paragraphs: [
      'You can review and close sessions in Profile, Settings, Active devices.',
    ],
    note: 'If it was not you, change your password right away.',
    warn: true,
  },
  password_changed: {
    subject: 'Your password was changed',
    preheader: 'We confirm your password change.',
    tag: 'Security notice',
    title: 'Your password changed',
    lead: 'We signed out your other devices.',
    paragraphs: [
      'From now on sign in with the new password.',
    ],
    note: 'If it was not you, recover your account right away and write to support.',
    warn: true,
  },
  sessions_revoked: {
    subject: 'We signed you out of all your devices',
    preheader: 'All sessions of your account were closed.',
    tag: 'Security notice',
    title: 'Sessions closed',
    lead: 'We signed you out of every device.',
    paragraphs: [
      'You will need to sign in again.',
    ],
    note: 'If you did not ask for it, we recommend changing your password.',
    warn: true,
  },
  account_deleted: {
    subject: 'Your Abitus-D account was deleted',
    preheader: 'We erased your account and all its data.',
    tag: 'Confirmation',
    title: 'Your account was deleted',
    lead: 'Thank you for training with us.',
    paragraphs: [
      'We deleted your account with your workouts, routines, measurements, activities and devices. No copy remains on our server.',
      'The backups or exports you saved on your phone are still yours.',
    ],
    note: 'If it was not you, write to support as soon as possible.',
    warn: true,
  },
};
