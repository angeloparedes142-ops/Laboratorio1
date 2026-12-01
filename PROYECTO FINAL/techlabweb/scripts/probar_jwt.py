#!/usr/bin/env python3
"""Cliente interactivo de verificacion REST + JWT (Semanas 15 y 16).

No almacena ni imprime contrasenas ni el token completo.
Uso:
  python3 scripts/probar_jwt.py
  # En Windows:
  py scripts/probar_jwt.py
"""

import getpass
import json
import os
import urllib.error
import urllib.request

BASE_URL = os.environ.get("TECHLAB_BASE_URL", "http://127.0.0.1:8080").rstrip("/")


def request(path, method="GET", body=None, token=None):
    url = BASE_URL + path
    headers = {"Accept": "application/json"}
    data = None
    if body is not None:
        data = json.dumps(body).encode("utf-8")
        headers["Content-Type"] = "application/json"
    if token:
        headers["Authorization"] = f"Bearer {token}"

    req = urllib.request.Request(url, data=data, headers=headers, method=method)
    try:
        with urllib.request.urlopen(req, timeout=10) as resp:
            return resp.status, resp.read().decode("utf-8", errors="replace")
    except urllib.error.HTTPError as err:
        return err.code, err.read().decode("utf-8", errors="replace")


def main():
    status, _ = request("/api/v1/cafes")
    print("GET sin token:", status)

    username = input("Usuario: ").strip()
    password = getpass.getpass("Contrasena: ")
    if not username or not password:
        raise SystemExit("Debes ingresar usuario y contrasena.")

    status, payload = request(
        "/api/v1/auth/token",
        method="POST",
        body={"username": username, "password": password},
    )
    print("POST /api/v1/auth/token:", status)
    if status != 200:
        raise SystemExit("Autenticacion rechazada.")

    token = json.loads(payload)["access_token"]

    try:
        status, list_body = request("/api/v1/cafes", token=token)
        print("GET con token:", status, f"({len(json.loads(list_body))} bebidas)" if status == 200 else "")

        item_id = input("ID del cafe (Enter para omitir): ").strip()
        if item_id:
            if not item_id.isascii() or not item_id.isdecimal():
                raise SystemExit("Ingresa un ID numerico positivo.")
            if len(item_id) > 19 or not 1 <= int(item_id) < 2**63:
                raise SystemExit("Ingresa un ID numerico valido.")
            status, detail = request(f"/api/v1/cafes/{int(item_id)}", token=token)
            print("GET detalle:", status)
            if status == 200:
                cafe = json.loads(detail)
                for field in ("id", "nombre", "precioDesde", "categoriaNombre"):
                    print(f"  {field}: {cafe[field]}")

        status, _ = request("/api/v1/cafes", method="POST", body={}, token=token)
        print("POST vacio ({}):", status)
    finally:
        token = None


if __name__ == "__main__":
    main()
