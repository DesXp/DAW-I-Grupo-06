IF DB_ID(N'SEFER_DB') IS NULL CREATE DATABASE SEFER_DB;
GO
USE SEFER_DB;
GO

IF OBJECT_ID('dbo.Categoria','U') IS NULL
CREATE TABLE dbo.Categoria(
    id BIGINT IDENTITY(1,1) PRIMARY KEY,
    nombre NVARCHAR(80) NOT NULL UNIQUE,
    descripcion NVARCHAR(250) NULL,
    activo BIT NOT NULL DEFAULT 1
);
IF OBJECT_ID('dbo.Producto','U') IS NULL
CREATE TABLE dbo.Producto(
    id BIGINT IDENTITY(1,1) PRIMARY KEY,
    codigo NVARCHAR(30) NOT NULL UNIQUE,
    nombre NVARCHAR(120) NOT NULL,
    marca NVARCHAR(80) NOT NULL,
    presentacion NVARCHAR(80) NOT NULL,
    precioCompra DECIMAL(10,2) NOT NULL CHECK(precioCompra >= 0),
    precioVenta DECIMAL(10,2) NOT NULL CHECK(precioVenta >= 0),
    stock INT NOT NULL DEFAULT 0 CHECK(stock >= 0),
    stockMinimo INT NOT NULL DEFAULT 5 CHECK(stockMinimo >= 0),
    activo BIT NOT NULL DEFAULT 1,
    categoriaId BIGINT NOT NULL REFERENCES dbo.Categoria(id)
);
IF OBJECT_ID('dbo.Cliente','U') IS NULL
CREATE TABLE dbo.Cliente(
    id BIGINT IDENTITY(1,1) PRIMARY KEY,
    razonSocial NVARCHAR(150) NOT NULL,
    documento NVARCHAR(20) NULL,
    telefono NVARCHAR(30) NULL,
    direccion NVARCHAR(250) NOT NULL,
    distrito NVARCHAR(100) NOT NULL,
    referencia NVARCHAR(200) NULL,
    activo BIT NOT NULL DEFAULT 1
);
IF OBJECT_ID('dbo.Usuario','U') IS NULL
CREATE TABLE dbo.Usuario(
    id BIGINT IDENTITY(1,1) PRIMARY KEY,
    username NVARCHAR(60) NOT NULL UNIQUE,
    passwordHash NVARCHAR(100) NOT NULL,
    nombreCompleto NVARCHAR(120) NOT NULL,
    rol NVARCHAR(30) NOT NULL DEFAULT 'ADMIN',
    activo BIT NOT NULL DEFAULT 1
);
IF OBJECT_ID('dbo.Movil','U') IS NULL
CREATE TABLE dbo.Movil(
    id BIGINT IDENTITY(1,1) PRIMARY KEY,
    placa NVARCHAR(15) NOT NULL UNIQUE,
    descripcion NVARCHAR(100) NOT NULL,
    conductor NVARCHAR(120) NULL,
    estado NVARCHAR(30) NOT NULL DEFAULT 'DISPONIBLE'
);
IF OBJECT_ID('dbo.Pedido','U') IS NULL
CREATE TABLE dbo.Pedido(
    id BIGINT IDENTITY(1,1) PRIMARY KEY,
    clienteId BIGINT NOT NULL REFERENCES dbo.Cliente(id),
    fecha DATETIME2 NOT NULL DEFAULT SYSDATETIME(),
    estado NVARCHAR(30) NOT NULL DEFAULT 'REGISTRADO',
    total DECIMAL(12,2) NOT NULL DEFAULT 0,
    observacion NVARCHAR(300) NULL
);
IF OBJECT_ID('dbo.DetallePedido','U') IS NULL
CREATE TABLE dbo.DetallePedido(
    id BIGINT IDENTITY(1,1) PRIMARY KEY,
    pedidoId BIGINT NOT NULL REFERENCES dbo.Pedido(id),
    productoId BIGINT NOT NULL REFERENCES dbo.Producto(id),
    cantidad INT NOT NULL CHECK(cantidad > 0),
    precioUnitario DECIMAL(10,2) NOT NULL CHECK(precioUnitario >= 0),
    subtotal AS (cantidad * precioUnitario) PERSISTED
);
IF OBJECT_ID('dbo.Despacho','U') IS NULL
CREATE TABLE dbo.Despacho(
    id BIGINT IDENTITY(1,1) PRIMARY KEY,
    pedidoId BIGINT NOT NULL REFERENCES dbo.Pedido(id),
    movilId BIGINT NOT NULL REFERENCES dbo.Movil(id),
    fechaAsignacion DATETIME2 NOT NULL DEFAULT SYSDATETIME(),
    horaSalida DATETIME2 NULL,
    horaEntrega DATETIME2 NULL,
    estado NVARCHAR(30) NOT NULL DEFAULT 'PENDIENTE',
    observacion NVARCHAR(300) NULL
);
IF OBJECT_ID('dbo.UbicacionMovil','U') IS NULL
CREATE TABLE dbo.UbicacionMovil(
    id BIGINT IDENTITY(1,1) PRIMARY KEY,
    movilId BIGINT NOT NULL REFERENCES dbo.Movil(id),
    latitud DECIMAL(10,7) NOT NULL,
    longitud DECIMAL(10,7) NOT NULL,
    fechaRegistro DATETIME2 NOT NULL DEFAULT SYSDATETIME(),
    origen NVARCHAR(20) NOT NULL DEFAULT 'SIMULADO'
);
IF OBJECT_ID('dbo.MovimientoStock','U') IS NULL
CREATE TABLE dbo.MovimientoStock(
    id BIGINT IDENTITY(1,1) PRIMARY KEY,
    productoId BIGINT NOT NULL REFERENCES dbo.Producto(id),
    tipo NVARCHAR(20) NOT NULL CHECK(tipo IN ('ENTRADA','SALIDA','AJUSTE')),
    cantidad INT NOT NULL CHECK(cantidad > 0),
    motivo NVARCHAR(200) NOT NULL,
    fecha DATETIME2 NOT NULL DEFAULT SYSDATETIME()
);
IF OBJECT_ID('dbo.ComprobanteDespacho','U') IS NULL
CREATE TABLE dbo.ComprobanteDespacho(
    id BIGINT IDENTITY(1,1) PRIMARY KEY,
    despachoId BIGINT NOT NULL UNIQUE REFERENCES dbo.Despacho(id),
    numero NVARCHAR(30) NOT NULL UNIQUE,
    fechaEmision DATETIME2 NOT NULL DEFAULT SYSDATETIME(),
    tiempoDespachoMinutos INT NULL
);
GO

IF NOT EXISTS (SELECT 1 FROM dbo.Categoria)
BEGIN
 INSERT INTO dbo.Categoria(nombre,descripcion) VALUES
 ('Gaseosas','Bebidas gasificadas'),('Aguas','Agua de mesa y mineral'),
 ('Galletas y chocolates','Golosinas y galletas'),('Snacks','Snacks salados');
END;
GO
IF NOT EXISTS (SELECT 1 FROM dbo.Producto)
BEGIN
 INSERT INTO dbo.Producto(codigo,nombre,marca,presentacion,precioCompra,precioVenta,stock,stockMinimo,categoriaId)
 SELECT v.codigo,v.nombre,v.marca,v.presentacion,v.compra,v.venta,v.stock,v.minimo,c.id
 FROM (VALUES
 ('GAS-001','Gaseosa Inca Kola','Inca Kola','Botella 1.5 L',4.20,5.50,40,10,'Gaseosas'),
 ('GAS-002','Gaseosa Coca-Cola','Coca-Cola','Botella 1.5 L',4.00,5.30,35,10,'Gaseosas'),
 ('GAS-003','Gaseosa Pepsi','Pepsi','Botella 1.5 L',3.70,5.00,24,8,'Gaseosas'),
 ('AGU-001','Agua sin gas','San Luis','Botella 2.5 L',2.00,3.00,50,12,'Aguas'),
 ('AGU-002','Agua sin gas','Cielo','Botella 2.5 L',1.80,2.80,30,10,'Aguas'),
 ('GAL-001','Galleta Casino','Casino','Paquete',0.70,1.00,100,20,'Galletas y chocolates'),
 ('CHO-001','Chocolate Sublime','Sublime','Unidad',1.10,1.60,60,15,'Galletas y chocolates'),
 ('SNA-001','Papas Lay''s','Lay''s','Bolsa personal',1.30,2.00,45,12,'Snacks')
 ) v(codigo,nombre,marca,presentacion,compra,venta,stock,minimo,categoria)
 JOIN dbo.Categoria c ON c.nombre=v.categoria;
END;
GO
IF NOT EXISTS (SELECT 1 FROM dbo.Cliente)
INSERT INTO dbo.Cliente(razonSocial,documento,telefono,direccion,distrito,referencia) VALUES
 ('Bodega San Martín','00000001','900000001','Av. Brasil 1200','Pueblo Libre','Dirección referencial para pruebas'),
 ('Minimarket La Esquina','00000002','900000002','Av. La Marina 2200','San Miguel','Dirección referencial para pruebas'),
 ('Comercial Norte','00000003','900000003','Av. Túpac Amaru 3500','Independencia','Dirección referencial para pruebas');
GO
IF NOT EXISTS (SELECT 1 FROM dbo.Movil)
INSERT INTO dbo.Movil(placa,descripcion,conductor) VALUES
 ('DEMO-001','Móvil de reparto 1','Conductor de prueba 1'),
 ('DEMO-002','Móvil de reparto 2','Conductor de prueba 2');
GO
