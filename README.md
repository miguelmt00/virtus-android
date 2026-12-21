# VIRTUS — Android

VIRTUS é um espaço pessoal para organizar compromissos, tarefas, leituras, projetos e vida espiritual, com interface em vinho, dourado e marfim.

## Versão 0.2 — funcionalidades implementadas

- **Início:** resumo de tarefas concluídas e pendentes, contagem de registros e próximos compromissos cadastrados.
- **Agenda:** cadastrar, editar e excluir compromissos com data, horário e observações.
- **Tarefas:** cadastrar, editar, excluir e marcar tarefas como concluídas.
- **Leituras:** cadastrar livros e materiais, adicionar notas, definir uma meta e atualizar o progresso de 0 a 100%.
- **Projetos:** cadastrar, editar, excluir e marcar projetos como concluídos.
- **Fé:** registrar intenções de oração e fazer anotações de Lectio Divina nas quatro etapas: leitura, meditação, oração e contemplação/propósito.
- **Armazenamento local:** os registros e as anotações são salvos no próprio aparelho usando SharedPreferences, sem exigir login ou internet para consultar os dados já salvos.

## Limites desta versão

- Os dados ficam armazenados localmente neste aparelho; ainda não há sincronização em nuvem ou conta de usuário.
- A agenda registra data e horário, mas ainda não dispara notificações automáticas.
- Datas e horários são digitados nos campos do formulário (formato sugerido: AAAA-MM-DD e HH:MM).
- Esta versão gera um APK de depuração para instalação e testes. Para publicar na Play Store, será necessário configurar assinatura de lançamento e realizar testes adicionais.

## Gerar APK com GitHub Actions

1. Envie o conteúdo da pasta `Projeto_VIRTUS` para a raiz de um repositório GitHub.
2. Mantenha `.github/workflows/build-apk.yml` no caminho indicado.
3. Abra a aba **Actions** e execute **Build VIRTUS APK**, ou faça um commit na branch `main`.
4. Quando a execução terminar com sucesso, baixe o artefato `VIRTUS-debug-apk`.
5. Extraia o ZIP do artefato e instale `app-debug.apk` no Android.

## Requisitos de compilação

- JDK 17
- Android SDK Platform 35
- Android Build Tools 35.0.0
- Gradle 8.11.1

O workflow configura essas ferramentas automaticamente.

## Identidade

- Nome: VIRTUS
- Paleta: vinho `#521F32`, dourado `#C5A15B`, marfim `#F4EBDD`
- Application ID: `br.com.virtus.app`
