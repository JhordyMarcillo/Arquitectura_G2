namespace ec.edu.monster.modelos.utilidades
{
    public class SolicitudConversion
    {
        public string? De { get; set; }
        public string? A { get; set; }
        public decimal Monto { get; set; }
    }

    public class RespuestaMonedas : Respuesta
    {
        public List<string> Monedas { get; set; } = new();
    }

    public class RespuestaTasa : Respuesta
    {
        public string De { get; set; } = string.Empty;
        public string A { get; set; } = string.Empty;
        public decimal Tasa { get; set; }
        public string Fecha { get; set; } = string.Empty;
    }

    public class RespuestaConversion : Respuesta
    {
        public string De { get; set; } = string.Empty;
        public string A { get; set; } = string.Empty;
        public decimal Monto { get; set; }
        public decimal Tasa { get; set; }
        public decimal Resultado { get; set; }
        public string Fecha { get; set; } = string.Empty;
        public string? Cuenta { get; set; }
    }
}
