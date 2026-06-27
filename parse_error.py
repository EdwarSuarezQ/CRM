import requests
import re

session = requests.Session()
session.post("http://localhost:8080/login", data={'username': 'admin', 'password': 'admin'})

r1 = session.get("http://localhost:8080/clientes/nuevo")
if r1.status_code == 500:
    print("Error in /clientes/nuevo:")
    text = r1.text
    match = re.search(r'Exception:? (.*?)(?:\n|<)', text)
    if match: print("Exception:", match.group(1))
    print(text[:500])

r2 = session.get("http://localhost:8080/usuarios/nuevo")
if r2.status_code == 500:
    print("\nError in /usuarios/nuevo:")
    text = r2.text
    match = re.search(r'Exception:? (.*?)(?:\n|<)', text)
    if match: print("Exception:", match.group(1))
    print(text[:500])
