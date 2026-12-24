# VIRTUS 0.4.4

Aplicativo Android católico de organização pessoal e vida espiritual. O projeto está em desenvolvimento ativo.

## Estado atual

- Versão Android: **0.4.4** (`versionCode 8`).
- `applicationId`: `br.com.virtus.app`.
- Módulo Android: `app/`.
- Workflow de validação e APK: `.github/workflows/build-apk.yml`.
- Branch de desenvolvimento atual: `feat/rosary-20-mysteries-v2`.
- Pull request de desenvolvimento: [PR #3 — Santo Terço e Calendário Litúrgico](https://github.com/miguelmt00/virtus-android/pull/3).

## Compilar e testar

O GitHub Actions configura Java 17, Android SDK 35 e Gradle 8.11.1, executa os testes unitários, compila o APK debug e publica o artefato na execução correspondente.

Para testar a versão mais recente, abra a aba **Actions**, selecione uma execução bem-sucedida do workflow **Build VIRTUS 0.4.4 APK** na branch de desenvolvimento e baixe o artefato `VIRTUS-0.4.4-debug-apk`.

O projeto ainda não inclui Gradle Wrapper; o workflow instala a versão de Gradle explicitamente. A inclusão do wrapper está registrada nas prioridades técnicas.

## Funcionalidades e frentes em andamento

- Navegação entre Início, Agenda, Tarefas, Leituras, Projetos e Fé.
- Persistência local para os dados do aplicativo.
- Calendário litúrgico com navegação, registros de santos e informações de contexto.
- Santo Terço guiado com catálogo dos vinte mistérios, sequência de oração, progresso e primeira coleção de imagens sacras locais.
- Curadoria das imagens restantes, revisão do calendário e validação em aparelho físico continuam em andamento.

## Fluxo de contribuição

- Desenvolver na branch de trabalho indicada para a tarefa e abrir/atualizar o pull request correspondente.
- Não enviar commits diretamente para `main`.
- Não mesclar pull requests sem revisão e autorização explícita.
- Consultar [PRIORIDADES_VIRTUS.md](PRIORIDADES_VIRTUS.md) antes de iniciar uma nova frente.
