package logic;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.UUID;

import data.DataPreReserva;
import entities.PreReserva;

public class LogicPreReserva {

    private DataPreReserva dp = new DataPreReserva();

    public PreReserva crearPreReserva(int idUsuario, int idSalon,
                                      LocalDate fecha,
                                      LocalTime desde,
                                      LocalTime hasta) throws Exception {
    	entities.Salon salon = new data.DataSalon().getById(idSalon);
    	if (salon == null || !salon.isEstado()) {
    	    throw new Exception("El salón no está disponible.");
    	}
    	for (entities.Alquiler_salon alq : new data.DataAlquiler_salon().getBySalonYFecha(idSalon, fecha)) {
            if (desde.isBefore(alq.getHoraHasta()) && hasta.isAfter(alq.getHoraDesde())) {
                throw new Exception("El horario ya no está disponible");
            }
        }
        PreReserva p = new PreReserva();

        p.setIdUsuario(idUsuario);
        p.setIdSalon(idSalon);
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

    public PreReserva obtenerPorToken(String token) throws Exception {
        return dp.getByToken(token);
    }

    public void eliminarPorToken(String token) throws Exception {
        dp.deleteByToken(token);
    }
}
