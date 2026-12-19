import { BrowserRouter } from 'react-router'
import { AuthProvider } from './features/auth/context/AuthContext.jsx'
import AppRouter from './routes/AppRouter.jsx'
import MainLayout from './shared/layouts/MainLayout.jsx'

export default function App() {
  return (
    <BrowserRouter>
      <AuthProvider>
        <MainLayout>
          <AppRouter />
        </MainLayout>
      </AuthProvider>
    </BrowserRouter>
  )
}
