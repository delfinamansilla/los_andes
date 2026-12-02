import { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import NavbarAdmin from './NavbarAdmin';
import '../styles/AgregarActividad.css';
import { API_URL } from "../config";

const AgregarActividad: React.FC = () => {
  const navigate = useNavigate();
  const [formData, setFormData] = useState({
    nombre: '',
    cupo: '',
    descripcion: '',
    inscripcion_desde: '',
    inscripcion_hasta: '',
    id_profesor: '',
    id_cancha: '',
  });

  const [profesores, setProfesores] = useState<any[]>([]);
  const [canchas, setCanchas] = useState<any[]>([]);
  const [loading, setLoading] = useState(false);
  const [actividadCreada, setActividadCreada] = useState(false);
  const [actividad, setActividad] = useState<any | null>(null);
  const [mensaje, setMensaje] = useState("");

  useEffect(() => {
    const fetchData = async () => {
      try {
        const [profRes, canchaRes] = await Promise.all([
          fetch(`${API_URL}/profesor?action=listar`),
          fetch(`${API_URL}/cancha?action=listar`),
        ]);

        const profesoresData = await profRes.json();
        const canchasData = await canchaRes.json();

        setProfesores(profesoresData);
        setCanchas(canchasData.filter((c: any) => c.estado));
      } catch (err) {
        console.error('❌ Error al cargar datos:', err);
      }
    };

    fetchData();
  }, []);

  const handleChange = (e: React.ChangeEvent<HTMLInputElement | HTMLTextAreaElement | HTMLSelectElement>) => {
    const { name, value } = e.target;
    setFormData(prev => ({ ...prev, [name]: value }));
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setMensaje("");
    if (!formData.nombre.trim()) { setMensaje("El nombre de la actividad no puede estar vacío."); return; }
    if (!formData.cupo || Number(formData.cupo) <= 0) { setMensaje("El cupo debe ser mayor que cero."); return; }
    if (!formData.inscripcion_desde || !formData.inscripcion_hasta) { setMensaje("Las fechas de inscripción no pueden ser nulas."); return; }
    if (!formData.id_profesor) { setMensaje("Debe seleccionar un profesor."); return; }
    if (!formData.id_cancha) { setMensaje("Debe seleccionar una cancha."); return; }
    setLoading(true);

    const payload = {
      nombre: formData.nombre,
      cupo: parseInt(formData.cupo),
      descripcion: formData.descripcion,
      inscripcion_desde: formData.inscripcion_desde?.slice(0, 10),
      inscripcion_hasta: formData.inscripcion_hasta?.slice(0, 10),
      id_profesor: parseInt(formData.id_profesor),
      id_cancha: parseInt(formData.id_cancha),
    };

    try {
      const res = await fetch(`${API_URL}/actividad?action=crear`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(payload),
      });

      const text = await res.text();
      const data = JSON.parse(text);
      if (!res.ok) throw new Error(data.error || 'Error al crear la actividad');
	  
	  const nuevaActividad = data.actividad || payload;
	  setActividad(nuevaActividad);
	  setActividadCreada(true);

      setMensaje("Actividad creada correctamente");
      
    } catch (err) {
      console.error('🚫 Error al crear actividad:', err);
	  setMensaje(err instanceof Error ? err.message : "Error al crear la actividad");
    } finally {
      setLoading(false);
    }
  };
  
  const handleAgregarHorario = () => {
    if (actividadCreada && actividad) {
      localStorage.setItem('actividad', JSON.stringify(actividad));
      navigate('/agregar-horario');
    } else {
      setMensaje("Primero debes crear la actividad");
    }
  };


  return (
      <div className="agregar-actividad-page">
        <NavbarAdmin />
        <div className="page-container">
          <h2>Nueva Actividad</h2>

          <form className="form-actividad" onSubmit={handleSubmit} noValidate>
		  {mensaje && (
		    <div className="mensaje-simple">
		      {mensaje}
		    </div>
		  )}
            <label>
              Nombre:
              <input type="text" name="nombre" value={formData.nombre} onChange={handleChange} required />
            </label>

            <label>
              Cupo:
              <input type="number" name="cupo" value={formData.cupo} onChange={handleChange} required />
            </label>

            <label>
              Descripción:
              <textarea name="descripcion" value={formData.descripcion} onChange={handleChange} />
            </label>

            <label>
              Inscripción Desde:
              <input type="date" name="inscripcion_desde" value={formData.inscripcion_desde} onChange={handleChange} required />
            </label>

            <label>
              Inscripción Hasta:
              <input type="date" name="inscripcion_hasta" value={formData.inscripcion_hasta} onChange={handleChange} required />
            </label>

            <label>
              Profesor:
              <select name="id_profesor" value={formData.id_profesor} onChange={handleChange} required>
                <option value="">Seleccionar profesor</option>
                {profesores.map(p => (
                  <option key={p.id} value={p.id}>
                    {p.nombre_completo}
                  </option>
                ))}
              </select>
            </label>

            <label>
              Cancha:
              <select name="id_cancha" value={formData.id_cancha} onChange={handleChange} required>
                <option value="">Seleccionar cancha</option>
                {canchas.map(c => (
                  <option key={c.id} value={c.id}>
                    {c.descripcion} (N° {c.nro_cancha})
                  </option>
                ))}
              </select>
            </label>

            <div className="form-actions">
              <button type="submit" disabled={loading}>
                {loading ? 'Creando...' : 
                  <>
                    <i className="fa-solid fa-plus"></i> Crear Actividad
                  </>
                }
              </button>
              <button type="button" onClick={() => navigate('/actividades')}>
                Volver
              </button>

              <button
                type="button"
                onClick={handleAgregarHorario}
                disabled={!actividadCreada}
              >
                <i className="fa-solid fa-plus"></i> Agregar Horario
              </button>
            </div>
          </form>
        </div>
      </div>
    );
};

export default AgregarActividad;