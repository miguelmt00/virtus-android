# VIRTUS 0.5.0 — Notas de desenvolvimento

## O que entrou nesta etapa

- Experiência inicial de Santo Terço guiado, com seleção dos mistérios por dia da semana e possibilidade de escolha manual.
- Sequência organizada em orações iniciais, cinco dezenas e encerramento.
- Atualização automática dos mistérios sugeridos e da saudação conforme o dia e o horário local.
- Estrutura preparada para inserir os textos integrais das orações conforme a redação escolhida pelo usuário.
- Cadastro de livros com total de páginas e última página lida.
- Cálculo automático da porcentagem lida: página atual ÷ total de páginas × 100.
- Lembretes individuais para Liturgia Diária, Santo Terço, leitura espiritual e revisão do dia.
- Cada lembrete possui mensagem própria e horário configurável.
- Destaque da Liturgia Diária na tela inicial.
- Busca de santos e celebrações posicionada depois do conteúdo principal do calendário.

## Observações

- Os lembretes usam WorkManager e podem sofrer pequenas variações de horário impostas pelo Android e pelo gerenciamento de bateria.
- O Android 13 ou superior solicita permissão para exibir notificações.
- A sequência do Terço está pronta para receber os textos integrais; eles não foram inventados nem substituídos por versões não aprovadas.
- Esta branch é de desenvolvimento e ainda depende de compilação e validação do APK antes de ser considerada pronta para instalação.
