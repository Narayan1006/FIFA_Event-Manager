import React from 'react'

/**
 * Quick action buttons for common stadium queries.
 * Clicking a button pre-fills and sends a predefined message to the AI.
 *
 * @param {function} onSelect - Callback called with the selected prompt text
 */
const QuickActions = ({ onSelect }) => {
  const actions = [
    { icon: '🗺️', label: 'Find my seat', prompt: 'How do I find my seat in Section 112, Row 15?' },
    { icon: '🚌', label: 'Shuttle info', prompt: 'What are the shuttle bus schedules and pickup locations?' },
    { icon: '🚻', label: 'Nearest restroom', prompt: 'Where is the nearest accessible restroom from Gate B?' },
    { icon: '🍔', label: 'Food & drinks', prompt: 'Where are the food and beverage stands near Gate C?' },
    { icon: '♿', label: 'Accessibility', prompt: 'What accessibility services are available at the stadium?' },
    { icon: '🚨', label: 'Emergency exit', prompt: 'Where are the nearest emergency exits from the south stands?' },
    { icon: '🅿️', label: 'Parking help', prompt: 'Where can I park and which parking lots are available?' },
    { icon: '🌿', label: 'Eco tips', prompt: 'What sustainability and eco-friendly initiatives are at this stadium?' },
    { icon: '👷', label: 'Staff briefing', prompt: 'What are the volunteer briefing areas and shift timings?' },
    { icon: '🌍', label: 'Crowd status', prompt: 'What is the current crowd density and which gates are least congested?' },
  ]

  return (
    <div className="card" role="complementary" aria-label="Quick action shortcuts">
      <div className="card-header">
        <span className="card-icon" aria-hidden="true">⚡</span>
        <h3 className="card-title">Quick Actions</h3>
      </div>
      <div className="quick-actions-grid">
        {actions.map((action) => (
          <button
            key={action.label}
            className="quick-btn"
            onClick={() => onSelect(action.prompt)}
            aria-label={`Quick action: ${action.label}`}
            title={action.prompt}
            id={`quick-action-${action.label.toLowerCase().replace(/\s+/g, '-')}`}
          >
            <span className="quick-btn-icon" aria-hidden="true">{action.icon}</span>
            {action.label}
          </button>
        ))}
      </div>
    </div>
  )
}

export default QuickActions
