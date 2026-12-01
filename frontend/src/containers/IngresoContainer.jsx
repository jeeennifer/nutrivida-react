import { useState } from 'react'
import { useLocation } from 'react-router-dom'
import { useNutrivida } from '../hooks/useNutrivida'
import { useFormulario } from '../hooks/useFormulario'
import { FormularioNutrivida } from '../components/organisms/FormularioNutrivida'
import { FORMULARIOS } from '../data/formularios'
import { validarCorreo, validarPassword } from '../utils/validaciones'
import { destinoPaciente } from '../utils/almacenamiento'

// CONTAINER: inicia sesión mediante la API y distingue administrador/paciente.
export function IngresoContainer() {
  const { ingresar } = useNutrivida()
  const form = useFormulario({ correo: '', password: '' })
  const [consultando, setConsultando] = useState(false)
  const location = useLocation()

  async function enviar(evento) {
    evento.preventDefault()

    if (consultando || form.enviando) {
      return
    }

    const { correo, password } = form.valores
    const errores = {
      correo: validarCorreo(correo),
      password: validarPassword(password),
    }

    if (!form.comprobar(errores)) {
      return
    }

    setConsultando(true)

    try {
      const usuario = await ingresar(correo.trim().toLowerCase(), password)

      let destino = destinoPaciente()

      if (usuario.tipo === 'Administrador') {
        destino = '/admin'
      } else if (location.state?.destino === '/agendar-cita') {
        destino = '/agendar-cita'
      }

      form.exito('¡Sesión iniciada correctamente!', destino, 600)
    } catch (error) {
      form.error(error.message)
    } finally {
      setConsultando(false)
    }
  }

  return (
    <FormularioNutrivida
      configuracion={FORMULARIOS.ingreso}
      {...form}
      enviando={consultando || form.enviando}
      onSubmit={enviar}
    />
  )
}