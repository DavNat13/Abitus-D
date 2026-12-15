// Common structure: preheader, brand banner, hero, content and footer (15b-CORREOS-PLANTILLAS.md).
import { Body, Container, Head, Heading, Html, Img, Preview, Section, Text } from '@react-email/components';
import type { ReactNode } from 'react';
import { styles } from './mail-styles.js';

interface MailLayoutProps {
  readonly lang: string;
  readonly preheader: string;
  readonly appName: string;
  readonly tag: string;
  readonly title: string;
  readonly lead: string;
  readonly warn: boolean;
  readonly footerLines: readonly string[];
  readonly children: ReactNode;
}

export function MailLayout(props: MailLayoutProps) {
  return (
    <Html lang={props.lang}>
      <Head>
        <meta name="color-scheme" content="light" />
      </Head>
      <Preview>{props.preheader}</Preview>
      <Body style={styles.body}>
        <Container style={styles.container}>
          <Img src="cid:abitus-banner" alt={props.appName} width="600" style={styles.banner} />
          <Section style={styles.hero}>
            <Text style={props.warn ? styles.tagWarn : styles.tag}>{props.tag}</Text>
            <Heading as="h1" style={styles.title}>
              {props.title}
            </Heading>
            <Text style={styles.lead}>{props.lead}</Text>
          </Section>
          <Section style={props.warn ? styles.barWarn : styles.bar}>&nbsp;</Section>
          <Section style={styles.content}>{props.children}</Section>
          <Section style={styles.footerBox}>
            <Img src="cid:abitus-foot" alt="" width="120" style={styles.footerLogo} />
            {props.footerLines.map((line) => (
              <Text key={line} style={styles.footer}>
                {line}
              </Text>
            ))}
          </Section>
        </Container>
      </Body>
    </Html>
  );
}
