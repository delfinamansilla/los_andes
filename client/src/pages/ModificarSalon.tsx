import React, { useState, useEffect } from 'react';
import NavbarAdmin from './NavbarAdmin';
import { useNavigate } from 'react-router-dom';
import '../styles/ModificarSalon.css';
import { API_URL } from "../config";
import Modal from './Modal';

interface Salon {
  id: number;
  nombre: string;
  capacidad: number;
  descripcion: string;
  imagen: string | null;
  estado: boolean;
}

const ModificarSalon: React.FC = () => {
  const navigate = useNavigate();
  const [salon, setSalon] = useState<Salon | null>(null);

  const [mensajeExito, setMensajeExito] = useState('');
  const [mensajeError, setMensajeError] = useState('');

  const [nombre, setNombre] = useState('');
  const [capacidad, setCapacidad] = useState(0);
  const [descripcion, setDescripcion] = useState('');
  const [estado, setEstado] = useState(true);
  const [mostrarModal, setMostrarModal] = useState(false);
  const [nuevaImagen, setNuevaImagen] = useState<File | null>(null);

  const [previewImagen, setPreviewImagen] = useState<string | null>(null);

  useEffect(() => {
    const stored = localStorage.getItem('salonSeleccionado');
    if (!stored) {
      navigate('/salones-admin');
      return;
    }
    const s = JSON.parse(stored) as Salon;
    setSalon(s);
    setNombre(s.nombre);
    setCapacidad(s.capacidad);
    setDescripcion(s.descripcion);
	setEstado(s.estado !== false);

    setPreviewImagen(s.imagen);
  }, [navigate]);

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    if (!salon) return;
    if (salon.estado !== false && !estado) {
      setMostrarModal(true);
      return;
    }
    guardar();
  };

  const guardar = async () => {
    if (!salon) return;

    const formData = new FormData();
    formData.append('action', 'actualizar');
    formData.append('id', salon.id.toString());
    formData.append('nombre', nombre);
    formData.append('capacidad', capacidad.toString());
    formData.append('descripcion', descripcion);
	formData.append('estado', estado.toString());

    if (nuevaImagen) {
      formData.append('imagen', nuevaImagen);
    }	  else {
	    formData.append('imagenActual', salon.imagen ?? '');
	  }

    try {
      const res = await fetch(`${API_URL}/salon`, {
        method: 'POST',
        body: formData
      });

      if (res.ok) {
		const data = await res.json().catch(() => ({}));
		setMensajeExito(data.cancelados > 0
		  ? `Salón actualizado correctamente. Se cancelaron ${data.cancelados} reservas y se avisó por mail a los socios.`
		  : 'Salón actualizado correctamente');
		localStorage.removeItem('salonSeleccionado');
		setTimeout(() => navigate('/salones-admin'), 4000);
      } else {
		const data = await res.json().catch(() => ({}));
		setMensajeError(data.error || 'Error al actualizar el salón');
        setTimeout(() => setMensajeError(''), 3000);
      }
    } catch (err) {
      setMensajeError('Error de conexión con el servidor');
      setTimeout(() => setMensajeError(''), 3000);
    }
  };

  const handleImagenChange = (file: File | null) => {
    setNuevaImagen(file);

    if (file) {
      const reader = new FileReader();
      reader.onload = () => setPreviewImagen(reader.result as string);
      reader.readAsDataURL(file);
    }
  };

  if (!salon) return <p>Cargando salón...</p>;

  return (
	<div className="pag-modificar-salon">
	  <NavbarAdmin />
	  {mostrarModal && (
	    <Modal
	      titulo="Confirmar cambio de estado"
	      mensaje="Al marcar el salón como no disponible se cancelarán todas sus reservas futuras y se avisará por mail a los socios. ¿Desea continuar?"
	      onConfirmar={() => { setMostrarModal(false); guardar(); }}
	      onCancelar={() => setMostrarModal(false)}
	    />
	  )}

	  <div className="contenido-salon">
	    <h1>Modificar Salón {salon.nombre}</h1>

	    <div className="mensajes-globales">
	      {mensajeExito && <p className="mensaje-exito">{mensajeExito}</p>}
	      {mensajeError && <p className="mensaje-error">{mensajeError}</p>}
	    </div>

	    <div className="form-modificar-salon">
          <form onSubmit={handleSubmit} className="modificar-salon">
            <label>Nombre del salón:</label>
            <input
              value={nombre}
              onChange={(e) => setNombre(e.target.value)}
            />

            <label>Capacidad:</label>
            <input
              type="number"
              value={capacidad}
              onChange={(e) => setCapacidad(Number(e.target.value))}
            />

            <label>Descripción:</label>
            <input
              value={descripcion}
              onChange={(e) => setDescripcion(e.target.value)}
            />

			<label>Estado:</label>
			<select value={estado ? 'true' : 'false'} onChange={(e) => setEstado(e.target.value === 'true')}>
			  <option value="true">Disponible</option>
			  <option value="false">No disponible</option>
			</select>

			<label>Nueva Imagen (opcional):</label>
            <input 
              type="file" 
              accept="image/*" 
              onChange={(e) => handleImagenChange(e.target.files?.[0] || null)} 
            />

            {previewImagen && (
              <div className="imagen-actual">
                <p>Vista previa:</p>
                <img src={previewImagen} alt="Vista previa del salón" />
              </div>
            )}

            <div className="botones-container">
              <button type="submit">Guardar cambios</button>
              <button 
                type="button" 
                onClick={() => navigate('/salones-admin')} 
                className="btn-cancel"
              >
                Cancelar
              </button>
            </div>
          </form>
        </div>
      </div>
    </div>
  );
};

export default ModificarSalon;
