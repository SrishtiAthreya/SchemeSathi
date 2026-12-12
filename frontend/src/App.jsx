import { useEffect, useState } from 'react'
import { api } from './api.js'
import { LANGUAGES, t } from './i18n.js'
import ChatPanel from './components/ChatPanel.jsx'
import EligibilityPanel from './components/EligibilityPanel.jsx'

const LANG_KEY = 'schemesathi.lang'

function initialLanguage() {
  try {
    return localStorage.getItem(LANG_KEY) || 'en'
  } catch {
    return 'en'
  }
}

export default function App() {
  const [lang, setLang] = useState(initialLanguage)
  const [tab, setTab] = useState('ask')
  const [schemes, setSchemes] = useState([])
  const [schemeFilter, setSchemeFilter] = useState('')

  useEffect(() => {
    try {
      localStorage.setItem(LANG_KEY, lang)
    } catch {
      /* storage unavailable */
    }
    document.documentElement.lang = lang
  }, [lang])

  useEffect(() => {
    api.schemes().then(setSchemes).catch(() => setSchemes([]))
  }, [])

  function askAboutScheme(code) {
    setSchemeFilter(code)
    setTab('ask')
  }

  return (
    <div className="app">
      <header className="header">
        <div className="brand">
          <span className="logo" aria-hidden="true">स</span>
          <div>
            <h1>SchemeSathi</h1>
            <p className="tagline">{t(lang, 'tagline')}</p>
          </div>
        </div>
        <div className="lang-switch" role="group" aria-label="Language">
          {LANGUAGES.map((l) => (
            <button
              key={l.code}
              className={lang === l.code ? 'active' : ''}
              onClick={() => setLang(l.code)}
              aria-pressed={lang === l.code}
            >
              {l.label}
            </button>
          ))}
        </div>
      </header>

      <nav className="tabs">
        <button className={tab === 'ask' ? 'active' : ''} onClick={() => setTab('ask')}>
          {t(lang, 'tabAsk')}
        </button>
        <button className={tab === 'find' ? 'active' : ''} onClick={() => setTab('find')}>
          {t(lang, 'tabFind')}
        </button>
      </nav>

      <main>
        {tab === 'ask' ? (
          <ChatPanel
            lang={lang}
            schemes={schemes}
            schemeFilter={schemeFilter}
            onSchemeFilterChange={setSchemeFilter}
          />
        ) : (
          <EligibilityPanel lang={lang} onAskAbout={askAboutScheme} />
        )}
      </main>
    </div>
  )
}
