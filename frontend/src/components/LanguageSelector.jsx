import React from 'react'

/**
 * Language selector component.
 * Allows users to select the language for AI responses.
 *
 * @param {string}   selectedLang  - Currently selected ISO language code
 * @param {function} onSelect      - Callback called with the selected language code
 */
const LanguageSelector = ({ selectedLang, onSelect }) => {
  const languages = [
    { code: 'en', flag: '🇺🇸', name: 'English' },
    { code: 'es', flag: '🇪🇸', name: 'Español' },
    { code: 'fr', flag: '🇫🇷', name: 'Français' },
    { code: 'ar', flag: '🇸🇦', name: 'العربية' },
    { code: 'pt', flag: '🇧🇷', name: 'Português' },
    { code: 'de', flag: '🇩🇪', name: 'Deutsch' },
    { code: 'zh', flag: '🇨🇳', name: '中文' },
    { code: 'ja', flag: '🇯🇵', name: '日本語' },
  ]

  return (
    <div className="card" role="region" aria-label="Language selection">
      <div className="card-header">
        <span className="card-icon" aria-hidden="true">🌍</span>
        <h3 className="card-title">Language</h3>
      </div>
      <div
        className="language-grid"
        role="group"
        aria-label="Choose response language"
      >
        {languages.map((lang) => (
          <button
            key={lang.code}
            className={`lang-btn ${selectedLang === lang.code ? 'active' : ''}`}
            onClick={() => onSelect(lang.code)}
            aria-pressed={selectedLang === lang.code}
            aria-label={`Select ${lang.name}`}
            id={`lang-${lang.code}`}
          >
            <span aria-hidden="true">{lang.flag}</span>
            {lang.name}
          </button>
        ))}
      </div>
    </div>
  )
}

export default LanguageSelector
