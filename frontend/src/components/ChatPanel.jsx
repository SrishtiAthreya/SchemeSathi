import { useEffect, useRef, useState } from 'react'
import { api } from '../api.js'
import { schemeName, t } from '../i18n.js'
import AnswerText from './AnswerText.jsx'
import CitationList from './CitationList.jsx'

export default function ChatPanel({ lang, schemes, schemeFilter, onSchemeFilterChange }) {
  const [messages, setMessages] = useState([])
  const [input, setInput] = useState('')
  const [loading, setLoading] = useState(false)
  const bottomRef = useRef(null)

  useEffect(() => {
    bottomRef.current?.scrollIntoView({ behavior: 'smooth' })
  }, [messages, loading])

  async function send(question) {
    const q = (question ?? input).trim()
    if (!q || loading) return
    setInput('')
    const history = messages
      .filter((m) => !m.error)
      .slice(-8)
      .map((m) => ({ role: m.role, content: m.text }))
    setMessages((prev) => [...prev, { role: 'user', text: q }])
    setLoading(true)
    try {
      const res = await api.ask({ question: q, language: lang, schemeCode: schemeFilter, history })
      setMessages((prev) => [
        ...prev,
        {
          role: 'assistant',
          text: res.answer,
          citations: res.citations,
          grounded: res.grounded,
          disclaimer: res.disclaimer,
          id: crypto.randomUUID(),
        },
      ])
    } catch (e) {
      setMessages((prev) => [...prev, { role: 'assistant', text: `${t(lang, 'error')}: ${e.message}`, error: true }])
    } finally {
      setLoading(false)
    }
  }

  return (
    <section className="panel chat">
      <div className="toolbar">
        <select value={schemeFilter} onChange={(e) => onSchemeFilterChange(e.target.value)}>
          <option value="">{t(lang, 'allSchemes')}</option>
          {schemes.map((s) => (
            <option key={s.code} value={s.code}>
              {schemeName(lang, s)}
            </option>
          ))}
        </select>
      </div>

      <div className="messages">
        {messages.length === 0 && (
          <div className="empty">
            <p>{t(lang, 'examples')}</p>
            {['ex1', 'ex2', 'ex3'].map((k) => (
              <button key={k} className="example" onClick={() => send(t(lang, k))}>
                {t(lang, k)}
              </button>
            ))}
          </div>
        )}

        {messages.map((m, i) => (
          <div key={i} className={`msg ${m.role} ${m.error ? 'error' : ''}`}>
            {m.role === 'assistant' && !m.error ? (
              <>
                <AnswerText text={m.text} messageId={m.id} />
                {m.citations?.length > 0 ? (
                  <CitationList lang={lang} citations={m.citations} messageId={m.id} />
                ) : (
                  <p className="muted small">{t(lang, 'notGrounded')}</p>
                )}
                {m.disclaimer && <p className="disclaimer">{m.disclaimer}</p>}
              </>
            ) : (
              <p>{m.text}</p>
            )}
          </div>
        ))}

        {loading && <div className="msg assistant thinking">{t(lang, 'thinking')}</div>}
        <div ref={bottomRef} />
      </div>

      <form
        className="composer"
        onSubmit={(e) => {
          e.preventDefault()
          send()
        }}
      >
        <textarea
          value={input}
          onChange={(e) => setInput(e.target.value)}
          onKeyDown={(e) => {
            if (e.key === 'Enter' && !e.shiftKey) {
              e.preventDefault()
              send()
            }
          }}
          placeholder={t(lang, 'placeholder')}
          rows={2}
          maxLength={2000}
        />
        <button type="submit" disabled={loading || !input.trim()}>
          {t(lang, 'send')}
        </button>
      </form>
    </section>
  )
}
