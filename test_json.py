import requests
session = requests.Session()
session.post("http://localhost:8080/login", data={'username': 'admin', 'password': 'admin'})
r1 = session.get("http://localhost:8080/clientes/nuevo")
r2 = session.get("http://localhost:8080/usuarios/nuevo")
