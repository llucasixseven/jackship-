# Roteiro de teste interno

Registre modelo, versão do Android, WebView, pista, piloto, ação, resultado esperado e observado. Não envie credenciais nem dados pessoais nos registros.

- [ ] Testar instalação limpa, primeira abertura em modo avião e recuperação após fechar o app. Confirmar os nove pilotos, seus retratos e as naves giratórias.
- [ ] Completar Cindra, Vésper, Alvor, Solara, Íon e Nívea. Conferir metas da carreira, vitória e derrota, repetição e liberação da próxima pista.
- [ ] Acelerar, virar, frear, subir e descer. Arrastar para turbo e laser mantendo a direção. Testar esquiva com alerta à direita e à esquerda, pulso, míssil, supernova, colisão e retorno.
- [ ] Testar controle Bluetooth, teclado, vibração, HUD espelhado e recortes em telas 16:9 e 20:9. Conferir toque na borda e navegação pelo botão Voltar.
- [ ] Alternar entre aplicativos, bloquear, retomar e conferir pausa e áudio. Manter uma sessão de 20 minutos e verificar quadros, bateria, memória, aquecimento e travamentos.
- [ ] Testar Android 12 e Android 16 ou mais recente em aparelhos de capacidades diferentes. Verificar instalação e atualização da versão assinada pelo teste interno.
- [ ] Conferir política dentro e fora do app, retenção de progresso entre aberturas, remoção ao limpar dados e ausência de pedidos de acesso inesperados.
- [ ] Gerar capturas reais com a beta. Conferir que nenhum segredo foi empacotado, que a assinatura corresponde à chave de upload e que o AAB é válido antes de avançar.

## Regressão da beta 2

- [ ] Com dados anteriores, abrir a carreira e confirmar o piloto, as etapas e os ajustes. Atualizar sem desinstalar.
- [ ] Avançar de Cindra pelo pódio, testar Repetir e Menu. No controle, usar A para seguir, X para repetir com a opção Seguir disponível e B para voltar ao menu.
- [ ] Sair logo após cruzar a linha e verificar o progresso. Abandonar antes da chegada não deve liberar pistas.
- [ ] Chegar em segundo em Nívea e repetir. Vencer e conferir o título da Copa. Disputar uma rápida e conferir que a classificação da Copa permanece igual.
- [ ] Comparar tempos com as mesmas opções de voltas, obstáculos, assistência, aceleração e disparo. Trocar opções e conferir a separação das marcas.
- [ ] Testar o HUD em celular pequeno, tela com recorte e tablet. Verificar se os três botões do pódio respondem, inclusive após redimensionar.
- [ ] Com turbo e direção ativos, verificar se a adaptação de resolução preserva o toque e a legibilidade do HUD. Suspender e retomar sem deixar aceleração ou laser presos.
- [ ] Conferir recuperação de vídeo em aparelho de teste. Se o processo de renderização for encerrado, Reabrir deve voltar ao menu sem reinícios sucessivos.
