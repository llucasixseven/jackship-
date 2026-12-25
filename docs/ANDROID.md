# Compilar e assinar o Jackship Rasante

## Primeiro build no Windows

1. Clone o projeto ou extraia o ZIP em uma pasta curta, como D:\Jackship. Confira applicationId e versionCode em app/build.gradle. Se já houver ficha, use a mesma identificação e um código maior que os anteriores. O pacote de desenvolvimento termina em .teste.
2. No SDK Manager do Android Studio recente, instale Android SDK Platform 36 e Build-Tools 36.0.0. Use JDK 17 ou 21. Revise compilar.ps1 e rode .\compilar.ps1 no PowerShell na raiz do projeto. Se a política de scripts do PC impedir a execução, use o Gradle 9.3.1 instalado para rodar gradle wrapper e depois gradle :app:lintDebug :app:assembleDebug :app:checkBeta :app:lintRelease :app:bundleRelease.
3. A primeira compilação baixa o Gradle e as dependências. A cópia do Three.js r128 já está em app/vendor. O motor é conferido por SHA-256 e incluído no pacote. É possível fornecer o arquivo verificado em app/vendor/three.min.js. O jogo usa o Android System WebView atualizado, WebGL e OpenGL ES 3.0. Compatibilidade pretendida a partir de Android 12.
4. Se a política estiver com campos PREENCHER_, atualize o texto idêntico em docs/privacidade.html e app/src/main/assets/index.html antes da variante release. Confirme também a prática de retenção de e-mails. O projeto bloqueia release enquanto esses campos estiverem pendentes.
5. Rode o APK de desenvolvimento em celular real. Faça os testes de docs/testes.md e confira o manifesto mesclado, logs e resultados do lint. O pacote release criado pela linha de comando fica sem assinatura.
6. Abra a raiz no Android Studio. Em Build > Generate Signed Bundle / APK > Android App Bundle escolha app e release. Use a chave de upload existente ou, se for o primeiro cadastro, crie a chave em pasta segura fora do projeto. Não a envie ao repositório ou por chat. Guarde backup separado. Escolha a pasta de saída e confira o AAB assinado com jarsigner -verify -verbose -certs e bundletool validate --bundle=CAMINHO_DO_AAB. Compare o certificado com o cadastrado no Play Console. Guarde o mapping.txt de cada versão.
7. No Play Console, configure a assinatura e o teste interno, selecione o AAB assinado e cole as notas. Cadastre os testadores e compartilhe o link de adesão só depois que a versão estiver disponível. Confira o relatório de pré-lançamento. Revise público, classificação de conteúdo, dados, propriedade dos assets e suporte antes de ampliar o teste.

Projeto sem login, publicidade, compras ou SDK de analytics. Manifesto com VIBRATE, sem INTERNET. O jogo usa armazenamento local para a carreira e os ajustes. A política para hospedagem pública está em docs/privacidade.html. O material de marketing precisa usar capturas reais da compilação final.

https://developer.android.com/studio/publish/app-signing
https://support.google.com/googleplay/android-developer/answer/9845334
https://support.google.com/googleplay/android-developer/answer/14151465
https://support.google.com/googleplay/android-developer/answer/10787469
https://gradle.org/release-checksums/

O código do jogo é a revisão 16, com política e integração Android adicionadas nesta versão. Antes de distribuir, confirme a titularidade do identificador, suporte, direitos de imagens e áudio e o prazo de 90 dias proposto para excluir e-mails. O teste interno é a primeira etapa sugerida. Se o Play Console pedir teste fechado antes da produção, siga as condições da sua conta. Prepare capturas reais do app em aparelhos e confira a ficha antes de disponibilizá-la.

## Assinatura opcional pelo PowerShell

Após uma compilação bem-sucedida, para assinar com sua chave de upload existente, use no terminal local .\assinar.ps1 -Chave "D:\Chaves\upload.jks" -Apelido "upload". Troque o caminho e o apelido pelos reais. O JDK pede a senha diretamente. Mantenha a chave em pasta privada e faça backup separado. Para criar sua primeira chave, siga o passo 6.

A saída fica em app\build\entregas, dentro de uma nova pasta com a data e a hora. Só considere o AAB com nome Jackship-Rasante e o código de versão após o término sem erros. Ignore qualquer arquivo pendente.aab. O auxiliar verifica a assinatura e arquivos essenciais. Confirme a identidade do certificado, execute bundletool validate e teste a versão assinada antes de distribuir. Guarde uma cópia da entrega em local privado antes de limpar o projeto. Nenhum script envia dados ao Play Console.
