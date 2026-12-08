using System.Runtime.Serialization;

namespace ec.edu.monster.modelos.utilidades
{
    [DataContract(Namespace = EspacioNombres.WS)]
    public class SolicitudConversion
    {
        [DataMember(Name = "de", Order = 1)]
        public string? De { get; set; }
        [DataMember(Name = "a", Order = 2)]
        public string? A { get; set; }
        [DataMember(Name = "monto", Order = 3)]
        public decimal Monto { get; set; }
    }

    [DataContract(Namespace = EspacioNombres.WS)]
    public class RespuestaMonedas : Respuesta
    {
        [DataMember(Name = "monedas", Order = 1)]
        public List<string> Monedas { get; set; } = new();
    }

    [DataContract(Namespace = EspacioNombres.WS)]
    public class RespuestaTasa : Respuesta
    {
        [DataMember(Name = "de", Order = 1)]
        public string De { get; set; } = string.Empty;
        [DataMember(Name = "a", Order = 2)]
        public string A { get; set; } = string.Empty;
        [DataMember(Name = "tasa", Order = 3)]
        public decimal Tasa { get; set; }
        [DataMember(Name = "fecha", Order = 4)]
        public string Fecha { get; set; } = string.Empty;
    }

    [DataContract(Namespace = EspacioNombres.WS)]
    public class RespuestaConversion : Respuesta
    {
        [DataMember(Name = "de", Order = 1)]
        public string De { get; set; } = string.Empty;
        [DataMember(Name = "a", Order = 2)]
        public string A { get; set; } = string.Empty;
        [DataMember(Name = "monto", Order = 3)]
        public decimal Monto { get; set; }
        [DataMember(Name = "tasa", Order = 4)]
        public decimal Tasa { get; set; }
        [DataMember(Name = "resultado", Order = 5)]
        public decimal Resultado { get; set; }
        [DataMember(Name = "fecha", Order = 6)]
        public string Fecha { get; set; } = string.Empty;
        [DataMember(Name = "cuenta", Order = 7)]
        public string? Cuenta { get; set; }
    }
}
