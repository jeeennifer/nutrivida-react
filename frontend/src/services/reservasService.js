const API = import.meta.env.VITE_RESERVAS_API_URL

export async function crearReserva(datos) {
  let respuesta

  try {
    respuesta = await fetch(`${API}/reservas`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(datos),
    })
  } catch {
    throw new Error('No se pudo conectar con el servidor.')
  }

  if (!respuesta.ok) {
    const error = await respuesta.json().catch(() => ({}))
    throw new Error(error.message || `Error ${respuesta.status}`)
  }

  return respuesta.json()
}