import requests
from html.parser import HTMLParser

class MyHTMLParser(HTMLParser):
    def __init__(self):
        super().__init__()
        self.in_message = False
        self.message = ""

    def handle_starttag(self, tag, attrs):
        if tag == 'div':
            for attr in attrs:
                if attr[0] == 'class' and 'message' in attr[1]:
                    self.in_message = True

    def handle_data(self, data):
        if self.in_message:
            self.message += data

    def handle_endtag(self, tag):
        if tag == 'div' and self.in_message:
            self.in_message = False

session = requests.Session()
session.post("http://localhost:8080/login", data={'username': 'admin', 'password': 'admin'})

r1 = session.get("http://localhost:8080/clientes/nuevo")
if r1.status_code == 500:
    parser = MyHTMLParser()
    parser.feed(r1.text)
    print("Clientes error:", parser.message.strip())

r2 = session.get("http://localhost:8080/usuarios/nuevo")
if r2.status_code == 500:
    parser = MyHTMLParser()
    parser.feed(r2.text)
    print("Usuarios error:", parser.message.strip())

