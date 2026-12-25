"""Prévia de desenvolvimento. Serve somente os arquivos usados pelo jogo."""
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
from pathlib import Path
from urllib.parse import urlsplit

APP = Path(__file__).resolve().parent / "app"
ASSETS = APP / "src" / "main" / "assets"
FILES = {
    "/": (ASSETS / "index.html", "text/html"),
    "/index.html": (ASSETS / "index.html", "text/html"),
    "/game.js": (ASSETS / "game.js", "application/javascript"),
    "/game.css": (ASSETS / "game.css", "text/css"),
    "/three.min.js": (APP / "vendor" / "three.min.js", "application/javascript"),
}


class Game(BaseHTTPRequestHandler):
    def do_GET(self):
        entry = FILES.get(urlsplit(self.path).path)
        if entry is None or not entry[0].is_file():
            self.send_error(404)
            return
        data = entry[0].read_bytes()
        self.send_response(200)
        self.send_header("Content-Type", entry[1] + "; charset=utf-8")
        self.send_header("Content-Length", str(len(data)))
        self.send_header("Cache-Control", "no-store")
        self.end_headers()
        self.wfile.write(data)


if __name__ == "__main__":
    with ThreadingHTTPServer(("127.0.0.1", 8080), Game) as server:
        print("Abra http://127.0.0.1:8080 no navegador. Ctrl+C encerra o jogo.")
        try:
            server.serve_forever()
        except KeyboardInterrupt:
            pass
