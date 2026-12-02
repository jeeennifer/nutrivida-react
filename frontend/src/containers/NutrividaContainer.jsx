import { useCallback, useEffect, useMemo, useState } from 'react'
import { ContextoNutrivida } from '../context/NutriContext'
import { borrarDestinoTrasLogin, guardarDatos, leerObjeto, leerSesion, persistirSesion } from '../utils/almacenamiento'
import { rutaImagen } from '../utils/formato'
import { useCarrito } from '../hooks/useCarrito'
import { actualizarPlan, borrarPlan, crearPlan, listarPlanes } from '../services/planesService'
import { crearReserva } from '../services/reservasService'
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

  // PLANES: se guardan en la API y luego se vuelve a pedir el listado.
  async function refrescarPlanes() {
    try {
      setPlanes(await listarPlanes())
    } catch {
      // Si falla, se mantienen los planes que ya estaban en pantalla.
    }
  }

  async function guardarPlan(datos, id) {
    if (id) {
      await actualizarPlan(id, datos)
    } else {
      await crearPlan({
        ...datos,
        imagen: '/assets/img/plan-consulta.jpg',
      })
    }

    await refrescarPlanes()
  }

  async function eliminarPlan(id) {
    await borrarPlan(id)
    eliminarDelCarrito(id)
    await refrescarPlanes()
  }

  // USUARIOS: se consultan y guardan mediante la API.
  const cargarUsuarios = useCallback(async () => {
    setUsuarios(await listarUsuarios())
  }, [])

  async function refrescarUsuarios() {
    // El registro público no necesita pedir la lista de usuarios.
    if (sesion?.tipo !== 'Administrador') {
      return
    }

    try {
      await cargarUsuarios()
    } catch {
      // El cambio ya se guardó: no se informa como un error al guardar.
    }
  }

  async function guardarUsuario(datos, runOriginal) {
    if (!runOriginal) {
      await crearUsuario(datos)
    } else {
      const guardado = await actualizarUsuario(runOriginal, datos)

      if (sesion?.run === runOriginal) {
        setSesion(persistirUsuarioSesion(guardado))
      }
    }

    await refrescarUsuarios()
  }

  async function eliminarUsuario(run) {
    await borrarUsuario(run)

    if (sesion?.run === run) {
      cerrarSesion()
      return
    }

    await refrescarUsuarios()
  }

  // RESERVA: la API comprueba los cupos, calcula el total y guarda la cita.
  async function confirmarCita(fecha, hora) {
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

    let reserva

    try {
      reserva = await crearReserva({
        correoPaciente: sesion.correo,
        fecha,
        hora,
        detalle: carrito.map((item) => ({
          planId: item.id,
          cantidad: item.cantidad,
        })),
      })
    } catch (error) {
      refrescarPlanes()
        return { error: error.message, campos: error.campos }
    }

    const cita = {
      planes: reserva.detalle.map((item) => ({
        id: item.planId,
        nombre: item.nombre,
        precio: item.precio,
        cantidad: item.cantidad,
      })),
      total: reserva.total,
      fecha: reserva.fecha,
      hora: reserva.hora,
      correoPaciente: sesion.correo,
    }

    guardarDatos('ultimaCita', cita)
    setUltimaCita(cita)
    vaciarCarrito()
    refrescarPlanes()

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