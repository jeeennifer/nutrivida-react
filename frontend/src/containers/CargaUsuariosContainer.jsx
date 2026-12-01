import { useEffect, useState } from 'react'
import { Outlet } from 'react-router-dom'
import { Alert, Container, Spinner } from 'react-bootstrap'
import { useNutrivida } from '../hooks/useNutrivida'

// CONTAINER: pide los usuarios a la API antes de mostrar su administración.
export function CargaUsuariosContainer() {
  const { cargarUsuarios } = useNutrivida()
  const [cargando, setCargando] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    cargarUsuarios()
      .catch((e) => setError(e.message))
      .finally(() => setCargando(false))
  }, [cargarUsuarios])

  if (cargando) {
    return (
      <Container className="py-5 text-center">
        <Spinner animation="border" role="status" />
      </Container>
    )
  }

  if (error) {
    return (
      <Container className="py-5">
        <Alert variant="danger">{error}</Alert>
      </Container>
    )
  }

  return <Outlet />
}