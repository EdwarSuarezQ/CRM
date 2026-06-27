import requests

session = requests.Session()
login_data = {
    'username': 'admin',
    'password': 'admin'
}

print("Logging in...")
r = session.post("http://localhost:8080/login", data=login_data)
print("Login status:", r.status_code)

print("\nFetching /roles/nuevo...")
r = session.get("http://localhost:8080/roles/nuevo")
print("Roles/nuevo status:", r.status_code)
if r.status_code != 200:
    print(r.text)

print("\nFetching /usuarios/nuevo...")
r = session.get("http://localhost:8080/usuarios/nuevo")
print("Usuarios/nuevo status:", r.status_code)
if r.status_code != 200:
    print(r.text)

print("\nFetching /clientes/nuevo...")
r = session.get("http://localhost:8080/clientes/nuevo")
print("Clientes/nuevo status:", r.status_code)
if r.status_code != 200:
    print(r.text)
