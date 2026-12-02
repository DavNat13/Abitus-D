// Author decision (Phase 9): new accounts only with Google mail addresses.
const ALLOWED_DOMAINS = new Set(['gmail.com', 'googlemail.com']);

/** True when the already lowercased address belongs to an allowed domain. */
export function isAllowedEmail(email: string): boolean {
  const at = email.lastIndexOf('@');
  return at > 0 && ALLOWED_DOMAINS.has(email.slice(at + 1));
}
