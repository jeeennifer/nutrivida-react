import { useNutrivida } from '../hooks/useNutrivida'
import { useFormulario } from '../hooks/useFormulario'
import { FormularioNutrivida } from '../components/organisms/FormularioNutrivida'
import { FORMULARIOS } from '../data/formularios'
import { validarTexto, validarPrecio, validarStock } from '../utils/validaciones'
import { useState } from 'react'

// CONTAINER: formulario de creación y edición de un plan.
export function EditorPlanContainer({ plan }) {
  const { guardarPlan } = useNutrivida()
  const [guardando, setGuardando] = useState(false)
  const form = useFormulario({
    nombre: plan?.nombre ?? '',
    etiqueta: plan?.etiqueta ?? '',
    descripcion: plan?.descripcion ?? '',
    incluye: plan?.incluye.join('\n') ?? '',
    precio: plan?.precio ?? '',
    stock: plan?.stock ?? '',
  })

  const configuracion = {
    ...FORMULARIOS.planAdmin,
    titulo: plan ? 'Editar plan' : 'Nuevo plan',
    volver: '/admin/planes',
  }

    async function enviar(evento) {
    evento.preventDefault()

    if (guardando || form.enviando) {
      return
    }

    const datos = form.valores

    const errores = {
      nombre: validarTexto(datos.nombre, 'El nombre', 3, 100),
      etiqueta: validarTexto(datos.etiqueta, 'La categoría', 2, 50),
      precio: validarPrecio(datos.precio),
      stock: validarStock(datos.stock),
    }

    if (!form.comprobar(errores, 'Revisa los campos marcados antes de guardar.')) {
      return
    }

    const descripcion = datos.descripcion.trim()

    setGuardando(true)

    try {
      await guardarPlan(
        {
          nombre: datos.nombre.trim(),
          etiqueta: datos.etiqueta.trim(),
          descripcion,
          // Si la descripción no cambió, se conserva la descripción larga
          descripcionLarga: plan && descripcion === plan.descripcion
            ? plan.descripcionLarga
            : descripcion,
          incluye: datos.incluye
            .split('\n')
            .map((linea) => linea.trim())
            .filter(Boolean),
          precio: Number(datos.precio),
          stock: Number(datos.stock),
        },
        plan?.id,
      )
      form.exito('Plan guardado correctamente.', '/admin/planes')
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