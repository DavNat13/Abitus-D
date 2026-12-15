// Content blocks shared by the templates. Tables, so Outlook keeps the layout.
import { Button, Column, Heading, Row, Section, Text } from '@react-email/components';
import type { MailStep } from '../texts/mail-texts.js';
import { styles } from './mail-styles.js';

export function CodeBox({ code }: { readonly code: string }) {
  return (
    <Section style={styles.codeBox}>
      <Text style={styles.code}>{code}</Text>
    </Section>
  );
}

/** Name and value pairs; a row without value is a plain list line. */
export function InfoTable({ rows }: { readonly rows: readonly (readonly [string, string])[] }) {
  return (
    <Section style={styles.table}>
      {rows.map(([name, value]) => (
        <Row key={name}>
          <Column style={styles.cell}>
            <Text style={value ? styles.cellName : styles.stepTitle}>{name}</Text>
          </Column>
          <Column style={styles.cell}>
            <Text style={styles.cellValue}>{value}</Text>
          </Column>
        </Row>
      ))}
    </Section>
  );
}

interface StepsProps {
  readonly title?: string | undefined;
  readonly steps: readonly MailStep[];
}

export function Steps({ title, steps }: StepsProps) {
  return (
    <Section>
      {title === undefined ? null : (
        <Heading as="h2" style={styles.heading}>
          {title}
        </Heading>
      )}
      {steps.map((step, index) => (
        <Row key={step.title}>
          <Column style={styles.badgeCell}>
            <div style={styles.badge}>{String(index + 1)}</div>
          </Column>
          <Column style={styles.stepCell}>
            <Text style={styles.stepTitle}>{step.title}</Text>
            <Text style={styles.stepText}>{step.text}</Text>
            {step.where === undefined ? null : <Text style={styles.stepWhere}>{step.where}</Text>}
          </Column>
        </Row>
      ))}
    </Section>
  );
}

export function ActionButton({ label, href }: { readonly label: string; readonly href: string }) {
  return (
    <Section style={styles.buttonBox}>
      <Button href={href} style={styles.button}>
        {label}
      </Button>
    </Section>
  );
}

export function Note({ text, warn }: { readonly text: string; readonly warn: boolean }) {
  return (
    <Section style={warn ? styles.noteWarn : styles.note}>
      <Text style={styles.noteText}>{text}</Text>
    </Section>
  );
}
