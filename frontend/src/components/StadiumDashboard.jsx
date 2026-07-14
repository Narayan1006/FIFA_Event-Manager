import React, { useState, useEffect } from 'react'
import { getStadiumStatus } from '../services/api'

/**
 * Stadium Dashboard sidebar component.
 * Displays real-time venue status: crowd density, gate status,
 * transport info, alerts, and sustainability metrics.
 * Polls the backend every 30 seconds for fresh data.
 */
const StadiumDashboard = () => {
  const [status, setStatus] = useState(null)
  const [loading, setLoading] = useState(true)
  const [lastUpdated, setLastUpdated] = useState(null)

  const fetchStatus = async () => {
    try {
      const data = await getStadiumStatus()
      setStatus(data)
      setLastUpdated(new Date().toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' }))
    } catch (err) {
      console.error('Failed to fetch stadium status:', err)
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => {
    fetchStatus()
    // Refresh every 30 seconds to simulate live data
    const interval = setInterval(fetchStatus, 30000)
    return () => clearInterval(interval)
  }, [])

  const crowdClass = status?.crowdDensity?.toLowerCase() || 'low'

  const gateStatusClass = (s) => {
    if (!s) return 'open'
    return s.toLowerCase().includes('congested') ? 'congested'
         : s.toLowerCase().includes('closed') ? 'closed' : 'open'
  }

  if (loading) {
    return (
      <div className="card" aria-busy="true" aria-label="Loading stadium status">
        <div style={{ textAlign: 'center', padding: '20px', color: 'var(--text-muted)' }}>
          <div className="spinner" />
          <p style={{ marginTop: 10, fontSize: 13 }}>Loading venue status...</p>
        </div>
      </div>
    )
  }

  return (
    <>
      {/* Crowd Density Card */}
      <div className="card" role="region" aria-label="Crowd density status">
        <div className="card-header">
          <span className="card-icon" aria-hidden="true">👥</span>
          <h3 className="card-title">Crowd Density</h3>
          {lastUpdated && (
            <span style={{ marginLeft: 'auto', fontSize: 11, color: 'var(--text-muted)' }}>
              {lastUpdated}
            </span>
          )}
        </div>

        {status ? (
          <div className="crowd-meter">
            <div
              className="crowd-bar-bg"
              role="progressbar"
              aria-valuenow={status.crowdLevel}
              aria-valuemin={0}
              aria-valuemax={100}
              aria-label={`Crowd level: ${status.crowdLevel}%`}
            >
              <div
                className={`crowd-bar-fill ${crowdClass}`}
                style={{ width: `${status.crowdLevel}%` }}
              />
            </div>
            <div className="crowd-info">
              <span style={{ color: 'var(--text-secondary)', fontSize: 13 }}>
                {status.venueName}
              </span>
              <span className={`crowd-level-badge ${crowdClass}`}>
                {status.crowdDensity} · {status.crowdLevel}%
              </span>
            </div>
          </div>
        ) : (
          <p style={{ fontSize: 13, color: 'var(--text-muted)' }}>Status unavailable</p>
        )}
      </div>

      {/* Gate Status Card */}
      {status?.gateStatus && (
        <div className="card" role="region" aria-label="Gate status">
          <div className="card-header">
            <span className="card-icon" aria-hidden="true">🚪</span>
            <h3 className="card-title">Gate Status</h3>
          </div>
          <div className="gate-grid">
            {Object.entries(status.gateStatus).map(([gate, gStatus]) => (
              <div
                key={gate}
                className="gate-item"
                role="status"
                aria-label={`Gate ${gate}: ${gStatus}`}
              >
                <div className="gate-name">Gate {gate}</div>
                <div className={`gate-status-text ${gateStatusClass(gStatus)}`}>
                  {gStatus.split(' ')[0]}
                </div>
              </div>
            ))}
          </div>
        </div>
      )}

      {/* Transport Status Card */}
      {status?.transportStatus && (
        <div className="card" role="region" aria-label="Transportation status">
          <div className="card-header">
            <span className="card-icon" aria-hidden="true">🚇</span>
            <h3 className="card-title">Transportation</h3>
          </div>
          <div className="transport-list">
            {Object.entries(status.transportStatus).map(([type, tStatus]) => (
              <div key={type} className="transport-item">
                <span className="transport-type">{type}</span>
                <span className="transport-status-text">{tStatus}</span>
              </div>
            ))}
          </div>
        </div>
      )}

      {/* Active Alerts Card */}
      {status?.activeAlerts && status.activeAlerts.length > 0 && (
        <div className="card" role="region" aria-label="Active stadium alerts" aria-live="polite">
          <div className="card-header">
            <span className="card-icon" aria-hidden="true">🔔</span>
            <h3 className="card-title">Live Alerts</h3>
          </div>
          <div className="alert-list">
            {status.activeAlerts.map((alert, idx) => (
              <div key={idx} className="alert-item" role="alert">
                <span className="alert-icon" aria-hidden="true">⚠️</span>
                <span>{alert}</span>
              </div>
            ))}
          </div>
        </div>
      )}

      {/* Sustainability Card */}
      {status?.sustainability && (
        <div className="card" role="region" aria-label="Sustainability metrics">
          <div className="card-header">
            <span className="card-icon" aria-hidden="true">🌿</span>
            <h3 className="card-title">Sustainability</h3>
          </div>
          <div className="sustain-grid">
            <div className="sustain-item">
              <div className="sustain-value">{status.sustainability.carbonOffsetTonnes}t</div>
              <div className="sustain-label">Carbon Offset</div>
            </div>
            <div className="sustain-item">
              <div className="sustain-value">80%</div>
              <div className="sustain-label">Water Recycled</div>
            </div>
            <div className="sustain-item" style={{ gridColumn: '1 / -1', background: 'rgba(34, 197, 94, 0.05)' }}>
              <div className="sustain-value" style={{ fontSize: 13, color: '#22c55e' }}>
                ☀️ {status.sustainability.solarPowerStatus}
              </div>
            </div>
          </div>
        </div>
      )}
    </>
  )
}

export default StadiumDashboard
