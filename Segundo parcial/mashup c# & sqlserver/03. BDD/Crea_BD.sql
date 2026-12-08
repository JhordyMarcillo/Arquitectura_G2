IF OBJECT_ID(N'[__EFMigrationsHistory]') IS NULL
BEGIN
    CREATE TABLE [__EFMigrationsHistory] (
        [MigrationId] nvarchar(150) NOT NULL,
        [ProductVersion] nvarchar(32) NOT NULL,
        CONSTRAINT [PK___EFMigrationsHistory] PRIMARY KEY ([MigrationId])
    );
END;
GO

BEGIN TRANSACTION;
IF NOT EXISTS (
    SELECT * FROM [__EFMigrationsHistory]
    WHERE [MigrationId] = N'20261208022057_Inicial'
)
BEGIN
    CREATE TABLE [agencias] (
        [IdAgencia] int NOT NULL IDENTITY,
        [Codigo] nvarchar(10) NOT NULL,
        [Nombre] nvarchar(max) NOT NULL,
        [Direccion] nvarchar(max) NOT NULL,
        [Ciudad] nvarchar(max) NOT NULL,
        [Provincia] nvarchar(max) NOT NULL,
        [Telefono] nvarchar(max) NOT NULL,
        [Correo] nvarchar(max) NOT NULL,
        [Latitud] float NOT NULL,
        [Longitud] float NOT NULL,
        [Horario] nvarchar(max) NOT NULL,
        [Servicios] nvarchar(max) NOT NULL,
        [Activa] bit NOT NULL,
        CONSTRAINT [PK_agencias] PRIMARY KEY ([IdAgencia])
    );
END;

IF NOT EXISTS (
    SELECT * FROM [__EFMigrationsHistory]
    WHERE [MigrationId] = N'20261208022057_Inicial'
)
BEGIN
    CREATE TABLE [clientes] (
        [IdCliente] bigint NOT NULL IDENTITY,
        [FechaRegistro] datetime2 NOT NULL DEFAULT (SYSDATETIME()),
        [Identificacion] nvarchar(20) NOT NULL,
        [Nombre] nvarchar(80) NOT NULL,
        [Apellido] nvarchar(80) NOT NULL,
        [Correo] nvarchar(120) NOT NULL,
        [Telefono] nvarchar(20) NULL,
        CONSTRAINT [PK_clientes] PRIMARY KEY ([IdCliente])
    );
END;

IF NOT EXISTS (
    SELECT * FROM [__EFMigrationsHistory]
    WHERE [MigrationId] = N'20261208022057_Inicial'
)
BEGIN
    CREATE TABLE [cuentas] (
        [IdCuenta] bigint NOT NULL IDENTITY,
        [IdCliente] bigint NOT NULL,
        [NumeroCuenta] nvarchar(30) NOT NULL,
        [Tipo] nvarchar(30) NOT NULL,
        [Saldo] decimal(15,2) NOT NULL,
        [Moneda] nvarchar(3) NOT NULL,
        [Estado] nvarchar(20) NOT NULL,
        CONSTRAINT [PK_cuentas] PRIMARY KEY ([IdCuenta]),
        CONSTRAINT [ck_cuentas_saldo] CHECK ([Saldo] >= 0),
        CONSTRAINT [FK_cuentas_clientes_IdCliente] FOREIGN KEY ([IdCliente]) REFERENCES [clientes] ([IdCliente]) ON DELETE NO ACTION
    );
END;

IF NOT EXISTS (
    SELECT * FROM [__EFMigrationsHistory]
    WHERE [MigrationId] = N'20261208022057_Inicial'
)
BEGIN
    CREATE TABLE [usuarios] (
        [IdUsuario] bigint NOT NULL IDENTITY,
        [IdCliente] bigint NOT NULL,
        [Username] nvarchar(50) NOT NULL,
        [PasswordHash] nvarchar(255) NOT NULL,
        [Rol] nvarchar(20) NOT NULL,
        [Activo] bit NOT NULL,
        CONSTRAINT [PK_usuarios] PRIMARY KEY ([IdUsuario]),
        CONSTRAINT [FK_usuarios_clientes_IdCliente] FOREIGN KEY ([IdCliente]) REFERENCES [clientes] ([IdCliente]) ON DELETE CASCADE
    );
END;

IF NOT EXISTS (
    SELECT * FROM [__EFMigrationsHistory]
    WHERE [MigrationId] = N'20261208022057_Inicial'
)
BEGIN
    CREATE TABLE [establecimientos] (
        [IdEstablecimiento] int NOT NULL IDENTITY,
        [NombreComercial] nvarchar(150) NOT NULL,
        [IdentificacionTributaria] nvarchar(13) NOT NULL,
        [Direccion] nvarchar(200) NOT NULL,
        [Correo] nvarchar(100) NOT NULL,
        [Activo] bit NOT NULL,
        [IdCuentaReceptora] bigint NOT NULL,
        CONSTRAINT [PK_establecimientos] PRIMARY KEY ([IdEstablecimiento]),
        CONSTRAINT [FK_establecimientos_cuentas_IdCuentaReceptora] FOREIGN KEY ([IdCuentaReceptora]) REFERENCES [cuentas] ([IdCuenta]) ON DELETE NO ACTION
    );
END;

IF NOT EXISTS (
    SELECT * FROM [__EFMigrationsHistory]
    WHERE [MigrationId] = N'20261208022057_Inicial'
)
BEGIN
    CREATE TABLE [movimientos] (
        [IdMovimiento] bigint NOT NULL IDENTITY,
        [IdCuenta] bigint NOT NULL,
        [Tipo] nvarchar(20) NOT NULL,
        [Valor] decimal(15,2) NOT NULL,
        [Fecha] datetime2 NOT NULL,
        [Descripcion] nvarchar(255) NULL,
        [SaldoResultante] decimal(15,2) NOT NULL,
        CONSTRAINT [PK_movimientos] PRIMARY KEY ([IdMovimiento]),
        CONSTRAINT [FK_movimientos_cuentas_IdCuenta] FOREIGN KEY ([IdCuenta]) REFERENCES [cuentas] ([IdCuenta]) ON DELETE NO ACTION
    );
END;

IF NOT EXISTS (
    SELECT * FROM [__EFMigrationsHistory]
    WHERE [MigrationId] = N'20261208022057_Inicial'
)
BEGIN
    CREATE TABLE [solicitudes_pago_qr] (
        [IdSolicitud] int NOT NULL IDENTITY,
        [Token] nvarchar(64) NOT NULL,
        [IdEstablecimiento] int NOT NULL,
        [Importe] decimal(15,2) NOT NULL,
        [Moneda] nvarchar(3) NOT NULL,
        [FechaCreacionUtc] datetime2 NOT NULL,
        [FechaExpiracionUtc] datetime2 NOT NULL,
        [Pagada] bit NOT NULL,
        CONSTRAINT [PK_solicitudes_pago_qr] PRIMARY KEY ([IdSolicitud]),
        CONSTRAINT [FK_solicitudes_pago_qr_establecimientos_IdEstablecimiento] FOREIGN KEY ([IdEstablecimiento]) REFERENCES [establecimientos] ([IdEstablecimiento]) ON DELETE NO ACTION
    );
END;

IF NOT EXISTS (
    SELECT * FROM [__EFMigrationsHistory]
    WHERE [MigrationId] = N'20261208022057_Inicial'
)
BEGIN
    CREATE TABLE [pagos_qr] (
        [IdPago] int NOT NULL IDENTITY,
        [Referencia] uniqueidentifier NOT NULL,
        [IdSolicitud] int NOT NULL,
        [IdCuentaOrigen] bigint NOT NULL,
        [IdCuentaDestino] bigint NOT NULL,
        [Importe] decimal(15,2) NOT NULL,
        [FechaPagoUtc] datetime2 NOT NULL,
        [Estado] nvarchar(20) NOT NULL,
        [IdempotencyKey] nvarchar(100) NOT NULL,
        CONSTRAINT [PK_pagos_qr] PRIMARY KEY ([IdPago]),
        CONSTRAINT [FK_pagos_qr_cuentas_IdCuentaOrigen] FOREIGN KEY ([IdCuentaOrigen]) REFERENCES [cuentas] ([IdCuenta]) ON DELETE NO ACTION,
        CONSTRAINT [FK_pagos_qr_solicitudes_pago_qr_IdSolicitud] FOREIGN KEY ([IdSolicitud]) REFERENCES [solicitudes_pago_qr] ([IdSolicitud]) ON DELETE NO ACTION
    );
END;

IF NOT EXISTS (
    SELECT * FROM [__EFMigrationsHistory]
    WHERE [MigrationId] = N'20261208022057_Inicial'
)
BEGIN
    CREATE UNIQUE INDEX [IX_agencias_Codigo] ON [agencias] ([Codigo]);
END;

IF NOT EXISTS (
    SELECT * FROM [__EFMigrationsHistory]
    WHERE [MigrationId] = N'20261208022057_Inicial'
)
BEGIN
    CREATE UNIQUE INDEX [IX_clientes_Correo] ON [clientes] ([Correo]);
END;

IF NOT EXISTS (
    SELECT * FROM [__EFMigrationsHistory]
    WHERE [MigrationId] = N'20261208022057_Inicial'
)
BEGIN
    CREATE UNIQUE INDEX [IX_clientes_Identificacion] ON [clientes] ([Identificacion]);
END;

IF NOT EXISTS (
    SELECT * FROM [__EFMigrationsHistory]
    WHERE [MigrationId] = N'20261208022057_Inicial'
)
BEGIN
    CREATE INDEX [IX_cuentas_IdCliente] ON [cuentas] ([IdCliente]);
END;

IF NOT EXISTS (
    SELECT * FROM [__EFMigrationsHistory]
    WHERE [MigrationId] = N'20261208022057_Inicial'
)
BEGIN
    CREATE UNIQUE INDEX [IX_cuentas_NumeroCuenta] ON [cuentas] ([NumeroCuenta]);
END;

IF NOT EXISTS (
    SELECT * FROM [__EFMigrationsHistory]
    WHERE [MigrationId] = N'20261208022057_Inicial'
)
BEGIN
    CREATE INDEX [IX_establecimientos_IdCuentaReceptora] ON [establecimientos] ([IdCuentaReceptora]);
END;

IF NOT EXISTS (
    SELECT * FROM [__EFMigrationsHistory]
    WHERE [MigrationId] = N'20261208022057_Inicial'
)
BEGIN
    CREATE INDEX [IX_movimientos_IdCuenta] ON [movimientos] ([IdCuenta]);
END;

IF NOT EXISTS (
    SELECT * FROM [__EFMigrationsHistory]
    WHERE [MigrationId] = N'20261208022057_Inicial'
)
BEGIN
    CREATE INDEX [IX_pagos_qr_IdCuentaOrigen] ON [pagos_qr] ([IdCuentaOrigen]);
END;

IF NOT EXISTS (
    SELECT * FROM [__EFMigrationsHistory]
    WHERE [MigrationId] = N'20261208022057_Inicial'
)
BEGIN
    CREATE UNIQUE INDEX [IX_pagos_qr_IdempotencyKey] ON [pagos_qr] ([IdempotencyKey]);
END;

IF NOT EXISTS (
    SELECT * FROM [__EFMigrationsHistory]
    WHERE [MigrationId] = N'20261208022057_Inicial'
)
BEGIN
    CREATE UNIQUE INDEX [IX_pagos_qr_IdSolicitud] ON [pagos_qr] ([IdSolicitud]);
END;

IF NOT EXISTS (
    SELECT * FROM [__EFMigrationsHistory]
    WHERE [MigrationId] = N'20261208022057_Inicial'
)
BEGIN
    CREATE UNIQUE INDEX [IX_pagos_qr_Referencia] ON [pagos_qr] ([Referencia]);
END;

IF NOT EXISTS (
    SELECT * FROM [__EFMigrationsHistory]
    WHERE [MigrationId] = N'20261208022057_Inicial'
)
BEGIN
    CREATE INDEX [IX_solicitudes_pago_qr_IdEstablecimiento] ON [solicitudes_pago_qr] ([IdEstablecimiento]);
END;

IF NOT EXISTS (
    SELECT * FROM [__EFMigrationsHistory]
    WHERE [MigrationId] = N'20261208022057_Inicial'
)
BEGIN
    CREATE UNIQUE INDEX [IX_solicitudes_pago_qr_Token] ON [solicitudes_pago_qr] ([Token]);
END;

IF NOT EXISTS (
    SELECT * FROM [__EFMigrationsHistory]
    WHERE [MigrationId] = N'20261208022057_Inicial'
)
BEGIN
    CREATE UNIQUE INDEX [IX_usuarios_IdCliente] ON [usuarios] ([IdCliente]);
END;

IF NOT EXISTS (
    SELECT * FROM [__EFMigrationsHistory]
    WHERE [MigrationId] = N'20261208022057_Inicial'
)
BEGIN
    CREATE UNIQUE INDEX [IX_usuarios_Username] ON [usuarios] ([Username]);
END;

IF NOT EXISTS (
    SELECT * FROM [__EFMigrationsHistory]
    WHERE [MigrationId] = N'20261208022057_Inicial'
)
BEGIN
    INSERT INTO [__EFMigrationsHistory] ([MigrationId], [ProductVersion])
    VALUES (N'20261208022057_Inicial', N'10.0.15');
END;

COMMIT;
GO

