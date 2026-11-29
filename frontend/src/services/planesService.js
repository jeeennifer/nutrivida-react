const API = import.meta.env.VITE_PLANES_API_URL

export async function listarPlanes() {
  const respuesta = await fetch(`${API}/planes`)

  if (!respuesta.ok) {
    throw new Error(`Error ${respuesta.status}`)
  }

  return respuesta.json()
}