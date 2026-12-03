#!/usr/bin/env python3
import getpass
import json
import os
import urllib.error
import urllib.request

BASE_URL = os.environ.get("TECHLAB_BASE_URL", "http://127.0.0.1:8080")


def request(path, method="GET", body=None, token=None):
    url = f"{BASE_URL}{path}"
    headers = {"Accept": "application/json"}
    data = None
    if body is not None:
        headers["Content-Type"] = "application/json"
        data = json.dumps(body).encode("utf-8")
    if token:
        headers["Authorization"] = f"Bearer {token}"

    req = urllib.request.Request(url, data=data, headers=headers, method=method)
    try:
        with urllib.request.urlopen(req) as resp:
            return resp.status, resp.read().decode("utf-8")
    except urllib.error.HTTPError as err:
        return err.code, err.read().decode("utf-8", errors="replace")


def main():
    status, _ = request("/api/v1/cursos")
    print("GET sin token:", status)

    username = input("Usuario: ").strip()
    password = getpass.getpass("Contraseña: ")

    status, auth_body = request(
        "/api/v1/auth/token",
        method="POST",
        body={"username": username, "password": password},
    )
    print("POST /api/v1/auth/token:", status)
    if status != 200:
        raise SystemExit("No se pudo obtener el token.")

    token = json.loads(auth_body)["access_token"]

    try:
        status, listado = request("/api/v1/cursos", token=token)
        print("GET con token:", status, f"({len(json.loads(listado))} cursos)")

        course_id = input("ID del curso (Enter para omitir): ").strip()
        if course_id:
            if not course_id.isascii() or not course_id.isdecimal():
                raise SystemExit("Ingresa un ID numérico positivo.")
            if len(course_id) > 19 or not 1 <= int(course_id) < 2**63:
                raise SystemExit("Ingresa un ID numérico válido.")
            status, detail = request(
                f"/api/v1/cursos/{int(course_id)}", token=token
            )
            print("GET detalle:", status)
            if status == 200:
                course = json.loads(detail)
                for field in ("id", "titulo", "horas", "categoriaNombre"):
                    print(f"{field}: {course[field]}")

        status, empty_post = request("/api/v1/cursos", method="POST", body={}, token=token)
        print("POST vacío {}:", status)
    except Exception as exc:
        raise SystemExit(f"Error en prueba REST: {exc}")


if __name__ == "__main__":
    main()
