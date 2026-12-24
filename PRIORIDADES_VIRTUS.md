# VIRTUS — Lista de prioridades

## Em andamento
- [ ] Santo Terço completo: galeria dos 20 mistérios com arte sacra individual, meditações, referências bíblicas, seleção automática pelo dia da semana, seleção manual e integração à oração guiada.
  - Testes unitários adicionados para conferir os quatro conjuntos, os 20 registros, os campos de meditação/referência e a distribuição semanal dos mistérios.
  - Pipeline do GitHub agora executa `:app:testDebugUnitTest` antes de gerar o APK.
  - Catálogo dos 20 mistérios adicionado.
  - Tela de oração guiada integrada à seção Fé.
  - O guia utiliza o mesmo catálogo dos 20 mistérios, evitando listas duplicadas; meditação e referência bíblica acompanham cada etapa da dezena.
  - Pendente: criar e integrar as 20 imagens sacras individuais na galeria e validar a experiência visual no aparelho.

## Em andamento — Calendário Litúrgico
- [ ] Aprimorar o calendário brasileiro existente, sem criar módulo duplicado.
  - Cartão Santo do Dia apresenta os santos e as biografias breves cadastradas para a data selecionada.
  - Tela nativa de detalhes criada, exibindo descrição, natureza do registro e fonte informada para cada santo.
  - Recordações hagiográficas permanecem diferenciadas do grau litúrgico celebrado na Missa.
  - Primeira integração visual: componente de imagem do santo com busca no Wikimedia Commons, carregamento fora da thread principal, cache em memória e crédito/licença visíveis; quando não houver correspondência, o app informa a ausência em vez de inventar uma imagem.
  - Pendente: validar a correspondência das imagens em aparelho, curar manualmente resultados ambíguos, ampliar biografias com fontes verificadas, revisar a precisão do calendário brasileiro e validar build/testes.

## Reservado para discussão
- [ ] Widget espiritual Android — discutir requisitos com o usuário antes de iniciar qualquer implementação.

## Regra de conclusão
Uma prioridade só deve ser marcada como concluída depois da implementação funcional, integração na navegação do app e validação de build. Não marcar como concluída apenas por existir documentação ou estrutura inicial.
