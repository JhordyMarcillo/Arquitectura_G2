using EurekaBank.Models;
using Microsoft.EntityFrameworkCore;

namespace EurekaBank.Data
{
    public class EurekaBankContext(DbContextOptions<EurekaBankContext> opciones) : DbContext(opciones)
    {
        public DbSet<Cliente> Clientes => Set<Cliente>();
        public DbSet<Usuario> Usuarios => Set<Usuario>();
        public DbSet<Cuenta> Cuentas => Set<Cuenta>();
        public DbSet<Movimiento> Movimientos => Set<Movimiento>();
        public DbSet<Agencia> Agencias => Set<Agencia>();
        public DbSet<Establecimiento> Establecimientos => Set<Establecimiento>();
        public DbSet<SolicitudPagoQR> SolicitudesPagoQR => Set<SolicitudPagoQR>();
        public DbSet<PagoQR> PagosQR => Set<PagoQR>();

        protected override void ConfigureConventions(ModelConfigurationBuilder convenciones) =>
            convenciones.Properties<decimal>().HavePrecision(15, 2);

        protected override void OnModelCreating(ModelBuilder modelo)
        {
            modelo.Entity<Cliente>(e =>
            {
                e.ToTable("clientes");
                e.HasKey(c => c.IdCliente);
                e.HasIndex(c => c.Identificacion).IsUnique();
                e.HasIndex(c => c.Correo).IsUnique();
                e.Property(c => c.Identificacion).HasMaxLength(20);
                e.Property(c => c.FechaRegistro).HasDefaultValueSql("SYSDATETIME()");
                e.HasOne(c => c.Usuario).WithOne(u => u.Cliente).HasForeignKey<Usuario>(u => u.IdCliente);
            });
            modelo.Entity<Usuario>(e =>
            {
                e.ToTable("usuarios");
                e.HasKey(u => u.IdUsuario);
                e.HasIndex(u => u.Username).IsUnique();
                e.Property(u => u.Username).HasMaxLength(50);
                e.Property(u => u.PasswordHash).HasMaxLength(255);
                e.Property(u => u.Rol).HasMaxLength(20);
            });
            modelo.Entity<Cuenta>(e =>
            {
                e.ToTable("cuentas", t => t.HasCheckConstraint("ck_cuentas_saldo", "[Saldo] >= 0"));
                e.HasKey(c => c.IdCuenta);
                e.HasIndex(c => c.NumeroCuenta).IsUnique();
                e.Property(c => c.NumeroCuenta).HasMaxLength(30);
                e.Property(c => c.Tipo).HasMaxLength(30);
                e.Property(c => c.Moneda).HasMaxLength(3);
                e.Property(c => c.Estado).HasMaxLength(20);
                e.HasOne(c => c.Cliente).WithMany(c => c.Cuentas).HasForeignKey(c => c.IdCliente).OnDelete(DeleteBehavior.Restrict);
            });
            modelo.Entity<Movimiento>(e =>
            {
                e.ToTable("movimientos");
                e.HasKey(m => m.IdMovimiento);
                e.Property(m => m.Tipo).HasMaxLength(20);
                e.Property(m => m.Descripcion).HasMaxLength(255);
                e.HasOne(m => m.Cuenta).WithMany(c => c.Movimientos).HasForeignKey(m => m.IdCuenta).OnDelete(DeleteBehavior.Restrict);
            });
            modelo.Entity<Agencia>(e =>
            {
                e.ToTable("agencias");
                e.HasKey(a => a.IdAgencia);
                e.HasIndex(a => a.Codigo).IsUnique();
                e.Property(a => a.Codigo).HasMaxLength(10);
            });
            modelo.Entity<Establecimiento>(e =>
            {
                e.ToTable("establecimientos");
                e.HasKey(x => x.IdEstablecimiento);
                e.HasOne(x => x.CuentaReceptora).WithMany().HasForeignKey(x => x.IdCuentaReceptora).OnDelete(DeleteBehavior.Restrict);
            });
            modelo.Entity<SolicitudPagoQR>(e =>
            {
                e.ToTable("solicitudes_pago_qr");
                e.HasKey(s => s.IdSolicitud);
                e.HasIndex(s => s.Token).IsUnique();
                e.HasOne(s => s.Establecimiento).WithMany().HasForeignKey(s => s.IdEstablecimiento).OnDelete(DeleteBehavior.Restrict);
            });
            modelo.Entity<PagoQR>(e =>
            {
                e.ToTable("pagos_qr");
                e.HasKey(p => p.IdPago);
                e.HasIndex(p => p.Referencia).IsUnique();
                e.HasIndex(p => p.IdSolicitud).IsUnique();       // un QR no se paga dos veces
                e.HasIndex(p => p.IdempotencyKey).IsUnique();
                e.HasOne(p => p.Solicitud).WithMany().HasForeignKey(p => p.IdSolicitud).OnDelete(DeleteBehavior.Restrict);
                e.HasOne(p => p.CuentaOrigen).WithMany().HasForeignKey(p => p.IdCuentaOrigen).OnDelete(DeleteBehavior.Restrict);
            });
        }
    }
}
