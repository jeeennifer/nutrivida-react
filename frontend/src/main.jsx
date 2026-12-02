import { StrictMode } from 'react'
import { createRoot } from 'react-dom/client'
import { BrowserRouter } from 'react-router-dom'
import 'bootstrap/dist/css/bootstrap.min.css'
import './index.css'
import App from './App.jsx'
import { CargaPlanesContainer } from './containers/CargaPlanesContainer'

createRoot(document.getElementById('root')).render(
  <StrictMode>
    <BrowserRouter>
      <CargaPlanesContainer>
        <App />
      </CargaPlanesContainer>
    </BrowserRouter>
  </StrictMode>,
)