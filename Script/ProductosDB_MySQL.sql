/* =====================================================================
   ProductosDB  -  MySQL
   Estructura de la base de datos equivalente al modelo de clases:

       Producto (abstracta)  ->  tabla Producto   (columnas comunes)
       Bebida   extends      ->  tabla Bebida     (mililitros)
       Comida   extends      ->  tabla Comida     (vegetariana)

   Cada subclase tiene su propia tabla cuya llave primaria es, a la vez,
   llave foránea hacia Producto (herencia por tablas).

   ADVERTENCIA: el script elimina y vuelve a crear las tablas. No lo
   ejecute de nuevo si ya tiene productos que quiere conservar.
   Para ejecutarlo: mysql -u root -p < ProductosDB_MySQL.sql
   (o abrirlo en MySQL Workbench y ejecutarlo completo).
   ===================================================================== */

CREATE DATABASE IF NOT EXISTS ProductosDB
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE ProductosDB;

DROP TABLE IF EXISTS Comida;
DROP TABLE IF EXISTS Bebida;
DROP TABLE IF EXISTS Producto;

/* ---------------------------------------------------------------------
   Tabla base: atributos de la clase Producto (nombre y precio)
   Tipo indica a qué subclase pertenece la fila (BEBIDA o COMIDA).
   --------------------------------------------------------------------- */
CREATE TABLE Producto (
    IdProducto  INT           NOT NULL AUTO_INCREMENT,
    Nombre      VARCHAR(100)  NOT NULL,
    Precio      DECIMAL(10,2) NOT NULL,
    Tipo        VARCHAR(10)   NOT NULL,
    CONSTRAINT PK_Producto        PRIMARY KEY (IdProducto),
    CONSTRAINT CK_Producto_Precio CHECK (Precio >= 0),
    CONSTRAINT CK_Producto_Tipo   CHECK (Tipo IN ('BEBIDA', 'COMIDA'))
) ENGINE = InnoDB;

/* Subclase Bebida: atributo mililitros */
CREATE TABLE Bebida (
    IdProducto  INT NOT NULL,
    Mililitros  INT NOT NULL,
    CONSTRAINT PK_Bebida          PRIMARY KEY (IdProducto),
    CONSTRAINT FK_Bebida_Producto FOREIGN KEY (IdProducto)
        REFERENCES Producto (IdProducto) ON DELETE CASCADE,
    CONSTRAINT CK_Bebida_Ml       CHECK (Mililitros > 0)
) ENGINE = InnoDB;

/* Subclase Comida: atributo vegetariana */
CREATE TABLE Comida (
    IdProducto     INT     NOT NULL,
    EsVegetariana  BOOLEAN NOT NULL DEFAULT FALSE,
    CONSTRAINT PK_Comida          PRIMARY KEY (IdProducto),
    CONSTRAINT FK_Comida_Producto FOREIGN KEY (IdProducto)
        REFERENCES Producto (IdProducto) ON DELETE CASCADE
) ENGINE = InnoDB;

/* ---------------------------------------------------------------------
   Datos de ejemplo (los precios son los que la aplicación leerá)
   --------------------------------------------------------------------- */
INSERT INTO Producto (Nombre, Precio, Tipo) VALUES
    ('Café americano',   2.50, 'BEBIDA'),
    ('Jugo de naranja',  3.20, 'BEBIDA'),
    ('Gaseosa',          2.00, 'BEBIDA'),
    ('Agua',             1.50, 'BEBIDA'),
    ('Sándwich de pollo',5.50, 'COMIDA'),
    ('Ensalada César',   6.00, 'COMIDA'),
    ('Empanada',         2.80, 'COMIDA'),
    ('Pizza vegetariana',4.50, 'COMIDA');

INSERT INTO Bebida (IdProducto, Mililitros)
SELECT IdProducto, 350 FROM Producto WHERE Nombre = 'Café americano';
INSERT INTO Bebida (IdProducto, Mililitros)
SELECT IdProducto, 400 FROM Producto WHERE Nombre = 'Jugo de naranja';
INSERT INTO Bebida (IdProducto, Mililitros)
SELECT IdProducto, 500 FROM Producto WHERE Nombre = 'Gaseosa';
INSERT INTO Bebida (IdProducto, Mililitros)
SELECT IdProducto, 600 FROM Producto WHERE Nombre = 'Agua';

INSERT INTO Comida (IdProducto, EsVegetariana)
SELECT IdProducto, FALSE FROM Producto WHERE Nombre = 'Sándwich de pollo';
INSERT INTO Comida (IdProducto, EsVegetariana)
SELECT IdProducto, TRUE  FROM Producto WHERE Nombre = 'Ensalada César';
INSERT INTO Comida (IdProducto, EsVegetariana)
SELECT IdProducto, FALSE FROM Producto WHERE Nombre = 'Empanada';
INSERT INTO Comida (IdProducto, EsVegetariana)
SELECT IdProducto, TRUE  FROM Producto WHERE Nombre = 'Pizza vegetariana';

/* ---------------------------------------------------------------------
   Usuario de la aplicación: solo puede leer y modificar datos de
   ProductosDB (no puede borrar tablas ni crear otras bases).
   CAMBIE la contraseña de ejemplo y no la suba a un repositorio público.
   --------------------------------------------------------------------- */
CREATE USER IF NOT EXISTS 'ea4_app'@'localhost' IDENTIFIED BY 'Ea4_Productos_2026!';
GRANT SELECT, INSERT, UPDATE, DELETE ON ProductosDB.* TO 'ea4_app'@'localhost';

/* ---------------------------------------------------------------------
   Verificación: así ve la aplicación los productos
   --------------------------------------------------------------------- */
SELECT p.IdProducto, p.Tipo, p.Nombre, p.Precio, b.Mililitros, c.EsVegetariana
FROM Producto p
LEFT JOIN Bebida b ON b.IdProducto = p.IdProducto
LEFT JOIN Comida c ON c.IdProducto = p.IdProducto
ORDER BY p.Tipo, p.Nombre;
