"""Capturas del cliente web del TG.1.4 con Playwright (Edge). Requiere servidor (5080) y web (5090) en marcha."""
import os, sys, asyncio
from playwright.async_api import async_playwright

WEB = "http://localhost:5090"
SALIDA = r"C:\Users\Acer\Documents\ESPE\9no\Arquitectura G2\Segundo parcial\TG.1.4 RESTFUL_DOTNET_BDDNUBE_NRC36884_GR02\05. DOCUMENTACION\CAPTURAS"
os.makedirs(SALIDA, exist_ok=True)


async def main():
    async with async_playwright() as p:
        nav = await p.chromium.launch(channel="msedge")
        ctx = await nav.new_context(viewport={"width": 1440, "height": 900}, geolocation={"latitude": -0.2105, "longitude": -78.4912},
                                    permissions=["geolocation"], locale="es-EC")
        pg = await ctx.new_page()

        async def foto(nombre, completa=False):
            await pg.wait_for_timeout(700)
            await pg.screenshot(path=os.path.join(SALIDA, nombre), full_page=completa)
            print("captura", nombre)

        await pg.goto(WEB + "/Login")
        await foto("web_01_login.png")
        await pg.fill("[name=Usuario]", "MONSTER")
        await pg.fill("[name=Clave]", "Monster9")
        await pg.click("button[type=submit]")
        await pg.wait_for_url("**/")
        await foto("web_02_cuentas.png", True)

        await pg.goto(WEB + "/Movimientos?cuenta=00100001")
        await foto("web_03_movimientos.png", True)

        await pg.goto(WEB + "/Operacion/deposito")
        await pg.fill("[name=Cuenta]", "00100001")
        await pg.fill("[name=Importe]", "10")
        await pg.click("form.tarjeta button[type=submit]")
        await pg.wait_for_selector(".comprobante")
        await foto("web_04_deposito.png")

        # conversion
        await pg.goto(WEB + "/Conversion")
        await pg.fill("[name=Monto]", "100")
        await pg.select_option("[name=De]", "USD")
        await pg.select_option("[name=A]", "PEN")
        await pg.click("form[action*='Importe'] button[type=submit]")
        await pg.wait_for_selector(".comprobante")
        await foto("web_05_conversion.png")
        await pg.goto(WEB + "/Conversion")
        await pg.fill("[name=Cuenta]", "00100002")
        await pg.select_option("[name=AMoneda]", "PEN")
        await pg.click("form[action*='Saldo'] button[type=submit]")
        await pg.wait_for_selector(".comprobante")
        await foto("web_06_conversion_saldo.png")

        # pago con QR
        await pg.goto(WEB + "/PagoQr")
        await foto("web_07_comercios_qr.png", True)
        await pg.goto(WEB + "/PagoQr?Codigo=EUREKABANK%7CPAY%7Ca3f15d8e-9a21-4e72-8d51-3c7f6b2a91d0")
        await pg.fill("[name=Cuenta]", "00100002")
        await pg.fill("[name=Clave]", "123456")
        await pg.fill("[name=Importe]", "12.50")
        await foto("web_08_pago_qr_formulario.png")
        await pg.click("form.tarjeta button:has-text('Pagar')")
        await pg.wait_for_selector(".comprobante")
        await foto("web_09_pago_qr_comprobante.png")
        # rechazo por moneda distinta
        await pg.goto(WEB + "/PagoQr?Codigo=EUREKABANK%7CPAY%7Ca3f15d8e-9a21-4e72-8d51-3c7f6b2a91d0")
        await pg.fill("[name=Cuenta]", "00100001")
        await pg.fill("[name=Clave]", "123456")
        await pg.fill("[name=Importe]", "5")
        await pg.click("form.tarjeta button:has-text('Pagar')")
        await pg.wait_for_selector(".comprobante")
        await foto("web_10_pago_qr_rechazado.png")
        await pg.goto(WEB + "/Pagos")
        await foto("web_11_historial_pagos.png", True)

        # agencias y rutas
        await pg.goto(WEB + "/Agencias")
        await pg.wait_for_timeout(2500)
        await foto("web_12_agencias_mapa.png")
        await pg.click("#btnUbicacion")
        await pg.select_option("#selAgencia", index=3)
        await pg.click("#btnRutas")
        await pg.wait_for_selector("#listaRutas li", timeout=30000)
        await pg.wait_for_timeout(4000)
        await foto("web_13_agencias_rutas.png", True)
        await pg.click("input[value=distancia]")
        await pg.wait_for_timeout(2500)
        await foto("web_14_agencias_ruta_corta.png")
        await nav.close()


asyncio.run(main())
