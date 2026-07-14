import React, { useState, useCallback } from 'react'
import ChatAssistant from './components/ChatAssistant'
import StadiumDashboard from './components/StadiumDashboard'
import QuickActions from './components/QuickActions'
import LanguageSelector from './components/LanguageSelector'

/**
 * Root application component.
 * Manages global state: selected language, user type, and high-contrast mode.
 * Coordinates quick-action prompts between QuickActions and ChatAssistant.
 */
function App() {
  const [language, setLanguage] = useState('en')
  const [userType, setUserType] = useState('fan')
  const [highContrast, setHighContrast] = useState(false)
  const [pendingPrompt, setPendingPrompt] = useState(null)

  /** Called by QuickActions when a button is clicked */
  const handleQuickAction = useCallback((prompt) => {
    setPendingPrompt({ text: prompt, id: Date.now() })
  }, [])

  const userTypes = [
    { id: 'fan', icon: '⚽', label: 'Fan' },
    { id: 'staff', icon: '👔', label: 'Staff' },
    { id: 'volunteer', icon: '🙋', label: 'Volunteer' },
    { id: 'organizer', icon: '📋', label: 'Organizer' },
  ]

  return (
    <div className={`app ${highContrast ? 'high-contrast' : ''}`}>
      {/* ── Header ── */}
      <header className="header" role="banner">
        <div className="header-inner">
          <div className="logo">
            <span className="logo-icon" aria-hidden="true">🏟️</span>
            <span className="logo-text">StadiumAI</span>
            <span className="logo-badge">FIFA WC 2026</span>
          </div>

          <div className="header-right">
            {/* Accessibility Toggle */}
            <button
              id="contrast-toggle"
              onClick={() => setHighContrast(prev => !prev)}
              aria-pressed={highContrast}
              aria-label="Toggle high contrast mode"
              title="High Contrast"
              style={{
                background: 'none',
                border: '1px solid var(--border-color)',
                borderRadius: '8px',
                padding: '6px 10px',
                cursor: 'pointer',
                color: 'var(--text-secondary)',
                fontSize: '16px',
                transition: 'all 0.15s ease'
              }}
            >
              {highContrast ? '🔆' : '🌙'}
            </button>

            <div className="status-indicator" aria-label="System status: Online">
              <div className="status-dot" />
              <span>Live</span>
            </div>
          </div>
        </div>
      </header>

      {/* ── Main Grid ── */}
      <main className="main-content">
        {/* Hero Banner */}
        <section className="hero-banner" aria-label="Welcome banner">
          <div className="hero-text">
            <h1>Smart Stadium Assistant</h1>
            <p>
              AI-powered real-time guidance for fans, staff, and volunteers at FIFA World Cup 2026.
              Ask about navigation, transport, crowd management, and more.
            </p>

            {/* User Type Selector */}
            <div
              className="user-type-row"
              style={{ marginTop: 16 }}
              role="group"
              aria-label="Select your role"
            >
              {userTypes.map(({ id, icon, label }) => (
                <button
                  key={id}
                  id={`user-type-${id}`}
                  className={`user-type-btn ${userType === id ? 'active' : ''}`}
                  onClick={() => setUserType(id)}
                  aria-pressed={userType === id}
                  aria-label={`I am a ${label}`}
                >
                  <span className="user-type-icon" aria-hidden="true">{icon}</span>
                  {label}
                </button>
              ))}
            </div>
          </div>

          <div className="hero-stats" aria-label="Stadium statistics">
            <div className="hero-stat">
              <div className="hero-stat-value">12</div>
              <div className="hero-stat-label">Host Venues</div>
            </div>
            <div className="hero-stat">
              <div className="hero-stat-value">48</div>
              <div className="hero-stat-label">Teams</div>
            </div>
            <div className="hero-stat">
              <div className="hero-stat-value">104</div>
              <div className="hero-stat-label">Matches</div>
            </div>
            <div className="hero-stat">
              <div className="hero-stat-value">5M+</div>
              <div className="hero-stat-label">Expected Fans</div>
            </div>
          </div>
        </section>

        {/* Left Column: Chat + Quick Actions */}
        <div style={{ display: 'flex', flexDirection: 'column', gap: 24 }}>
          <ChatAssistant
            language={language}
            userType={userType}
            pendingPrompt={pendingPrompt}
          />
          <QuickActions onSelect={handleQuickAction} />
          <LanguageSelector selectedLang={language} onSelect={setLanguage} />
        </div>

        {/* Right Column: Dashboard Sidebar */}
        <aside className="sidebar" aria-label="Stadium live dashboard">
          <StadiumDashboard />
        </aside>
      </main>

      {/* Footer */}
      <footer
        style={{
          textAlign: 'center',
          padding: '20px',
          borderTop: '1px solid var(--border-color)',
          color: 'var(--text-muted)',
          fontSize: 12
        }}
        role="contentinfo"
      >
        <p>StadiumAI · FIFA World Cup 2026 · Powered by Google Gemini</p>
        <p style={{ marginTop: 4 }}>
          Google PromptWars Challenge 4: Smart Stadiums &amp; Tournament Operations
        </p>
      </footer>
    </div>
  )
}

export default App
