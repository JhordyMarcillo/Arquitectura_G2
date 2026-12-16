using TicketPremium.Comun;

Host.Publicar<WSTicketPremium, ITicketPremium>(args, 5400, "TicketPremium.svc", "TicketPremium comercializadora - SOAP");
