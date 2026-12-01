const API = import.meta.env.VITE_USUARIOS_API_URL

async function solicitar(ruta, { method = 'GET', datos } = {}) {
  let respuesta

  try {
    respuesta = await fetch(`${API}${ruta}`, {
      method,
      headers: datos ? { 'Content-Type': 'application/json' } : undefined,
      body: datos ? JSON.stringify(datos) : undefined,
    })
  } catch {
    throw new Error('No se pudo conectar con el servidor.')
  }

  if (!respuesta.ok) {
    const error = await respuesta.json().catch(() => ({}))
    const fallo = new Error(error.message || `Error ${respuesta.status}`)
    fallo.campos = error.campos
    throw fallo
  }

  return respuesta.status === 204 ? null : respuesta.json()
}

export const iniciarSesion = (correo, password) =>
  solicitar('/auth/login', { method: 'POST', datos: { correo, password } })

export const listarUsuarios = () => solicitar('/usuarios')

export const crearUsuario = (datos) =>
  solicitar('/usuarios', { method: 'POST', datos })

export const actualizarUsuario = (run, datos) =>
  solicitar(`/usuarios/${run}`, { method: 'PUT', datos })

export const borrarUsuario = (run) =>
  solicitar(`/usuarios/${run}`, { method: 'DELETE' })