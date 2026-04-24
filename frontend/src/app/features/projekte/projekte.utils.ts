/**
 * Truncates a description string to a maximum length.
 * If the text exceeds maxLength characters, it is cut to maxLength characters
 * with "…" appended. Otherwise, the full text is returned.
 */
export function truncateDescription(text: string, maxLength: number): string {
  if (text.length <= maxLength) {
    return text;
  }
  return text.slice(0, maxLength) + '…';
}
