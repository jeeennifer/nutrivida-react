import { useState } from 'react'
import { useNutrivida } from '../hooks/useNutrivida'
import { useFormulario } from '../hooks/useFormulario'
import { FormularioNutrivida } from '../components/organisms/FormularioNutrivida'
import { FORMULARIOS } from '../data/formularios'
import {
  validarCorreo,
  validarPassword,
  validarRun,
  validarTexto,
} from '../utils/validaciones'

const VACIO = {
  run: '',
  nombre: '',
  apellidos: '',
  correo: '',
  password: '',
}

// CONTAINER: registra pacientes mediante la API.
export function RegistroContainer() {
  const { guardarUsuario } = useNutrivida()
  const form = useFormulario(VACIO)
  const [guardando, setGuardando] = useState(false)

  async function enviar(evento) {
    evento.preventDefault()

    if (guardando || form.enviando) {
      return
    }

    const datos = form.valores
    const errores = {
      run: validarRun(datos.run),
      nombre: validarTexto(datos.nombre, 'El nombre', 2, 50),
      apellidos: validarTexto(datos.apellidos, 'Los apellidos', 2, 100),
      correo: validarCorreo(datos.correo),
      password: validarPassword(datos.password),
    }

    if (!form.comprobar(errores)) {
      return
    }

    setGuardando(true)

    try {
      await guardarUsuario({
        run: datos.run.trim().toUpperCase(),
        nombre: datos.nombre.trim(),
        apellidos: datos.apellidos.trim(),
        correo: datos.correo.trim().toLowerCase(),
        password: datos.password,
        tipo: 'Paciente',
      })

      form.setValores(VACIO)
      form.exito(
        '¡Cuenta creada con éxito! Ahora puedes iniciar sesión.',
        '/login',
        900,
      )
    } catch (error) {
      form.errorServidor(error)
    } finally {
      setGuardando(false)
    }
  }

  return (
    <FormularioNutrivida
      configuracion={FORMULARIOS.registro}
      {...form}
      enviando={guardando || form.enviando}
      onSubmit={enviar}
    />
  )
}