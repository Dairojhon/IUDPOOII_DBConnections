/* =====================================================================
   ProductosDB  -  SQL Server
   Estructura de la base de datos equivalente al modelo de clases:

       Producto (abstracta)  ->  tabla Producto   (columnas comunes)
       Bebida   extends      ->  tabla Bebida     (mililitros)
       Comida   extends      ->  tabla Comida     (vegetariana)

   Cada subclase tiene su propia tabla cuya llave primaria es, a la vez,
   llave foránea hacia Producto (herencia por tablas).

   ADVERTENCIA: el script elimina y vuelve a crear las tablas. No lo
   ejecute de nuevo si ya tiene productos que quiere conservar.
   Para ejecutarlo: abrir en SQL Server Management Studio (SSMS) con un
   login que pueda crear bases de datos y logins, y ejecutar todo (F5).
   ===================================================================== */

IF DB_ID('ProductosDB') IS NULL
    CREATE DATABASE ProductosDB;
GO

USE ProductosDB;
GO

IF OBJECT_ID('dbo.Comida',   'U') IS NOT NULL DROP TABLE dbo.Comida;
IF OBJECT_ID('dbo.Bebida',   'U') IS NOT NULL DROP TABLE dbo.Bebida;
IF OBJECT_ID('dbo.Producto', 'U') IS NOT NULL DROP TABLE dbo.Producto;
GO

/* ---------------------------------------------------------------------
   Tabla base: atributos de la clase Producto (nombre y precio)
   Tipo indica a qué subclase pertenece la fila (BEBIDA o COMIDA).
   --------------------------------------------------------------------- */
CREATE TABLE dbo.Producto (
    IdProducto  INT            IDENTITY(1,1) NOT NULL,
    Nombre      NVARCHAR(100)  NOT NULL,
    Precio      DECIMAL(10,2)  NOT NULL,
    Tipo        VARCHAR(10)    NOT NULL,
    CONSTRAINT PK_Producto        PRIMARY KEY (IdProducto),
    CONSTRAINT CK_Producto_Precio CHECK (Precio >= 0),
    CONSTRAINT CK_Producto_Tipo   CHECK (Tipo IN ('BEBIDA', 'COMIDA'))
);
GO

/* Subclase Bebida: atributo mililitros */
CREATE TABLE dbo.Bebida (
    IdProducto  INT NOT NULL,
    Mililitros  INT NOT NULL,
    CONSTRAINT PK_Bebida          PRIMARY KEY (IdProducto),
    CONSTRAINT FK_Bebida_Producto FOREIGN KEY (IdProducto)
        REFERENCES dbo.Producto (IdProducto) ON DELETE CASCADE,
    CONSTRAINT CK_Bebida_Ml       CHECK (Mililitros > 0)
);
GO

/* Subclase Comida: atributo vegetariana */
CREATE TABLE dbo.Comida (
    IdProducto     INT NOT NULL,
    EsVegetariana  BIT NOT NULL CONSTRAINT DF_Comida_Veg DEFAULT 0,
    CONSTRAINT PK_Comida          PRIMARY KEY (IdProducto),
    CONSTRAINT FK_Comida_Producto FOREIGN KEY (IdProducto)
        REFERENCES dbo.Producto (IdProducto) ON DELETE CASCADE
);
GO

/* ---------------------------------------------------------------------
   Datos de ejemplo (los precios son los que la aplicación leerá)
   --------------------------------------------------------------------- */
INSERT INTO dbo.Producto (Nombre, Precio, Tipo) VALUES
    (N'Café americano',    2.50, 'BEBIDA'),
    (N'Jugo de naranja',   3.20, 'BEBIDA'),
    (N'Gaseosa',           2.00, 'BEBIDA'),
    (N'Agua',              1.50, 'BEBIDA'),
    (N'Sándwich de pollo', 5.50, 'COMIDA'),
    (N'Ensalada César',    6.00, 'COMIDA'),
    (N'Empanada',          2.80, 'COMIDA'),
    (N'Pizza vegetariana', 4.50, 'COMIDA');
GO

INSERT INTO dbo.Bebida (IdProducto, Mililitros)
SELECT IdProducto, 350 FROM dbo.Producto WHERE Nombre = N'Café americano';
INSERT INTO dbo.Bebida (IdProducto, Mililitros)
SELECT IdProducto, 400 FROM dbo.Producto WHERE Nombre = N'Jugo de naranja';
INSERT INTO dbo.Bebida (IdProducto, Mililitros)
SELECT IdProducto, 500 FROM dbo.Producto WHERE Nombre = N'Gaseosa';
INSERT INTO dbo.Bebida (IdProducto, Mililitros)
SELECT IdProducto, 600 FROM dbo.Producto WHERE Nombre = N'Agua';

INSERT INTO dbo.Comida (IdProducto, EsVegetariana)
SELECT IdProducto, 0 FROM dbo.Producto WHERE Nombre = N'Sándwich de pollo';
INSERT INTO dbo.Comida (IdProducto, EsVegetariana)
SELECT IdProducto, 1 FROM dbo.Producto WHERE Nombre = N'Ensalada César';
INSERT INTO dbo.Comida (IdProducto, EsVegetariana)
SELECT IdProducto, 0 FROM dbo.Producto WHERE Nombre = N'Empanada';
INSERT INTO dbo.Comida (IdProducto, EsVegetariana)
SELECT IdProducto, 1 FROM dbo.Producto WHERE Nombre = N'Pizza vegetariana';
GO

/* ---------------------------------------------------------------------
   Login y usuario de la aplicación: solo pueden leer y modificar datos
   de ProductosDB (no pueden borrar tablas ni crear otras bases).
   CAMBIE la contraseña de ejemplo y no la suba a un repositorio público.
   (Si su login no tiene permiso para crear logins, puede omitir esta
   sección y usar directamente su login actual en la aplicación.)
   --------------------------------------------------------------------- */
USE master;
GO
IF NOT EXISTS (SELECT 1 FROM sys.server_principals WHERE name = 'ea4_app')
    CREATE LOGIN ea4_app WITH PASSWORD = 'Ea4_Productos_2026!';
GO

USE ProductosDB;
GO
IF NOT EXISTS (SELECT 1 FROM sys.database_principals WHERE name = 'ea4_app')
    CREATE USER ea4_app FOR LOGIN ea4_app;
GO
GRANT SELECT, INSERT, UPDATE, DELETE ON SCHEMA::dbo TO ea4_app;
GO

/* ---------------------------------------------------------------------
   Verificación: así ve la aplicación los productos
   --------------------------------------------------------------------- */
SELECT p.IdProducto, p.Tipo, p.Nombre, p.Precio, b.Mililitros, c.EsVegetariana
FROM dbo.Producto p
LEFT JOIN dbo.Bebida b ON b.IdProducto = p.IdProducto
LEFT JOIN dbo.Comida c ON c.IdProducto = p.IdProducto
ORDER BY p.Tipo, p.Nombre;
GO
