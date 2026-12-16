using CoreWCF;
using CoreWCF.Configuration;
using CoreWCF.Description;
using Microsoft.AspNetCore.Server.Kestrel.Core;

public static class Host
{
    public static void Publicar<TServicio, TContrato>(string[] args, int puerto, string archivo, string titulo) where TServicio : class
    {
        var builder = WebApplication.CreateBuilder(args);
        builder.WebHost.UseUrls(Environment.GetEnvironmentVariable("URLS") ?? $"http://0.0.0.0:{puerto}");
        builder.Services.Configure<KestrelServerOptions>(o => o.AllowSynchronousIO = true);
        builder.Services.AddServiceModelServices();
        builder.Services.AddServiceModelMetadata();
        builder.Services.AddSingleton<IServiceBehavior, UseRequestHeadersForMetadataAddressBehavior>();
        builder.Logging.SetMinimumLevel(LogLevel.Warning);
        var app = builder.Build();
        app.UseServiceModel(c =>
        {
            c.AddService<TServicio>(o => o.DebugBehavior.IncludeExceptionDetailInFaults = true);
            c.AddServiceEndpoint<TServicio, TContrato>(new BasicHttpBinding { MaxReceivedMessageSize = 20_000_000 }, "/" + archivo);
            app.Services.GetRequiredService<ServiceMetadataBehavior>().HttpGetEnabled = true;
        });
        app.MapGet("/", () => Results.Text($"{titulo} (Marcillo Jhordy). WSDL: /{archivo}?wsdl"));
        Console.WriteLine($"{titulo} en el puerto {puerto}: /{archivo}?wsdl");
        app.Run();
    }
}
