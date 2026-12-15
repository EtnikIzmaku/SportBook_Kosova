import { BrowserRouter } from 'react-router'
import { AuthProvider } from './features/auth/context/AuthContext.jsx'
import AppRouter from './routes/AppRouter.jsx'

export default function App() {
  return (
    <BrowserRouter>
      <AuthProvider>
        <AppRouter />
      </AuthProvider>
    </BrowserRouter>
  )
}
