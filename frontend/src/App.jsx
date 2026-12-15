import { BrowserRouter } from 'react-router'
import AppRouter from './routes/AppRouter.jsx'

export default function App({ authState }) {
  return (
    <BrowserRouter>
      <AppRouter authState={authState} />
    </BrowserRouter>
  )
}
