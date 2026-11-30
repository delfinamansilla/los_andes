package entities;

public class Profesor {
    private int id;
    private String nombre_completo;
    private String telefono;
    private String mail;
    private String cod_pais;

    
    public Profesor(String nombre_completo, String telefono, String mail, String cod_pais) {
        this.nombre_completo = nombre_completo;
        this.telefono = telefono;
        this.mail = mail;
        this.cod_pais=cod_pais;
    }

    
    public Profesor() {
    }

   
    public Profesor(int id, String nombre_completo, String telefono, String mail, String cod_pais) {
        this.id = id;
        this.nombre_completo = nombre_completo;
        this.telefono = telefono;
        this.mail = mail;
        this.cod_pais=cod_pais;

    }

 
    public int getIdProfesor() {
        return id;
    }

    public String getNombreCompleto() {
        return nombre_completo;
    }

    public String getTelefono() {
        return telefono;
    }

    public String getMail() {
        return mail;
    }

    public String getCodPais() {
        return cod_pais;
    }
    
    public void setIdProfesor(int id) {
        this.id = id;
    }

    public void setNombreCompleto(String nombre_completo) {
        this.nombre_completo = nombre_completo;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public void setMail(String mail) {
        this.mail = mail;
    }
    public void setCodPais(String cod_pais) {
        this.cod_pais = cod_pais;
    }
}
