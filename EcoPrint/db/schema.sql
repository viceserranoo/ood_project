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

INSERT INTO CLIENTE (ID, CODIGO, NOMBRE, RUT, EMAIL) VALUES
    (1, 'CLI-0001', 'Camila Rojas', '19.452.810-3', 'camila.rojas@duocuc.cl'),
    (2, 'CLI-0002', 'Matías Fernández', '18.763.921-K', 'm.fernandez@estudioverde.cl'),
    (3, 'CLI-0003', 'Javiera Soto', '20.114.509-8', 'jsoto@editorialsur.cl');
INSERT INTO ORDEN_IMPRESION (ID, CODIGO, CLIENTE_ID, DESCRIPCION, CANTIDAD_COPIAS, ESTADO, TIPO_ORDEN, VALOR_TOTAL) VALUES
    (1, 'IMP-0001', 1, 'Informe técnico de proyecto', 2, 'Pendiente', 'Documento', 3000.00),
    (2, 'IMP-0002', 2, 'Afiche promocional feria sustentable', 3, 'En proceso', 'Afiche', 12000.00),
    (3, 'IMP-0003', 3, 'Manual de identidad corporativa', 4, 'Finalizada', 'Documento', 9000.00);
INSERT INTO DOCUMENTO (ORDEN_ID, NUM_PAGINAS, MODALIDAD) VALUES
    (1, 10, 'Color'),
    (3, 45, 'Blanco y negro');
INSERT INTO AFICHE (ORDEN_ID, TAMANO, ACABADO) VALUES
    (2, 'A2', 'Brillante'),
    (4, 'A3', 'Mate');