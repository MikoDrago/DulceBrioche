package dulcebrioche;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class Conecta {
    
    private Connection con = null;

//* Constructor: se conecta segun el rol de la sesion
//* Admin -> ConectarAdmin, Cliente -> ConectarCliente, sin sesion (visitante) -> ConectarInvitado
    public Conecta() {
        if (Sesion.esAdmin()) {
            ConectarAdmin();
        } else if (Sesion.haySesion()) {
            ConectarCliente();
        } else {
            ConectarInvitado();
        }

    }

//* Constructor para login y registro: se conectan como cliente aunque aun no haya sesion
    public Conecta(boolean comoCliente) {
        if (comoCliente) {
            ConectarCliente();
        } else {
            Conectar();
        }

    }

//* Coneccion a administrador (usuario de MySQL brioche_admin)
    public void ConectarAdmin() {
        try {
            // Cargar el driver correcto
            Class.forName("com.mysql.cj.jdbc.Driver");
            String url = ConfiguracionBD.obtenerUrl();
            String user = ConfiguracionBD.obtenerValor("DB_ADMIN_USER");
            String password = ConfiguracionBD.obtenerValor("DB_ADMIN_PASSWORD");
            System.out.println("Usuario: " + user);


            con = DriverManager.getConnection(url, user, password);
            System.out.println("Conectado a la base de datos en MySQL Server");
        } catch (ClassNotFoundException cnfe) {
            System.out.println("Driver JDBC no encontrado: " + cnfe.getMessage());
        } catch (IOException ioe) {
            System.out.println("Error al leer el archivo .env: " + ioe.getMessage());
        } catch (SQLException sqle) {
            System.out.println("Error al conectar: " + sqle.getMessage());
        }
    }

//* Coneccion a cliente (usuario de MySQL brioche_cliente)
    public void ConectarCliente() {
        try {
            
            Class.forName("com.mysql.cj.jdbc.Driver");
            String url = ConfiguracionBD.obtenerUrl();
            String user = ConfiguracionBD.obtenerValor("DB_CLIENTE_USER");
            String password = ConfiguracionBD.obtenerValor("DB_CLIENTE_PASSWORD");
            System.out.println("Usuario: " + user);

            con = DriverManager.getConnection(url, user, password);
            System.out.println("Conectado a la base de datos en MySQL Server");
        } catch (ClassNotFoundException cnfe) {
            System.out.println("Driver JDBC no encontrado: " + cnfe.getMessage());
        } catch (IOException ioe) {
            System.out.println("Error al leer el archivo .env: " + ioe.getMessage());   
        } catch (SQLException sqle) {
            System.out.println("Error al conectar: " + sqle.getMessage());
        }
    }
    
//* Coneccion a invitado (usuario de MySQL brioche_invitado, solo puede ver productos)
//* Si aun no esta configurado en el .env, entra como cliente para que el catalogo siga funcionando
    public void ConectarInvitado() {
        try {

            Class.forName("com.mysql.cj.jdbc.Driver");
            String url = ConfiguracionBD.obtenerUrl();
            String user = ConfiguracionBD.obtenerValor("DB_INVITADO_USER");
            String password = ConfiguracionBD.obtenerValor("DB_INVITADO_PASSWORD");
            if (user == null || user.isBlank() || password == null || password.isBlank()) {
                System.out.println("DB_INVITADO_USER no definido en el .env, se usa el perfil cliente");
                ConectarCliente();
                return;
            }
            System.out.println("Usuario: " + user);

            con = DriverManager.getConnection(url, user, password);
            System.out.println("Conectado a la base de datos en MySQL Server");
        } catch (ClassNotFoundException cnfe) {
            System.out.println("Driver JDBC no encontrado: " + cnfe.getMessage());
        } catch (IOException ioe) {
            System.out.println("Error al leer el archivo .env: " + ioe.getMessage());
        } catch (SQLException sqle) {
            System.out.println("Error al conectar: " + sqle.getMessage());
        }
    }

//* Método para conectar
    public void Conectar() {
        try {
            
            // Cargar el driver correcto
            Class.forName("com.mysql.cj.jdbc.Driver");
            
            // URL de conexión: usa ?user=...&password=... en lugar de coma
            String url = ConfiguracionBD.obtenerUrl();
            String user = "root";
            String password = ConfiguracionBD.obtenerPassword();
            System.out.println("Usuario: " + user);
            if (password == null || password.isBlank()) {
                throw new SQLException("DB_PASSWORD no está definida en las variables de entorno ni en el archivo .env");
            }
            
            con = DriverManager.getConnection(url, user, password);
            System.out.println("Conectado a la base de datos en MySQL Server");
            System.out.println("Ya esta listo");
        } catch (ClassNotFoundException cnfe) {
            System.out.println("Driver JDBC no encontrado: " + cnfe.getMessage());
        } catch (IOException ioe) {
            System.out.println("Error al leer el archivo .env: " + ioe.getMessage());
        } catch (SQLException sqle) {
            System.out.println("Error al conectar: " + sqle.getMessage());
        }
    }

    public Connection getConnection() {
        return con;
    }
    
//* Cierre del metodo Conectar
    public void desconectar()
    {
        try{
            if(con!=null)
                con.close();
            
            con=null;
            System.out.println("Ya esta desconectado");
        }catch(Exception e)
        {
            e.printStackTrace();
        }
        
    }
    
//* Insert Persona e Usuario
    public void InsertPersonaUsuario(Persona persona, Usuario usuario)
    {
        try
        {
            con.setAutoCommit(false);
            PreparedStatement psPersona =con.prepareStatement(
                    "INSERT INTO personas(" +
                    "Nombre," +
                    "ApellidoPaterno," +
                    "ApellidoMaterno," +
                    "Telefono," +
                    "Calle," +
                    "NumeroExterior," +
                    "NumeroInterior," +
                    "Colonia," +
                    "Ciudad," +
                    "Estado," +
                    "CodigoPostal" +
                    ") VALUES(?,?,?,?,?,?,?,?,?,?,?)"
                    );

            psPersona.setString(1,persona.getNombre());
            psPersona.setString(2,persona.getApellidoPaterno());
            psPersona.setString(3,persona.getApellidoMaterno());
            psPersona.setString(4,persona.getTelefono());
            psPersona.setString(5,persona.getCalle());
            psPersona.setString(6,persona.getNumeroExterior());
            psPersona.setString(7,persona.getNumeroInterior());
            psPersona.setString(8,persona.getColonia());
            psPersona.setString(9,persona.getCiudad());
            psPersona.setString(10,persona.getEstado());
            psPersona.setString(11,persona.getCodigoPostal());

            psPersona.executeUpdate();
            Statement stm = con.createStatement();
            ResultSet rs = stm.executeQuery("SELECT LAST_INSERT_ID()");

            int idPersona = 0;

            if(rs.next())
            {
                idPersona = rs.getInt(1);
            }

            PreparedStatement psUsuario =con.prepareStatement(
                    "INSERT INTO usuarios(" +
                    "IdPersona," +
                    "IdRol," +
                    "NombreUsuario," +
                    "CorreoElectronico," +
                    "Contrasena" +
                    ") VALUES(?,?,?,?,?)"
                    );
            psUsuario.setInt(1,idPersona);
            psUsuario.setInt(2,usuario.getIdRol());
            psUsuario.setString(3,usuario.getUsuario());
            psUsuario.setString(4,usuario.getCorreo());
            psUsuario.setString(5,usuario.getContrasena());
            psUsuario.executeUpdate();
            con.commit();

            System.out.println("Transaccion exitosa");
        }
        catch(Exception e)
        {
            if(con != null)
            {
                try
                {
                    con.rollback();
                }
                catch(SQLException ex)
                {
                    ex.printStackTrace();
                }
            }

            System.out.println("Se cancelo la operacion");
        }
    }

//* Insert Producto
    public void insertarProducto(Producto obj, List<byte[]> imagenes)
    {
        try
        {
            con.setAutoCommit(false);
            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO productos(" +
                    "NombreProducto," +
                    "Categoria," +
                    "Precio," +
                    "Stock," +
                    "DiasAnticipacion," +
                    "Descripcion" +
                    ") VALUES(?,?,?,?,?,?)"
                    );
            ps.setString(1,obj.getNombreProducto());
            ps.setString(2,obj.getCategoria());
            ps.setDouble(3,obj.getPrecio());
            ps.setInt(4,obj.getStock());
            ps.setInt(5,obj.getDiasAnticipacion());
            ps.setString(6,obj.getDescripcion());
            ps.executeUpdate();
            Statement stm = con.createStatement();
            ResultSet rs = stm.executeQuery("SELECT LAST_INSERT_ID()");
            int idProducto = 0;
            if(rs.next())
            {
                idProducto = rs.getInt(1);
            }

            if(imagenes != null && !imagenes.isEmpty())
            {
                PreparedStatement psImagen = con.prepareStatement(
                        "INSERT INTO ImagenesProducto(" +
                        "IdProducto," +
                        "Imagen" +
                        ") VALUES(?,?)"
                        );
                for(byte[] imagen : imagenes)
                {
                    psImagen.setInt(1,idProducto);
                    psImagen.setBytes(2,imagen);
                    psImagen.executeUpdate();
                }
            }

            con.commit();

            System.out.println("Transaccion exitosa");
        }
        catch(Exception e)
        {
            if(con != null)
            {
                try
                {
                    con.rollback();
                }
                catch(SQLException ex)
                {
                    ex.printStackTrace();
                }
            }
            System.out.println("Se cancelo la operacion");
            e.printStackTrace();
        }
    }

    //* Select Productos
    public ArrayList<Producto> consultarProductos()
    {
        ArrayList<Producto> lista = new ArrayList<>();
        try
        {
        Statement stm = con.createStatement();
        ResultSet rs =stm.executeQuery("SELECT * FROM Productos");
            while(rs.next())
            {
            Producto p =new Producto(
            rs.getInt("IdProducto"),
            rs.getString("NombreProducto"),
            rs.getString("Categoria"),
            rs.getDouble("Precio"),
            rs.getInt("Stock"),
            rs.getInt("DiasAnticipacion"),
            rs.getString("Descripcion")
            );
            lista.add(p);
            }
            rs.close();
            stm.close();
            }
            catch(Exception e)
            {
                e.printStackTrace();
            }
            return lista;
        }

    public byte[] obtenerPrimeraImagen(int idProducto)
    {
        byte[] imagen = null;
        try
        {
            PreparedStatement ps =
                con.prepareStatement(
                "SELECT Imagen " +
                "FROM ImagenesProducto " +
                "WHERE IdProducto = ? " +
                "LIMIT 1");
            ps.setInt(1, idProducto);
            ResultSet rs = ps.executeQuery();

            if(rs.next())
            {
                imagen = rs.getBytes("Imagen");
            }
            rs.close();
            ps.close();
        }
        catch(Exception e)
        {
            e.printStackTrace();
        }
        if(imagen != null)
        {
            System.out.println(
                "Imagen encontrada para Producto "
                + idProducto
                + " tamaño="
                + imagen.length);
        }
        else
        {
            System.out.println(
                "SIN IMAGEN para Producto "
                + idProducto);
        }
                return imagen;
    }


    public List<ItemCarrito>obtenerCarrito(int idUsuario)
    {
        List<ItemCarrito> lista =new ArrayList<>();

        try
        {
            String sql =
            "SELECT dc.IdDetalleCarrito, " +
            "p.IdProducto, " +
            "p.NombreProducto, " +
            "p.Precio, " +
            "dc.Cantidad " +
            "FROM carrito c " +
            "INNER JOIN detallecarrito dc " +
            "ON c.IdCarrito = dc.IdCarrito " +
            "INNER JOIN productos p " +
            "ON dc.IdProducto = p.IdProducto " +
            "WHERE c.IdUsuario = ?";

            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1,idUsuario);
            ResultSet rs = ps.executeQuery();
            while(rs.next())
            {
                ItemCarrito item =
            new ItemCarrito( rs.getInt("IdDetalleCarrito"),
                    rs.getInt("IdProducto"), rs.getString("NombreProducto"),
                    rs.getDouble("Precio"), rs.getInt("Cantidad"));
                lista.add(item);
            }
        }
        catch(Exception e)
        {
            e.printStackTrace();
        }
        return lista;
    }    

    public void eliminarProductoCarrito(int idDetalleCarrito)
    {
    try
    {
        con.setAutoCommit(false);
        PreparedStatement ps = con.prepareStatement(
                "DELETE FROM detallecarrito " +
                "WHERE IdDetalleCarrito = ?"
                );
        ps.setInt(1,idDetalleCarrito);
        ps.executeUpdate();
        con.commit();
        System.out.println("Transaccion exitosa");
    }
    catch(Exception e)
    {
        if(con != null)
        {
            try
            {
                con.rollback();
            }
            catch(SQLException ex)
            {
                ex.printStackTrace();
            }
        }
        System.out.println("Se cancelo la operacion");
        e.printStackTrace();
    }
}

    public int obtenerOCrearCarrito(int idUsuario)
    {
        int idCarrito = -1;
        try
        {
            String sql =
                    "SELECT IdCarrito " +
                    "FROM carrito " +
                    "WHERE IdUsuario = ?";

            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, idUsuario);
            ResultSet rs = ps.executeQuery();

            if(rs.next())
            {
                idCarrito = rs.getInt("IdCarrito");
            }
            else
            {
                sql =
                "INSERT INTO carrito(IdUsuario) " +
                "VALUES(?)";

                ps = con.prepareStatement(sql,Statement.RETURN_GENERATED_KEYS);
                ps.setInt(1,idUsuario);
                ps.executeUpdate();
                ResultSet keys = ps.getGeneratedKeys();

                if(keys.next())
                {
                    idCarrito = keys.getInt(1);
                }
            }
        }
        catch(Exception e)
        {
            e.printStackTrace();
        }
        return idCarrito;
    }

//* Agregar producto al carrito
    public void agregarProductoCarrito(int idUsuario, int idProducto, int cantidad)
    {
    try
    {
        con.setAutoCommit(false);
        int idCarrito = obtenerOCrearCarrito(idUsuario);
        String sql =
                "SELECT * " +
                "FROM detallecarrito " +
                "WHERE IdCarrito = ? " +
                "AND IdProducto = ?";
        PreparedStatement ps =con.prepareStatement(sql);
        ps.setInt(1,idCarrito);
        ps.setInt(2,idProducto);
        ResultSet rs =ps.executeQuery();
        if(rs.next())
        {
            sql =
            "UPDATE detallecarrito " +
            "SET Cantidad = Cantidad + ? " +
            "WHERE IdCarrito = ? " +
            "AND IdProducto = ?";
            ps = con.prepareStatement(sql);
            ps.setInt(1,cantidad);
            ps.setInt(2,idCarrito);
            ps.setInt(3,idProducto);
            ps.executeUpdate();
        }
        else
        {
            sql =
            "INSERT INTO detallecarrito(" +
            "IdCarrito," +
            "IdProducto," +
            "Cantidad) " +
            "VALUES(?,?,?)";

            ps = con.prepareStatement(sql);
            ps.setInt(1,idCarrito);
            ps.setInt(2,idProducto);
            ps.setInt(3,cantidad);
            ps.executeUpdate();
        }
        con.commit();
        System.out.println("Transaccion exitosa");
    }
    catch(Exception e)
    {
        if(con != null)
        {
            try
            {
                con.rollback();
            }
            catch(SQLException ex)
            {
                ex.printStackTrace();
            }
        }
        System.out.println("Se cancelo la operacion");
        e.printStackTrace();
    }
}

    public boolean iniciarSesion(String usuarioCorreo,String contrasena)
    {
        try
        {
            String sql =
            "SELECT * " +
            "FROM usuarios " +
            "WHERE (NombreUsuario = ? " +
            "OR CorreoElectronico = ?) " +
            "AND Contrasena = ? " +
            "AND Activo = 1";

            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, usuarioCorreo);
            ps.setString(2, usuarioCorreo);
            ps.setString(3, contrasena);
            ResultSet rs = ps.executeQuery();
            
            if(rs.next())
            {
                Sesion.idUsuario = rs.getInt("IdUsuario");
                Sesion.idPersona = rs.getInt("IdPersona");
                Sesion.idRol = rs.getInt("IdRol");
                Sesion.nombreUsuario = rs.getString("NombreUsuario");
                Sesion.correo = rs.getString("CorreoElectronico");
                return true;
            }
        }
        catch(Exception e)
        {
            e.printStackTrace();
        }
        return false;
    }

    public double obtenerTotalCarrito(int idUsuario)
    {
        double total = 0;

        try
        {
            String sql =
            "SELECT SUM(p.Precio * dc.Cantidad) Total " +
            "FROM carrito c " +
            "INNER JOIN detallecarrito dc " +
            "ON c.IdCarrito = dc.IdCarrito " +
            "INNER JOIN productos p " +
            "ON dc.IdProducto = p.IdProducto " +
            "WHERE c.IdUsuario = ?";

            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1,idUsuario);
            ResultSet rs = ps.executeQuery();
            if(rs.next())
            {
                total = rs.getDouble("Total");
            }
        }
        catch(Exception e)
        {
            e.printStackTrace();
        }
        return total;
    }

//* Insert Pedido 
public int generarPedido(int idUsuario)
{
    int idPedido = 0;
    try
    {
        con.setAutoCommit(false);
        int idCarrito = obtenerOCrearCarrito(idUsuario);

        double total =obtenerTotalCarrito(idUsuario);

        String sql =
                "INSERT INTO pedidos(" +
                "IdUsuario," +
                "Total," +
                "IdEstado) " +
                "VALUES(?,?,?)";
        PreparedStatement ps = con.prepareStatement(sql);

        ps.setInt(1,idUsuario);
        ps.setDouble(2,total);
        ps.setInt(3,1);
        ps.executeUpdate();
        ResultSet rsPedido = con.createStatement()
                   .executeQuery("SELECT LAST_INSERT_ID()");

        if(rsPedido.next())
        {
            idPedido =rsPedido.getInt(1);
        }
        sql =
                "SELECT dc.IdProducto, " +
                "dc.Cantidad, " +
                "p.Precio " +
                "FROM detallecarrito dc " +
                "INNER JOIN productos p " +
                "ON dc.IdProducto = p.IdProducto " +
                "WHERE dc.IdCarrito = ?";
        ps = con.prepareStatement(sql);
        ps.setInt(1,idCarrito);
        ResultSet rs = ps.executeQuery();
        while(rs.next())
        {
            int idProducto = rs.getInt("IdProducto");
            int cantidad = rs.getInt("Cantidad");
            double precio = rs.getDouble("Precio");

            PreparedStatement detalle = con.prepareStatement(
                    "INSERT INTO detallepedido(" +
                    "IdPedido," +
                    "IdProducto," +
                    "Cantidad," +
                    "PrecioUnitario) " +
                    "VALUES(?,?,?,?)"
                    );
            detalle.setInt(1,idPedido);
            detalle.setInt(2,idProducto);
            detalle.setInt(3,cantidad);
            detalle.setDouble(4,precio);
            detalle.executeUpdate();
            PreparedStatement stock =con.prepareStatement(
                    "UPDATE productos " +
                    "SET Stock = Stock - ? " +
                    "WHERE IdProducto = ?"
                    );
            stock.setInt(1,cantidad);
            stock.setInt(2,idProducto);
            stock.executeUpdate();
        }

        PreparedStatement limpiar = con.prepareStatement(
                "DELETE FROM detallecarrito " +
                "WHERE IdCarrito = ?"
                );
        limpiar.setInt(
                1,
                idCarrito);
        limpiar.executeUpdate();
        con.commit();
        System.out.println(
                "Transaccion exitosa");
        return idPedido;
    }
    catch(Exception e)
    {
        if(con != null)
        {
            try
            {
                con.rollback();
            }
            catch(SQLException ex)
            {
                ex.printStackTrace();
            }
        }

        System.out.println(
                "Se cancelo la operacion");

        e.printStackTrace();
    }
    return 0;
}
    public List<ItemCarrito> obtenerDetallePedido(
            int idPedido)
    {
        List<ItemCarrito> lista =
                new ArrayList<>();
        try
        {
            String sql =
            "SELECT p.IdProducto, " +
            "p.NombreProducto, " +
            "dp.Cantidad, " +
            "dp.PrecioUnitario " +
            "FROM detallepedido dp " +
            "INNER JOIN productos p " +
            "ON dp.IdProducto = p.IdProducto " +
            "WHERE dp.IdPedido = ?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, idPedido);
            ResultSet rs = ps.executeQuery();
            while(rs.next())
            {
                ItemCarrito item =
                        new ItemCarrito(
                                0,
                                rs.getInt("IdProducto"),
                                rs.getString("NombreProducto"),
                                rs.getDouble("PrecioUnitario"),
                                rs.getInt("Cantidad")
                        );

                lista.add(item);
            }
        }
        catch(Exception e)
        {
            e.printStackTrace();
        }
        return lista;
    }
    public ArrayList<String[]> obtenerPedidosCliente(int idUsuario)
    {
        ArrayList<String[]> lista = new ArrayList<>();

        try
        {
            String sql =
            "SELECT p.IdPedido, " +
            "p.FechaPedido, " +
            "p.Total, " +
            "e.NombreEstado " +
            "FROM pedidos p " +
            "INNER JOIN estadospedido e " +
            "ON p.IdEstado = e.IdEstado " +
            "WHERE p.IdUsuario = ? " +
            "ORDER BY p.FechaPedido DESC";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1,idUsuario);
            ResultSet rs = ps.executeQuery();
            while(rs.next())
            {
                lista.add(
                    new String[]{
                        rs.getString("IdPedido"),
                        rs.getString("FechaPedido"),
                        rs.getString("NombreEstado"),
                        rs.getString("Total")
                    });
            }
        }
        catch(Exception e)
        {
            e.printStackTrace();
        }
        return lista;
    }

    public ArrayList<String[]> obtenerDetallePedidoTabla(int idPedido)
    {
        ArrayList<String[]> lista = new ArrayList<>();
        try
        {
            String sql =
            "SELECT p.NombreProducto, " +
            "dp.Cantidad, " +
            "dp.PrecioUnitario " +
            "FROM detallepedido dp " +
            "INNER JOIN productos p " +
            "ON dp.IdProducto = p.IdProducto " +
            "WHERE dp.IdPedido = ?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1,idPedido);
            ResultSet rs = ps.executeQuery();
            while(rs.next())
            {
                lista.add( new String[]{
                        rs.getString("NombreProducto"),
                        rs.getString("Cantidad"),
                        rs.getString("PrecioUnitario")
                    });
            }
        }
        catch(Exception e)
        {
            e.printStackTrace();
        }
        return lista;
    }

    public ArrayList<String[]> obtenerTodosLosPedidos()
    {
        ArrayList<String[]> lista = new ArrayList<>();

        try
        {
            String sql =
            "SELECT " +
            "p.IdPedido, " +
            "u.NombreUsuario, " +
            "p.FechaPedido, " +
            "e.NombreEstado, " +
            "p.Total " +
            "FROM pedidos p " +
            "INNER JOIN usuarios u " +
            "ON p.IdUsuario = u.IdUsuario " +
            "INNER JOIN estadospedido e " +
            "ON p.IdEstado = e.IdEstado " +
            "ORDER BY p.FechaPedido DESC";
            Statement stm = con.createStatement();
            ResultSet rs = stm.executeQuery(sql);
            while(rs.next())
            {
                lista.add(
                    new String[]{
                        rs.getString("IdPedido"),
                        rs.getString("NombreUsuario"),
                        rs.getString("FechaPedido"),
                        rs.getString("NombreEstado"),
                        rs.getString("Total")
                    });
            }
        }
        catch(Exception e)
        {
            e.printStackTrace();
        }
        return lista;
    }

public void actualizarEstadoPedido(int idPedido, int idEstado)
    {
        try
        {
            con.setAutoCommit(false);
            String sql =
            "UPDATE pedidos " +
            "SET IdEstado = ? " +
            "WHERE IdPedido = ?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, idEstado);
            ps.setInt(2, idPedido);
            ps.executeUpdate();

            con.commit();
            System.out.println("Transaccion exitosa");
        }
        catch(SQLException e)
        {
            if(con != null)
            {
                try
                {
                    con.rollback();
                }
                catch(SQLException ex)
                {
                    System.err.println("Error al intentar hacer rollback: " + ex.getMessage());
                }
            }
            System.out.println("Se cancelo la operacion");
        }
    }

    public ArrayList<String[]> obtenerPedidosPerfil(int idUsuario)
    {
        ArrayList<String[]> lista =new ArrayList<>();
        try
        {
            String sql =
            "SELECT " +
            "p.IdPedido, " +
            "p.FechaPedido, " +
            "p.Total, " +
            "ep.NombreEstado " +
            "FROM pedidos p " +
            "INNER JOIN estadospedido ep " +
            "ON p.IdEstado = ep.IdEstado " +
            "WHERE p.IdUsuario = ? " +
            "ORDER BY " +
            "CASE " +
            "WHEN ep.NombreEstado = 'Entregado' " +
            "THEN 2 " +
            "ELSE 1 " +
            "END, " +
            "p.FechaPedido DESC";

            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1,idUsuario);
            ResultSet rs =
                    ps.executeQuery();

            while(rs.next())
            {
                lista.add(
                    new String[]{
                        rs.getString("IdPedido"),
                        rs.getString("FechaPedido"),
                        rs.getString("Total"),
                        rs.getString("NombreEstado")
                    });
            }
        }
        catch(SQLException e)
        {
            System.err.println("Error al obtener pedidos: " + e.getMessage());
        }
        return lista;
    }
    
    public void eliminarProducto(Producto obj)
    {
        System.out.println("Eliminando producto: " + obj.getNombreProducto());
        try
        {
            con.setAutoCommit(false);
            PreparedStatement ps = con.prepareStatement("DELETE FROM productos WHERE NombreProducto = ?");
            ps.setString(1, obj.getNombreProducto());
            int filasEliminadas = ps.executeUpdate();
            System.out.println("Numero de registros eliminados: " + filasEliminadas);
            ps.close();
            con.commit();
            System.out.println("Transaccion exitosa");
        }
        catch(SQLException e)
        {
            if(con != null)
            {
                try
                {
                    con.rollback();
                }
                catch(SQLException ex)
                {
                    System.err.println("Error al intentar hacer rollback: " + ex.getMessage());
                }
            }
            System.out.println("Se cancelo la operacion");
        }
    }

    public boolean eliminarCuentaCliente(int idPersona) {
        System.out.println("Eliminando cuenta de persona ID: " + idPersona);
        try {
            PreparedStatement ps = con.prepareStatement("DELETE FROM personas WHERE IdPersona = ?");
            ps.setInt(1, idPersona);
            int filasEliminadas = ps.executeUpdate();
            System.out.println("Numero de registros eliminados: " + filasEliminadas);
            ps.close();
            return filasEliminadas > 0;
        } catch (SQLException sqle) {
            System.err.println("Error al eliminar cuenta: " + sqle.getMessage());
            sqle.printStackTrace();
        }
        return false;
    }

    public void actualizarCuenta(Persona p, String correo, String contrasena)
    {
        try
        {
            con.setAutoCommit(false);
            PreparedStatement ps = con.prepareStatement(
                    "UPDATE personas " +
                    "SET Nombre = ?, " +
                    "ApellidoPaterno = ?, " +
                    "ApellidoMaterno = ?, " +
                    "Telefono = ?, " +
                    "Calle = ?, " +
                    "NumeroExterior = ?, " +
                    "NumeroInterior = ?, " +
                    "Colonia = ?, " +
                    "Ciudad = ?, " +
                    "Estado = ?, " +
                    "CodigoPostal = ? " +
                    "WHERE IdPersona = ?"
                    );

            ps.setString(1, p.getNombre());
            ps.setString(2, p.getApellidoPaterno());
            ps.setString(3, p.getApellidoMaterno());
            ps.setString(4, p.getTelefono());
            ps.setString(5, p.getCalle());
            ps.setString(6, p.getNumeroExterior());
            ps.setString(7, p.getNumeroInterior());
            ps.setString(8, p.getColonia());
            ps.setString(9, p.getCiudad());
            ps.setString(10, p.getEstado());
            ps.setString(11, p.getCodigoPostal());
            ps.setInt(12, Sesion.idPersona);
            ps.executeUpdate();

            if(contrasena != null && !contrasena.trim().isEmpty())
            {
                ps = con.prepareStatement(
                "UPDATE usuarios " +
                "SET CorreoElectronico = ?, " +
                "Contrasena = ? " +
                "WHERE IdUsuario = ?"
                );

                ps.setString(1, correo);
                ps.setString(2, contrasena);
                ps.setInt(3, Sesion.idUsuario);
            }
            else
            {
                ps = con.prepareStatement(
                "UPDATE usuarios " +
                "SET CorreoElectronico = ? " +
                "WHERE IdUsuario = ?"
                );

                ps.setString(1, correo);
                ps.setInt(2, Sesion.idUsuario);
            }

            ps.executeUpdate();

            con.commit();
            System.out.println("Transaccion exitosa");
        }
        catch(SQLException e)
        {
            if(con != null)
            {
                try
                {
                    con.rollback();
                }
                catch(SQLException ex)
                {
                    System.err.println("Error al intentar hacer rollback: " + ex.getMessage());
                }
            }
            System.out.println("Se cancelo la operacion");
        }
    }

    public Persona LlenarDatosPersona()
    {
        Persona p = null;

        try
        {
            PreparedStatement ps = con.prepareStatement(

                    "SELECT " +
                    "Nombre, " +
                    "ApellidoPaterno, " +
                    "ApellidoMaterno, " +
                    "Telefono, " +
                    "Calle, " +
                    "NumeroExterior, " +
                    "NumeroInterior, " +
                    "Colonia, " +
                    "Ciudad, " +
                    "Estado, " +
                    "CodigoPostal " +
                    "FROM personas " +
                    "WHERE IdPersona = ?"

                    );

            ps.setInt(  1, Sesion.idPersona);

            ResultSet rs = ps.executeQuery();

            if(rs.next())
            {
                p = new Persona();
                p.setNombre(rs.getString("Nombre"));
                p.setApellidoPaterno(rs.getString("ApellidoPaterno"));
                p.setApellidoMaterno(rs.getString("ApellidoMaterno"));
                p.setTelefono(rs.getString("Telefono"));
                p.setCalle(rs.getString("Calle"));
                p.setNumeroExterior(rs.getString("NumeroExterior"));
                p.setNumeroInterior(rs.getString("NumeroInterior"));
                p.setColonia(rs.getString("Colonia"));
                p.setCiudad(rs.getString("Ciudad"));
                p.setEstado(rs.getString("Estado"));
                p.setCodigoPostal(rs.getString("CodigoPostal"));
            }
        }
        catch(SQLException e)
        {
            System.err.println("Error al llenar los datos de la persona: " + e.getMessage());
        }

        return p;
    }

    public String obtenerCorreo()
    {
        String correo = "";
        try
        {
            PreparedStatement ps = con.prepareStatement(
                    "SELECT CorreoElectronico " +
                    "FROM usuarios " +
                    "WHERE IdUsuario = ?"
                    );

            ps.setInt(1, Sesion.idUsuario);
            ResultSet rs =ps.executeQuery();
            if(rs.next())
            {
                correo =rs.getString("CorreoElectronico");
            }
        }
        catch(SQLException e)
        {
            System.err.println("Error al obtener el correo: " + e.getMessage());
        }
        return correo;
    }

    public void actualizarDatos(Persona p, String correo, String contrasena)
    {
        try
        {
            con.setAutoCommit(false);
            PreparedStatement ps = con.prepareStatement(
                    "UPDATE personas " +
                    "SET Nombre = ?, " +
                    "ApellidoPaterno = ?, " +
                    "ApellidoMaterno = ?, " +
                    "Telefono = ?, " +
                    "Calle = ?, " +
                    "NumeroExterior = ?, " +
                    "NumeroInterior = ?, " +
                    "Colonia = ?, " +
                    "Ciudad = ?, " +
                    "Estado = ?, " +
                    "CodigoPostal = ? " +
                    "WHERE IdPersona = ?"
                    );
            ps.setString(1, p.getNombre());
            ps.setString(2, p.getApellidoPaterno());
            ps.setString(3, p.getApellidoMaterno());
            ps.setString(4, p.getTelefono());
            ps.setString(5, p.getCalle());
            ps.setString(6, p.getNumeroExterior());
            ps.setString(7, p.getNumeroInterior());
            ps.setString(8, p.getColonia());
            ps.setString(9, p.getCiudad());
            ps.setString(10, p.getEstado());
            ps.setString(11, p.getCodigoPostal());
            ps.setInt(12, Sesion.idPersona);
            ps.executeUpdate();

            ps = con.prepareStatement(
            "UPDATE usuarios " +
            "SET CorreoElectronico = ? " +
            "WHERE IdUsuario = ?"
            );

            ps.setString(1, correo);
            ps.setInt(2, Sesion.idUsuario);
            ps.executeUpdate();

            con.commit();
            System.out.println("Transaccion exitosa");
        }
        catch(SQLException e)
        {
            if(con != null)
            {
                try
                {
                    con.rollback();
                }
                catch(SQLException ex)
                {
                    System.err.println("Error al revertir la transaccion: " + ex.getMessage());
                }
            }
            System.out.println("Se cancelo la operacion");
        }
    }

    public void actualizarProducto(Producto p, byte[] imagenNueva)
    {
        try
        {
            con.setAutoCommit(false);
            PreparedStatement ps = con.prepareStatement(
                "UPDATE productos " +
                "SET NombreProducto = ?, " +
                "Categoria = ?, " +
                "Precio = ?, " +
                "Stock = ?, " +
                "DiasAnticipacion = ?, " +
                "Descripcion = ? " +
                "WHERE IdProducto = ?"
            );

            ps.setString(1, p.getNombreProducto());
            ps.setString(2, p.getCategoria());
            ps.setDouble(3, p.getPrecio());
            ps.setInt(4, p.getStock());
            ps.setInt(5, p.getDiasAnticipacion());
            ps.setString(6, p.getDescripcion());
            ps.setInt(7, p.getIdProducto());
            ps.executeUpdate();

            // Actualizar imagen si seleccionaron una
            if(imagenNueva != null)
            {
                ps = con.prepareStatement(
                    "UPDATE imagenesproducto " +
                    "SET Imagen = ? " +
                    "WHERE IdProducto = ?"
                );
                ps.setBytes(1, imagenNueva);
                ps.setInt(2, p.getIdProducto());
                int filas = ps.executeUpdate();
                if(filas == 0)
                {
                    ps = con.prepareStatement(
                        "INSERT INTO imagenesproducto(" +
                        "IdProducto, Imagen" +
                        ") VALUES(?,?)"
                    );
                    ps.setInt(1, p.getIdProducto());
                    ps.setBytes(2, imagenNueva);
                    ps.executeUpdate();
                }
            }
            con.commit();
            System.out.println("Transaccion exitosa");
        }
        catch(SQLException e)
        {
            if(con != null)
            {
                try
                {
                    con.rollback();
                }
                catch(SQLException ex)
                {
                    System.err.println("Error al revertir la transaccion: " + ex.getMessage());
                }
            }
            System.err.println("Error al actualizar el producto: " + e.getMessage());
            System.out.println("Se cancelo la operacion");
        }
    }

//* Select Estados de pedido 
    public ArrayList<String> obtenerEstadosPedido()
    {
        ArrayList<String> lista = new ArrayList<>();
        try
        {
            Statement stm = con.createStatement();
            ResultSet rs = stm.executeQuery(
                    "SELECT NombreEstado " +
                    "FROM estadospedido " +
                    "ORDER BY IdEstado");
            while(rs.next())
            {
                lista.add(rs.getString("NombreEstado"));
            }
            rs.close();
            stm.close();
        }
        catch(SQLException e)
        {
            System.err.println("Error al obtener los estados: " + e.getMessage());
        }
        return lista;
    }

//* Busca el IdEstado a partir del nombre (reemplaza el switch de las interfaces)
    public int obtenerIdEstado(String nombreEstado)
    {
        int idEstado = 0;
        try
        {
            PreparedStatement ps = con.prepareStatement(
                    "SELECT IdEstado " +
                    "FROM estadospedido " +
                    "WHERE NombreEstado = ?"
                    );
            ps.setString(1, nombreEstado);
            ResultSet rs = ps.executeQuery();
            if(rs.next())
            {
                idEstado = rs.getInt("IdEstado");
            }
            rs.close();
            ps.close();
        }
        catch(SQLException e)
        {
            System.err.println("Error al buscar el estado: " + e.getMessage());
        }
        return idEstado;
    }

//* Busca pedidos pendientes (no entregados ni cancelados) por id, cliente o estado.
//* idUsuario = 0 busca en todos los clientes (Admin)
    public ArrayList<String[]> buscarPedidos(String texto, int idUsuario)
    {
        ArrayList<String[]> lista = new ArrayList<>();
        try
        {
            String sql =
            "SELECT " +
            "p.IdPedido, " +
            "u.NombreUsuario, " +
            "p.FechaPedido, " +
            "e.NombreEstado, " +
            "p.Total " +
            "FROM pedidos p " +
            "INNER JOIN usuarios u " +
            "ON p.IdUsuario = u.IdUsuario " +
            "INNER JOIN estadospedido e " +
            "ON p.IdEstado = e.IdEstado " +
            "WHERE e.NombreEstado NOT IN ('Entregado','Cancelado') " +
            "AND (CAST(p.IdPedido AS CHAR) LIKE ? " +
            "OR u.NombreUsuario LIKE ? " +
            "OR e.NombreEstado LIKE ?) " +
            (idUsuario > 0 ? "AND p.IdUsuario = ? " : "") +
            "ORDER BY p.FechaPedido DESC";

            String patron = "%" + (texto == null ? "" : texto.trim()) + "%";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, patron);
            ps.setString(2, patron);
            ps.setString(3, patron);
            if(idUsuario > 0)
            {
                ps.setInt(4, idUsuario);
            }
            ResultSet rs = ps.executeQuery();
            while(rs.next())
            {
                lista.add(
                    new String[]{
                        rs.getString("IdPedido"),
                        rs.getString("NombreUsuario"),
                        rs.getString("FechaPedido"),
                        rs.getString("NombreEstado"),
                        rs.getString("Total")
                    });
            }
            rs.close();
            ps.close();
        }
        catch(SQLException e)
        {
            System.err.println("Error al buscar pedidos: " + e.getMessage());
        }
        return lista;
    }

//* Select Clientes: usuarios con rol Cliente para elegir de quien imprimir las ventas
//* Devuelve [IdUsuario, NombreUsuario]
    public ArrayList<String[]> obtenerClientes()
    {
        ArrayList<String[]> lista = new ArrayList<>();
        try
        {
            PreparedStatement ps = con.prepareStatement(
                    "SELECT IdUsuario, " +
                    "NombreUsuario " +
                    "FROM usuarios " +
                    "WHERE IdRol = ? " +
                    "ORDER BY NombreUsuario"
                    );
            ps.setInt(1, Sesion.ROL_CLIENTE);
            ResultSet rs = ps.executeQuery();
            while(rs.next())
            {
                lista.add(
                    new String[]{
                        rs.getString("IdUsuario"),
                        rs.getString("NombreUsuario")
                    });
            }
            rs.close();
            ps.close();
        }
        catch(SQLException e)
        {
            System.err.println("Error al obtener los clientes: " + e.getMessage());
        }
        return lista;
    }
}