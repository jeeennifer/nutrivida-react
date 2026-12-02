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

// CONTAINER: formulario de creación y edición de un usuario.
// El RUN identifica la cuenta y queda bloqueado durante la edición.
export function EditorUsuarioContainer({ usuario }) {
  const { guardarUsuario } = useNutrivida()
  const [guardando, setGuardando] = useState(false)
  const form = useFormulario({
    run: usuario?.run ?? '',
    nombre: usuario?.nombre ?? '',
    apellidos: usuario?.apellidos ?? '',
    correo: usuario?.correo ?? '',
    password: '',
    tipo: usuario?.tipo ?? '',
  })

  const configuracion = {
    ...FORMULARIOS.usuarioAdmin,
    titulo: usuario ? 'Editar usuario' : 'Nuevo usuario',
    volver: '/admin/usuarios',
    campos: FORMULARIOS.usuarioAdmin.campos.map((campo) =>
      campo.name === 'run'
        ? { ...campo, disabled: Boolean(usuario) }
        : campo,
    ),
  }

  async function enviar(evento) {
    evento.preventDefault()

    if (guardando || form.enviando) {
      return
    }

    const datos = form.valores
    const errores = {
      run: usuario ? '' : validarRun(datos.run),
      nombre: validarTexto(datos.nombre, 'El nombre', 2, 50),
      apellidos: validarTexto(datos.apellidos, 'Los apellidos', 2, 100),
      correo: validarCorreo(datos.correo),
      password: !usuario || datos.password !== ''
        ? validarPassword(datos.password)
        : '',
      tipo: ['Administrador', 'Nutricionista', 'Paciente'].includes(datos.tipo)
        ? ''
        : 'Selecciona un tipo de usuario.',
    }

    if (!form.comprobar(errores, 'Revisa los campos marcados antes de guardar.')) {
      return
    }

    const nuevos = {
      run: datos.run.trim().toUpperCase(),
      nombre: datos.nombre.trim(),
      apellidos: datos.apellidos.trim(),
      correo: datos.correo.trim().toLowerCase(),
      tipo: datos.tipo,
    }

    // Al editar, si la contraseña queda vacía se mantiene la anterior.
    if (datos.password) {
      nuevos.password = datos.password
    }

    setGuardando(true)

    try {
      await guardarUsuario(nuevos, usuario?.run)
      form.exito('Usuario guardado correctamente.', '/admin/usuarios')
    } catch (error) {
      form.errorServidor(error)
    } finally {
      setGuardando(false)
    }
  }

  return (
    <FormularioNutrivida
      configuracion={configuracion}
      {...form}
      enviando={guardando || form.enviando}
      onSubmit={enviar}
    />
  )
}