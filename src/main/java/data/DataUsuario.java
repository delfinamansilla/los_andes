package data;

import entities.Usuario;
import java.sql.*;
import java.time.LocalDate;
import java.util.LinkedList;


public class DataUsuario {

	public Usuario getByDNI(String dni) {
	    Usuario u = null;
	    PreparedStatement stmt = null;
	    ResultSet rs = null;

	    try {
	        stmt = DbConnector.getInstancia().getConn().prepareStatement(
	            "SELECT * FROM usuario WHERE dni = ?"
	        );
	        stmt.setString(1, dni);
	        rs = stmt.executeQuery();

	        if (rs != null && rs.next()) {
	            u = new Usuario();
	            u.setIdUsuario(rs.getInt("id"));
	            u.setNombreCompleto(rs.getString("nombre_completo"));
	            u.setDni(rs.getString("dni"));
	            u.setTelefono(rs.getString("telefono"));
	            u.setCodPais(rs.getString("cod_pais"));
	            u.setMail(rs.getString("mail"));
	            
	            Date fecha = rs.getDate("fecha_nacimiento");
	            if (fecha != null) {
	                u.setFechaNacimiento(fecha.toLocalDate());
	            }
	            u.setContrasenia(rs.getString("contrasenia"));
	            u.setEstado(rs.getBoolean("estado"));
	            u.setRol(rs.getString("rol"));
	        }
	    } catch (SQLException e) {
	        e.printStackTrace();
	    } finally {
	        try {
	            if (rs != null) rs.close();
	            if (stmt != null) stmt.close();
	            DbConnector.getInstancia().releaseConn();
	        } catch (SQLException e) {
	            e.printStackTrace();
	        }
	    }

	    return u;
	}


    public LinkedList<Usuario> getAll() {
        Statement stmt = null;
        ResultSet rs = null;
        LinkedList<Usuario> usuarios = new LinkedList<>();

        try {
            stmt = DbConnector.getInstancia().getConn().createStatement();
            rs = stmt.executeQuery("SELECT * FROM usuario");

            if (rs != null) {
                while (rs.next()) {
                    Usuario u = new Usuario();
                    u.setIdUsuario(rs.getInt("id"));
                    u.setNombreCompleto(rs.getString("nombre_completo"));
                    u.setDni(rs.getString("dni"));
                    u.setTelefono(rs.getString("telefono"));
                    u.setCodPais(rs.getString("cod_pais"));
                    u.setMail(rs.getString("mail"));
                    
                    Date fecha = rs.getDate("fecha_nacimiento");
                    if (fecha != null) {
                        u.setFechaNacimiento(fecha.toLocalDate());
                    }
                    
                    u.setContrasenia(rs.getString("contrasenia"));
                    u.setEstado(rs.getBoolean("estado"));
                    u.setRol(rs.getString("rol"));
                    Date fechaAlta = rs.getDate("fecha_alta");
                    if (fechaAlta != null) {
                        u.setFechaAlta(fechaAlta.toLocalDate());
                    }

                    usuarios.add(u);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            try {
                if (rs != null) rs.close();
                if (stmt != null) stmt.close();
                DbConnector.getInstancia().releaseConn();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }

        return usuarios;
    }
    public int getCantSociosActivos() {
        int cant = 0;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        try {
            stmt = DbConnector.getInstancia().getConn().prepareStatement(
                "SELECT COUNT(*) FROM usuario WHERE rol = 'socio' AND estado = 1"
            );
            rs = stmt.executeQuery();
            if (rs.next()) {
                cant = rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DbConnector.getInstancia().releaseConn();
        }
        return cant;
    }
    public Usuario getByMailAndContrasenia(Usuario usuario) {
        Usuario u = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            stmt = DbConnector.getInstancia().getConn().prepareStatement(
                "SELECT * FROM usuario WHERE mail = ? AND contrasenia = ?"
            );
            stmt.setString(1, usuario.getMail());
            stmt.setString(2, usuario.getContrasenia());
            rs = stmt.executeQuery();

            if (rs != null && rs.next()) {
                u = new Usuario();
                u.setIdUsuario(rs.getInt("id"));
                u.setNombreCompleto(rs.getString("nombre_completo"));
                u.setDni(rs.getString("dni"));
                u.setTelefono(rs.getString("telefono"));
                u.setCodPais(rs.getString("cod_pais"));
                u.setMail(rs.getString("mail"));
                
                Date fecha = rs.getDate("fecha_nacimiento");
                if (fecha != null) {
                    u.setFechaNacimiento(fecha.toLocalDate());
                }
                u.setContrasenia(rs.getString("contrasenia"));
                u.setEstado(rs.getBoolean("estado"));
                u.setRol(rs.getString("rol"));
                Date fechaAlta = rs.getDate("fecha_alta");
                if (fechaAlta != null) {
                    u.setFechaAlta(fechaAlta.toLocalDate());
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            try {
                if (rs != null) rs.close();
                if (stmt != null) stmt.close();
                DbConnector.getInstancia().releaseConn();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }

        return u;
    }


    public void add(Usuario u) {
        PreparedStatement stmt = null;
        ResultSet keyResultSet = null;

        try {
            stmt = DbConnector.getInstancia().getConn().prepareStatement(
                    "INSERT INTO usuario (nombre_completo, dni, telefono, mail, fecha_nacimiento, contrasenia, estado, rol, cod_pais, fecha_alta) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, CURDATE())",
                PreparedStatement.RETURN_GENERATED_KEYS
            );
            stmt.setString(1, u.getNombreCompleto());
            stmt.setString(2, u.getDni());
            stmt.setString(3, u.getTelefono());
            stmt.setString(4, u.getMail());
            stmt.setDate(5, Date.valueOf(u.getFechaNacimiento()));
            stmt.setString(6, u.getContrasenia());
            stmt.setBoolean(7, u.isEstado());
            stmt.setString(8, u.getRol());
            stmt.setString(9, u.getCodPais());

            stmt.executeUpdate();

            keyResultSet = stmt.getGeneratedKeys();
            if (keyResultSet != null && keyResultSet.next()) {
                u.setIdUsuario(keyResultSet.getInt(1));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            try {
                if (keyResultSet != null) keyResultSet.close();
                if (stmt != null) stmt.close();
                DbConnector.getInstancia().releaseConn();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }


    public void update(Usuario u) {
        PreparedStatement stmt = null;

        try {
            stmt = DbConnector.getInstancia().getConn().prepareStatement(
                "UPDATE usuario SET nombre_completo=?, dni=?, telefono=?, mail=?, fecha_nacimiento=?, contrasenia=?, estado=?, rol=?, cod_pais=? " +
                "WHERE id=?"
            );
            stmt.setString(1, u.getNombreCompleto());
            stmt.setString(2, u.getDni());
            stmt.setString(3, u.getTelefono());
            stmt.setString(4, u.getMail());
            stmt.setDate(5, Date.valueOf(u.getFechaNacimiento()));
            stmt.setString(6, u.getContrasenia());
            stmt.setBoolean(7, u.isEstado());
            stmt.setString(8, u.getRol());
            stmt.setString(9, u.getCodPais());
            stmt.setInt(10, u.getIdUsuario());
            stmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            try {
                if (stmt != null) stmt.close();
                DbConnector.getInstancia().releaseConn();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    public Usuario getById(int id) {
        Usuario u = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            stmt = DbConnector.getInstancia().getConn().prepareStatement(
                "SELECT * FROM usuario WHERE id = ?"
            );
            stmt.setInt(1, id);
            rs = stmt.executeQuery();

            if (rs != null && rs.next()) {
                u = new Usuario();
                u.setIdUsuario(rs.getInt("id"));
                u.setNombreCompleto(rs.getString("nombre_completo"));
                u.setDni(rs.getString("dni"));
                u.setTelefono(rs.getString("telefono"));
                u.setCodPais(rs.getString("cod_pais"));
                u.setMail(rs.getString("mail"));
                
                Date fecha = rs.getDate("fecha_nacimiento");
                if (fecha != null) {
                    u.setFechaNacimiento(fecha.toLocalDate());
                }
                u.setContrasenia(rs.getString("contrasenia"));
                u.setEstado(rs.getBoolean("estado"));
                u.setRol(rs.getString("rol"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            try {
                if (rs != null) rs.close();
                if (stmt != null) stmt.close();
                DbConnector.getInstancia().releaseConn();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }

        return u;
    }
    

    public void delete(int id) {
        PreparedStatement stmt = null;

        try {
            stmt = DbConnector.getInstancia().getConn().prepareStatement(
                "DELETE FROM usuario WHERE id = ?"
            );
            stmt.setInt(1, id);
            stmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            try {
                if (stmt != null) stmt.close();
                DbConnector.getInstancia().releaseConn();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
    

    public void updateFoto(int idUsuario, java.io.InputStream fotoStream) {
        PreparedStatement stmt = null;
        try {
            stmt = DbConnector.getInstancia().getConn().prepareStatement(
                "UPDATE usuario SET foto = ? WHERE id = ?"
            );
            stmt.setBlob(1, fotoStream); 
            stmt.setInt(2, idUsuario);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            try {
                if (stmt != null) stmt.close();
                DbConnector.getInstancia().releaseConn();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }


    public byte[] getFotoById(int idUsuario) {
        PreparedStatement stmt = null;
        ResultSet rs = null;
        byte[] fotoData = null;
        try {
            stmt = DbConnector.getInstancia().getConn().prepareStatement(
                "SELECT foto FROM usuario WHERE id = ?"
            );
            stmt.setInt(1, idUsuario);
            rs = stmt.executeQuery();
            if (rs != null && rs.next()) {
                java.sql.Blob fotoBlob = rs.getBlob("foto");
                if (fotoBlob != null) {

                    fotoData = fotoBlob.getBytes(1, (int) fotoBlob.length());
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            try {
                if (rs != null) rs.close();
                if (stmt != null) stmt.close();
                DbConnector.getInstancia().releaseConn();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        return fotoData;
    }
    public LinkedList<Usuario> getSociosPendientes() {
        LinkedList<Usuario> usuarios = new LinkedList<>();
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            stmt = DbConnector.getInstancia().getConn().prepareStatement(
                "SELECT * FROM usuario WHERE rol = ? AND estado = ?"
            );

            stmt.setString(1, "socio");
            stmt.setBoolean(2, false);

            rs = stmt.executeQuery();

            while (rs.next()) {
                Usuario u = new Usuario();

                u.setIdUsuario(rs.getInt("id"));
                u.setNombreCompleto(rs.getString("nombre_completo"));
                u.setDni(rs.getString("dni"));
                u.setTelefono(rs.getString("telefono"));
                u.setCodPais(rs.getString("cod_pais"));
                u.setMail(rs.getString("mail"));

                Date fecha = rs.getDate("fecha_nacimiento");
                if (fecha != null) {
                    u.setFechaNacimiento(fecha.toLocalDate());
                }

                u.setContrasenia(rs.getString("contrasenia"));
                u.setEstado(rs.getBoolean("estado"));
                u.setRol(rs.getString("rol"));

                usuarios.add(u);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            try {
                if (rs != null) rs.close();
                if (stmt != null) stmt.close();
                DbConnector.getInstancia().releaseConn();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }

        return usuarios;
    }
    public void aprobarSocio(int id) {
        PreparedStatement stmt = null;

        try {
            stmt = DbConnector.getInstancia().getConn().prepareStatement(
                    "UPDATE usuario SET estado = true, fecha_alta = CURDATE() WHERE id = ?"
            );

            stmt.setInt(1, id);

            stmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            try {
                if (stmt != null) stmt.close();
                DbConnector.getInstancia().releaseConn();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
 
    public LinkedList<Usuario> getAdminsPendientes() {
        LinkedList<Usuario> usuarios = new LinkedList<>();
        PreparedStatement stmt = null;
        ResultSet rs = null;
        try {
            stmt = DbConnector.getInstancia().getConn().prepareStatement(
                "SELECT * FROM usuario WHERE rol = ? AND estado = ?"
            );
            stmt.setString(1, "administrador");
            stmt.setBoolean(2, false);
            rs = stmt.executeQuery();

            while (rs.next()) {
                Usuario u = new Usuario();
                u.setIdUsuario(rs.getInt("id"));
                u.setNombreCompleto(rs.getString("nombre_completo"));
                u.setDni(rs.getString("dni"));
                u.setTelefono(rs.getString("telefono"));
                u.setCodPais(rs.getString("cod_pais"));
                u.setMail(rs.getString("mail"));
                Date fecha = rs.getDate("fecha_nacimiento");
                if (fecha != null) u.setFechaNacimiento(fecha.toLocalDate());
                u.setContrasenia(rs.getString("contrasenia"));
                u.setEstado(rs.getBoolean("estado"));
                u.setRol(rs.getString("rol"));
                usuarios.add(u);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            try {
                if (rs != null) rs.close();
                if (stmt != null) stmt.close();
                DbConnector.getInstancia().releaseConn();
            } catch (SQLException e) { e.printStackTrace(); }
        }
        return usuarios;
    }
    
}