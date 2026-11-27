package logic;

import data.*;
import entities.*;
import java.util.HashMap;
import java.time.LocalDate;
import java.util.LinkedList;
import java.text.Normalizer;
import java.util.Comparator;
import java.util.Map;

public class LogicInformeOcupacion {
    private DataAlquiler_cancha dac = new DataAlquiler_cancha();
    private DataAlquiler_salon das = new DataAlquiler_salon();
    private DataCancha dc = new DataCancha();
    private DataSalon ds = new DataSalon();
    private DataUsuario du = new DataUsuario();
    private DataHorario dh = new DataHorario();
    private DataActividad da = new DataActividad();
    private DataPartido dp = new DataPartido();

    public LinkedList<InformeOcupacion> generarInforme(LocalDate desde, LocalDate hasta) throws Exception {
        if (desde == null || hasta == null) {
            throw new Exception("Por favor seleccione fecha desde y fecha hasta.");
        }
        if (desde.isAfter(hasta)) {
            throw new Exception("La fecha 'Desde' no puede ser posterior a la fecha 'Hasta'.");
        }
        LinkedList<InformeOcupacion> listaFinal = new LinkedList<>();
        
        Map<Integer, Cancha> canchas = new HashMap<>();
        for (Cancha c : dc.getAll()) {
            canchas.put(c.getId(), c);
        }
        
        
        for (Alquiler_cancha ac : dac.getAll()) {
            LocalDate fecha = ac.getFechaAlquiler();
            if (fecha == null || fecha.isBefore(desde) || fecha.isAfter(hasta)) continue;
 
            Usuario u = du.getById(ac.getId_usuario());
            listaFinal.add(crearFila(
                    "Cancha",
                    nombreCancha(canchas.get(ac.getId_cancha())),
                    "Alquiler",
                    u != null ? u.getNombreCompleto() : "Usuario desconocido",
                    fecha,
                    ac.getHoraDesde() + " - " + ac.getHoraHasta()));
        }

        for (Alquiler_salon as : das.getAll()) {
            LocalDate fecha = as.getFecha();
            if (fecha == null || fecha.isBefore(desde) || fecha.isAfter(hasta)) continue;
 
            Salon s = ds.getById(as.getIdSalon());
            Usuario u = du.getById(as.getIdUsuario());
            listaFinal.add(crearFila(
                    "Salón",
                    s != null ? s.getNombre() : "Salón eliminado",
                    "Alquiler",
                    u != null ? u.getNombreCompleto() : "Usuario desconocido",
                    fecha,
                    as.getHoraDesde() + " - " + as.getHoraHasta()));
        }
        
        Map<Integer, Actividad> actividades = new HashMap<>();
        for (Actividad a : da.getAll()) {
            actividades.put(a.getIdActividad(), a);
        }
        
        for (Horario h : dh.getAll()) {
            Actividad act = actividades.get(h.getIdActividad());
            if (act == null) continue;
 
            String diaHorario = normalizarDia(h.getDia());
            for (LocalDate f = desde; !f.isAfter(hasta); f = f.plusDays(1)) {
                if (diaHorario.equals(nombreDia(f))) {
                    listaFinal.add(crearFila(
                            "Cancha",
                            nombreCancha(canchas.get(act.getIdCancha())),
                            "Clase",
                            act.getNombre(),
                            f,
                            h.getHoraDesde() + " - " + h.getHoraHasta()));
                }
            }
        }

        for (Partido p : dp.getByFechaRango(desde, hasta)) {
            // Partido de visitante: no ocupa una cancha del club
            if (p.getId_cancha() == null || p.getId_cancha() <= 0) continue;
 
            listaFinal.add(crearFila(
                    "Cancha",
                    nombreCancha(canchas.get(p.getId_cancha())),
                    "Partido",
                    "vs " + p.getOponente(),
                    p.getFecha(),
                    p.getHora_desde() + " - " + p.getHora_hasta()));
        }

        listaFinal.sort(Comparator.comparing(InformeOcupacion::getFecha)
                .thenComparing(InformeOcupacion::getHorario));

        return listaFinal;
    }
    
    private InformeOcupacion crearFila(String tipoRecurso, String nombreRecurso, String motivo,
            							String detalle, LocalDate fecha, String horario) {
		InformeOcupacion io = new InformeOcupacion();
		io.setTipoRecurso(tipoRecurso);
		io.setNombreRecurso(nombreRecurso);
		io.setMotivo(motivo);
		io.setNombreUsuario(detalle);
		io.setFecha(fecha.toString());
		io.setHorario(horario);
		return io;
	}
		
	private String nombreCancha(Cancha c) {
		return c != null ? "Cancha " + c.getNro_cancha() : "Cancha eliminada";
	}
		
	private String normalizarDia(String dia) {
		if (dia == null) return "";
		String sinTildes = Normalizer.normalize(dia, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
		return sinTildes.trim().toLowerCase();
	}

    private String nombreDia(LocalDate fecha) {
        switch (fecha.getDayOfWeek()) {
            case MONDAY:    return "lunes";
            case TUESDAY:   return "martes";
            case WEDNESDAY: return "miercoles";
            case THURSDAY:  return "jueves";
            case FRIDAY:    return "viernes";
            case SATURDAY:  return "sabado";
            default:        return "domingo";
        }
    }
}