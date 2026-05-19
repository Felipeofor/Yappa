import React, { useEffect, useState } from 'react'
import { useParams, useNavigate } from 'react-router-dom'
import { getErrorMessage, turnosApi } from '../services/api'

const ESTADOS = ['Pendiente', 'Confirmado', 'Cancelado', 'Atendido', 'NoShow']

export default function TurnoDetalle() {
  const { id } = useParams()
  const [turno, setTurno] = useState(null)
  const [estadoSeleccionado, setEstadoSeleccionado] = useState('')
  const navigate = useNavigate()

  useEffect(() => {
    turnosApi.getById(id)
      .then(res => {
        setTurno(res.data)
        setEstadoSeleccionado(res.data.estado)
      })
      .catch(error => alert(getErrorMessage(error)))
  }, [id])

  const actualizarEstado = async () => {
    try {
      await turnosApi.actualizarEstado(id, { estado: estadoSeleccionado })
      setTurno(prev => ({ ...prev, estado: estadoSeleccionado }))
    } catch (error) {
      alert(getErrorMessage(error))
    }
  }

  const cancelarTurno = async () => {
    try {
      await turnosApi.cancelar(id)
      setTurno(prev => ({ ...prev, estado: 'Cancelado' }))
    } catch (error) {
      alert(getErrorMessage(error))
    }
  }

  const marcarAusencia = async () => {
    try {
      await turnosApi.marcarAusencia(id)
      setTurno(prev => ({ ...prev, estado: 'NoShow' }))
    } catch (error) {
      alert(getErrorMessage(error))
    }
  }

  if (!turno) return <p>Cargando...</p>

  return (
    <div className="card" style={{ maxWidth: '560px' }}>
      <h2>Turno #{turno.id}</h2>
      <p><strong>Paciente:</strong> {turno.paciente?.nombreCompleto}</p>
      <p><strong>Médico:</strong> {turno.medico?.nombreCompleto} — {turno.medico?.especialidad}</p>
      <p><strong>Sucursal:</strong> {turno.medico?.sucursal?.nombre}</p>
      <p><strong>Fecha y hora:</strong> {new Date(turno.fechaHora).toLocaleString('es-AR')}</p>
      <p><strong>Estado:</strong> <span className={`badge badge-${turno.estado?.toLowerCase()}`}>{turno.estado}</span></p>
      <p><strong>Motivo:</strong> {turno.motivo}</p>
      <hr />
      <h3>Actualizar estado</h3>
      <div style={{ display: 'flex', gap: '8px', alignItems: 'center' }}>
        <select value={estadoSeleccionado} onChange={e => setEstadoSeleccionado(e.target.value)}>
          {ESTADOS.map(e => <option key={e} value={e}>{e}</option>)}
        </select>
        <button onClick={actualizarEstado}>Guardar</button>
      </div>
      <div style={{ marginTop: '12px', display: 'flex', gap: '8px' }}>
        <button className="btn-danger" onClick={cancelarTurno}>Cancelar turno</button>
        <button className="btn-danger" onClick={marcarAusencia}>Marcar ausencia</button>
        <button onClick={() => navigate('/turnos')} style={{ background: '#6c757d' }}>Volver</button>
      </div>
    </div>
  )
}
