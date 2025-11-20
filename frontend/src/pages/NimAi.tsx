import { useEffect, useState } from 'react'
import { getNimAi } from '../api/finance'

export default function NimAi() {
  const userEmail = localStorage.getItem('username') || ''
  const now = new Date()
  const [tips, setTips] = useState<string[]>([])
  const [error, setError] = useState<string | null>(null)

  useEffect(() => {
    getNimAi({ userEmail, year: now.getFullYear(), month: now.getMonth() + 1 }).then(setTips).catch(e => setError(e.message))
  }, [])

  return (
    <div>
      <h2>NimAi</h2>
      {error && <p style={{ color: 'red' }}>{error}</p>}
      <ul>
        {tips.map((t, i) => (<li key={i}>{t}</li>))}
      </ul>
    </div>
  )
}

