package dulcebrioche;

public class Sesion
{
    public static final int ROL_ADMIN = 1;
    public static final int ROL_CLIENTE = 2;

    public static int idUsuario;
    public static int idPersona;
    public static int idRol;

    public static String nombreUsuario;
    public static String correo;

    public static boolean esAdmin()
    {
        return idRol == ROL_ADMIN;
    }

    public static boolean haySesion()
    {
        return idUsuario > 0;
    }

//* Limpia los datos al cerrar sesion
    public static void cerrarSesion()
    {
        idUsuario = 0;
        idPersona = 0;
        idRol = 0;
        nombreUsuario = null;
        correo = null;
    }
}
