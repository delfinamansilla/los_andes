package logic;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

import data.DataAlquiler_cancha;
import data.DataAlquiler_salon;
import data.DataPreReserva;
import data.DataPrereservaCancha;
import data.DataUsuario;
import entities.Alquiler_cancha;
import entities.Alquiler_salon;
import entities.Cancha;
import entities.MailSender;
import entities.PreReserva;
import entities.PrereservaCancha;
import entities.Salon;
import entities.Usuario;

/**
 * Cancela las reservas futuras (confirmadas y pendientes) de un salón o una cancha
 * que deja de estar disponible, y avisa por mail a cada socio afectado.
 */
public class LogicCancelacionReservas {

    private DataUsuario du = new DataUsuario();
    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    /**
     * Cancela las reservas futuras de un salón.
     * @param s El salón que dejó de estar disponible.
     * @return Cantidad de reservas canceladas.
     */
    public int cancelarReservasSalon(Salon s) {
        int cant = 0;
        String recurso = "el salón " + s.getNombre();

        DataAlquiler_salon da = new DataAlquiler_salon();
        for (Alquiler_salon a : da.getBySalon(s.getId())) {
            if (esFutura(a.getFecha(), a.getHoraHasta())) {
                da.delete(a.getId());
                avisar(a.getIdUsuario(), recurso, a.getFecha(), a.getHoraDesde(), a.getHoraHasta());
                cant++;
            }
        }

        try {
            DataPreReserva dp = new DataPreReserva();
            for (PreReserva p : dp.getPendientesBySalon(s.getId())) {
                dp.deleteById(p.getId());
                avisar(p.getIdUsuario(), recurso, p.getFecha(), p.getHoraDesde(), p.getHoraHasta());
                cant++;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return cant;
    }

    /**
     * Cancela las reservas futuras de una cancha.
     * @param c La cancha que dejó de estar disponible.
     * @return Cantidad de reservas canceladas.
     */
    public int cancelarReservasCancha(Cancha c) {
        int cant = 0;
        String recurso = "la cancha " + c.getNro_cancha();

        DataAlquiler_cancha da = new DataAlquiler_cancha();
        for (Alquiler_cancha a : da.getByCancha(c.getId())) {
            if (esFutura(a.getFechaAlquiler(), a.getHoraHasta())) {
                da.delete(a.getId());
                avisar(a.getId_usuario(), recurso, a.getFechaAlquiler(), a.getHoraDesde(), a.getHoraHasta());
                cant++;
            }
        }

        try {
            DataPrereservaCancha dp = new DataPrereservaCancha();
            for (PrereservaCancha p : dp.getPendientesByCancha(c.getId())) {
                dp.deleteById(p.getId());
                avisar(p.getIdUsuario(), recurso, p.getFecha(), p.getHoraDesde(), p.getHoraHasta());
                cant++;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return cant;
    }

    private boolean esFutura(LocalDate fecha, LocalTime horaHasta) {
        LocalDate hoy = LocalDate.now();
        return fecha.isAfter(hoy) || (fecha.equals(hoy) && horaHasta.isAfter(LocalTime.now()));
    }

    private void avisar(int idUsuario, String recurso, LocalDate fecha, LocalTime desde, LocalTime hasta) {
        Usuario u = du.getById(idUsuario);
        if (u == null || u.getMail() == null) return;

        String cuerpo = "<h2>Club Los Andes</h2>"
                + "<p>Hola " + u.getNombreCompleto() + ",</p>"
                + "<p>Te informamos que " + recurso + " dejó de estar disponible, por lo que tu reserva del "
                + fecha.format(FORMATO) + " de " + desde + " a " + hasta + " fue cancelada.</p>"
                + "<p>Disculpá las molestias. Podés hacer una nueva reserva desde el sistema o comunicarte con nosotros a losandesclubrosario@gmail.com.</p>";

        try {
            MailSender.enviarCorreo(u.getMail(), "Reserva cancelada - Club Los Andes", cuerpo);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}