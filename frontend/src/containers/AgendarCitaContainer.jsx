import { useState } from 'react'
import { Navigate, useNavigate } from 'react-router-dom'
import { useNutrivida } from '../hooks/useNutrivida'
import { useFormulario } from '../hooks/useFormulario'
import { FormularioNutrivida } from '../components/organisms/FormularioNutrivida'
import { FORMULARIOS } from '../data/formularios'
import { fechaLocalActual, formatearPrecio } from '../utils/formato'
import { presentarReservas } from '../utils/presentacion'
import { guardarDestinoTrasLogin } from '../utils/almacenamiento'

// CONTAINER: valida fecha y horario, y confirma la reserva mediante la API.
export function AgendarCitaContainer() {
  const { carrito, total, confirmarCita } = useNutrivida()
  const form = useFormulario({ fecha: '', hora: '' })
  const [guardando, setGuardando] = useState(false)
  const [confirmada, setConfirmada] = useState(false)
  const navigate = useNavigate()
  const hoy = fechaLocalActual()

  const configuracion = {
    ...FORMULARIOS.cita,
    campos: FORMULARIOS.cita.campos.map((campo) =>
      campo.name === 'fecha' ? { ...campo, min: hoy } : campo,
    ),
  }

  async function enviar(evento) {
    evento.preventDefault()

    if (guardando) {
      return
    }

    const { fecha, hora } = form.valores
    const horarios = FORMULARIOS.cita.campos
      .find((campo) => campo.name === 'hora')
      .opciones.map((opcion) => opcion.value)
      .filter(Boolean)

    let errorFecha = ''

    if (!fecha) {
      errorFecha = 'Selecciona un día para tu cita.'
    } else if (fecha < hoy) {
      errorFecha = 'La fecha no puede ser anterior a hoy.'
    }

    const errores = {
      fecha: errorFecha,
      hora: horarios.includes(hora) ? '' : 'Selecciona un horario.',
    }

    if (!form.comprobar(errores)) {
      return
    }

    setGuardando(true)

    const resultado = await confirmarCita(fecha, hora)

    if (resultado.sinSesion) {
      guardarDestinoTrasLogin('/agendar-cita')
      navigate('/login')
      return
    }

    if (resultado.error) {
      setGuardando(false)
      form.errorServidor({ message: resultado.error, campos: resultado.campos })
      return
    }

    setConfirmada(true)
  }

  if (confirmada) {
    return <Navigate to="/cita-confirmada" replace />
  }

  // Mientras se guarda no se redirige, porque al confirmar se vacía el carrito.
  if (carrito.length === 0 && !guardando) {
    return <Navigate to="/planes" replace />
  }

  return (
    <FormularioNutrivida
      configuracion={configuracion}
      {...form}
      enviando={guardando}
      onSubmit={enviar}
      resumen={{
        items: presentarReservas(carrito),
        total: formatearPrecio(total),
      }}
    />
  )
}