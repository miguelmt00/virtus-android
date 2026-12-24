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
  - No Santo Terço, as imagens são locais, sem faixas de autoria/licença ou chamadas para acervos; a busca automática foi removida para evitar imagens sem correspondência iconográfica.
  - Primeira remessa de seis obras clássicas, com licença CC0/Open Access verificada, preparada em recursos drawable-nodpi: Anunciação, Natividade, Batismo no Jordão, Última Ceia, Ressurreição e Coroação de Maria.
  - GitHub Actions baixa as seis fontes aprovadas, otimiza em JPEG mantendo a composição completa e persiste os arquivos na branch de desenvolvimento. A compilação também verifica a presença dos seis recursos.
  - Nas orações iniciais, a imagem e a meditação do primeiro mistério acompanham a pessoa; nas dezenas, a oração vem primeiro e a imagem, a identificação, a referência bíblica e as contas ficam logo abaixo.
  - Testes adicionados para conferir as 79 etapas, as 50 Ave-Marias individuais das dezenas, as três Ave-Marias iniciais, o vínculo da imagem/meditação/referência ao mistério e a oração opcional.
  - Build versionada para VIRTUS 0.4.4 (versionCode 8).
  - Seis arquivos locais já confirmados na branch de desenvolvimento: Anunciação, Natividade, Batismo, Última Ceia, Ressurreição e Coroação de Maria. Não dependem de busca online durante a oração.
  - Build VIRTUS 0.4.4 aprovada no commit 60e63e592915d34567800f77afcae5a19a02e8d3: testes unitários, assembleDebug, verificação e upload do APK concluídos na execução GitHub Actions #240.
  - Pendente: concluir a curadoria e o empacotamento das outras 14 imagens; validar visualmente a experiência e a sequência completa em aparelho Android físico.

## Qualidade técnica e estabilidade
- [x] Estabilizar GitHub Actions: versões de Actions compatíveis com Node 24 e concorrência configurada para não cancelar builds em andamento.
- [x] Tornar a recuperação das seis imagens idempotente: validar e reutilizar arquivos locais, baixando somente os ausentes ou corrompidos.
- [x] Atualizar ícones direcionais e indicadores de progresso Compose que usavam APIs obsoletas.
- [ ] Substituir o comando `sdkmanager` legado pela interface Android CLI recomendada, removendo o aviso de descontinuação do workflow.
- [ ] Continuar acompanhando os avisos do Gradle e das bibliotecas nativas; não tratar avisos informativos como falhas de compilação.

## Em andamento — Calendário Litúrgico
- [ ] Aprimorar o calendário brasileiro existente, sem criar módulo duplicado.
  - Cartão Santo do Dia apresenta os santos e as biografias breves cadastradas para a data selecionada.
  - Tela nativa de detalhes criada, exibindo descrição, natureza do registro e fonte informada para cada santo.
  - Recordações hagiográficas permanecem diferenciadas do grau litúrgico celebrado na Missa.
  - Primeira integração visual: componente de imagem do santo com busca no Wikimedia Commons, carregamento fora da thread principal, cache em memória e crédito/licença visíveis; quando não houver correspondência, o app informa a ausência em vez de inventar uma imagem.
  - Pendente: validar a correspondência das imagens em aparelho, curar manualmente resultados ambíguos, ampliar biografias com fontes verificadas, revisar a precisão do calendário brasileiro e validar build/testes.

## Reservado para discussão
- [ ] Widget espiritual Android — discutir requisitos com o usuário antes de iniciar qualquer implementação.

## Identidade visual e ícone
- [ ] Revisar a identidade do VIRTUS com inspiração na heráldica e na cavalaria cristã.
  - Direção em discussão: azul-marinho e dourado, com Cruz de Malta de oito pontas e linguagem de brasão/insígnia medieval.
  - O ícone atualmente integrado ainda usa fundo vinho (#521F32) e uma cruz vetorial dourada de quatro braços; não é a Cruz de Malta.
  - Os arquivos PNG `virtus_icon.png` (raiz e drawable-nodpi) não são a fonte do launcher atual: `ic_launcher.xml` aponta para `virtus_launcher_foreground.xml`.
  - Não substituir o ícone nem a paleta geral antes de comparar a proposta visual e confirmar se o azul-marinho será exclusivo do ícone ou também da interface.

## Higiene do repositório e pull requests
- [x] Auditoria da branch de desenvolvimento: PR #3 está aberto em rascunho, aponta para `main`, está 71 commits à frente e 0 atrás; GitHub reporta mergeabilidade. A execução Actions #242 passou no SHA atual da auditoria.
- [ ] PR #1 (`feat/virtus-home-notifications`) está aberto, mas o GitHub reporta `mergeable=false` / `dirty`: há conflito de integração. Revisar e reaproveitar as funcionalidades úteis antes de decidir fechar ou reconstruir o PR.
- [ ] PR #2 (`design/ui-ux-pro-max-foundation`) está aberto e limpo, mas tem como base `feat/virtus-reminders-streak-rosary-07`, não `main`; avaliar a cadeia de branches e a diferença de versão antes de integrá-lo.
- [x] README principal corrigido para refletir a versão atual e orientar trabalho pela branch de desenvolvimento, sem instruir commits diretos em `main`.
- [ ] Adicionar Gradle Wrapper ao repositório para builds locais reproduzíveis; o workflow atual instala Gradle 8.11.1 explicitamente e continua funcional.

## Regra de conclusão
Uma prioridade só deve ser marcada como concluída depois da implementação funcional, integração na navegação do app e validação de build. Não marcar como concluída apenas por existir documentação ou estrutura inicial.
