const API = import.meta.env.VITE_PLANES_API_URL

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

  // DELETE responde 204, sin contenido
  return respuesta.status === 204 ? null : respuesta.json()
}

export const listarPlanes = () => solicitar('/planes')

export const crearPlan = (datos) =>
  solicitar('/planes', { method: 'POST', datos })

export const actualizarPlan = (id, datos) =>
  solicitar(`/planes/${id}`, { method: 'PUT', datos })

export const borrarPlan = (id) =>
  solicitar(`/planes/${id}`, { method: 'DELETE' })