"""Toma capturas de pantalla de la aplicación en ejecución (http://localhost:8080)."""
import sys
from pathlib import Path
from playwright.sync_api import sync_playwright

BASE = sys.argv[1] if len(sys.argv) > 1 else "http://localhost:8080"
SALIDA = Path(sys.argv[2] if len(sys.argv) > 2 else "docs/capturas")
SALIDA.mkdir(parents=True, exist_ok=True)


def ingresar(page, email, clave):
    page.goto(f"{BASE}/login")
    page.fill("#email", email)
    page.fill("#password", clave)
    page.click("main button[type=submit]")
    page.wait_for_load_state("networkidle")
    print("login", email, "->", page.url)


with sync_playwright() as p:
    navegador = p.chromium.launch()
    ctx = navegador.new_context(viewport={"width": 1366, "height": 900}, device_scale_factor=1, locale="es-CO")
    page = ctx.new_page()

    page.goto(BASE)
    page.screenshot(path=SALIDA / "01-inicio.png", full_page=True)

    page.goto(f"{BASE}/productos?categoria=tecnologia")
    page.screenshot(path=SALIDA / "02-catalogo.png", full_page=True)

    page.goto(f"{BASE}/productos/1")
    page.screenshot(path=SALIDA / "03-detalle.png", full_page=True)

    ingresar(page, "carlos@correo.com", "Carlos123*")
    page.goto(f"{BASE}/productos/2")
    page.click("button:has-text('Agregar al carrito')")
    page.wait_for_load_state("networkidle")
    page.goto(f"{BASE}/carrito")
    page.screenshot(path=SALIDA / "04-carrito.png", full_page=True)
    page.goto(f"{BASE}/carrito/checkout")
    print("checkout ->", page.url, "|", page.inner_text("main")[:400].replace("\n", " "))
    page.fill("#direccion", "Cali, barrio Ciudad Jardín, calle 16 # 105-20")
    page.click("text=Confirmar compra")
    page.wait_for_load_state("networkidle")
    page.screenshot(path=SALIDA / "05-pedido.png", full_page=True)
    ctx.clear_cookies()

    ingresar(page, "laura@correo.com", "Laura123*")
    page.goto(f"{BASE}/vender")
    page.screenshot(path=SALIDA / "06-panel-vendedor.png", full_page=True)
    ctx.clear_cookies()

    ingresar(page, "admin@tiendavirtual.co", "Admin123*")
    page.goto(f"{BASE}/admin/usuarios")
    page.screenshot(path=SALIDA / "07-administracion.png", full_page=True)

    movil = navegador.new_context(viewport={"width": 390, "height": 844}, device_scale_factor=2, locale="es-CO")
    pm = movil.new_page()
    pm.goto(BASE)
    pm.screenshot(path=SALIDA / "08-movil.png")
    navegador.close()
print("Capturas guardadas en", SALIDA)
