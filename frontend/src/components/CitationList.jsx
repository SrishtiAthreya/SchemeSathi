import { useState } from 'react'
import { t } from '../i18n.js'

function Citation({ lang, c, messageId }) {
  const [open, setOpen] = useState(false)
  const excerpt = c.excerpt || ''
  const short = excerpt.length > 220 ? excerpt.slice(0, 220) + '…' : excerpt
  return (
    <li id={`cite-${messageId}-${c.marker}`} className="citation">
      <div className="citation-head">
        <span className="cite-chip static">{c.marker}</span>
        <div>
          <strong>{c.schemeName}</strong>
          <div className="muted small">
            {c.documentTitle} · {t(lang, 'clause')} {c.clauseId}
            {c.heading ? ` (${c.heading})` : ''}
            {c.totalParts > 1 ? ` · ${t(lang, 'part')} ${c.part} ${t(lang, 'of')} ${c.totalParts}` : ''}
            {c.page ? ` · ${t(lang, 'page')} ${c.page}` : ''}
          </div>
        </div>
      </div>
      <blockquote lang={c.sourceLanguage} onClick={() => setOpen(!open)} title="Click to expand">
        {open ? excerpt : short}
      </blockquote>
      {c.sourceUrl && (
        <a className="small" href={c.sourceUrl} target="_blank" rel="noreferrer">
          {t(lang, 'official')} ↗
        </a>
      )}
    </li>
  )
}

export default function CitationList({ lang, citations, messageId }) {
  return (
    <div className="citations">
      <h4>{t(lang, 'sources')}</h4>
      <ol>
        {citations.map((c) => (
          <Citation key={c.marker} lang={lang} c={c} messageId={messageId} />
        ))}
      </ol>
    </div>
  )
}
