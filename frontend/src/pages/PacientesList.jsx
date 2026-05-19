import React, { useEffect, useState } from 'react'
import { getErrorMessage, pacientesApi } from '../services/api'

export default function PacientesList() {
  const [pacientes, setPacientes] = useState([])

  useEffect(() => {
    pacientesApi.getAll()
      .then(res => setPacientes(res.data))
      .catch(error => alert(getErrorMessage(error)))
  }, [])

  const eliminar = async (id) => {
    try {
      await pacientesApi.delete(id)
      setPacientes(prev => prev.filter(p => p.id !== id))
    } catch (error) {
      alert(getErrorMessage(error))
    }
  }

  return (
    <div>
      <h2>Pacientes</h2>
      {pacientes.length > 0 ? (
        <table>
          <thead>
            <tr>
              <th>#</th>
              <th>Nombre</th>
              <th>DNI</th>
              <th>Email</th>
              <th>Teléfono</th>
              <th>No-shows</th>
              <th>Bloqueado</th>
              <th>Acciones</th>
            </tr>
          </thead>
          <tbody>
            {pacientes.map(p => (
              <tr key={p.id}>
                <td>{p.id}</td>
                <td>{p.nombreCompleto}</td>
                <td>{p.dni}</td>
                <td>{p.email}</td>
                <td>{p.telefono}</td>
                <td>{p.noShowCount}</td>
                <td>{p.bloqueado ? 'Sí' : 'No'}</td>
                <td><button className="btn-danger" onClick={() => eliminar(p.id)}>Eliminar</button></td>
              </tr>
            ))}
          </tbody>
        </table>
      ) : (
        <p>No hay pacientes registrados.</p>
      )}
    </div>
  )
}
