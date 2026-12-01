import { useCallback, useEffect, useMemo, useState } from 'react'
import { ContextoNutrivida } from '../context/NutriContext'
import { borrarDestinoTrasLogin, guardarDatos, leerObjeto, leerSesion, persistirSesion } from '../utils/almacenamiento'
import { rutaImagen } from '../utils/formato'
import { useCarrito } from '../hooks/useCarrito'
import { actualizarPlan, borrarPlan, crearPlan } from '../services/planesService'
import { actualizarUsuario, borrarUsuario, crearUsuario, iniciarSesion, listarUsuarios } from '../services/usuariosService'

// Solo se recupera la sesión si coincide con el correo guardado.
function leerUsuarioSesion() {
  const identidad = leerSesion()
  const usuario = leerObjeto('usuarioSesion')

  return identidad && usuario?.correo?.toLowerCase() === identidad.correo
    ? usuario
    : null
}

// Guarda los datos de la sesión, nunca la contraseña.
function persistirUsuarioSesion(usuario) {
  const datos = usuario && {
    run: usuario.run,
    nombre: usuario.nombre,
    correo: usuario.correo,
    tipo: usuario.tipo,
  }

  guardarDatos('usuarioSesion', datos)
  persistirSesion(datos)

  return datos
}

// CONTAINER raíz: estado y persistencia de Nutrivida.
export function NutrividaContainer({ children, planesIniciales }) {
  const [planes, setPlanes] = useState(planesIniciales)
  const [usuarios, setUsuarios] = useState([])
  const [sesion, setSesion] = useState(leerUsuarioSesion)
  const [ultimaCita, setUltimaCita] = useState(() => leerObjeto('ultimaCita'))

  const catalogo = useMemo(() =>
    planes.map((plan) => ({
      ...plan,
      imagen: rutaImagen(plan.imagen),
    })),
    [planes],
  )

  // CARRITO: su estado y sus reglas viven en el hook useCarrito.
  const {
    carrito, total, cantidad, panelAbierto, setPanelAbierto,
    aviso, setAviso, agregarPlan, restarPlan,
    eliminarDelCarrito, vaciarCarrito,
  } = useCarrito(catalogo)

  // SINCRONIZACIÓN: recoge cambios realizados desde otra pestaña del sitio.
  useEffect(() => {
    function sincronizar(evento) {
      if (evento.storageArea !== localStorage) {
        return
      }

      if (
        !evento.key ||
        ['sesionActiva', 'correoSesion', 'usuarioSesion'].includes(evento.key)
      ) {
        setSesion(leerUsuarioSesion())
      }

      if (!evento.key || evento.key === 'ultimaCita') {
        setUltimaCita(leerObjeto('ultimaCita'))
      }
    }

    window.addEventListener('storage', sincronizar)

    return () => window.removeEventListener('storage', sincronizar)
  }, [])

  // SESIÓN: las credenciales se comprueban en la API.
  async function ingresar(correo, password) {
    const usuario = await iniciarSesion(correo, password)
    setSesion(persistirUsuarioSesion(usuario))
    return usuario
  }

  function cerrarSesion() {
    persistirUsuarioSesion(null)
    borrarDestinoTrasLogin()
    setSesion(null)
    vaciarCarrito()
    setPanelAbierto(false)
  }

  // PLANES: se guardan en la API y luego se actualiza la pantalla.
  async function guardarPlan(datos, id) {
    if (id) {
      const guardado = await actualizarPlan(id, datos)
      setPlanes((actuales) =>
        actuales.map((plan) => (plan.id === id ? guardado : plan)),
      )
    } else {
      const creado = await crearPlan({
        ...datos,
        imagen: '/assets/img/plan-consulta.jpg',
      })
      setPlanes((actuales) => [...actuales, creado])
    }
  }

  async function eliminarPlan(id) {
    await borrarPlan(id)
    setPlanes((actuales) => actuales.filter((plan) => plan.id !== id))
    eliminarDelCarrito(id)
  }

  // USUARIOS: se consultan y guardan mediante la API.
  const cargarUsuarios = useCallback(async () => {
    setUsuarios(await listarUsuarios())
  }, [])

  async function guardarUsuario(datos, runOriginal) {
    if (!runOriginal) {
      const creado = await crearUsuario(datos)
      setUsuarios((actuales) => [...actuales, creado])
      return
    }

    const guardado = await actualizarUsuario(runOriginal, datos)
    setUsuarios((actuales) =>
      actuales.map((usuario) =>
        usuario.run === runOriginal ? guardado : usuario,
      ),
    )

    if (sesion?.run === runOriginal) {
      setSesion(persistirUsuarioSesion(guardado))
    }
  }

  async function eliminarUsuario(run) {
    await borrarUsuario(run)
    setUsuarios((actuales) => actuales.filter((usuario) => usuario.run !== run))

    if (sesion?.run === run) {
      cerrarSesion()
    }
  }

  // RESERVA: valida toda la selección antes de descontar un solo cupo.
  function confirmarCita(fecha, hora) {
    const sesionActual = leerSesion()

    if (
      !sesionActual ||
      sesionActual.correo !== sesion?.correo.toLowerCase()
    ) {
      setSesion(leerUsuarioSesion())

      return {
        error: 'Debes iniciar sesión para confirmar la cita.',
        sinSesion: true,
      }
    }

    if (carrito.length === 0) {
      return { error: 'Tu carrito está vacío.' }
    }

    const actuales = planes

    for (const item of carrito) {
      const plan = actuales.find((actual) => actual.id === item.id)

      if (!plan || item.cantidad > plan.stock) {
        return {
          error: 'Un plan ya no está disponible o no tiene cupos suficientes. ' +
            'Revisa Mis Horas.',
        }
      }
    }

    const actualizados = actuales.map((plan) => ({
      ...plan,
      stock: plan.stock - (
        carrito.find((item) => item.id === plan.id)?.cantidad ?? 0
      ),
    }))

    const cita = { planes: carrito, total, fecha, hora, correoPaciente: sesion.correo }

    guardarDatos('ultimaCita', cita)
    setPlanes(actualizados)
    setUltimaCita(cita)
    vaciarCarrito()

    return { cita }
  }

  const contexto = {
    planes: catalogo, usuarios, carrito, total, cantidad, sesion, ultimaCita,
    panelAbierto, setPanelAbierto, aviso, setAviso,
    agregarPlan, restarPlan, eliminarDelCarrito, vaciarCarrito,
    ingresar, cerrarSesion, guardarPlan, eliminarPlan, cargarUsuarios, guardarUsuario, eliminarUsuario, confirmarCita,
  }

  return (
    <ContextoNutrivida.Provider value={contexto}>
      {children}
    </ContextoNutrivida.Provider>
  )
}