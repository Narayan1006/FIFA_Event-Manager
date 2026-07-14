import axios from 'axios'

/**
 * Axios instance pre-configured to call the Spring Boot backend.
 * In development, Vite proxies /api → http://localhost:8081
 */
const api = axios.create({
  baseURL: '/api',
  headers: {
    'Content-Type': 'application/json',
  },
  timeout: 35000, // 35 seconds (slightly longer than backend timeout)
})

/**
 * Sends a chat message to the AI backend.
 *
 * @param {string} message     - The user's message
 * @param {string} language    - ISO 639-1 language code (e.g., 'en', 'es')
 * @param {string} userType    - One of: fan | staff | volunteer | organizer
 * @returns {Promise<{message: string, model: string, success: boolean}>}
 */
export const sendChatMessage = async (message, language = 'en', userType = 'fan') => {
  const response = await api.post('/chat', { message, language, userType })
  return response.data
}

/**
 * Fetches the current stadium operational status.
 *
 * @returns {Promise<StadiumStatus>}
 */
export const getStadiumStatus = async () => {
  const response = await api.get('/stadium/status')
  return response.data
}

/**
 * Fetches the list of all FIFA World Cup 2026 host venues.
 *
 * @returns {Promise<Array>}
 */
export const getVenues = async () => {
  const response = await api.get('/stadium/venues')
  return response.data
}

export default api
