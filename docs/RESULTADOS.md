# Registro de desenvolvimento e testes

Os testes foram feitos em Windows, com um celular Android físico e um Zeblaze Btalk 3 Plus. Os resultados abaixo descrevem o aparelho testado.

## Ambiente e execução

O ambiente inicial não expunha Git, Python ou as ferramentas Android no terminal. Foi instalado Git para Windows. Usamos Python portátil para os testes, Microsoft OpenJDK 17 para o Gradle, Azul Zulu 8 para o toolchain do exemplo e Android SDK 34 para o build. O clone do FitCloudPro foi fixado na revisão indicada no README.

Cinco testes Python passaram. O Gradle compilou o APK de debug e o ADB instalou e abriu o aplicativo. O build exigiu priorizar o Maven Central sobre o espelho que retornava HTTP 502 para o KSP.

O celular foi pareado com o ADB por Wi-Fi. A porta de pareamento e a porta de conexão foram diferentes. Na leitura remota, o ADB conseguiu obter o texto da interface. O Android bloqueou a simulação de toques via ADB, então os testes interativos foram acionados no celular.

## Conexão com o relógio

O primeiro vínculo travou em Conectando. O log mostrou uma tentativa de cerca de 30 segundos e código GATT 147. O app já tinha permissões de Bluetooth. Durante a resolução, foram fechados FitCloudPro, Hello Zeblaze e nRF Connect. O fluxo **Device → Bind → Other devices** foi indicado para aparelhos já pareados. A conexão BLE com o Btalk 3 Plus foi confirmada pelos relatórios do SDK.

Consultas consecutivas de interface e mostradores tiveram falhas `BleGattCannotStartException`. Passamos a consultar mostradores primeiro e registrar `DIAL_COMPONENT` independentemente da resposta da lista de espaços. A leitura de mostradores voltou a funcionar. A consulta posterior da interface falhou em algumas tentativas e respondeu em outras.

## Capacidades confirmadas no relatório

| Campo | Resultado |
| --- | --- |
| Modelo | Zeblaze Btalk 3 Plus |
| Software | V1.14 no relógio, `448A.4620.114` no SDK |
| Tela | Circular, 360 × 360 |
| Interface | 3550, serial 3 nas leituras que responderam |
| Mostradores | LCD 3, ferramenta 1.5, cinco espaços reportados |
| Recursos anunciados | DIAL_PUSH, DIAL_COMPONENT, GUI e SPORT_PUSH |
| Recursos não anunciados | CUSTOM_CARD e GAME_PUSH |

## Alerta do VMAXNET

O botão **Enviar alerta de teste** usa `FcMessageFeature.sendNotification` com o tipo `OTHERS_APP`, título **VMAXNET** e texto **Rede normal**. O proprietário confirmou que o alerta chegou ao relógio.

A integração prevista deve enviar um alerta na transição entre rede indisponível e rede normal. O VMAXTÉCNICO ainda precisa receber essa integração e ter o fluxo completo testado.

## Mostrador VMAXNET Pulse

O arquivo do proprietário é um projeto `.tbwf` com manifesto `TiBoWaFe.json` e fundo circular de 480 × 480. Os campos de passos, distância, calorias e pulso apontam para dados do próprio relógio. O manifesto define a apresentação dos campos.

O [Crique Azur](https://norulab.com/en/watch-faces/crique-azur/) foi baixado para comparar a estrutura de um indicador de conexão com imagens separadas. Em uma cópia de teste do Pulse, adicionamos um ícone verde com + e um vermelho com −, mantendo a arte original. O proprietário importou e instalou a cópia e confirmou que os ícones acompanham a conexão Bluetooth com o celular.

O Pulse original apareceu no espaço 4 com ID `1111305`. Uma leitura posterior registrou ID `4747006` no mesmo espaço. Os relatórios de ambos retornaram zero componentes editáveis nos cinco espaços. O sinal `DIAL_COMPONENT` indica uma capacidade geral do relógio. Até o momento, nenhum campo que o VMAXTÉCNICO possa atualizar no Pulse foi identificado.

## Informações de produção

O botão **Ler informações da placa** chama `requestAssistInfo()`. A consulta retornou os seguintes dados.

| Item | Resultado |
| --- | --- |
| Família de chip inferida pelo SDK | `IC_8762C`, família Realtek RTL8762C |
| Flash | `128M` como exibido no relatório. Espaço de código indisponível. |
| Controlador de toque | 816S, firmware `F0060008` |
| Sensor de movimento | STK8321 |
| Algoritmo de passos | YC, biblioteca `03080014` |
| Algoritmo de calorias | YC baseado em distância, otimização de exercício versão 9 |
| Tela | Modelo e código do driver reportados como 0 |
| Sensor cardíaco | Suporte informado, modelo ausente |
| Bateria na coleta | 51%, 3821 mV. Tensão de carga completa configurada em 4,2 V. |

A família resulta da interpretação de recursos pelo SDK. A variante física, o código da peça e a revisão da placa ainda precisam de confirmação. A pesquisa encontrou o [registro R-R-Y4R-Btalk3Plus](https://fccid.io/R-R-Y4R-Btalk3Plus), sem foto interna ou referência de peça na ficha pública consultada.

## Firmware

A consulta oficial não ofereceu atualização aplicável ao aparelho. Não identificamos uma API documentada para exportar a imagem instalada pelo Bluetooth. Nenhuma atualização de firmware foi instalada durante os testes. Os tamanhos das seções inferidos a partir das leituras OTA não representam espaço livre.

## Pendências

- Integrar a notificação de mudança de status ao VMAXTÉCNICO e validar queda, retorno e reconexão.
- Se for necessário exibir status permanente no mostrador, testar primeiro um dial que reporte componentes editáveis.
- Obter da Zeblaze o código da placa, a variante do chip e a revisão antes de selecionar qualquer firmware de recuperação.
