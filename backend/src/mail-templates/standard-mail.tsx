// Shared body of every template; each one only chooses which blocks it has in its texts.
import { Heading, Text } from '@react-email/components';
import { ActionButton, CodeBox, InfoTable, Note, Steps } from './components/mail-blocks.js';
import { MailLayout } from './components/mail-layout.js';
import { styles } from './components/mail-styles.js';
import type { TemplateTexts } from './texts/mail-texts.js';

export interface StandardMailProps {
  readonly lang: string;
  readonly appName: string;
  readonly texts: TemplateTexts;
  readonly code?: string | undefined;
  readonly button?: { readonly label: string; readonly href: string } | undefined;
  readonly footerLines: readonly string[];
}

export function StandardMail({ texts, ...props }: StandardMailProps) {
  const warn = texts.warn === true;
  return (
    <MailLayout
      lang={props.lang}
      appName={props.appName}
      preheader={texts.preheader}
      tag={texts.tag}
      title={texts.title}
      lead={texts.lead}
      warn={warn}
      footerLines={props.footerLines}
    >
      {props.code === undefined ? null : <CodeBox code={props.code} />}
      {texts.rows === undefined ? null : (
        <>
          {texts.rowsTitle === undefined ? null : (
            <Heading as="h2" style={styles.heading}>
              {texts.rowsTitle}
            </Heading>
          )}
          <InfoTable rows={texts.rows} />
        </>
      )}
      {props.button === undefined ? null : <ActionButton {...props.button} />}
      {texts.steps === undefined ? null : <Steps title={texts.stepsTitle} steps={texts.steps} />}
      {texts.paragraphs.map((paragraph) => (
        <Text key={paragraph} style={styles.paragraph}>
          {paragraph}
        </Text>
      ))}
      {texts.note === undefined ? null : <Note text={texts.note} warn={warn} />}
    </MailLayout>
  );
}
