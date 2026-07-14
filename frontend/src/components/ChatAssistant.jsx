import React, { useState, useEffect, useRef, useCallback } from 'react'
import { sendChatMessage } from '../services/api'

/**
 * Main AI Chat component.
 * Handles message history, sending messages to the backend, and displaying responses.
 *
 * @param {string}   language      - Currently selected language code
 * @param {string}   userType      - Currently selected user type
 * @param {object}   pendingPrompt - Prompt from QuickActions {text, id}; triggers auto-send on change
 */
const ChatAssistant = ({ language, userType, pendingPrompt }) => {
  const [messages, setMessages] = useState([
    {
      id: 1,
      role: 'ai',
      text: '👋 Welcome to StadiumAI! I\'m your personal assistant for FIFA World Cup 2026 at MetLife Stadium. Ask me anything about navigation, crowd updates, transportation, accessibility services, or sustainability. How can I help you today?',
      time: new Date().toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })
    }
  ])
  const [inputText, setInputText] = useState('')
  const [isLoading, setIsLoading] = useState(false)
  const [error, setError] = useState(null)
  const messagesEndRef = useRef(null)
  const inputRef = useRef(null)

  /** Auto-scroll to latest message */
  const scrollToBottom = useCallback(() => {
    messagesEndRef.current?.scrollIntoView({ behavior: 'smooth' })
  }, [])

  useEffect(() => {
    scrollToBottom()
  }, [messages, scrollToBottom])

  /** When a quick action is triggered from parent, auto-send it */
  useEffect(() => {
    if (pendingPrompt?.text) {
      handleSend(pendingPrompt.text)
    }
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [pendingPrompt])

  /** Handles sending a message */
  const handleSend = async (messageText) => {
    const text = (messageText || inputText).trim()
    if (!text || isLoading) return

    const userMessage = {
      id: Date.now(),
      role: 'user',
      text,
      time: new Date().toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })
    }

    setMessages(prev => [...prev, userMessage])
    setInputText('')
    setIsLoading(true)
    setError(null)

    try {
      const response = await sendChatMessage(text, language, userType)

      const aiMessage = {
        id: Date.now() + 1,
        role: 'ai',
        text: response.message,
        time: new Date().toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' }),
        model: response.model
      }

      setMessages(prev => [...prev, aiMessage])
    } catch (err) {
      console.error('Chat error:', err)
      const errorMessage = err.response?.data?.message || 'Unable to reach the AI service. Please ensure the backend is running.'
      setError(errorMessage)

      setMessages(prev => [...prev, {
        id: Date.now() + 1,
        role: 'ai',
        text: '⚠️ I\'m having trouble connecting right now. Please try again in a moment, or visit the nearest Info Desk for assistance.',
        time: new Date().toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })
      }])
    } finally {
      setIsLoading(false)
      inputRef.current?.focus()
    }
  }

  /** Handles keyboard submission (Enter to send, Shift+Enter for newline) */
  const handleKeyDown = (e) => {
    if (e.key === 'Enter' && !e.shiftKey) {
      e.preventDefault()
      handleSend()
    }
  }

  return (
    <div className="card chat-section" role="main" aria-label="AI Chat Assistant">
      <div className="card-header">
        <span className="card-icon" aria-hidden="true">🤖</span>
        <h2 className="card-title">StadiumAI Assistant</h2>
        {isLoading && <span className="spinner" aria-label="AI is thinking..." />}
      </div>

      {/* Messages */}
      <div
        className="chat-messages"
        role="log"
        aria-live="polite"
        aria-label="Chat conversation"
      >
        {messages.map((msg) => (
          <div
            key={msg.id}
            className={`message ${msg.role}`}
            role="article"
            aria-label={`${msg.role === 'ai' ? 'StadiumAI' : 'You'} said`}
          >
            <div className="message-avatar" aria-hidden="true">
              {msg.role === 'ai' ? '🤖' : '👤'}
            </div>
            <div>
              <div className="message-bubble">{msg.text}</div>
              <div className="message-time" aria-label={`Sent at ${msg.time}`}>
                {msg.time}
                {msg.model && <span style={{ marginLeft: 6, opacity: 0.6 }}>· {msg.model}</span>}
              </div>
            </div>
          </div>
        ))}

        {/* Typing indicator */}
        {isLoading && (
          <div className="message ai" aria-label="StadiumAI is typing">
            <div className="message-avatar" aria-hidden="true">🤖</div>
            <div className="message-bubble typing-indicator">
              <div className="typing-dot" />
              <div className="typing-dot" />
              <div className="typing-dot" />
            </div>
          </div>
        )}

        <div ref={messagesEndRef} />
      </div>

      {/* Error Banner */}
      {error && (
        <div className="error-banner" role="alert">
          <span aria-hidden="true">⚠️</span>
          {error}
        </div>
      )}

      {/* Input Area */}
      <div className="chat-input-area">
        <div className="chat-input-row">
          <textarea
            ref={inputRef}
            id="chat-input"
            className="chat-input"
            value={inputText}
            onChange={(e) => setInputText(e.target.value)}
            onKeyDown={handleKeyDown}
            placeholder="Ask about gates, transport, seats, accessibility..."
            disabled={isLoading}
            rows={1}
            maxLength={500}
            aria-label="Type your message"
            aria-describedby="char-count"
          />
          <button
            id="send-button"
            className="send-btn"
            onClick={() => handleSend()}
            disabled={isLoading || !inputText.trim()}
            aria-label="Send message"
            title="Send (Enter)"
          >
            {isLoading ? <span className="spinner" /> : '➤'}
          </button>
        </div>

        {inputText.length > 400 && (
          <div
            id="char-count"
            style={{ fontSize: 11, color: inputText.length > 490 ? '#f97316' : 'var(--text-muted)', textAlign: 'right' }}
            aria-live="polite"
          >
            {inputText.length}/500
          </div>
        )}
      </div>
    </div>
  )
}

export default ChatAssistant
