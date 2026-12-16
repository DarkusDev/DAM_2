-- 1. Tablas sin claves foraneas
CREATE TABLE Empleado (
  DNI        VARCHAR(9) PRIMARY KEY,
  Nombre     VARCHAR(100) NOT NULL,
  Edad       INT,
  Genero     VARCHAR(20),
  Direccion  VARCHAR(150),
  Telefono   VARCHAR(15)
);

CREATE TABLE Especie (
  ID         INT PRIMARY KEY,
  Nombre     VARCHAR(100) NOT NULL,
  Tipo_Agua  VARCHAR(20)          -- dulce / salada
);

CREATE TABLE Cliente (
  DNI        VARCHAR(9) PRIMARY KEY,
  Nombre     VARCHAR(100) NOT NULL,
  Telefono   VARCHAR(15),
  Direccion  VARCHAR(150)
);

CREATE TABLE Proveedor (
  ID         INT PRIMARY KEY,
  Nombre     VARCHAR(100) NOT NULL,
  Telefono   VARCHAR(15),
  Direccion  VARCHAR(150)
);

-- 2. Pez (Relación 1:N)
CREATE TABLE Pez (
  ID          INT PRIMARY KEY,
  Nombre      VARCHAR(100),
  Edad        INT,
  Comida      VARCHAR(100),
  ID_Especie  INT NOT NULL,
  FOREIGN KEY (ID_Especie) REFERENCES Especie(ID)
);

-- 3. Tablas de las relaciones N:M
CREATE TABLE Empleado_Vende_Pez (
  DNI_Emp  VARCHAR(9),
  ID_Pez   INT,
  PRIMARY KEY (DNI_Emp, ID_Pez),
  FOREIGN KEY (DNI_Emp) REFERENCES Empleado(DNI),
  FOREIGN KEY (ID_Pez)  REFERENCES Pez(ID)
);

CREATE TABLE Cliente_Compra_Pez (
  DNI_Cliente  VARCHAR(9),
  ID_Pez       INT,
  PRIMARY KEY (DNI_Cliente, ID_Pez),
  FOREIGN KEY (DNI_Cliente) REFERENCES Cliente(DNI),
  FOREIGN KEY (ID_Pez)      REFERENCES Pez(ID)
);

CREATE TABLE Proveedor_Provee_Pez (
  ID_Prov  INT,
  ID_Pez   INT,
  PRIMARY KEY (ID_Prov, ID_Pez),
  FOREIGN KEY (ID_Prov) REFERENCES Proveedor(ID),
  FOREIGN KEY (ID_Pez)  REFERENCES Pez(ID)
);