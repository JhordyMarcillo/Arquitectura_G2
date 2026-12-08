using System.Runtime.Serialization;

namespace ec.edu.monster.modelos.utilidades
{
    [DataContract(Namespace = EspacioNombres.WS)]
    public class DatosAgencia
    {
        [DataMember(Name = "codigo", Order = 1)]
        public string Codigo { get; set; } = string.Empty;
        [DataMember(Name = "nombre", Order = 2)]
        public string Nombre { get; set; } = string.Empty;
        [DataMember(Name = "direccion", Order = 3)]
        public string Direccion { get; set; } = string.Empty;
        [DataMember(Name = "ciudad", Order = 4)]
        public string Ciudad { get; set; } = string.Empty;
        [DataMember(Name = "provincia", Order = 5)]
        public string Provincia { get; set; } = string.Empty;
        [DataMember(Name = "telefono", Order = 6)]
        public string Telefono { get; set; } = string.Empty;
        [DataMember(Name = "correo", Order = 7)]
        public string Correo { get; set; } = string.Empty;
        [DataMember(Name = "latitud", Order = 8)]
        public double Latitud { get; set; }
        [DataMember(Name = "longitud", Order = 9)]
        public double Longitud { get; set; }
        [DataMember(Name = "horario", Order = 10)]
        public string Horario { get; set; } = string.Empty;
        [DataMember(Name = "servicios", Order = 11)]
        public string Servicios { get; set; } = string.Empty;
    }

    [DataContract(Namespace = EspacioNombres.WS)]
    public class RespuestaAgencias : Respuesta
    {
        [DataMember(Name = "agencias", Order = 1)]
        public List<DatosAgencia> Agencias { get; set; } = new();
    }

    [DataContract(Namespace = EspacioNombres.WS)]
    public class DatosRuta
    {
        [DataMember(Name = "numero", Order = 1)]
        public int Numero { get; set; }
        [DataMember(Name = "distanciaMetros", Order = 2)]
        public double DistanciaMetros { get; set; }
        [DataMember(Name = "duracionSegundos", Order = 3)]
        public double DuracionSegundos { get; set; }
        [DataMember(Name = "masRapida", Order = 4)]
        public bool MasRapida { get; set; }
        [DataMember(Name = "masCorta", Order = 5)]
        public bool MasCorta { get; set; }
        /// <summary>Recorrido como pares [latitud, longitud].</summary>
        [DataMember(Name = "trazado", Order = 6)]
        public List<double[]> Trazado { get; set; } = new();
        [DataMember(Name = "indicaciones", Order = 7)]
        public List<string> Indicaciones { get; set; } = new();
    }

    [DataContract(Namespace = EspacioNombres.WS)]
    public class RespuestaRutas : Respuesta
    {
        [DataMember(Name = "agencia", Order = 1)]
        public DatosAgencia? Agencia { get; set; }
        [DataMember(Name = "latitudOrigen", Order = 2)]
        public double LatitudOrigen { get; set; }
        [DataMember(Name = "longitudOrigen", Order = 3)]
        public double LongitudOrigen { get; set; }
        [DataMember(Name = "rutas", Order = 4)]
        public List<DatosRuta> Rutas { get; set; } = new();
    }
}
