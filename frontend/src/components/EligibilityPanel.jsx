import { useState } from 'react'
import { api } from '../api.js'
import { reasonText, schemeName, STATES, t } from '../i18n.js'

const EMPTY = { age: '', gender: '', occupation: '', state: '', annualIncome: '' }

export default function EligibilityPanel({ lang, onAskAbout }) {
  const [form, setForm] = useState(EMPTY)
  const [results, setResults] = useState(null)
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')

  const set = (k) => (e) => setForm({ ...form, [k]: e.target.value })

  async function submit(e) {
    e.preventDefault()
    setLoading(true)
    setError('')
    try {
      const profile = {
        age: form.age === '' ? null : Number(form.age),
        gender: form.gender || null,
        occupation: form.occupation || null,
        state: form.state || null,
        annualIncome: form.annualIncome === '' ? null : Number(form.annualIncome),
      }
      setResults(await api.eligibility(profile))
    } catch (err) {
      setError(err.message)
    } finally {
      setLoading(false)
    }
  }

  return (
    <section className="panel">
      <form className="profile" onSubmit={submit}>
        <label>
          {t(lang, 'age')}
          <input type="number" min="0" max="120" value={form.age} onChange={set('age')} />
        </label>
        <label>
          {t(lang, 'gender')}
          <select value={form.gender} onChange={set('gender')}>
            <option value="">{t(lang, 'any')}</option>
            <option value="FEMALE">{t(lang, 'female')}</option>
            <option value="MALE">{t(lang, 'male')}</option>
            <option value="OTHER">{t(lang, 'other')}</option>
          </select>
        </label>
        <label>
          {t(lang, 'occupation')}
          <select value={form.occupation} onChange={set('occupation')}>
            <option value="">{t(lang, 'any')}</option>
            <option value="FARMER">{t(lang, 'farmer')}</option>
            <option value="STUDENT">{t(lang, 'student')}</option>
            <option value="SALARIED">{t(lang, 'salaried')}</option>
            <option value="SELF_EMPLOYED">{t(lang, 'selfEmployed')}</option>
            <option value="UNEMPLOYED">{t(lang, 'unemployed')}</option>
            <option value="OTHER">{t(lang, 'occOther')}</option>
          </select>
        </label>
        <label>
          {t(lang, 'state')}
          <select value={form.state} onChange={set('state')}>
            <option value="">{t(lang, 'any')}</option>
            {STATES.map((s) => (
              <option key={s} value={s}>
                {s.replaceAll('_', ' ')}
              </option>
            ))}
          </select>
        </label>
        <label>
          {t(lang, 'income')}
          <input type="number" min="0" step="1000" value={form.annualIncome} onChange={set('annualIncome')} />
        </label>
        <button type="submit" disabled={loading}>
          {t(lang, 'check')}
        </button>
      </form>

      {error && <p className="error-text">{t(lang, 'error')}: {error}</p>}

      {results && (
        <>
          <p className="disclaimer">{t(lang, 'disclaimerFind')}</p>
          {results.length === 0 && <p className="muted">{t(lang, 'noMatches')}</p>}
          <ul className="matches">
            {results.map((r) => (
              <li key={r.schemeCode} className={`match ${r.status.toLowerCase()}`}>
                <div className="match-head">
                  <strong>{schemeName(lang, r)}</strong>
                  <span className="badge">{t(lang, r.status)}</span>
                </div>
                {r.summaryEn && lang === 'en' && <p className="small">{r.summaryEn}</p>}
                <ul className="reasons">
                  {r.reasons.map((reason, i) => (
                    <li key={i} className={reason.passed ? 'pass' : 'warn'}>
                      {reason.passed ? '✓' : '•'} {reasonText(lang, reason.code)}
                    </li>
                  ))}
                </ul>
                <div className="match-actions">
                  <button className="link" onClick={() => onAskAbout(r.schemeCode)}>
                    {t(lang, 'askAbout')} →
                  </button>
                  {r.officialUrl && (
                    <a href={r.officialUrl} target="_blank" rel="noreferrer">
                      {t(lang, 'official')} ↗
                    </a>
                  )}
                </div>
              </li>
            ))}
          </ul>
        </>
      )}
    </section>
  )
}
