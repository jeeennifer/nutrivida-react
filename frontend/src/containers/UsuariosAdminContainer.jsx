import { useState } from 'react'
import { Alert } from 'react-bootstrap'
import { useNutrivida } from '../hooks/useNutrivida'
import { TablaAdministrador } from '../components/organisms/TablaAdministrador'

// CONTAINER: prepara las filas y conecta las acciones de usuarios.
export function UsuariosAdminContainer() {
  const { usuarios, eliminarUsuario } = useNutrivida()
  const [error, setError] = useState('')

  const filas = usuarios.map((usuario) => ({
    id: usuario.run,
    celdas: [
      usuario.run,
      `${usuario.nombre} ${usuario.apellidos}`,
      usuario.correo,
      usuario.tipo,
    ],
    editar: `/admin/usuarios/${encodeURIComponent(usuario.run)}/editar`,
  }))

  async function eliminar(run) {
    if (!window.confirm('¿Eliminar este usuario?')) {
      return
    }

    setError('')

    try {
      await eliminarUsuario(run)
    } catch (e) {
      setError(e.message)
    }
  }

  return (
    <>
      {error && <Alert variant="danger">{error}</Alert>}
      <TablaAdministrador
        titulo="Listado de usuarios"
        columnas={['RUN', 'Nombre completo', 'Correo', 'Tipo']}
        filas={filas}
        nuevo={{ to: '/admin/usuarios/nuevo', texto: '+ Nuevo usuario' }}
        onEliminar={eliminar}
      />
    </>
  )
}