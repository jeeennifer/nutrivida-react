import { useEffect, useState } from 'react'
import { Alert, Container, Spinner } from 'react-bootstrap'
import { listarPlanes } from '../services/planesService'
import { NutrividaContainer } from './NutrividaContainer'

// CONTAINER: pide los planes a la API antes de mostrar la aplicación.
export function CargaPlanesContainer({ children }) {
  const [planes, setPlanes] = useState(null)
  const [error, setError] = useState('')

  useEffect(() => {
    listarPlanes()
      .then(setPlanes)
      .catch(() => setError('No se pudieron cargar los planes. Intenta nuevamente.'))
  }, [])

  if (error) {
    return (
      <Container className="py-5">
        <Alert variant="danger">{error}</Alert>
      </Container>
    )
  }

  if (!planes) {
    return (
      <Container className="py-5 text-center">
        <Spinner animation="border" role="status" />
      </Container>
    )
  }

  return (
    <NutrividaContainer planesIniciales={planes}>
      {children}
    </NutrividaContainer>
  )
}