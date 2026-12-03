namespace ec.edu.monster.modelos.utilidades
{
    public class DatosAgencia
    {
        public string Codigo { get; set; } = string.Empty;
        public string Nombre { get; set; } = string.Empty;
        public string Direccion { get; set; } = string.Empty;
        public string Ciudad { get; set; } = string.Empty;
        public string Provincia { get; set; } = string.Empty;
        public string Telefono { get; set; } = string.Empty;
        public string Correo { get; set; } = string.Empty;
        public double Latitud { get; set; }
        public double Longitud { get; set; }
        public string Horario { get; set; } = string.Empty;
        public string Servicios { get; set; } = string.Empty;
    }

    public class RespuestaAgencias : Respuesta
    {
        public List<DatosAgencia> Agencias { get; set; } = new();
    }

    public class DatosRuta
    {
        public int Numero { get; set; }
        public double DistanciaMetros { get; set; }
        public double DuracionSegundos { get; set; }
        public bool MasRapida { get; set; }
        public bool MasCorta { get; set; }
        /// <summary>Recorrido como pares [latitud, longitud].</summary>
        public List<double[]> Trazado { get; set; } = new();
        public List<string> Indicaciones { get; set; } = new();
    }

    public class RespuestaRutas : Respuesta
    {
        public DatosAgencia? Agencia { get; set; }
        public double LatitudOrigen { get; set; }
        public double LongitudOrigen { get; set; }
        public List<DatosRuta> Rutas { get; set; } = new();
    }
}
