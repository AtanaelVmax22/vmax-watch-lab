# Continuidade do VMAX Watch Lab

O laboratório usa o exemplo oficial do FitCloudPro para testar a integração do VMAXTÉCNICO com o Zeblaze Btalk 3 Plus. Consulte o [README](README.md) para preparar o ambiente e o [registro de testes](docs/RESULTADOS.md) para conhecer os resultados físicos.

A próxima entrega é integrar ao VMAXTÉCNICO o alerta por mudança de estado da rede. O botão de teste do laboratório já enviou VMAXNET e Rede normal ao relógio pelo SDK. Confirme conexão, entrega, retorno da rede e comportamento após reconexão na implementação final.

O Pulse foi instalado e testado. Seu indicador personalizado acompanha a conexão Bluetooth com o celular. O relógio anuncia DIAL_COMPONENT, mas os mostradores consultados reportaram zero componentes editáveis. Para testar um indicador controlado pelo aplicativo, primeiro encontre um mostrador que exponha ao menos um componente e confirme se o SDK alterna seus estilos.

O SDK classificou o chip como IC_8762C. A variante física e a revisão da placa continuam sem confirmação. A consulta oficial não retornou atualização e o caminho de exportação do firmware instalado não foi identificado.

Mantenha o SDK oficial em uma pasta separada, na revisão do instalador. Registre no histórico os testes realizados e se o resultado veio do SDK, do relógio físico ou de confirmação do proprietário.
