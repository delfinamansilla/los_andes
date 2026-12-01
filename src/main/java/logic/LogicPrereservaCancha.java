package logic;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.UUID;

import data.DataPrereservaCancha;
import entities.PrereservaCancha;

public class LogicPrereservaCancha {

	private DataPrereservaCancha dp = new DataPrereservaCancha();

	public PrereservaCancha crearPreReserva(
	        int idUsuario, 
	        int idCancha,
	        LocalDate fecha,
	        LocalTime desde,
	        LocalTime hasta
	) throws Exception {
		entities.Cancha cancha = new data.DataCancha().getOne(idCancha);
		if (cancha == null || !cancha.isEstado()) {
		    throw new Exception("La cancha no está disponible.");
		}
		for (entities.Alquiler_cancha alq : new data.DataAlquiler_cancha().getAlquileresByCancha(idCancha)) {
	        if (alq.getFechaAlquiler().equals(fecha)
	                && desde.isBefore(alq.getHoraHasta())
	                && hasta.isAfter(alq.getHoraDesde())) {
	            throw new Exception("La cancha ya está alquilada en ese horario.");
	        }
	    }
	    PrereservaCancha p = new PrereservaCancha();

	    p.setIdUsuario(idUsuario);
	    p.setIdCancha(idCancha);
	    p.setFecha(fecha);
	    p.setHoraDesde(desde);
	    p.setHoraHasta(hasta);

	    String token = UUID.randomUUID().toString();
	    p.setToken(token);

	    LocalDateTime exp = LocalDateTime.now().plusMinutes(30);
	    p.setExpiracion(exp);

	    dp.add(p);  

	    return p;
	}

	public PrereservaCancha obtenerPorToken(String token) throws Exception {
	    return dp.getByToken(token);
	}

	public void eliminarPorToken(String token) throws Exception {
	    dp.deleteByToken(token);
	}

}
