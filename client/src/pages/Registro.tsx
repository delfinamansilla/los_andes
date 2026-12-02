import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import '../styles/Registro.css';
import Navbar from './Navbar';
import { API_URL } from "../config";
import { CODIGOS_PAIS } from "../codigosPais";

const Registro: React.FC = () => {
  const [rol, setRol] = useState<'socio' | 'administrador'>('socio');
  
  const [formData, setFormData] = useState({
    nombre_completo: '',
    dni: '',
    telefono: '',
    mail: '',
    fecha_nacimiento: '',
    contrasenia: '',
	cod_pais: '',
  });
  const [isPasswordVisible, setIsPasswordVisible] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [success, setSuccess] = useState<string | null>(null);
  const navigate = useNavigate();

  const toggleRol = () => {
    setRol((prev) => (prev === 'socio' ? 'administrador' : 'socio'));
  };

  const togglePasswordVisibility = () => {
    setIsPasswordVisible((prev) => !prev);
  };

const handleInputChange = (e: React.ChangeEvent<HTMLInputElement | HTMLSelectElement>) => {    const { name, value } = e.target;
    setFormData((prevData) => ({
      ...prevData,
      [name]: value,
    }));
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setError(null);
    setSuccess(null);
	const { nombre_completo, dni, cod_pais, telefono, mail, fecha_nacimiento, contrasenia } = formData;
	if (![nombre_completo, dni, cod_pais, telefono, mail, fecha_nacimiento, contrasenia].every(v => v.trim() !== '')) {
	      setError('Debe completar todos los campos para continuar');
	      return;
	    }
	
	const mailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
	if (!mailRegex.test(formData.mail.trim())) {
	  setError('El formato del email no es válido.');
	  return;
	}
	

    try {
      const params = new URLSearchParams();
      params.append('action', 'registrar');
      params.append('nombre_completo', formData.nombre_completo);
      params.append('dni', formData.dni);
	  params.append('cod_pais', formData.cod_pais);
      params.append('telefono', formData.telefono);
      params.append('mail', formData.mail);
      params.append('fecha_nacimiento', formData.fecha_nacimiento);
      params.append('contrasenia', formData.contrasenia);
      params.append('rol', rol);

	  const res = await fetch(`${API_URL}/usuario`, {
	    method: 'POST',
	    headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
	    body: params.toString(),
	  });

	  const text = await res.text();

	  if (res.ok) {
	    setSuccess('Usuario registrado correctamente. Redirigiendo...');
	    setTimeout(() => navigate('/login'), 4000);
	  } else {
		let msg = text;
		try { msg = JSON.parse(text).error || text; } catch {}
		setError(msg);
	  }

    } catch (err) {
      console.error(err);
      setError('Error al conectar con el servidor.');
    }
  };

  return (
    <div className="registro-page">
	<Navbar/>
      <div className="content-area">
        <div className="form-container">
          <h2>Registro de {rol === 'socio' ? 'Socio' : 'Administrador'}</h2>
          {error && <p className="error-box">{error}</p>}
          {success && <p className="success-box">{success}</p>}

		  <form onSubmit={handleSubmit} autoComplete="off" noValidate>
		  
		  <input style={{ display: 'none' }} type="text" autoComplete="username" />
		  <input style={{ display: 'none' }} type="password" autoComplete="new-password" />


            <input
              type="text"
              placeholder="Nombre Completo"
              name="nombre_completo"
              value={formData.nombre_completo}
              onChange={handleInputChange}
              required
            />

            <input
              type="text"
              placeholder="DNI"
              name="dni"
              value={formData.dni}
              onChange={handleInputChange}
              required
            />
			<div className="telefono-row">
				<select name="cod_pais" value={formData.cod_pais} onChange={handleInputChange} required>
				<option value="" disabled>Seleccioná un país</option>
				{CODIGOS_PAIS.map((c) => (
				  <option key={c.pais} value={c.codigo}>{c.pais} ({c.codigo})</option>
				))}
				</select>
	
	            <input
	              type="tel"
	              placeholder="Teléfono"
	              name="telefono"
	              value={formData.telefono}
	              onChange={handleInputChange}
	              required
	            />
			</div>

            <input
              type="email"
              placeholder="Email"
              name="mail"
              value={formData.mail}
              onChange={handleInputChange}
              required
            />

            <input
              type="date"
              name="fecha_nacimiento"
              value={formData.fecha_nacimiento}
              onChange={handleInputChange}
              required
            />

            <div className="password-field">
              <input
                type={isPasswordVisible ? 'text' : 'password'}
                placeholder="Contraseña"
                name="contrasenia"
                value={formData.contrasenia}
                onChange={handleInputChange}
                required
              />
              <button type="button" onClick={togglePasswordVisibility}>
                {isPasswordVisible ? '🔒' : '👁️'}
              </button>
            </div>

            <button type="submit" className="btn-primary">Registrarse</button>
          </form>

          <div className="separador">
            <button onClick={toggleRol} className="btn-toggle-role">
              {rol === 'socio'
                ? 'Registrarme como Administrador'
                : 'Registrarme como Socio'}
            </button>
          </div>

          <div className="volver-container">
            <button onClick={() => navigate('/login')} className="volver-btn">
              Volver al Login
            </button>
          </div>
        </div>
      </div>
    </div>
  );
};

export default Registro;
