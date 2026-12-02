# Dulce Brioche — Creación de la base de datos

Copia todo el bloque y ejecútalo en MySQL Workbench conectado como `root` (botón ⚡).

Antes de ejecutar cambia:
- `ContraseñaAdmin`, `ContraseñaCliente` y `ContraseñaInvitado` por tus contraseñas (las mismas que pondrás en el `.env`).
- `192.168.1.%` por tu red (la IP de la PC principal sin el último número, ver `ipconfig`).

> ⚠️ El script empieza con `DROP DATABASE`: borra todos los datos existentes.

```sql
-- =====================================================================
--  DULCE BRIOCHE - SCRIPT COMPLETO
--  1) Base de datos y tablas   2) Datos iniciales   3) Usuarios MySQL
-- =====================================================================

DROP DATABASE IF EXISTS reposteria;
CREATE DATABASE reposteria;
USE reposteria;

-- =========================
-- TABLA ROLES
-- =========================
CREATE TABLE Roles
(
    IdRol INT AUTO_INCREMENT PRIMARY KEY,
    NombreRol VARCHAR(50) NOT NULL UNIQUE
);

-- =========================
-- TABLA PERSONAS
-- =========================
CREATE TABLE Personas
(
    IdPersona INT AUTO_INCREMENT PRIMARY KEY,
    Nombre VARCHAR(100) NOT NULL,
    ApellidoPaterno VARCHAR(100) NOT NULL,
    ApellidoMaterno VARCHAR(100),
    Telefono VARCHAR(20) NOT NULL,
    Calle VARCHAR(150) NOT NULL,
    NumeroExterior VARCHAR(20) NOT NULL,
    NumeroInterior VARCHAR(20),
    Colonia VARCHAR(100) NOT NULL,
    Ciudad VARCHAR(100) NOT NULL,
    Estado VARCHAR(100) NOT NULL,
    CodigoPostal VARCHAR(10) NOT NULL
);

-- =========================
-- TABLA USUARIOS
-- =========================
CREATE TABLE Usuarios
(
    IdUsuario INT AUTO_INCREMENT PRIMARY KEY,
    IdPersona INT NOT NULL,
    IdRol INT NOT NULL,
    NombreUsuario VARCHAR(100) NOT NULL UNIQUE,
    CorreoElectronico VARCHAR(150) NOT NULL UNIQUE,
    Contrasena VARCHAR(255) NOT NULL,
    Activo BOOLEAN NOT NULL DEFAULT TRUE,

    CONSTRAINT FK_Usuarios_Personas
        FOREIGN KEY(IdPersona)
        REFERENCES Personas(IdPersona)
        ON DELETE CASCADE,

    CONSTRAINT FK_Usuarios_Roles
        FOREIGN KEY(IdRol)
        REFERENCES Roles(IdRol)
);

-- =========================
-- TABLA PRODUCTOS
-- =========================
CREATE TABLE Productos
(
    IdProducto INT AUTO_INCREMENT PRIMARY KEY,
    NombreProducto VARCHAR(150) NOT NULL,
    Categoria VARCHAR(100) NOT NULL,
    Precio DECIMAL(10,2) NOT NULL CHECK (Precio > 0),
    Stock INT NOT NULL CHECK (Stock >= 0),
    DiasAnticipacion INT NOT NULL CHECK (DiasAnticipacion >= 0),
    Descripcion TEXT,
    Activo TINYINT(1) NOT NULL DEFAULT 1   -- 0 = eliminado del catalogo (baja logica)
);

-- =========================
-- TABLA IMAGENES PRODUCTO
-- =========================
CREATE TABLE ImagenesProducto
(
    IdImagen INT AUTO_INCREMENT PRIMARY KEY,
    IdProducto INT NOT NULL,
    Imagen LONGBLOB NOT NULL,

    CONSTRAINT FK_Imagenes_Producto
        FOREIGN KEY(IdProducto)
        REFERENCES Productos(IdProducto)
        ON DELETE CASCADE
);

-- =========================
-- TABLA CARRITO
-- =========================
CREATE TABLE Carrito
(
    IdCarrito INT AUTO_INCREMENT PRIMARY KEY,
    IdUsuario INT NOT NULL UNIQUE,

    CONSTRAINT FK_Carrito_Usuario
        FOREIGN KEY(IdUsuario)
        REFERENCES Usuarios(IdUsuario)
        ON DELETE CASCADE
);

-- =========================
-- DETALLE CARRITO
-- =========================
CREATE TABLE DetalleCarrito
(
    IdDetalleCarrito INT AUTO_INCREMENT PRIMARY KEY,
    IdCarrito INT NOT NULL,
    IdProducto INT NOT NULL,
    Cantidad INT NOT NULL CHECK (Cantidad > 0),

    CONSTRAINT UQ_Carrito_Producto UNIQUE (IdCarrito, IdProducto),

    CONSTRAINT FK_DetalleCarrito_Carrito
        FOREIGN KEY(IdCarrito)
        REFERENCES Carrito(IdCarrito)
        ON DELETE CASCADE,

    CONSTRAINT FK_DetalleCarrito_Producto
        FOREIGN KEY(IdProducto)
        REFERENCES Productos(IdProducto)
        ON DELETE CASCADE
);

-- =========================
-- ESTADOS PEDIDO
-- =========================
CREATE TABLE EstadosPedido
(
    IdEstado INT AUTO_INCREMENT PRIMARY KEY,
    NombreEstado VARCHAR(50) NOT NULL UNIQUE
);

-- =========================
-- PEDIDOS
-- =========================
CREATE TABLE Pedidos
(
    IdPedido INT AUTO_INCREMENT PRIMARY KEY,
    IdUsuario INT NOT NULL,
    FechaPedido TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    Total DECIMAL(10,2) NOT NULL CHECK (Total >= 0),
    IdEstado INT NOT NULL,
    ClavePedido VARCHAR(10) NOT NULL UNIQUE,   -- la genera el trigger trg_Pedidos_Clave

    CONSTRAINT FK_Pedidos_Usuario
        FOREIGN KEY(IdUsuario)
        REFERENCES Usuarios(IdUsuario),

    CONSTRAINT FK_Pedidos_Estado
        FOREIGN KEY(IdEstado)
        REFERENCES EstadosPedido(IdEstado)
);

-- =========================
-- DETALLE PEDIDO
-- =========================
CREATE TABLE DetallePedido
(
    IdDetallePedido INT AUTO_INCREMENT PRIMARY KEY,
    IdPedido INT NOT NULL,
    IdProducto INT NOT NULL,
    Cantidad INT NOT NULL CHECK (Cantidad > 0),
    PrecioUnitario DECIMAL(10,2) NOT NULL,

    CONSTRAINT FK_DetallePedido_Pedido
        FOREIGN KEY(IdPedido)
        REFERENCES Pedidos(IdPedido)
        ON DELETE CASCADE,

    CONSTRAINT FK_DetallePedido_Producto
        FOREIGN KEY(IdProducto)
        REFERENCES Productos(IdProducto)
);

-- =========================
-- TRIGGER: CLAVE DEL PEDIDO
-- Formato: DB + iniciales del cliente + numero de pedido
-- Ejemplo: Maria Perez, pedido 12 -> DB-MP012
-- =========================
DELIMITER $$
CREATE TRIGGER trg_Pedidos_Clave
BEFORE INSERT ON Pedidos
FOR EACH ROW
BEGIN
    DECLARE iniciales VARCHAR(2);
    DECLARE numero INT;

    IF NEW.ClavePedido IS NULL OR NEW.ClavePedido = '' THEN
        -- Iniciales: primera letra del nombre + primera del apellido paterno
        SELECT UPPER(CONCAT(LEFT(pe.Nombre, 1), LEFT(pe.ApellidoPaterno, 1)))
          INTO iniciales
          FROM Usuarios u
          INNER JOIN Personas pe ON pe.IdPersona = u.IdPersona
         WHERE u.IdUsuario = NEW.IdUsuario;

        -- Numero de pedido: siguiente consecutivo
        SELECT IFNULL(MAX(IdPedido), 0) + 1 INTO numero FROM Pedidos;

        SET NEW.ClavePedido = CONCAT('DB-', IFNULL(iniciales, 'XX'),
                                     IF(numero < 1000, LPAD(numero, 3, '0'), numero));
    END IF;
END$$
DELIMITER ;

-- =====================================================================
--  2) DATOS INICIALES
--  (el orden importa: IdRol 1 = Admin, 2 = Cliente; IdEstado 1 = Pendiente)
-- =====================================================================
INSERT INTO Roles (NombreRol)
VALUES ('Administrador'), ('Cliente');

INSERT INTO EstadosPedido (NombreEstado)
VALUES ('Pendiente'), ('Confirmado'), ('Preparacion'), ('Listo'), ('Entregado'), ('Cancelado');

-- Administrador inicial (login en la app: admin / admin123)
INSERT INTO Personas
(Nombre, ApellidoPaterno, ApellidoMaterno, Telefono, Calle, NumeroExterior,
 NumeroInterior, Colonia, Ciudad, Estado, CodigoPostal)
VALUES
('Administrador', 'Sistema', '', '0000000000', 'Principal', '1',
 '', 'Centro', 'Durango', 'Durango', '34000');

INSERT INTO Usuarios
(IdPersona, IdRol, NombreUsuario, CorreoElectronico, Contrasena, Activo)
VALUES
(1, 1, 'admin', 'admin@dulcebrioche.com', 'admin123', TRUE);

-- =====================================================================
--  3) USUARIOS DE MYSQL (los que usa la app en el .env)
--  'localhost'   = la app corriendo en la PC principal
--  '192.168.1.%' = la app corriendo en otras PCs de la misma red
-- =====================================================================

-- ===== ADMIN: control total de la base =====
CREATE USER IF NOT EXISTS 'brioche_admin'@'localhost'   IDENTIFIED BY 'ContraseñaAdmin';
CREATE USER IF NOT EXISTS 'brioche_admin'@'192.168.1.%' IDENTIFIED BY 'ContraseñaAdmin';

GRANT ALL PRIVILEGES ON reposteria.* TO 'brioche_admin'@'localhost', 'brioche_admin'@'192.168.1.%';

-- ===== CLIENTE: login, registro, carrito y pedidos =====
CREATE USER IF NOT EXISTS 'brioche_cliente'@'localhost'   IDENTIFIED BY 'ContraseñaCliente';
CREATE USER IF NOT EXISTS 'brioche_cliente'@'192.168.1.%' IDENTIFIED BY 'ContraseñaCliente';

GRANT SELECT         ON reposteria.Productos        TO 'brioche_cliente'@'localhost', 'brioche_cliente'@'192.168.1.%';
GRANT UPDATE (Stock) ON reposteria.Productos        TO 'brioche_cliente'@'localhost', 'brioche_cliente'@'192.168.1.%';
GRANT SELECT         ON reposteria.ImagenesProducto TO 'brioche_cliente'@'localhost', 'brioche_cliente'@'192.168.1.%';
GRANT SELECT         ON reposteria.EstadosPedido    TO 'brioche_cliente'@'localhost', 'brioche_cliente'@'192.168.1.%';
GRANT SELECT, INSERT, UPDATE, DELETE ON reposteria.Personas       TO 'brioche_cliente'@'localhost', 'brioche_cliente'@'192.168.1.%';
GRANT SELECT, INSERT, UPDATE         ON reposteria.Usuarios       TO 'brioche_cliente'@'localhost', 'brioche_cliente'@'192.168.1.%';
GRANT SELECT, INSERT, UPDATE, DELETE ON reposteria.Carrito        TO 'brioche_cliente'@'localhost', 'brioche_cliente'@'192.168.1.%';
GRANT SELECT, INSERT, UPDATE, DELETE ON reposteria.DetalleCarrito TO 'brioche_cliente'@'localhost', 'brioche_cliente'@'192.168.1.%';
GRANT SELECT, INSERT ON reposteria.Pedidos       TO 'brioche_cliente'@'localhost', 'brioche_cliente'@'192.168.1.%';
GRANT SELECT, INSERT ON reposteria.DetallePedido TO 'brioche_cliente'@'localhost', 'brioche_cliente'@'192.168.1.%';

-- ===== INVITADO: visitantes sin sesion, solo ven productos =====
CREATE USER IF NOT EXISTS 'brioche_invitado'@'localhost'   IDENTIFIED BY 'ContraseñaInvitado';
CREATE USER IF NOT EXISTS 'brioche_invitado'@'192.168.1.%' IDENTIFIED BY 'ContraseñaInvitado';

GRANT SELECT ON reposteria.Productos        TO 'brioche_invitado'@'localhost', 'brioche_invitado'@'192.168.1.%';
GRANT SELECT ON reposteria.ImagenesProducto TO 'brioche_invitado'@'localhost', 'brioche_invitado'@'192.168.1.%';

FLUSH PRIVILEGES;

-- =====================================================================
--  4) COMPROBACION (deben salir 6 usuarios)
-- =====================================================================
SELECT user, host FROM mysql.user WHERE user LIKE 'brioche%' ORDER BY user, host;
```

## Archivo `.env`

Va junto a `DulceBrioche.jar` (o en la raíz del proyecto). Las contraseñas deben ser **exactamente las mismas** que pusiste en el script.

```
DB_HOST=localhost
DB_PORT=3306
DB_NAME=reposteria

DB_ADMIN_USER=brioche_admin
DB_ADMIN_PASSWORD=ContraseñaAdmin

DB_CLIENTE_USER=brioche_cliente
DB_CLIENTE_PASSWORD=ContraseñaCliente

DB_INVITADO_USER=brioche_invitado
DB_INVITADO_PASSWORD=ContraseñaInvitado
```

En las demás PCs cambia `DB_HOST` por la IP de la PC principal (ej. `192.168.1.20`).

## Si los usuarios ya existían

`CREATE USER IF NOT EXISTS` no cambia la contraseña de un usuario que ya existe. Para cambiarla:

```sql
ALTER USER 'brioche_invitado'@'localhost'   IDENTIFIED BY 'NuevaContraseña';
ALTER USER 'brioche_invitado'@'192.168.1.%' IDENTIFIED BY 'NuevaContraseña';
FLUSH PRIVILEGES;
```

---

# Instalar el programa en otra computadora

Hay una **PC principal** (tiene MySQL con la base de datos) y una o varias **PCs cliente** (solo corren el programa y se conectan a la principal). Todas deben estar **en la misma red** (mismo Wi-Fi o módem).

## 1. En la PC principal (una sola vez)

### 1.1 Saber su IP
En PowerShell ejecuta `ipconfig` y anota la **Dirección IPv4** del adaptador que usas (Wi-Fi o Ethernet), por ejemplo `192.168.1.20`.

### 1.2 Abrir el puerto de MySQL en el firewall
PowerShell **como administrador**:
```powershell
New-NetFirewallRule -DisplayName "MySQL 3306" -Direction Inbound -Protocol TCP -LocalPort 3306 -Action Allow
```
Si dice que ya existe, no pasa nada. Además, en *Configuración → Red e Internet*, el perfil de red debe estar en **Privada**.

### 1.3 Solo si la red NO es `192.168.1.x`
Los usuarios de MySQL están creados para `192.168.1.%`. Si tu IP empieza distinto (por ejemplo `192.168.0.x`), ejecuta como `root` la **parte 3) del script** de arriba cambiando `192.168.1.%` por tu red (`192.168.0.%`) y con las mismas contraseñas del `.env`.

### 1.4 Generar el programa
En NetBeans: clic derecho al proyecto → **Clean and Build**. Se crea:
```
dist\
   DulceBrioche.jar
   lib\
      itextpdf-5.5.13.3.jar
      mysql-connector-j-26.7.0.jar
```
> El `.jar` solo no funciona: siempre va junto con la carpeta `lib`.

## 2. Pasar el programa

1. Dentro de `dist`, selecciona `DulceBrioche.jar` y la carpeta `lib` → clic derecho → **Comprimir en archivo ZIP**.
2. Pásalo a la otra PC (USB, Drive, correo…).
3. **No metas el `.env` en el zip** si lo vas a subir o mandar por chat (tiene contraseñas). Se crea a mano en la otra PC.

## 3. En cada PC cliente

### 3.1 Instalar Java
En PowerShell: `java -version`. Si no existe o es menor a 21, instala **Eclipse Temurin JDK 21** (o más nuevo) desde **adoptium.net** (`.msi` Windows x64) con las opciones **Add to PATH** y **Set JAVA_HOME** activadas. Cierra y abre PowerShell de nuevo.

### 3.2 Descomprimir
En una ruta sin espacios ni acentos, por ejemplo:
```
C:\DulceBrioche\
   DulceBrioche.jar
   lib\
```

### 3.3 Crear el `.env`
Abre el **Bloc de notas**, pega lo siguiente y llénalo:
```
DB_HOST=192.168.1.20
DB_PORT=3306
DB_NAME=reposteria
DB_ADMIN_USER=brioche_admin
DB_ADMIN_PASSWORD=
DB_CLIENTE_USER=brioche_cliente
DB_CLIENTE_PASSWORD=
DB_INVITADO_USER=brioche_invitado
DB_INVITADO_PASSWORD=
```
- `DB_HOST` = la IP de la PC principal (paso 1.1).
- Las contraseñas = las mismas del `.env` de la PC principal (después del `=`, sin espacios ni comillas).
- `DB_PASSWORD` (la de root) **no va** en las PCs cliente.

**Archivo → Guardar como** en `C:\DulceBrioche`, tipo **Todos los archivos (\*.\*)**, nombre `.env`.

Comprueba con `dir C:\DulceBrioche -Force` que se llame `.env` y no `.env.txt`. Si salió `.txt`:
```powershell
Rename-Item C:\DulceBrioche\.env.txt .env
```

### 3.4 Probar la conexión con la PC principal
```powershell
Test-NetConnection 192.168.1.20 -Port 3306
```
Debe decir `TcpTestSucceeded : True`. Si dice `False`: revisa firewall, IP, que la principal esté prendida con MySQL corriendo y que estén en la misma red.

### 3.5 Ejecutar
```powershell
java -jar C:\DulceBrioche\DulceBrioche.jar
```

### 3.6 (Opcional) Abrir con doble clic
Guarda esto en el Bloc de notas como `C:\DulceBrioche\Iniciar DulceBrioche.bat` (tipo *Todos los archivos*):
```bat
@echo off
cd /d C:\DulceBrioche
java -jar DulceBrioche.jar
pause
```

## 4. Si cambia algo

| Cambió… | Qué hacer |
|---|---|
| La IP de la PC principal (puede cambiar al reiniciar el módem) | `ipconfig` en la principal y cambiar solo `DB_HOST` en el `.env` de cada cliente. Para evitarlo, reserva la IP en el módem (DHCP reservation). |
| La red (ya no es `192.168.1.x`) | Paso 1.3 en la principal y luego cambiar `DB_HOST` en los clientes. |
| Una contraseña de MySQL | `ALTER USER` (ver arriba) para `localhost` y para la red, y cambiarla en **todos** los `.env`. |
| El código del programa | Clean and Build y volver a pasar `DulceBrioche.jar` + `lib`. El `.env` de cada cliente se queda igual. |

## 5. Errores comunes

| Mensaje | Causa → solución |
|---|---|
| `Unable to access jarfile` | Ruta incorrecta → usa la ruta completa o `cd C:\DulceBrioche` antes. |
| `Driver JDBC no encontrado` | Falta la carpeta `lib` junto al jar → cópiala. |
| `UnsupportedClassVersionError` | Java viejo → instala Java 21 o más nuevo. |
| `Access denied for user '...'@'localhost'` | No encontró `DB_HOST` → el `.env` no está junto al jar o se guardó como `.env.txt`. |
| `Access denied for user '...'@'192.168.x.x'` | Contraseña del `.env` distinta a la de MySQL, o falta crear el usuario para esa red (1.3). |
| `Communications link failure` | No llega a la principal → firewall, IP o red (3.4). |
| El catálogo sale vacío | `DB_INVITADO_PASSWORD` incorrecta. |
