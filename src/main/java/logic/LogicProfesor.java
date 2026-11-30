package logic;

import data.DataProfesor;
import entities.Profesor;

import java.util.LinkedList;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class LogicProfesor {

    private DataProfesor dp;

    public LogicProfesor() {
        this.dp = new DataProfesor();
    }

   
    public LinkedList<Profesor> getAll() {
        return dp.getAll();
    }

 
    public void add(Profesor p) throws Exception {
        validarProfesor(p);
        p.setMail(p.getMail().toLowerCase());

        dp.add(p);
    }

    public void update(Profesor p) throws Exception {
        validarProfesor(p);
        p.setMail(p.getMail().toLowerCase());
        dp.update(p);
    }

  
    public void delete(int id) throws Exception {
        if (id <= 0) return;
        boolean tieneActividades = new data.DataActividad().getAll().stream()
                .anyMatch(a -> a.getIdProfesor() == id);
        if (tieneActividades) {
            throw new Exception("No se puede eliminar el profesor porque tiene actividades asignadas.");
        }
        dp.delete(id);
    }

 
    public Profesor getOne(int id) {
        return dp.getOne(id);
    }
    

  
    private void validarProfesor(Profesor p) throws Exception {

        if (p.getNombreCompleto() == null || p.getNombreCompleto().trim().isEmpty()) {
            throw new Exception("El nombre completo no puede estar vacío.");
        }
        if (!p.getNombreCompleto().matches("^[a-zA-ZáéíóúÁÉÍÓÚñÑ ]+$")) {
            throw new Exception("El nombre no puede contener números ni caracteres especiales.");
        }
        if (p.getDni() == null || p.getDni().trim().isEmpty()) {
            throw new Exception("El DNI no puede estar vacío.");
        }
        if (!p.getDni().matches("\\d{7,8}")) {
            throw new Exception("El DNI debe contener entre 7 y 8 dígitos numéricos.");
        }
        if (p.getCodPais() == null || !p.getCodPais().matches("\\+\\d{1,3}")) {
            throw new Exception("El código de país no es válido (ej: +54).");
        }

        if (p.getTelefono() == null || p.getTelefono().trim().isEmpty()) {
            throw new Exception("El teléfono no puede estar vacío.");
        }
        if (!p.getTelefono().matches("\\d{6,14}")) {
            throw new Exception("El teléfono debe contener solo números (entre 6 y 14 dígitos), sin el código de país.");
        }

        if (p.getMail() == null || p.getMail().trim().isEmpty()) {
            throw new Exception("El email no puede estar vacío.");
        }

        String regexEmail = "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,6}$";
        Pattern pattern = Pattern.compile(regexEmail);
        Matcher matcher = pattern.matcher(p.getMail());
        if (!matcher.matches()) {
            throw new Exception("El formato del email no es válido.");
        }

        LinkedList<Profesor> profesores = dp.getAll();
        for (Profesor existente : profesores) {
            if (existente.getDni() != null && existente.getDni().equals(p.getDni()) &&
                    existente.getIdProfesor() != p.getIdProfesor()) {
                    throw new Exception("Ya existe un profesor con el mismo DNI.");
                }
        }
        
        

    }
}
