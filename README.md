# Jackship Rasante

**BBingo Studio · Beta 1.1.0-beta.2 · Android 12+**

Corrida rasante em seis circuitos com nove pilotos, turbo, combate, corrida rápida e Copa Rasante.

[Baixar o APK de teste](https://github.com/llucasixseven/jackship-/raw/refs/heads/main/teste/Jackship-Rasante-Teste-3.apk) · [Código do jogo](app/src/main/assets/game.js) · [Compilação Android](docs/ANDROID.md)

## Testar no PC

Com Git e Python 3 instalados, abra o terminal e rode

```sh
git clone https://github.com/llucasixseven/jackship-.git
cd jackship-
python jogar.py
```

No Windows, se necessário, use `py jogar.py`. No macOS ou Linux, use `python3 jogar.py`. Abra [o jogo local](http://127.0.0.1:8080/) em um navegador com WebGL. Recarregue a aba após editar os arquivos. Use Ctrl+C para encerrar o servidor.

## Onde editar

| Parte | Arquivo |
| --- | --- |
| Física, pistas, nave, combate, carreira e HUD | [game.js](app/src/main/assets/game.js) |
| Layout, menus e imagens embutidas | [game.css](app/src/main/assets/game.css) |
| Tela inicial e controles de toque | [index.html](app/src/main/assets/index.html) |
| Integração Android e WebView | [MainActivity.java](app/src/main/java/com/jackship/rasante/MainActivity.java) |
| Versão, identificador e compilação | [app/build.gradle](app/build.gradle) |
| Roteiro de testes | [testes.md](docs/testes.md) |

## Trabalhar em equipe

1. Se você tem acesso de escrita, crie uma branch a partir de `main`. Caso contrário, clique em **Fork** no GitHub e clone sua cópia.
2. Crie uma branch com `git switch -c ajuste-hud`, faça a alteração e teste o jogo.
3. Salve um commit, envie a branch para o seu repositório e abra um **pull request** para `llucasixseven/jackship-:main`.
4. Depois da revisão e da integração, atualize sua cópia. No repositório original, use `git switch main` e `git pull --ff-only`. No fork, sincronize com o original antes de começar a próxima mudança.

Para trabalhar com uma IA, envie o link do repositório e peça que confira o último commit de `main` antes de editar. A conversa e o APK instalado não são atualizados automaticamente.

## Beta Android

O APK de teste usa o identificador `com.jackship.rasante.teste` e a assinatura de desenvolvimento. O arquivo é uma versão fixa e precisa ser recompilado para incorporar alterações. Os arquivos JS e CSS do repositório foram formatados para facilitar a edição depois da geração deste APK.

SHA-256 do APK

```text
4446cdb513ea09a1d820aad23b35bdf913a80382b1ff88b1f8e2da42a8e366d4
```

A versão de distribuição usa `com.jackship.rasante`. Mantenha as chaves e senhas fora do repositório. O motor Three.js r128 está em [app/vendor](app/vendor), com a [licença original](TERCEIROS/Three-LICENSE.txt).
