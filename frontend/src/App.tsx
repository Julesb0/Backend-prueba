import { Link, Outlet } from 'react-router-dom'

export default function App() {
  return (
    <div style={{ fontFamily: 'system-ui', maxWidth: 680, margin: '40px auto' }}>
      <nav style={{ display: 'flex', gap: 12, marginBottom: 16 }}>
        <Link to="/login">Login</Link>
        <Link to="/register">Registro</Link>
        <Link to="/welcome">Bienvenida</Link>
      </nav>
      <Outlet />
    </div>
  )
}

