/*
  EurekaBank REST .NET en la nube: tablas de las funciones del Mashup
  (pagos con codigo QR a comercios y agencias para el mapa).
  Es idempotente: se puede ejecutar varias veces. La conversion de monedas
  no necesita tablas: consulta la API Frankfurter.
*/
USE EUREKABANK;
GO

-- Tipos de movimiento para los pagos con QR
IF NOT EXISTS (SELECT 1 FROM TipoMovimiento WHERE chr_tipocodigo = '011')
    INSERT INTO TipoMovimiento VALUES ('011', 'Pago QR - Entrada', 'INGRESO', 'ACTIVO');
IF NOT EXISTS (SELECT 1 FROM TipoMovimiento WHERE chr_tipocodigo = '012')
    INSERT INTO TipoMovimiento VALUES ('012', 'Pago QR - Salida', 'SALIDA', 'ACTIVO');
GO

-- Comercios que reciben pagos QR (cada uno cobra en una cuenta del banco)
IF OBJECT_ID('Comercio') IS NULL
CREATE TABLE Comercio (
    chr_comecodigo     CHAR(4)      NOT NULL,
    vch_comenombre     VARCHAR(60)  NOT NULL,
    vch_comecategoria  VARCHAR(30)  NULL,
    chr_cuencodigo     CHAR(8)      NOT NULL,
    vch_comeestado     VARCHAR(15)  NOT NULL DEFAULT 'ACTIVO',
    CONSTRAINT PK_Comercio PRIMARY KEY (chr_comecodigo),
    CONSTRAINT FK_Comercio_Cuenta FOREIGN KEY (chr_cuencodigo) REFERENCES Cuenta (chr_cuencodigo)
);
GO

-- Codigo QR de cada comercio (el token viaja dentro del QR)
IF OBJECT_ID('CodigoQR') IS NULL
CREATE TABLE CodigoQR (
    int_qrcodigo       INT IDENTITY(1,1) NOT NULL,
    chr_qrtoken        CHAR(36)     NOT NULL,
    chr_comecodigo     CHAR(4)      NOT NULL,
    vch_qrestado       VARCHAR(15)  NOT NULL DEFAULT 'ACTIVO',
    dtt_qrfechacreacion DATETIME2   NOT NULL DEFAULT SYSDATETIME(),
    CONSTRAINT PK_CodigoQR PRIMARY KEY (int_qrcodigo),
    CONSTRAINT UQ_CodigoQR_Token UNIQUE (chr_qrtoken),
    CONSTRAINT FK_CodigoQR_Comercio FOREIGN KEY (chr_comecodigo) REFERENCES Comercio (chr_comecodigo)
);
GO

-- Pagos realizados con QR (la clave de idempotencia evita cobrar dos veces)
IF OBJECT_ID('PagoQR') IS NULL
CREATE TABLE PagoQR (
    int_pagocodigo     INT IDENTITY(1,1) NOT NULL,
    vch_pagoreferencia VARCHAR(30)  NOT NULL,
    int_qrcodigo       INT          NOT NULL,
    chr_cuenorigen     CHAR(8)      NOT NULL,
    chr_cuendestino    CHAR(8)      NOT NULL,
    dec_pagoimporte    DECIMAL(12,2) NOT NULL,
    chr_emplcodigo     CHAR(4)      NOT NULL,
    dtt_pagofecha      DATETIME2    NOT NULL DEFAULT SYSDATETIME(),
    vch_pagoestado     VARCHAR(15)  NOT NULL DEFAULT 'APROBADO',
    vch_pagoclaveidem  VARCHAR(60)  NOT NULL,
    CONSTRAINT PK_PagoQR PRIMARY KEY (int_pagocodigo),
    CONSTRAINT UQ_PagoQR_Referencia UNIQUE (vch_pagoreferencia),
    CONSTRAINT UQ_PagoQR_ClaveIdem UNIQUE (vch_pagoclaveidem),
    CONSTRAINT CK_PagoQR_Importe CHECK (dec_pagoimporte > 0),
    CONSTRAINT FK_PagoQR_CodigoQR FOREIGN KEY (int_qrcodigo) REFERENCES CodigoQR (int_qrcodigo),
    CONSTRAINT FK_PagoQR_Origen FOREIGN KEY (chr_cuenorigen) REFERENCES Cuenta (chr_cuencodigo),
    CONSTRAINT FK_PagoQR_Destino FOREIGN KEY (chr_cuendestino) REFERENCES Cuenta (chr_cuencodigo),
    CONSTRAINT FK_PagoQR_Empleado FOREIGN KEY (chr_emplcodigo) REFERENCES Empleado (chr_emplcodigo)
);
GO

-- Agencias que se muestran en el mapa
IF OBJECT_ID('Agencia') IS NULL
CREATE TABLE Agencia (
    chr_agencodigo     CHAR(6)       NOT NULL,
    vch_agennombre     VARCHAR(60)   NOT NULL,
    vch_agendireccion  VARCHAR(100)  NOT NULL,
    vch_agenciudad     VARCHAR(40)   NOT NULL,
    vch_agenprovincia  VARCHAR(40)   NOT NULL,
    vch_agentelefono   VARCHAR(20)   NULL,
    vch_agencorreo     VARCHAR(60)   NULL,
    dec_agenlatitud    DECIMAL(10,7) NOT NULL,
    dec_agenlongitud   DECIMAL(10,7) NOT NULL,
    vch_agenhorario    VARCHAR(60)   NULL,
    vch_agenservicios  VARCHAR(120)  NULL,
    vch_agenestado     VARCHAR(15)   NOT NULL DEFAULT 'ACTIVA',
    CONSTRAINT PK_Agencia PRIMARY KEY (chr_agencodigo),
    CONSTRAINT CK_Agencia_Latitud CHECK (dec_agenlatitud BETWEEN -90 AND 90),
    CONSTRAINT CK_Agencia_Longitud CHECK (dec_agenlongitud BETWEEN -180 AND 180)
);
GO

-- Detalle de movimientos: resultado de los cambios de divisas (el saldo no cambia)
IF OBJECT_ID('MovimientoDetalle') IS NULL
CREATE TABLE MovimientoDetalle (
    chr_cuencodigo  CHAR(8)      NOT NULL,
    int_movinumero  INTEGER      NOT NULL,
    vch_detalle     VARCHAR(100) NOT NULL,
    CONSTRAINT PK_MovimientoDetalle PRIMARY KEY (chr_cuencodigo, int_movinumero)
);
GO
IF NOT EXISTS (SELECT 1 FROM TipoMovimiento WHERE chr_tipocodigo = '013')
    INSERT INTO TipoMovimiento VALUES ('013', 'Cambio de divisas', 'INGRESO', 'ACTIVO');
GO
