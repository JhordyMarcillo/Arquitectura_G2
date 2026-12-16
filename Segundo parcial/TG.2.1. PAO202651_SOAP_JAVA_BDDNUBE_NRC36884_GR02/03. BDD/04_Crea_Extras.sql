-- Tablas de las funciones del Mashup (comercios, codigos QR, pagos y agencias). Se puede ejecutar varias veces.
USE eurekabank;

CREATE TABLE IF NOT EXISTS Comercio (
    chr_comecodigo    CHAR(4)     NOT NULL PRIMARY KEY,
    vch_comenombre    VARCHAR(60) NOT NULL,
    vch_comecategoria VARCHAR(30),
    chr_cuencodigo    CHAR(8)     NOT NULL,
    vch_comeestado    VARCHAR(15) NOT NULL DEFAULT 'ACTIVO',
    CONSTRAINT FK_Comercio_Cuenta FOREIGN KEY (chr_cuencodigo) REFERENCES Cuenta (chr_cuencodigo)
);

CREATE TABLE IF NOT EXISTS CodigoQR (
    int_qrcodigo        INT AUTO_INCREMENT PRIMARY KEY,
    chr_qrtoken         CHAR(36)    NOT NULL UNIQUE,
    chr_comecodigo      CHAR(4)     NOT NULL,
    vch_qrestado        VARCHAR(15) NOT NULL DEFAULT 'ACTIVO',
    dtt_qrfechacreacion DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT FK_CodigoQR_Comercio FOREIGN KEY (chr_comecodigo) REFERENCES Comercio (chr_comecodigo)
);

CREATE TABLE IF NOT EXISTS PagoQR (
    int_pagocodigo     INT AUTO_INCREMENT PRIMARY KEY,
    vch_pagoreferencia VARCHAR(30)   NOT NULL UNIQUE,
    int_qrcodigo       INT           NOT NULL,
    chr_cuenorigen     CHAR(8)       NOT NULL,
    chr_cuendestino    CHAR(8)       NOT NULL,
    dec_pagoimporte    DECIMAL(12,2) NOT NULL,
    chr_emplcodigo     CHAR(4)       NOT NULL,
    dtt_pagofecha      DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    vch_pagoestado     VARCHAR(15)   NOT NULL DEFAULT 'APROBADO',
    vch_pagoclaveidem  VARCHAR(60)   NOT NULL UNIQUE,
    CONSTRAINT CK_PagoQR_Importe CHECK (dec_pagoimporte > 0),
    CONSTRAINT FK_PagoQR_CodigoQR FOREIGN KEY (int_qrcodigo) REFERENCES CodigoQR (int_qrcodigo),
    CONSTRAINT FK_PagoQR_Origen FOREIGN KEY (chr_cuenorigen) REFERENCES Cuenta (chr_cuencodigo),
    CONSTRAINT FK_PagoQR_Destino FOREIGN KEY (chr_cuendestino) REFERENCES Cuenta (chr_cuencodigo),
    CONSTRAINT FK_PagoQR_Empleado FOREIGN KEY (chr_emplcodigo) REFERENCES Empleado (chr_emplcodigo)
);

CREATE TABLE IF NOT EXISTS Agencia (
    chr_agencodigo    CHAR(6)       NOT NULL PRIMARY KEY,
    vch_agennombre    VARCHAR(60)   NOT NULL,
    vch_agendireccion VARCHAR(100)  NOT NULL,
    vch_agenciudad    VARCHAR(40)   NOT NULL,
    vch_agenprovincia VARCHAR(40)   NOT NULL,
    vch_agentelefono  VARCHAR(20),
    vch_agencorreo    VARCHAR(60),
    dec_agenlatitud   DECIMAL(10,7) NOT NULL,
    dec_agenlongitud  DECIMAL(10,7) NOT NULL,
    vch_agenhorario   VARCHAR(60),
    vch_agenservicios VARCHAR(120),
    vch_agenestado    VARCHAR(15)   NOT NULL DEFAULT 'ACTIVA'
);

-- Detalle de movimientos: resultado de los cambios de divisas (el saldo no cambia)
CREATE TABLE IF NOT EXISTS MovimientoDetalle (
    chr_cuencodigo  CHAR(8)      NOT NULL,
    int_movinumero  INTEGER      NOT NULL,
    vch_detalle     VARCHAR(100) NOT NULL,
    PRIMARY KEY (chr_cuencodigo, int_movinumero)
);
INSERT IGNORE INTO TipoMovimiento VALUES ('013', 'Cambio de divisas', 'INGRESO', 'ACTIVO');
