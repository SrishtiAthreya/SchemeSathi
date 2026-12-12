// Renders the model's answer: paragraphs, simple bullet lists, **bold**, and [S1] markers as
// clickable chips that jump to the matching citation card below the answer.

const MARKER = /\[(S\d+(?:\s*,\s*S\d+)*)\]/g

function renderInline(text, messageId, keyPrefix) {
  const parts = []
  let last = 0
  let match
  MARKER.lastIndex = 0
  while ((match = MARKER.exec(text)) !== null) {
    if (match.index > last) parts.push(...renderBold(text.slice(last, match.index), `${keyPrefix}-t${last}`))
    match[1].split(',').map((s) => s.trim()).forEach((s) => {
      const n = s.slice(1)
      parts.push(
        <a key={`${keyPrefix}-m${match.index}-${n}`} className="cite-chip" href={`#cite-${messageId}-${n}`}>
          {n}
        </a>,
      )
    })
    last = match.index + match[0].length
  }
  if (last < text.length) parts.push(...renderBold(text.slice(last), `${keyPrefix}-t${last}`))
  return parts
}

function renderBold(text, key) {
  return text.split(/(\*\*[^*]+\*\*)/g).map((chunk, i) =>
    chunk.startsWith('**') && chunk.endsWith('**') ? (
      <strong key={`${key}-${i}`}>{chunk.slice(2, -2)}</strong>
    ) : (
      <span key={`${key}-${i}`}>{chunk}</span>
    ),
  )
}

const BULLET = /^(\s*)([-*•+]|\d+[.)])\s+(.*)$/

// Turns the answer into blocks: paragraphs, and lists whose items can have one level of
// sub-items (an indented bullet under a bullet, as models write "* Group:\n   * member").
// Blank lines end a paragraph but not a list, because models often leave blank lines between items.
function parse(text) {
  const out = []
  let list = null
  let paragraphOpen = false
  for (const raw of text.split('\n')) {
    if (!raw.trim()) {
      paragraphOpen = false
      continue
    }
    const m = raw.match(BULLET)
    if (!m) {
      list = null
      if (paragraphOpen) out[out.length - 1].text += ' ' + raw.trim()
      else out.push({ type: 'p', text: raw.trim() })
      paragraphOpen = true
      continue
    }
    paragraphOpen = false
    const indent = m[1].replace(/\t/g, '    ').length
    const item = { text: m[3], children: [] }
    if (!list) {
      list = { type: 'list', ordered: /\d/.test(m[2]), items: [], baseIndent: indent }
      out.push(list)
    }
    const parent = list.items[list.items.length - 1]
    if (indent > list.baseIndent && parent) parent.children.push(item)
    else list.items.push(item)
  }
  return out
}

export default function AnswerText({ text, messageId }) {
  const blocks = parse(text)
  return (
    <div className="answer">
      {blocks.map((b, bi) => {
        if (b.type === 'p') return <p key={bi}>{renderInline(b.text, messageId, `${bi}`)}</p>
        const List = b.ordered ? 'ol' : 'ul'
        return (
          <List key={bi}>
            {b.items.map((item, li) => (
              <li key={li}>
                {renderInline(item.text, messageId, `${bi}-${li}`)}
                {item.children.length > 0 && (
                  <ul>
                    {item.children.map((c, ci) => (
                      <li key={ci}>{renderInline(c.text, messageId, `${bi}-${li}-${ci}`)}</li>
                    ))}
                  </ul>
                )}
              </li>
            ))}
          </List>
        )
      })}
    </div>
  )
}
