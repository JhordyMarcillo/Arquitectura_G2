using System.Globalization;
using EurekaBank.Data;
using EurekaBank.Services;
using Microsoft.AspNetCore.Authentication.Cookies;
using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Localization;
using Microsoft.AspNetCore.Mvc;
using Microsoft.EntityFrameworkCore;

var builder = WebApplication.CreateBuilder(args);

// La clave de la base no va en el codigo: variable DB_CONNECTION_STRING o archivo bdd.env (no versionado)
string? cadena = Environment.GetEnvironmentVariable("DB_CONNECTION_STRING");
string archivo = Path.Combine(builder.Environment.ContentRootPath, "bdd.env");
if (string.IsNullOrWhiteSpace(cadena) && File.Exists(archivo))
{
    cadena = File.ReadLines(archivo).FirstOrDefault(l => l.StartsWith("DB_CONNECTION_STRING="))?.Split('=', 2)[1];
}
if (string.IsNullOrWhiteSpace(cadena))
{
    throw new InvalidOperationException("Falta la conexion: cree bdd.env a partir de bdd.env.example");
}

builder.Services.AddDbContext<EurekaBankContext>(o => o.UseSqlServer(cadena));
builder.Services.AddScoped<ServicioBanco>();
builder.Services.AddScoped<ServicioPagosQR>();
builder.Services.AddSingleton<ClienteFrankfurter>();
builder.Services.AddSingleton<ClienteOsrm>();
builder.Services.AddSingleton<ComparadorAgencias>();
builder.Services.AddAuthentication(CookieAuthenticationDefaults.AuthenticationScheme).AddCookie(o =>
{
    o.LoginPath = "/Acceso";
    o.AccessDeniedPath = "/Acceso/Denegado";
    o.ExpireTimeSpan = TimeSpan.FromMinutes(30);
});
// todo exige sesion salvo lo marcado como anonimo; todo formulario valida el token antifalsificacion
builder.Services.AddAuthorization(o => o.FallbackPolicy = new AuthorizationPolicyBuilder().RequireAuthenticatedUser().Build());
builder.Services.AddControllersWithViews(o => o.Filters.Add(new AutoValidateAntiforgeryTokenAttribute()));

var app = builder.Build();

using (var alcance = app.Services.CreateScope())
{
    var bd = alcance.ServiceProvider.GetRequiredService<EurekaBankContext>();
    bd.Database.Migrate();
    DatosPrueba.Cargar(bd);
}

app.UseExceptionHandler("/Home/Error");
app.UseStaticFiles();
// punto decimal en formularios e importes, sin importar el idioma de Windows
var cultura = new RequestCulture(CultureInfo.InvariantCulture);
app.UseRequestLocalization(new RequestLocalizationOptions { DefaultRequestCulture = cultura, RequestCultureProviders = [] });
app.UseRouting();
app.UseAuthentication();
app.UseAuthorization();
app.MapControllerRoute("default", "{controller=Home}/{action=Index}/{id?}");
app.Run();
