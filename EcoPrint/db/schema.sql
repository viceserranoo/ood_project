CREATE DATABASE IF NOT EXISTS ecoprint_db;

USE ecoprint_db;


CREATE TABLE CLIENTE (
                         ID INT AUTO_INCREMENT PRIMARY KEY,
                         CODIGO VARCHAR(10) NOT NULL UNIQUE,
                         NOMBRE VARCHAR(50) NOT NULL,
                         RUT VARCHAR(12) NOT NULL UNIQUE,
                         EMAIL VARCHAR(70) NOT NULL
);

CREATE TABLE ORDEN_IMPRESION (
                                 ID INT AUTO_INCREMENT PRIMARY KEY,
                                 CODIGO VARCHAR(10) NOT NULL UNIQUE,
                                 CLIENTE_ID INT NOT NULL,
                                 DESCRIPCION VARCHAR(100) NOT NULL,
                                 CANTIDAD_COPIAS INT NOT NULL,
                                 ESTADO VARCHAR(20) NOT NULL DEFAULT 'Pendiente',
                                 TIPO_ORDEN VARCHAR(20) NOT NULL,
                                 VALOR_TOTAL DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
                                 FECHA_CREACION DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,

                                 FOREIGN KEY (CLIENTE_ID) REFERENCES CLIENTE(ID) ON DELETE CASCADE,
                                 CONSTRAINT CHK_CANTIDAD_COPIAS CHECK(CANTIDAD_COPIAS BETWEEN 1 AND 100),
                                 CONSTRAINT CHK_ESTADO CHECK(ESTADO IN('Pendiente', 'En proceso', 'Finalizada')),
                                 CONSTRAINT CHK_TIPO_ORDEN CHECK(TIPO_ORDEN IN('Documento', 'Afiche'))
);

CREATE TABLE DOCUMENTO (
                           ORDEN_ID INT PRIMARY KEY,
                           NUM_PAGINAS INT NOT NULL,
                           MODALIDAD VARCHAR(20) NOT NULL,

                           FOREIGN KEY (ORDEN_ID) REFERENCES ORDEN_IMPRESION(ID) ON DELETE CASCADE,
                           CONSTRAINT CHK_NUM_PAGINAS CHECK (NUM_PAGINAS BETWEEN 1 AND 500),
                           CONSTRAINT CHK_MODALIDAD CHECK (MODALIDAD IN('Blanco y negro', 'Color'))
);

CREATE TABLE AFICHE (
                        ORDEN_ID INT PRIMARY KEY,
                        TAMANO VARCHAR(5) NOT NULL,
                        ACABADO VARCHAR(10) NOT NULL,

                        FOREIGN KEY (ORDEN_ID) REFERENCES ORDEN_IMPRESION(ID) ON DELETE CASCADE,
                        CONSTRAINT CHK_TAMANO CHECK(TAMANO IN('A3', 'A2')),
                        CONSTRAINT CHK_ACABADO CHECK(ACABADO IN('Mate', 'Brillante'))
);