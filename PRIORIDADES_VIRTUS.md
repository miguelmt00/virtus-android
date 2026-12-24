# VIRTUS — Lista de prioridades

## Em andamento
- [ ] Santo Terço completo: experiência única de oração guiada com os 20 mistérios, imagens sacras, meditações, referências bíblicas, sugestão automática pelo dia da semana e seleção manual.
  - Catálogo dos 20 mistérios implementado e compartilhado entre a seleção e a oração guiada.
  - Entrada direta intitulada "Santo Terço", sem convite redundante; mostra o conjunto sugerido para o dia e permite seleção manual.
  - Tela de oração reorganizada em um fluxo único: oração atual no topo, imagem do mistério em destaque, meditação e referência bíblica, progresso e controles de etapa.
  - Entrada sem convite redundante: mostra o conjunto sugerido, permite seleção manual e apresenta uma única prévia visual do primeiro mistério; não cria uma galeria de cinco cartões.
  - Na contemplação, a imagem aparece primeiro e a meditação fica em um bloco próprio. Durante as orações, o texto fica no topo, a imagem permanece em destaque e a meditação não é repetida a cada Ave-Maria.
  - Sequência completa incluída: Sinal da Cruz, Credo, Pai-Nosso, três Ave-Marias iniciais (fé, esperança e caridade), Glória, cinco mistérios, Pai-Nosso e dez Ave-Marias individuais em cada dezena, Glória, oração de Fátima opcional e encerramento com Salve-Rainha e Sinal da Cruz.
  - Cada Ave-Maria das dezenas é uma etapa própria; as dez contas permanecem visíveis no indicador de progresso e a imagem do mistério continua durante a dezena.
  - No Santo Terço, a imagem aparece limpa, sem faixa de autoria/licença ou chamada para abrir o Wikimedia. O componente aceita ilustrações locais empacotadas; enquanto a coleção final não é incluída no APK, mantém a busca de cena como alternativa sem créditos visíveis.
  - Testes adicionados para conferir as 79 etapas, as 50 Ave-Marias individuais das dezenas, as três Ave-Marias iniciais, o vínculo da imagem/meditação/referência ao mistério e a oração opcional.
  - Build versionada para VIRTUS 0.4.4 (versionCode 8).
  - Pendente: validar visualmente em aparelho; revisar individualmente a adequação iconográfica dos 20 resultados; empacotar a coleção local definitiva para dispensar internet durante a oração.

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
