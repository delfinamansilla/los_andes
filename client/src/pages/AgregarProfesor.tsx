import React, { useState,useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import NavbarAdmin from '../pages/NavbarAdmin';
import '../styles/AgregarProfesor.css';
import { API_URL } from "../config";
import { CODIGOS_PAIS } from "../codigosPais";

const AgregarProfesor: React.FC = () => {
  const [nombreCompleto, setNombreCompleto] = useState('');
  const [codPais, setCodPais] = useState('');
  const [telefono, setTelefono] = useState('');
  const [mail, setMail] = useState('');
  const [error, setError] = useState<string | null>(null);
  const [success, setSuccess] = useState<string | null>(null);
  const navigate = useNavigate();

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setError(null);
    setSuccess(null);
	if (!nombreCompleto || !codPais || !telefono || !mail) {
      setError('❌ Todos los campos son obligatorios.');
      return;
    }


    try {
      const params = new URLSearchParams();
      params.append('action', 'agregar');
      params.append('nombre_completo', nombreCompleto);
	  params.append('cod_pais', codPais);
      params.append('telefono', telefono);
      params.append('mail', mail);

      const res = await fetch(`${API_URL}/profesor`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
        body: params.toString(),
      });
	  
	     const responseClone = res.clone();

	     const rawText = await responseClone.text();

      const data = await res.json();

      if (data && data.status === 'ok') {
        setSuccess('¡Profesor agregado exitosamente!');

        setNombreCompleto('');
		setCodPais('');
        setTelefono('');
        setMail('');
		setTimeout(() => {
		         navigate('/listado-profesor');
		       }, 1500);
      } else {
        setError(data.message || 'Error inesperado al agregar el profesor.');
      }
    } catch (err) {
      console.error(err);
      setError('Error al conectar con el servidor.');
    }
  };

  return (
	
    <div className="agregar-profesor-page">
	<NavbarAdmin />
	<div className="content-area"> 
      <div className="form-container">
	 
        <h2>Agregar Nuevo Profesor</h2>
        <p>Complete los datos para registrar un nuevo profesor en el sistema.</p>

        <form onSubmit={handleSubmit}>
          <div className="form-group">
            <label htmlFor="nombreCompleto">Nombre Completo</label>
            <input
              id="nombreCompleto"
              type="text"
              className="inp"
              placeholder="Ej: Juan Pérez"
              value={nombreCompleto}
              onChange={(e) => setNombreCompleto(e.target.value)}
            />
          </div>

          <div className="form-group">
            <label htmlFor="telefono">Teléfono</label>
			<div className="telefono-row">
			  <select id="cod_pais" value={codPais} onChange={(e) => setCodPais(e.target.value)} required>
			    <option value="" disabled>País</option>
			    {CODIGOS_PAIS.map((c) => (
			      <option key={c.pais} value={c.codigo}>{c.pais} ({c.codigo})</option>
			    ))}
			  </select>
			  <input
			    id="telefono"
			    type="tel"
			    className="inp"
			    placeholder="Ej: 93415061823"
			    value={telefono}
			    onChange={(e) => setTelefono(e.target.value)}
			  />
			</div>
			<select id="cod_pais" className="inp" value={codPais} onChange={(e) => setCodPais(e.target.value)}>
			<option value="" disabled>Seleccioná un país</option>
			{CODIGOS_PAIS.map((c) => (
			  <option key={c.pais} value={c.codigo}>{c.pais} ({c.codigo})</option>
			))}
			</select>
            <input
              id="telefono"
              type="tel"
              className="inp"
              placeholder="Ej: 93415061823 (sin código de país)"
              value={telefono}
              onChange={(e) => setTelefono(e.target.value)}
            />
          </div>

          <div className="form-group">
            <label htmlFor="mail">Email</label>
            <input
              id="mail"
              type="email"
              className="inp"
              placeholder="Ej: juan.perez@example.com"
              value={mail}
              onChange={(e) => setMail(e.target.value)}
            />
          </div>

          <button type="submit" className="btn_agregar">Agregar Profesor</button>
        </form>

        {error && <p className="error-box">{error}</p>}
        {success && <p className="success-box">{success}</p>}
      </div>
	  </div>
    </div>
  );
};

export default AgregarProfesor;